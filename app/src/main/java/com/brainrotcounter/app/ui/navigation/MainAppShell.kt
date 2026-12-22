package com.brainrotcounter.app.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import com.brainrotcounter.app.data.local.DailyCountEntity
import com.brainrotcounter.app.data.preferences.LimitMode
import com.brainrotcounter.app.data.preferences.SettingsStore
import com.brainrotcounter.app.domain.DetectionMode
import com.brainrotcounter.app.domain.detection.ShortFormApp
import com.brainrotcounter.app.ui.about.AboutScreen
import com.brainrotcounter.app.ui.battery.BatteryGuideScreen
import com.brainrotcounter.app.ui.components.InkNavHomeIcon
import com.brainrotcounter.app.ui.components.InkNavSettingsIcon
import com.brainrotcounter.app.ui.components.InkNavStatsIcon
import com.brainrotcounter.app.ui.components.InkNavWatchIcon
import com.brainrotcounter.app.ui.home.HomeScreen
import com.brainrotcounter.app.ui.stats.StatsScreen
import com.brainrotcounter.app.ui.settings.SettingsScreen
import com.brainrotcounter.app.ui.watch.WatchInsteadScreen

enum class AppTab(val label: String) {
    HOME("Home"),
    STATS("Stats"),
    WATCH("Watch"),
    SETTINGS("Settings")
}

enum class SubScreen {
    NONE,
    ABOUT,
    BATTERY_GUIDE,
    EVIDENCE_CAPTURE,
    BRAIN_PREVIEW,
    LIMIT_SETTINGS,
    COLLECTION,
    COLLECTION_PREVIEW,
    PERMISSION_GUIDE_PREVIEW
}

