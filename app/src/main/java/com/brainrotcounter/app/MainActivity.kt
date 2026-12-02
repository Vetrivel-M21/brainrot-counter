package com.brainrotcounter.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.brainrotcounter.app.data.local.DailyCountEntity
import com.brainrotcounter.app.data.preferences.LimitMode
import com.brainrotcounter.app.domain.BrainState
import com.brainrotcounter.app.domain.DetectionMode
import com.brainrotcounter.app.domain.detection.ShortFormApp
import com.brainrotcounter.app.ui.navigation.MainAppShell
import com.brainrotcounter.app.ui.onboarding.OnboardingScreen
import com.brainrotcounter.app.ui.theme.BrainRotTheme
import com.brainrotcounter.app.ui.theme.isNightThemeMode
import com.brainrotcounter.app.util.DateUtils
import com.brainrotcounter.app.util.PermissionChecker
import com.brainrotcounter.app.util.ServiceStatus
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private var accessibilityStatus by mutableStateOf(ServiceStatus.OFF)
    private var isOverlayGranted by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        val app = application as BrainRotApplication
        val container = app.appContainer

        setContent {
            val scope = rememberCoroutineScope()
            val onboardingDone by container.settingsStore.onboardingDoneFlow.collectAsStateWithLifecycle(initialValue = false)

            val todayEntity by container.dailyCountRepository.getTodayCountFlow()
                .collectAsStateWithLifecycle(initialValue = DailyCountEntity(date = DateUtils.getTodayDate(), count = 0))

            val history by container.dailyCountRepository.getRecentHistory(30)
                .collectAsStateWithLifecycle(initialValue = emptyList())

            val currentSizeDp by container.settingsStore.overlaySizeDpFlow.collectAsStateWithLifecycle(initialValue = 48)
            val currentOpacity by container.settingsStore.overlayOpacityFlow.collectAsStateWithLifecycle(initialValue = 0.85f)
            val currentMode by container.settingsStore.detectionModeFlow.collectAsStateWithLifecycle(initialValue = DetectionMode.AUTO)
            val isOverlayHidden by container.settingsStore.overlayHiddenFlow.collectAsStateWithLifecycle(initialValue = false)
            val dailyLimit by container.settingsStore.dailyLimitFlow.collectAsStateWithLifecycle(initialValue = 100)
            val limitMode by container.settingsStore.limitModeFlow.collectAsStateWithLifecycle(initialValue = LimitMode.SHARED)
            val enabledApps by container.settingsStore.enabledAppsFlow.collectAsStateWithLifecycle(initialValue = ShortFormApp.entries.toSet())
            val perAppLimits by container.settingsStore.perAppLimitsFlow.collectAsStateWithLifecycle(
                initialValue = ShortFormApp.entries.associateWith { it.defaultDailyLimit }
            )
            val appCounts by container.dailyCountRepository.getTodayAppCountsFlow().collectAsStateWithLifecycle(
                initialValue = ShortFormApp.entries.associateWith { 0 }
            )
            val isTrackingPaused by container.settingsStore.trackingPausedFlow.collectAsStateWithLifecycle(initialValue = false)
            val themeMode by container.settingsStore.themeModeFlow.collectAsStateWithLifecycle(initialValue = "LIGHT")
            val activeDates by container.dailyCountRepository.getAllActiveDatesFlow().collectAsStateWithLifecycle(initialValue = emptyList())

            // Record active day and evaluate achievements on app open
            LaunchedEffect(Unit) {
                container.dailyCountRepository.recordActiveDay()
                container.dailyCountRepository.evaluateAndPersistAchievements()
            }

            // Re-sync detection mode to active counter
            LaunchedEffect(currentMode) {
                container.reelCounter.detectionMode = currentMode
            }

            BrainRotTheme(darkTheme = isNightThemeMode(themeMode)) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    if (!onboardingDone) {
                        OnboardingScreen(
                            settingsStore = container.settingsStore,
                            onFinish = { agreed ->
                                scope.launch {
                                    container.settingsStore.setOnboardingDone(true)
                                }
                            }
                        )
                    } else {
                        MainAppShell(
                            todayEntity = todayEntity,
                            history = history,
                            activeDates = activeDates.toSet(),
                            settingsStore = container.settingsStore,
                            currentSizeDp = currentSizeDp,
                            currentOpacity = currentOpacity,
                            currentMode = currentMode,
                            isOverlayHidden = isOverlayHidden,
                            dailyLimit = dailyLimit,
                            limitMode = limitMode,
                            enabledApps = enabledApps,
                            perAppLimits = perAppLimits,
                            appCounts = appCounts,
                            accessibilityStatus = accessibilityStatus,
                            isOverlayEnabled = isOverlayGranted,
                            isTrackingPaused = isTrackingPaused,
                            dailyCountRepository = container.dailyCountRepository,
                            onTogglePauseTracking = {
                                scope.launch {
                                    container.settingsStore.setTrackingPaused(!isTrackingPaused)
                                }
                            },
                            onEnableAccessibility = {
                                PermissionChecker.openAccessibilitySettings(this@MainActivity)
                            },
                            onEnableOverlay = {
                                PermissionChecker.openOverlaySettings(this@MainActivity)
                            },
                            onResetPosition = {
                                scope.launch {
                                    container.settingsStore.resetOverlayPosition()
                                }
                            },
                            onClearAllData = {
                                scope.launch {
                                    container.dailyCountRepository.clearAllData()
                                    container.settingsStore.clearAll()
                                }
                            },
                            reelCounter = container.reelCounter
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        accessibilityStatus = PermissionChecker.getAccessibilityStatus(this)
        isOverlayGranted = PermissionChecker.canDrawOverlays(this)
    }
}
