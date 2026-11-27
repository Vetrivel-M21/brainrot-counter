package com.brainrotcounter.app.domain.detection

import com.brainrotcounter.app.data.preferences.SettingsStore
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
 * Step 4: Self-Learning IDs with Validation.
 *
 * Rules:
 * - Candidate ID: viewIdResourceName found by Layer 2.
 * - Promotion criteria (ALL must be true):
 *   1. Seen on >= 5 consecutive counted swipes.
 *   2. Node is full-screen.
 *   3. Appeared on >= 3 separate Reels sessions.
 *   4. NOT present on a screen classified as non-Reels.
 * - Caps stored IDs at 10 (FIFO).
 * - Demotes/removes learned ID if seen on a non-Reels screen.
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

    private val candidates = mutableMapOf<String, CandidateIdState>()

    private val _learnedIds = MutableStateFlow<Set<String>>(emptySet())
    val learnedIds: StateFlow<Set<String>> = _learnedIds.asStateFlow()

    init {
        settingsStore?.let { store ->
            scope.launch {
                store.learnedIdsFlow.collect { ids ->
                    _learnedIds.value = ids
                }
            }
        }
    }

    /**
     * Record a candidate ID on a counted swipe in Reels.
     */
    fun onCountedSwipeInReels(
        candidateId: String?,
        isFullScreen: Boolean,
        sessionId: Long
    ) {
        if (candidateId == null || candidateId.isBlank() || !isFullScreen) {
            return
        }

        val current = candidates[candidateId] ?: CandidateIdState(candidateId = candidateId)

        // Increment consecutive swipes and record session
        val updated = current.copy(
            consecutiveSwipes = current.consecutiveSwipes + 1,
            distinctSessions = current.distinctSessions + sessionId
        )
        candidates[candidateId] = updated

        // Check promotion criteria
        if (shouldPromote(updated)) {
            promoteId(candidateId)
        }
    }

    /**
     * Called when a screen is classified as non-Reels (e.g. Home feed, Explore, Stories).
     * Any candidate or learned ID present here is permanently disqualified / demoted.
     */
    fun onNonReelsScreenInspected(detectedIds: Collection<String>) {
        for (id in detectedIds) {
            // Disqualify candidate
            candidates[id]?.let {
                candidates[id] = it.copy(appearedOnNonReels = true)
            }

            // Demote from learned IDs if currently present
            if (_learnedIds.value.contains(id)) {
                demoteId(id)
            }
        }
    }

    private fun shouldPromote(candidate: CandidateIdState): Boolean {
        return candidate.consecutiveSwipes >= REQUIRED_CONSECUTIVE_SWIPES &&
                candidate.distinctSessions.size >= REQUIRED_SEPARATE_SESSIONS &&
                !candidate.appearedOnNonReels &&
                !_learnedIds.value.contains(candidate.candidateId)
    }

    private fun promoteId(id: String) {
        val currentSet = _learnedIds.value.toMutableList()
        if (!currentSet.contains(id)) {
            if (currentSet.size >= MAX_LEARNED_IDS) {
                currentSet.removeAt(0) // Drop oldest
            }
            currentSet.add(id)
            val newSet = currentSet.toSet()
            _learnedIds.value = newSet
            settingsStore?.let { store ->
                scope.launch {
                    store.setLearnedIds(newSet)
                }
            }
        }
    }

    fun demoteId(id: String) {
        val currentSet = _learnedIds.value.toMutableSet()
        if (currentSet.remove(id)) {
            _learnedIds.value = currentSet
            settingsStore?.let { store ->
                scope.launch {
                    store.setLearnedIds(currentSet)
                }
            }
        }
    }

    fun clearAllLearnedIds() {
        candidates.clear()
        _learnedIds.value = emptySet()
        settingsStore?.let { store ->
            scope.launch {
                store.clearLearnedIds()
            }
        }
    }
}

