package com.brainrotcounter.app.service

import android.accessibilityservice.AccessibilityService
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.brainrotcounter.app.BrainRotApplication
import com.brainrotcounter.app.BuildConfig
import com.brainrotcounter.app.data.preferences.LimitMode
import com.brainrotcounter.app.debug.EvidenceCaptureTool
import com.brainrotcounter.app.debug.ReelsDiagnostics
import com.brainrotcounter.app.domain.BrainState
import com.brainrotcounter.app.domain.ReelCounter
import com.brainrotcounter.app.domain.detection.AndroidAccessibleNode
import com.brainrotcounter.app.domain.detection.AppDetectionProfile
import com.brainrotcounter.app.domain.detection.AppDetectionProfiles
import com.brainrotcounter.app.domain.detection.DetectionResult
import com.brainrotcounter.app.domain.detection.LearnedIdValidator
import com.brainrotcounter.app.domain.detection.ReelsScreenDetector
import com.brainrotcounter.app.domain.detection.ShortFormApp
import com.brainrotcounter.app.overlay.OverlayManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class ReelsAccessibilityService : AccessibilityService() {

    companion object {
        val isConnected = MutableStateFlow(false)
    }

    private val serviceScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var heartbeatJob: Job? = null
    private var watchdogJob: Job? = null
    private var entryRetryJob: Job? = null
    private var screenReceiver: BroadcastReceiver? = null
    private var consecutiveWatchdogMisses = 0

    private var reelCounter: ReelCounter? = null
    private var overlayManager: OverlayManager? = null
    private var learnedIdValidator: LearnedIdValidator? = null
    private var isTrackingPaused = false

    private var enabledApps: Set<ShortFormApp> = ShortFormApp.entries.toSet()
    private var limitMode: LimitMode = LimitMode.SHARED
    private var sharedDailyLimit: Int = 100
    private var perAppLimits: Map<ShortFormApp, Int> = ShortFormApp.entries.associateWith { it.defaultDailyLimit }
    private var currentActivePackage: String? = null
    private var currentProfile: AppDetectionProfile = AppDetectionProfiles.INSTAGRAM

    private val screenDetector by lazy {
        ReelsScreenDetector(
            learnedIdsByPackageSupplier = { pkg -> learnedIdValidator?.learnedIdsForPackage(pkg) ?: emptySet() },
            screenWidthSupplier = { resources.displayMetrics.widthPixels },
            screenHeightSupplier = { resources.displayMetrics.heightPixels }
        )
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        isConnected.value = true
        val app = application as? BrainRotApplication ?: return
        reelCounter = app.appContainer.reelCounter
        overlayManager = app.appContainer.overlayManager
        learnedIdValidator = app.appContainer.learnedIdValidator

        val counter = reelCounter ?: return
        val overlay = overlayManager ?: return
        val repository = app.appContainer.dailyCountRepository

        // Record active day when accessibility service connects
        serviceScope.launch {
            repository.recordActiveDay()
        }

        // Register dynamic screen off/on receiver
        registerScreenReceiver()

        // Observe pause tracking state
        serviceScope.launch {
            app.appContainer.settingsStore.trackingPausedFlow.collectLatest { paused ->
                isTrackingPaused = paused
                if (paused) {
                    counter.setInReelsState(false)
                    overlay.hide()
                    stopWatchdog()
                }
            }
        }

        // Observe enabled apps & limit settings
        serviceScope.launch {
            app.appContainer.settingsStore.enabledAppsFlow.collect { apps ->
                enabledApps = apps
                if (counter.isInReels && counter.state.value.currentApp !in apps) {
                    counter.endSession("app_disabled_in_settings")
                    overlay.hide()
                    stopWatchdog()
                }
            }
        }
        serviceScope.launch {
            app.appContainer.settingsStore.limitModeFlow.collect { mode ->
                limitMode = mode
            }
        }
        serviceScope.launch {
            app.appContainer.settingsStore.dailyLimitFlow.collect { limit ->
                sharedDailyLimit = limit
            }
        }
        serviceScope.launch {
            app.appContainer.settingsStore.perAppLimitsFlow.collect { limits ->
                perAppLimits = limits
            }
        }

        // Connect count increments to overlay animations (limit & brain state reflect active mode/app)
        counter.onAppCountIncremented = { appType, appCount, totalCount, _ ->
            serviceScope.launch {
                val activeLimit = limitForApp(appType)
                val displayCount = if (limitMode == LimitMode.PER_APP) appCount else totalCount
                val brainState = BrainState.fromUsage(appCount, activeLimit)
                overlay.updateCount(
                    count = displayCount,
                    state = brainState,
                    isEstimated = counter.isFallbackActive,
                    limit = activeLimit,
                    appBadge = appType.badgeCode
                )
            }
        }

        // Connect In-Reels state transitions to overlay visibility and watchdog lifecycle
        counter.onInReelsChanged = { inReels ->
            serviceScope.launch {
                if (inReels) {
                    val activeApp = counter.state.value.currentApp
                    val activeLimit = limitForApp(activeApp)
                    val appCount = repository.getTodayAppCountDirect(activeApp).count
                    val totalCount = repository.getTodayCountDirect().count
                    val displayCount = if (limitMode == LimitMode.PER_APP) appCount else totalCount
                    val state = BrainState.fromUsage(appCount, activeLimit)
                    overlay.show(
                        initialCount = displayCount,
                        initialBrainState = state,
                        limit = activeLimit,
                        appBadge = activeApp.badgeCode
                    )
                    startWatchdog()
                } else {
                    overlay.hide()
                    stopWatchdog()
                }
            }
        }

        startHeartbeat()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || isTrackingPaused) return

        val packageName = event.packageName?.toString()
        val className = event.className?.toString()
        val eventTypeStr = AccessibilityEvent.eventTypeToString(event.eventType)

        // Telemetry hook: record event arrival in real time
        if (BuildConfig.DEBUG) {
            val root = try { rootInActiveWindow } catch (_: Exception) { null }
            ReelsDiagnostics.updateServiceEvent(
                packageName = packageName,
                isRootNull = root == null,
                eventType = eventTypeStr,
                className = className
            )
            root?.recycleSafe()
        }

        // 1. Early package filter: only process enabled short-form apps
        val profile = AppDetectionProfiles.forPackage(packageName)
        if (profile == null || profile.app !in enabledApps) {
            if (reelCounter?.isInReels == true) {
                reelCounter?.endSession("non_enabled_package: $packageName")
                overlayManager?.hide()
                stopWatchdog()
            }
            return
        }

        currentProfile = profile
        currentActivePackage = packageName

        // Debug Evidence Capture Tool Hook
        if (BuildConfig.DEBUG) {
            EvidenceCaptureTool.onAccessibilityEvent(event) {
                try {
                    rootInActiveWindow
                } catch (_: Exception) {
                    null
                }
            }
        }

        val counter = reelCounter ?: return

        when (event.eventType) {
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> {
                handleWindowStateChanged(className)
            }

            AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED -> {
                handleWindowContentChanged()
            }

            AccessibilityEvent.TYPE_VIEW_SCROLLED -> {
                if (counter.isInReels) {
                    val sourceNode = event.source
                    val sourceId = try {
                        sourceNode?.viewIdResourceName
                    } finally {
                        sourceNode?.recycleSafe()
                    }

                    val counted = counter.onScroll(
                        fromIndex = event.fromIndex,
                        toIndex = event.toIndex,
                        sourceNodeId = sourceId
                    )

                    if (BuildConfig.DEBUG) {
                        val cState = counter.state.value
                        ReelsDiagnostics.updateCounterState(
                            sessionId = cState.currentSessionId,
                            currentIndex = if (event.toIndex >= 0) event.toIndex else event.fromIndex,
                            highestIndex = cState.highestIndexInSession,
                            baselineIndex = cState.baselineIndex,
                            lastReason = cState.lastCountReason,
                            timeToFirstMs = cState.timeToFirstCountMs
                        )
                    }

                    if (counted && sourceId != null) {
                        val pkg = currentActivePackage ?: currentProfile.packageNames.first()
                        learnedIdValidator?.onCountedSwipeInReels(
                            packageName = pkg,
                            candidateId = sourceId,
                            isFullScreen = true,
                            sessionId = counter.state.value.currentSessionId
                        )
                    }
                }
            }
        }
    }

    private fun handleWindowStateChanged(className: String?) {
        entryRetryJob?.cancel()
        entryRetryJob = null

        val counter = reelCounter ?: return
        val detectionResult = performDetection()
        counter.setInReelsState(detectionResult.inReels, detectionResult.app)

        if (detectionResult.inReels) {
            recordDetectionSuccess(detectionResult)
        } else {
            // View hierarchy may not yet be inflated on the first frame of activity transition.
            entryRetryJob = serviceScope.launch {
                val delayIntervals = listOf(300L, 500L, 700L) // cumulative ~300ms, ~800ms, ~1500ms
                for (d in delayIntervals) {
                    delay(d)
                    if (!isActive) break
                    val retryResult = performDetection()
                    if (retryResult.inReels) {
                        if (BuildConfig.DEBUG) {
                            Log.d("ReelsDetection", "Entry retry succeeded [App ${retryResult.app}, Layer ${retryResult.layer}, Confidence: ${retryResult.confidence}]")
                        }
                        counter.setInReelsState(true, retryResult.app)
                        recordDetectionSuccess(retryResult)
                        break
                    }
                }
            }
        }
    }

    private fun handleWindowContentChanged() {
        val counter = reelCounter ?: return
        val detectionResult = performDetection()
        counter.setInReelsState(detectionResult.inReels, detectionResult.app)

        if (detectionResult.inReels) {
            recordDetectionSuccess(detectionResult)
        } else {
            if (detectionResult.matchedId != null) {
                val pkg = currentActivePackage ?: currentProfile.packageNames.first()
                learnedIdValidator?.onNonReelsScreenInspected(pkg, listOf(detectionResult.matchedId))
            }
        }
    }

    private fun performDetection(): DetectionResult {
        val profile = currentProfile
        val activePkg = currentActivePackage ?: profile.packageNames.first()
        val detectionResult = screenDetector.detectScreen(profile, activePkg) {
            val root = try {
                rootInActiveWindow
            } catch (_: Exception) {
                null
            }
            root?.let { AndroidAccessibleNode(it) }
        }

        if (BuildConfig.DEBUG) {
            ReelsDiagnostics.updateDetection(
                inReels = detectionResult.inReels,
                layer = detectionResult.layer,
                confidence = detectionResult.confidence.name,
                matchedId = detectionResult.matchedId
            )
            Log.d(
                "ReelsDetection",
                "InReels: ${detectionResult.inReels} [Layer ${detectionResult.layer}, Confidence: ${detectionResult.confidence}, Reason: ${detectionResult.reason}]"
            )
        }
        return detectionResult
    }

    private fun recordDetectionSuccess(detectionResult: DetectionResult) {
        if (detectionResult.layer == 2 && detectionResult.matchedId != null) {
            val counter = reelCounter ?: return
            val pkg = currentActivePackage ?: detectionResult.app.packageNames.first()
            learnedIdValidator?.onCountedSwipeInReels(
                packageName = pkg,
                candidateId = detectionResult.matchedId,
                isFullScreen = true,
                sessionId = counter.state.value.currentSessionId
            )
        }
    }

    private fun limitForApp(app: ShortFormApp): Int {
        return if (limitMode == LimitMode.PER_APP) {
            perAppLimits[app] ?: app.defaultDailyLimit
        } else {
            sharedDailyLimit
        }
    }

    /**
     * Watchdog: while the overlay is visible, every 1500ms check rootInActiveWindow.
     * If it is null or its package is not an enabled short-form app on 2 consecutive checks,
     * end the session and remove the overlay immediately.
     */
    private fun startWatchdog() {
        stopWatchdog()
        consecutiveWatchdogMisses = 0
        watchdogJob = serviceScope.launch {
            while (isActive) {
                delay(1500L)
                val root = try {
                    rootInActiveWindow
                } catch (_: Exception) {
                    null
                }
                val activePkg = root?.packageName?.toString()
                root?.recycleSafe()

                val activeApp = ShortFormApp.fromPackage(activePkg)
                if (activeApp == null || activeApp !in enabledApps) {
                    consecutiveWatchdogMisses++
                    if (BuildConfig.DEBUG) {
                        Log.d("ReelsWatchdog", "Miss #$consecutiveWatchdogMisses (activePkg: $activePkg)")
                    }
                    if (consecutiveWatchdogMisses >= 2) {
                        // Instagram has left the foreground!
                        reelCounter?.endSession("watchdog: left foreground (activePkg=$activePkg)")
                        overlayManager?.hide()
                        stopWatchdog()
                    }
                } else {
                    consecutiveWatchdogMisses = 0
                }
            }
        }
    }

    private fun stopWatchdog() {
        watchdogJob?.cancel()
        watchdogJob = null
        consecutiveWatchdogMisses = 0
    }

    /**
     * Dynamic BroadcastReceiver for SCREEN_OFF to immediately hide overlay and end session.
     */
    private fun registerScreenReceiver() {
        if (screenReceiver != null) return
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                when (intent?.action) {
                    Intent.ACTION_SCREEN_OFF -> {
                        if (BuildConfig.DEBUG) {
                            Log.d("ReelsAccessibilityService", "ACTION_SCREEN_OFF: ending session and hiding overlay")
                        }
                        reelCounter?.setScreenState(false)
                        reelCounter?.endSession("screen_off")
                        overlayManager?.hide()
                        stopWatchdog()
                    }
                    Intent.ACTION_USER_PRESENT,
                    Intent.ACTION_SCREEN_ON -> {
                        reelCounter?.setScreenState(true)
                    }
                }
            }
        }
        val filter = IntentFilter(Intent.ACTION_SCREEN_OFF).apply {
            addAction(Intent.ACTION_USER_PRESENT)
            addAction(Intent.ACTION_SCREEN_ON)
        }
        registerReceiver(receiver, filter)
        screenReceiver = receiver
    }

    private fun unregisterScreenReceiver() {
        screenReceiver?.let {
            try {
                unregisterReceiver(it)
            } catch (_: Exception) {}
        }
        screenReceiver = null
    }

    override fun onInterrupt() {
        isConnected.value = false
        stopWatchdog()
        entryRetryJob?.cancel()
        reelCounter?.endSession("service_interrupted")
        overlayManager?.hide()
    }

    override fun onUnbind(intent: android.content.Intent?): Boolean {
        isConnected.value = false
        stopWatchdog()
        unregisterScreenReceiver()
        entryRetryJob?.cancel()
        reelCounter?.endSession("service_unbound")
        overlayManager?.hide()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        super.onDestroy()
        isConnected.value = false
        stopHeartbeat()
        stopWatchdog()
        unregisterScreenReceiver()
        entryRetryJob?.cancel()
        reelCounter?.endSession("service_destroyed")
        overlayManager?.destroy()
        serviceScope.cancel()
    }

    private fun startHeartbeat() {
        heartbeatJob?.cancel()
        heartbeatJob = serviceScope.launch {
            while (isActive) {
                delay(1000L)
                val counter = reelCounter ?: continue
                if (counter.isInReels) {
                    counter.onHeartbeat()
                }
            }
        }
    }

    private fun stopHeartbeat() {
        heartbeatJob?.cancel()
        heartbeatJob = null
    }

    private fun AccessibilityNodeInfo.recycleSafe() {
        try {
            recycle()
        } catch (_: Exception) {
            // Ignored on newer Android versions where recycle is a no-op
        }
    }
}

