package com.brainrotcounter.app.domain.detection

import com.brainrotcounter.app.data.preferences.SettingsStore
import com.brainrotcounter.app.domain.DetectionConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CandidateIdState(
    val candidateId: String,
    val consecutiveSwipes: Int = 0,
    val distinctSessions: Set<Long> = emptySet(),
    val appearedOnNonReels: Boolean = false
)

/**
 * Step 4: Package-Scoped Self-Learning IDs with Validation.
 *
 * Rules (isolated per packageName so Instagram, TikTok, and YouTube Shorts never cross-contaminate):
 * - Candidate ID: viewIdResourceName found by Layer 2.
 * - Promotion criteria (ALL must be true):
 *   1. Seen on >= 5 consecutive counted swipes.
 *   2. Node is full-screen.
 *   3. Appeared on >= 3 separate Reels/Shorts/Feed sessions.
 *   4. NOT present on a screen classified as non-short-form.
 * - Caps stored IDs at 10 per package (FIFO).
 * - Demotes/removes learned ID if seen on a non-short-form screen for that package.
 */
class LearnedIdValidator(
    private val settingsStore: SettingsStore?,
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
) {

    companion object {
        const val REQUIRED_CONSECUTIVE_SWIPES = 5
        const val REQUIRED_SEPARATE_SESSIONS = 3
        const val MAX_LEARNED_IDS = 10
    }

    private val candidatesByPackage = mutableMapOf<String, MutableMap<String, CandidateIdState>>()

    private val _learnedIdsByPackage = MutableStateFlow<Map<String, Set<String>>>(emptyMap())
    val learnedIdsByPackage: StateFlow<Map<String, Set<String>>> = _learnedIdsByPackage.asStateFlow()

    private val _learnedIds = MutableStateFlow<Set<String>>(emptySet())
    val learnedIds: StateFlow<Set<String>> = _learnedIds.asStateFlow()

    init {
        settingsStore?.let { store ->
            for (pkg in AppDetectionProfiles.ALL_SUPPORTED_PACKAGES) {
                scope.launch {
                    store.learnedIdsForPackageFlow(pkg).collect { ids ->
                        updatePackageState(pkg, ids)
                    }
                }
            }
        }
    }

    private fun updatePackageState(packageName: String, ids: Set<String>) {
        val currentMap = _learnedIdsByPackage.value.toMutableMap()
        currentMap[packageName] = ids
        _learnedIdsByPackage.value = currentMap
        if (packageName == DetectionConfig.INSTAGRAM_PACKAGE_NAME) {
            _learnedIds.value = ids
        }
    }

    fun learnedIdsForPackage(packageName: String): Set<String> {
        return _learnedIdsByPackage.value[packageName] ?: emptySet()
    }

    /**
     * Backward-compatible Instagram overload.
     */
    fun onCountedSwipeInReels(
        candidateId: String?,
        isFullScreen: Boolean,
        sessionId: Long
    ) = onCountedSwipeInReels(
        packageName = DetectionConfig.INSTAGRAM_PACKAGE_NAME,
        candidateId = candidateId,
        isFullScreen = isFullScreen,
        sessionId = sessionId
    )

    /**
     * Record a candidate ID on a counted swipe in a specific package.
     */
    fun onCountedSwipeInReels(
        packageName: String,
        candidateId: String?,
        isFullScreen: Boolean,
        sessionId: Long
    ) {
        if (packageName.isBlank() || candidateId == null || candidateId.isBlank() || !isFullScreen) {
            return
        }

        val pkgCandidates = candidatesByPackage.getOrPut(packageName) { mutableMapOf() }
        val current = pkgCandidates[candidateId] ?: CandidateIdState(candidateId = candidateId)

        val updated = current.copy(
            consecutiveSwipes = current.consecutiveSwipes + 1,
            distinctSessions = current.distinctSessions + sessionId
        )
        pkgCandidates[candidateId] = updated

        if (shouldPromote(packageName, updated)) {
            promoteId(packageName, candidateId)
        }
    }

    /**
     * Backward-compatible Instagram overload.
     */
    fun onNonReelsScreenInspected(detectedIds: Collection<String>) =
        onNonReelsScreenInspected(DetectionConfig.INSTAGRAM_PACKAGE_NAME, detectedIds)

    /**
     * Called when a screen is classified as non-short-form (e.g. Home feed, Explore, Stories, Search).
     * Any candidate or learned ID present here is permanently disqualified / demoted for this package only.
     */
    fun onNonReelsScreenInspected(packageName: String, detectedIds: Collection<String>) {
        val pkgCandidates = candidatesByPackage.getOrPut(packageName) { mutableMapOf() }
        val currentLearned = learnedIdsForPackage(packageName)
        for (id in detectedIds) {
            pkgCandidates[id]?.let {
                pkgCandidates[id] = it.copy(appearedOnNonReels = true)
            }
            if (currentLearned.contains(id)) {
                demoteId(packageName, id)
            }
        }
    }

    private fun shouldPromote(packageName: String, candidate: CandidateIdState): Boolean {
        return candidate.consecutiveSwipes >= REQUIRED_CONSECUTIVE_SWIPES &&
                candidate.distinctSessions.size >= REQUIRED_SEPARATE_SESSIONS &&
                !candidate.appearedOnNonReels &&
                !learnedIdsForPackage(packageName).contains(candidate.candidateId)
    }

    private fun promoteId(packageName: String, id: String) {
        val currentList = learnedIdsForPackage(packageName).toMutableList()
        if (!currentList.contains(id)) {
            if (currentList.size >= MAX_LEARNED_IDS) {
                currentList.removeAt(0)
            }
            currentList.add(id)
            val newSet = currentList.toSet()
            updatePackageState(packageName, newSet)
            settingsStore?.let { store ->
                scope.launch {
                    store.setLearnedIdsForPackage(packageName, newSet)
                }
            }
        }
    }

    fun demoteId(id: String) = demoteId(DetectionConfig.INSTAGRAM_PACKAGE_NAME, id)

    fun demoteId(packageName: String, id: String) {
        val currentSet = learnedIdsForPackage(packageName).toMutableSet()
        if (currentSet.remove(id)) {
            updatePackageState(packageName, currentSet)
            settingsStore?.let { store ->
                scope.launch {
                    store.setLearnedIdsForPackage(packageName, currentSet)
                }
            }
        }
    }

    fun clearAllLearnedIds() {
        candidatesByPackage.clear()
        _learnedIdsByPackage.value = emptyMap()
        _learnedIds.value = emptySet()
        settingsStore?.let { store ->
            scope.launch {
                store.clearLearnedIds()
            }
        }
    }
}
