package com.brainrotcounter.app.domain

import com.brainrotcounter.app.data.repository.DailyCountRepository
import com.brainrotcounter.app.domain.detection.Clock
import com.brainrotcounter.app.domain.detection.ShortFormApp
import com.brainrotcounter.app.domain.detection.SystemClock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class CountingMethod(val displayName: String) {
    SCROLL_INDEX("Scroll index"),
    SETTLED_SWIPE("Settled swipe"),
    TIME_ESTIMATE("Time estimate")
}

data class ReelCounterState(
    val isInReels: Boolean = false,
    val isScreenOn: Boolean = true,
    val isAppForeground: Boolean = true,
    val activeMethod: CountingMethod = CountingMethod.SCROLL_INDEX,
    val isTimeFallbackActive: Boolean = false,
    val currentSessionId: Long = 0L,
    val highestIndexInSession: Int = -1,
    val consecutiveSwipesInSession: Int = 0,
    val lastCountReason: String = "init",
    val timeToFirstCountMs: Long = -1L,
    val lastSettledIndex: Int = -1,
    val baselineIndex: Int = -1,
    val currentApp: ShortFormApp = ShortFormApp.INSTAGRAM
)

/**
 * Robust Distinct Reels Counting Engine.
 *
 * Rules:
 * - Primary Method: Scroll index relative to lastSettledIndex (+1 forward counts).
 *   Resets baseline on index drop without blocking future forward counts.
 * - Secondary Method: Settled swipe when indices are empty (-1).
 * - Minimum 700 ms debounce between increments. No dwell delay.
 * - Session tracking: Explicit start on entering Reels, ends on leaving signal or 10s gap.
 * - Time fallback: In AUTO mode, 30s inactivity triggers +1 per 20s. Restores scroll mode on swipe.
 * - Never counts when screen is off or app is background.
 */
