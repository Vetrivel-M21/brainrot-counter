package com.brainrotcounter.app.debug

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class LiveDiagnosticState(
    val lastSeenPackage: String = "none",
    val isRootNull: Boolean = false,
    val lastEventType: String = "none",
    val lastEventClassName: String = "none",
    val lastEventTimeMs: Long = 0L,
    val inReels: Boolean = false,
    val detectorLayer: Int = 0,
    val confidence: String = "NONE",
    val matchedId: String? = null,
    val sessionId: Long = 0L,
    val currentIndex: Int = -1,
    val highestIndex: Int = -1,
    val baselineIndex: Int = -1,
    val lastCountReason: String = "init",
    val timeToFirstCountMs: Long = -1L
)

object ReelsDiagnostics {
    private val _liveState = MutableStateFlow(LiveDiagnosticState())
    val liveState: StateFlow<LiveDiagnosticState> = _liveState.asStateFlow()

    fun updateServiceEvent(
        packageName: String?,
        isRootNull: Boolean,
        eventType: String,
        className: String?
    ) {
        _liveState.value = _liveState.value.copy(
            lastSeenPackage = packageName ?: "null",
            isRootNull = isRootNull,
            lastEventType = eventType,
            lastEventClassName = className ?: "unknown",
            lastEventTimeMs = System.currentTimeMillis()
        )
    }

    fun updateDetection(inReels: Boolean, layer: Int, confidence: String, matchedId: String?) {
        _liveState.value = _liveState.value.copy(
            inReels = inReels,
            detectorLayer = layer,
            confidence = confidence,
            matchedId = matchedId
        )
    }

    fun updateCounterState(
        sessionId: Long,
        currentIndex: Int,
        highestIndex: Int,
        baselineIndex: Int,
        lastReason: String,
        timeToFirstMs: Long
    ) {
        _liveState.value = _liveState.value.copy(
            sessionId = sessionId,
            currentIndex = currentIndex,
            highestIndex = highestIndex,
            baselineIndex = baselineIndex,
            lastCountReason = lastReason,
            timeToFirstCountMs = timeToFirstMs
        )
    }
}