@Composable
fun MainAppShell(
    todayEntity: DailyCountEntity,
    history: List<DailyCountEntity>,
    activeDates: Set<String> = emptySet(),
    settingsStore: SettingsStore,
    currentSizeDp: Int,
    currentOpacity: Float,
    currentMode: DetectionMode,
    isOverlayHidden: Boolean,
    dailyLimit: Int,
    limitMode: LimitMode = LimitMode.SHARED,
    enabledApps: Set<ShortFormApp> = ShortFormApp.entries.toSet(),
    perAppLimits: Map<ShortFormApp, Int> = ShortFormApp.entries.associateWith { it.defaultDailyLimit },
    appCounts: Map<ShortFormApp, Int> = ShortFormApp.entries.associateWith { 0 },
    accessibilityStatus: com.brainrotcounter.app.util.ServiceStatus = com.brainrotcounter.app.util.ServiceStatus.OFF,
    isOverlayEnabled: Boolean,
    isTrackingPaused: Boolean = false,
    dailyCountRepository: com.brainrotcounter.app.data.repository.DailyCountRepository? = null,
    onTogglePauseTracking: () -> Unit = {},
    onEnableAccessibility: () -> Unit,
    onEnableOverlay: () -> Unit,
    onResetPosition: () -> Unit,
    onClearAllData: () -> Unit,
    reelCounter: com.brainrotcounter.app.domain.ReelCounter? = null
) {
    val counterState by (reelCounter?.state ?: remember { kotlinx.coroutines.flow.MutableStateFlow(com.brainrotcounter.app.domain.ReelCounterState()) }).collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var selectedTab by remember { mutableStateOf(AppTab.HOME) }
    var currentSubScreen by remember { mutableStateOf(SubScreen.NONE) }

    BackHandler(enabled = currentSubScreen != SubScreen.NONE) {
        currentSubScreen = SubScreen.NONE
    }

    Scaffold(
        bottomBar = {
            if (currentSubScreen == SubScreen.NONE) {
                com.brainrotcounter.app.ui.components.ClayBottomNavBar(
                    selectedTab = selectedTab,
                    onTabSelected = { selectedTab = it },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (currentSubScreen) {
                SubScreen.ABOUT -> {
                    AboutScreen()
                }
                SubScreen.BATTERY_GUIDE -> {
                    BatteryGuideScreen()
                }
                SubScreen.EVIDENCE_CAPTURE -> {
                    com.brainrotcounter.app.ui.debug.EvidenceCaptureScreen(
                        onNavigateBack = { currentSubScreen = SubScreen.NONE }
                    )
                }
                SubScreen.BRAIN_PREVIEW -> {
                    com.brainrotcounter.app.ui.debug.BrainPreviewScreen(
                        onNavigateBack = { currentSubScreen = SubScreen.NONE }
                    )
                }
                SubScreen.LIMIT_SETTINGS -> {
                    com.brainrotcounter.app.ui.limit.SetDailyLimitScreen(
                        settingsStore = settingsStore,
                        initialLimit = dailyLimit,
                        onComplete = {
                            scope.launch {
                                dailyCountRepository?.evaluateAndPersistAchievements()
                            }
                            currentSubScreen = SubScreen.NONE
                        }
                    )
                }
                SubScreen.COLLECTION -> {
                    com.brainrotcounter.app.ui.collection.CollectionScreen(
                        history = history,
                        activeDates = activeDates,
                        dailyLimit = dailyLimit,
                        repository = dailyCountRepository,
                        settingsStore = settingsStore,
                        onNavigateBack = { currentSubScreen = SubScreen.NONE }
                    )
                }
                SubScreen.COLLECTION_PREVIEW -> {
                    com.brainrotcounter.app.ui.debug.CollectionPreviewScreen(
                        onNavigateBack = { currentSubScreen = SubScreen.NONE }
                    )
                }
                SubScreen.PERMISSION_GUIDE_PREVIEW -> {
                    com.brainrotcounter.app.ui.debug.PermissionGuidePreviewScreen(
                        onNavigateBack = { currentSubScreen = SubScreen.NONE }
                    )
                }
                SubScreen.NONE -> {
                    when (selectedTab) {
                        AppTab.HOME -> HomeScreen(
                            todayCount = todayEntity.count,
                            accessibilityStatus = accessibilityStatus,
                            isOverlayEnabled = isOverlayEnabled,
                            isOverlayHidden = isOverlayHidden,
                            dailyLimit = dailyLimit,
                            limitMode = limitMode,
                            enabledApps = enabledApps,
                            perAppLimits = perAppLimits,
                            appCounts = appCounts,
                            history = history,
                            activeDates = activeDates,
                            isTrackingPaused = isTrackingPaused,
                            isEstimated = counterState.isTimeFallbackActive,
                            repository = dailyCountRepository,
                            settingsStore = settingsStore,
                            onEnableAccessibility = onEnableAccessibility,
                            onEnableOverlay = onEnableOverlay,
                            onTogglePauseTracking = onTogglePauseTracking,
                            onUpdateDailyLimit = {
                                scope.launch {
                                    settingsStore.setDailyLimit(it)
                                    dailyCountRepository?.evaluateAndPersistAchievements(customDailyLimit = it)
                                }
                            },
                            onNavigateCollection = { currentSubScreen = SubScreen.COLLECTION },
                            onNavigateWatch = { selectedTab = AppTab.WATCH }
                        )
                        AppTab.STATS -> StatsScreen(
                            history = history,
                            activeDates = activeDates,
                            dailyLimit = dailyLimit,
                            limitMode = limitMode,
                            enabledApps = enabledApps,
                            perAppLimits = perAppLimits,
                            appCounts = appCounts,
                            repository = dailyCountRepository,
                            settingsStore = settingsStore,
                            onNavigateCollection = { currentSubScreen = SubScreen.COLLECTION }
                        )
                        AppTab.WATCH -> {
                            WatchInsteadScreen(
                                onSwapTapped = {
                                    scope.launch {
                                        settingsStore.incrementDocumentarySwaps()
                                        dailyCountRepository?.evaluateAndPersistAchievements()
                                    }
                                }
                            )
                        }
                        AppTab.SETTINGS -> SettingsScreen(
                            settingsStore = settingsStore,
                            currentSizeDp = currentSizeDp,
                            currentOpacity = currentOpacity,
                            currentMode = currentMode,
                            isOverlayHidden = isOverlayHidden,
                            dailyLimit = dailyLimit,
                            isTrackingPaused = isTrackingPaused,
                            onTogglePauseTracking = onTogglePauseTracking,
                            onResetPosition = onResetPosition,
                            onClearAllData = onClearAllData,
                            onNavigateBatteryGuide = { currentSubScreen = SubScreen.BATTERY_GUIDE },
                            onNavigateAbout = { currentSubScreen = SubScreen.ABOUT },
                            onNavigateEvidenceCapture = { currentSubScreen = SubScreen.EVIDENCE_CAPTURE },
                            onNavigateBrainPreview = { currentSubScreen = SubScreen.BRAIN_PREVIEW },
                            onNavigateLimitSettings = { currentSubScreen = SubScreen.LIMIT_SETTINGS },
                            onNavigateCollection = { currentSubScreen = SubScreen.COLLECTION },
                            onNavigateCollectionPreview = { currentSubScreen = SubScreen.COLLECTION_PREVIEW },
                            onNavigatePermissionGuidePreview = { currentSubScreen = SubScreen.PERMISSION_GUIDE_PREVIEW },
                            reelCounter = reelCounter
                        )
                    }
                }
            }
        }
    }
}