class ReelCounter(
    private val repository: DailyCountRepository,
    private val clock: Clock = SystemClock,
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
) {

    companion object {
        const val MIN_COUNT_GAP_MS = 700L
        const val SETTLE_GAP_MS = 400L
        const val SESSION_RESET_TIMEOUT_MS = 10_000L // 10 seconds
        const val FALLBACK_INACTIVITY_THRESHOLD_MS = 30_000L // 30 seconds
        const val FALLBACK_INTERVAL_MS = 20_000L // 20 seconds
    }

    var detectionMode: DetectionMode = DetectionMode.AUTO

    private val _state = MutableStateFlow(ReelCounterState())
    val state: StateFlow<ReelCounterState> = _state.asStateFlow()

    val isInReels: Boolean
        get() = _state.value.isInReels

    val isFallbackActive: Boolean
        get() = _state.value.isTimeFallbackActive

    val activeMethod: CountingMethod
        get() = _state.value.activeMethod

    private var lastCountTimestamp: Long = 0L
    private var lastScrollEventTimestamp: Long = 0L
    private var lastSettledIndex: Int = -1
    private var leftReelsTimestamp: Long = 0L
    private var lastTimeFallbackCountTimestamp: Long = 0L
    private var settleJob: Job? = null
    private var isSwipePendingSettle: Boolean = false
    private var sessionCounter: Long = 1L
    private var sessionStartTimestamp: Long = 0L
    private var sessionReelsCount: Int = 0

    var onCountIncremented: ((count: Int, state: BrainState) -> Unit)? = null
    var onAppCountIncremented: ((app: ShortFormApp, appCount: Int, totalCount: Int, state: BrainState) -> Unit)? = null
    var onInReelsChanged: ((inReels: Boolean) -> Unit)? = null
    var onSessionStarted: ((sessionId: Long) -> Unit)? = null

    fun setScreenState(isScreenOn: Boolean) {
        _state.value = _state.value.copy(isScreenOn = isScreenOn)
    }

    fun setAppForegroundState(isForeground: Boolean) {
        _state.value = _state.value.copy(isAppForeground = isForeground)
    }

    fun endSession(reason: String = "manual") {
        val now = clock.currentTimeMillis()
        val current = _state.value
        if (current.isInReels) {
            val sessionStart = sessionStartTimestamp
            val sessionReels = sessionReelsCount
            val sessionMethod = current.activeMethod.name.lowercase()
            if (sessionStart > 0L) {
                val appId = current.currentApp.id
                scope.launch {
                    repository.recordSession(
                        startEpochMs = sessionStart,
                        endEpochMs = now,
                        reelCount = sessionReels,
                        method = sessionMethod,
                        appId = appId
                    )
                }
            }
        }

        settleJob?.cancel()
        settleJob = null
        isSwipePendingSettle = false
        lastSettledIndex = -1
        sessionStartTimestamp = 0L
        sessionReelsCount = 0
        leftReelsTimestamp = now

        _state.value = current.copy(
            isInReels = false,
            isTimeFallbackActive = false,
            highestIndexInSession = -1,
            consecutiveSwipesInSession = 0,
            lastCountReason = "session_ended: $reason",
            timeToFirstCountMs = -1L,
            lastSettledIndex = -1,
            baselineIndex = -1
        )

        onInReelsChanged?.invoke(false)
    }

    fun setInReelsState(inReels: Boolean, app: ShortFormApp = _state.value.currentApp) {
        val now = clock.currentTimeMillis()
        val current = _state.value

        if (inReels && current.isInReels && current.currentApp != app) {
            endSession("switched_app: ${current.currentApp.id} -> ${app.id}")
        }

        val latest = _state.value
        if (latest.isInReels != inReels || (inReels && latest.currentApp != app)) {
            if (inReels) {
                val newSessionId = sessionCounter++
                sessionStartTimestamp = now
                sessionReelsCount = 0
                lastSettledIndex = -1
                lastScrollEventTimestamp = now
                lastTimeFallbackCountTimestamp = now

                _state.value = latest.copy(
                    isInReels = true,
                    currentApp = app,
                    currentSessionId = newSessionId,
                    highestIndexInSession = -1,
                    consecutiveSwipesInSession = 0,
                    isTimeFallbackActive = false,
                    activeMethod = CountingMethod.SCROLL_INDEX,
                    lastSettledIndex = -1,
                    baselineIndex = -1,
                    timeToFirstCountMs = -1L,
                    lastCountReason = "session_started: id=$newSessionId app=${app.id}"
                )

                onSessionStarted?.invoke(newSessionId)
                onInReelsChanged?.invoke(true)
            } else {
                endSession("left_reels")
            }
        }
    }

    /**
     * Called on TYPE_VIEW_SCROLLED.
     * Evaluates index method (primary) or settled swipe method (secondary).
     */
    fun onScroll(
        fromIndex: Int = -1,
        toIndex: Int = -1,
        sourceNodeId: String? = null
    ): Boolean {
        val current = _state.value

        // Guard: only count when in Reels, screen on, and app foreground
        if (!current.isInReels && detectionMode != DetectionMode.TIME_ONLY) {
            _state.value = current.copy(lastCountReason = "ignored:not in reels")
            return false
        }
        if (!current.isScreenOn) {
            _state.value = current.copy(lastCountReason = "ignored:screen off")
            return false
        }
        if (!current.isAppForeground) {
            _state.value = current.copy(lastCountReason = "ignored:app not in foreground")
            return false
        }
        if (detectionMode == DetectionMode.TIME_ONLY) return false

        val now = clock.currentTimeMillis()
        lastScrollEventTimestamp = now

        // Physical scroll immediately cancels time fallback
        if (current.isTimeFallbackActive) {
            _state.value = current.copy(
                isTimeFallbackActive = false,
                activeMethod = if (fromIndex >= 0 && toIndex >= 0) CountingMethod.SCROLL_INDEX else CountingMethod.SETTLED_SWIPE
            )
            lastTimeFallbackCountTimestamp = now
        }

        // PRIMARY METHOD: fromIndex / toIndex are populated (>= 0)
        if (fromIndex >= 0 && toIndex >= 0) {
            return handleIndexBasedScroll(fromIndex, toIndex, now)
        }

        // SECONDARY METHOD: Indices empty (-1) or unsupported -> Settled swipe detection
        return handleSettledSwipeScroll(now)
    }

    private fun handleIndexBasedScroll(fromIndex: Int, toIndex: Int, now: Long): Boolean {
        val current = _state.value
        settleJob?.cancel()
        settleJob = null
        isSwipePendingSettle = false

        val targetIndex = if (toIndex != fromIndex) toIndex else fromIndex

        // Case 1: First index event of the session
        if (lastSettledIndex == -1) {
            if (toIndex > fromIndex) {
                // Forward swipe in progress right as session begins
                lastSettledIndex = toIndex
                lastCountTimestamp = now
                val timeToFirst = if (sessionStartTimestamp > 0) now - sessionStartTimestamp else -1L
                val newHighest = maxOf(current.highestIndexInSession, toIndex)

                _state.value = current.copy(
                    activeMethod = CountingMethod.SCROLL_INDEX,
                    highestIndexInSession = newHighest,
                    consecutiveSwipesInSession = current.consecutiveSwipesInSession + 1,
                    lastSettledIndex = toIndex,
                    baselineIndex = fromIndex,
                    lastCountReason = "counted:index (first swipe $fromIndex->$toIndex)",
                    timeToFirstCountMs = timeToFirst
                )
                recordIncrement()
                return true
            } else {
                // Initial static view: establish baseline index
                lastSettledIndex = targetIndex
                _state.value = current.copy(
                    highestIndexInSession = targetIndex,
                    lastSettledIndex = targetIndex,
                    baselineIndex = targetIndex,
                    lastCountReason = "baseline set to index $targetIndex"
                )
                return false
            }
        }

        // Case 2: Subsequent index events in this session
        if (targetIndex > lastSettledIndex) {
            // Forward movement!
            val gap = now - lastCountTimestamp
            if (gap < MIN_COUNT_GAP_MS) {
                _state.value = current.copy(
                    lastCountReason = "ignored:debounce (${gap}ms < ${MIN_COUNT_GAP_MS}ms)"
                )
                return false
            }

            lastCountTimestamp = now
            val isPlusOne = targetIndex == lastSettledIndex + 1
            val timeToFirst = if (current.timeToFirstCountMs < 0 && sessionStartTimestamp > 0) {
                now - sessionStartTimestamp
            } else {
                current.timeToFirstCountMs
            }
            lastSettledIndex = targetIndex
            val newHighest = maxOf(current.highestIndexInSession, targetIndex)
            val newConsecutive = current.consecutiveSwipesInSession + 1

            _state.value = current.copy(
                activeMethod = CountingMethod.SCROLL_INDEX,
                highestIndexInSession = newHighest,
                consecutiveSwipesInSession = newConsecutive,
                lastSettledIndex = targetIndex,
                lastCountReason = if (isPlusOne) "counted:index (+$1 to $targetIndex)" else "counted:index (fast forward to $targetIndex)",
                timeToFirstCountMs = timeToFirst
            )
            recordIncrement()
            return true
        } else if (targetIndex < lastSettledIndex) {
            // Index dropped (scroll back or pager reset to lower index)
            // Reset baseline to new index without counting so future forward swipes count
            val previous = lastSettledIndex
            lastSettledIndex = targetIndex
            _state.value = current.copy(
                lastSettledIndex = targetIndex,
                baselineIndex = targetIndex,
                lastCountReason = "ignored:scroll back / baseline reset ($previous -> $targetIndex)"
            )
            return false
        } else {
            // Same index
            _state.value = current.copy(
                lastCountReason = "ignored:same index ($targetIndex)"
            )
            return false
        }
    }

    private fun handleSettledSwipeScroll(now: Long): Boolean {
        val current = _state.value
        val gap = now - lastCountTimestamp
        if (gap < MIN_COUNT_GAP_MS) {
            _state.value = current.copy(
                lastCountReason = "ignored:debounce (${gap}ms < ${MIN_COUNT_GAP_MS}ms)"
            )
            return false
        }

        lastCountTimestamp = now
        val timeToFirst = if (current.timeToFirstCountMs < 0 && sessionStartTimestamp > 0) {
            now - sessionStartTimestamp
        } else {
            current.timeToFirstCountMs
        }
        val newConsecutive = current.consecutiveSwipesInSession + 1

        _state.value = current.copy(
            activeMethod = CountingMethod.SETTLED_SWIPE,
            consecutiveSwipesInSession = newConsecutive,
            lastCountReason = "counted:settled",
            timeToFirstCountMs = timeToFirst
        )
        recordIncrement()
        return true
    }

    /**
     * Periodic heartbeat (called every 1s while in Reels).
     * Handles 30s inactivity fallback to +1 reel per 20s.
     */
    fun onHeartbeat(): Boolean {
        val current = _state.value
        if (!current.isInReels || !current.isScreenOn || !current.isAppForeground) return false

        val now = clock.currentTimeMillis()

        when (detectionMode) {
            DetectionMode.SCROLL_ONLY -> return false

            DetectionMode.TIME_ONLY -> {
                if (now - lastTimeFallbackCountTimestamp >= FALLBACK_INTERVAL_MS) {
                    lastTimeFallbackCountTimestamp = now
                    _state.value = current.copy(
                        activeMethod = CountingMethod.TIME_ESTIMATE,
                        isTimeFallbackActive = true
                    )
                    recordIncrement()
                    return true
                }
            }

            DetectionMode.AUTO -> {
                val idleDuration = now - lastScrollEventTimestamp
                if (idleDuration >= FALLBACK_INACTIVITY_THRESHOLD_MS) {
                    if (now - lastTimeFallbackCountTimestamp >= FALLBACK_INTERVAL_MS) {
                        lastTimeFallbackCountTimestamp = now
                        _state.value = current.copy(
                            activeMethod = CountingMethod.TIME_ESTIMATE,
                            isTimeFallbackActive = true
                        )
                        recordIncrement()
                        return true
                    }
                }
            }
        }

        return false
    }

    private fun recordIncrement() {
        sessionReelsCount++
        val activeApp = _state.value.currentApp
        val methodStr = _state.value.activeMethod.name.lowercase()
        scope.launch {
            val updated = repository.incrementTodayCount(method = methodStr, app = activeApp)
            val appCount = repository.getTodayAppCountDirect(activeApp).count
            val state = BrainState.fromCount(updated.count)
            onCountIncremented?.invoke(updated.count, state)
            onAppCountIncremented?.invoke(activeApp, appCount, updated.count, state)
        }
    }
}
