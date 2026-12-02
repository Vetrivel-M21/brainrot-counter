package com.brainrotcounter.app.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brainrotcounter.app.data.preferences.LimitMode
import com.brainrotcounter.app.data.preferences.SettingsStore
import com.brainrotcounter.app.domain.DetectionMode
import com.brainrotcounter.app.domain.detection.ShortFormApp
import com.brainrotcounter.app.ui.components.ClayButton
import com.brainrotcounter.app.ui.components.ClayButtonStyle
import com.brainrotcounter.app.ui.components.ClayCard
import com.brainrotcounter.app.ui.components.ClayDangerButton
import com.brainrotcounter.app.ui.components.ClayDialog
import com.brainrotcounter.app.ui.components.ClayRadioButton
import com.brainrotcounter.app.ui.components.ClaySecondaryButton
import com.brainrotcounter.app.ui.components.ClaySlider
import androidx.compose.ui.semantics.stateDescription
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.brainrotcounter.app.ui.components.ClayChip
import com.brainrotcounter.app.ui.components.ClaySwitch
import com.brainrotcounter.app.ui.theme.ClayTheme
import com.brainrotcounter.app.ui.theme.isNightThemeMode
import com.brainrotcounter.app.util.IntentHelper
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    settingsStore: SettingsStore,
    currentSizeDp: Int,
    currentOpacity: Float,
    currentMode: DetectionMode,
    isOverlayHidden: Boolean,
    dailyLimit: Int,
    isTrackingPaused: Boolean = false,
    onTogglePauseTracking: () -> Unit = {},
    onResetPosition: () -> Unit,
    onClearAllData: () -> Unit,
    onNavigateBatteryGuide: () -> Unit,
    onNavigateAbout: () -> Unit,
    onNavigateEvidenceCapture: () -> Unit = {},
    onNavigateBrainPreview: () -> Unit = {},
    onNavigateLimitSettings: () -> Unit = {},
    onNavigateCollection: () -> Unit = {},
    onNavigateCollectionPreview: () -> Unit = {},
    onNavigatePermissionGuidePreview: () -> Unit = {},
    onNavigateQuiz: () -> Unit = onNavigateLimitSettings,
    reelCounter: com.brainrotcounter.app.domain.ReelCounter? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showCalibrationDialog by remember { mutableStateOf(false) }
    var showPermissionHelpDialog by remember { mutableStateOf(false) }
    val themeMode by settingsStore.themeModeFlow.collectAsStateWithLifecycle(initialValue = "LIGHT")
    val isNightMode = isNightThemeMode(themeMode)
    val enabledApps by settingsStore.enabledAppsFlow.collectAsStateWithLifecycle(initialValue = ShortFormApp.entries.toSet())
    val limitMode by settingsStore.limitModeFlow.collectAsStateWithLifecycle(initialValue = LimitMode.SHARED)
    val perAppLimits by settingsStore.perAppLimitsFlow.collectAsStateWithLifecycle(
        initialValue = ShortFormApp.entries.associateWith { it.defaultDailyLimit }
    )
    val showOverlayAppBadge by settingsStore.showOverlayAppBadgeFlow.collectAsStateWithLifecycle(initialValue = true)
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ClayTheme.colors.background)
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        Text(
            text = "EQUIPMENT & CONTROLS",
            style = ClayTheme.typography.dossierTag,
            color = ClayTheme.colors.inkMuted
        )
        Text(
            text = "Settings",
            style = ClayTheme.typography.screenTitle,
            color = ClayTheme.colors.ink,
            modifier = Modifier.semantics { heading() }
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Appearance Mode Selector (Light / Night)
        ClayCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "APPEARANCE",
                style = ClayTheme.typography.dossierTag,
                color = ClayTheme.colors.inkMuted,
                modifier = Modifier.semantics { heading() }
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ClayChip(
                    label = "Light",
                    selected = !isNightMode,
                    onClick = { scope.launch { settingsStore.setThemeMode("LIGHT") } },
                    modifier = Modifier
                        .weight(1f)
                        .semantics {
                            stateDescription = if (!isNightMode) "Selected" else "Not selected"
                        }
                )
                ClayChip(
                    label = "Night",
                    selected = isNightMode,
                    onClick = { scope.launch { settingsStore.setThemeMode("NIGHT") } },
                    modifier = Modifier
                        .weight(1f)
                        .semantics {
                            stateDescription = if (isNightMode) "Selected" else "Not selected"
                        }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Banking & Payment Safety (UPI / Google Pay) Clay Card
        ClayCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "BANKING & PAYMENT SAFETY (UPI / GPAY)",
                style = ClayTheme.typography.dossierTag,
                color = ClayTheme.colors.inkMuted
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Pause Tracking",
                        style = ClayTheme.typography.cardTitle,
                        color = ClayTheme.colors.ink
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Removes floating overlay and halts event processing so Google Pay, PhonePe, and banking apps proceed with zero conflict.",
                        style = ClayTheme.typography.cardSubtitle,
                        color = ClayTheme.colors.inkMuted
                    )
                }
                Spacer(modifier = Modifier.padding(horizontal = 8.dp))
                ClaySwitch(
                    checked = isTrackingPaused,
                    onCheckedChange = { onTogglePauseTracking() }
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Quick Access: Add the 'BrainRot Tracking' Quick Settings tile in your Android notification shade to pause/resume with one tap before paying.",
                style = ClayTheme.typography.labelSmall,
                color = ClayTheme.colors.inkMuted
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Floating Pill Configuration Clay Card
        ClayCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "FLOATING PILL CONFIGURATION",
                style = ClayTheme.typography.dossierTag,
                color = ClayTheme.colors.inkMuted
            )
            Spacer(modifier = Modifier.height(12.dp))

            Spacer(modifier = Modifier.height(16.dp))

            // Monitored Apps Clay Card
            ClayCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "MONITORED APPS",
                    style = ClayTheme.typography.dossierTag,
                    color = ClayTheme.colors.inkMuted,
                    modifier = Modifier.semantics { heading() }
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Choose which short-form video apps are counted locally.",
                    style = ClayTheme.typography.cardSubtitle,
                    color = ClayTheme.colors.inkMuted
                )
                Spacer(modifier = Modifier.height(10.dp))
                ShortFormApp.entries.forEachIndexed { idx, app ->
                    val isEnabled = app in enabledApps
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${app.displayName} (${app.badgeCode})",
                                style = ClayTheme.typography.titleSmall,
                                color = ClayTheme.colors.ink
                            )
                            Text(
                                text = app.packageNames.joinToString(", "),
                                style = ClayTheme.typography.labelSmall,
                                color = ClayTheme.colors.inkMuted
                            )
                        }
                        ClaySwitch(
                            checked = isEnabled,
                            onCheckedChange = { checked ->
                                scope.launch { settingsStore.setAppEnabled(app, checked) }
                            }
                        )
                    }
                    if (idx < ShortFormApp.entries.lastIndex) {
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Hide overlay switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Hide Floating Pill",
                        style = ClayTheme.typography.titleMedium,
                        color = ClayTheme.colors.ink
                    )
                    Text(
                        text = "Counting continues quietly in the background.",
                        style = ClayTheme.typography.labelSmall,
                        color = ClayTheme.colors.inkMuted
                    )
                }
                Spacer(modifier = Modifier.padding(horizontal = 8.dp))
                ClaySwitch(
                    checked = isOverlayHidden,
                    onCheckedChange = { scope.launch { settingsStore.setOverlayHidden(it) } }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Optional app indicator switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Show App Badge (IG / TT / YT)",
                        style = ClayTheme.typography.titleMedium,
                        color = ClayTheme.colors.ink
                    )
                    Text(
                        text = "Displays a compact app tag on the floating pill.",
                        style = ClayTheme.typography.labelSmall,
                        color = ClayTheme.colors.inkMuted
                    )
                }
                Spacer(modifier = Modifier.padding(horizontal = 8.dp))
                ClaySwitch(
                    checked = showOverlayAppBadge,
                    onCheckedChange = { scope.launch { settingsStore.setShowOverlayAppBadge(it) } }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Size Tactile Clay Slider (40dp to 96dp)
            Text(
                text = "Pill Size: ${currentSizeDp}dp",
                style = ClayTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = ClayTheme.colors.ink
            )
            Spacer(modifier = Modifier.height(6.dp))
            ClaySlider(
                value = currentSizeDp.toFloat(),
                onValueChange = { scope.launch { settingsStore.setOverlaySizeDp(it.toInt()) } },
                valueRange = 40f..96f
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Opacity Tactile Clay Slider (20% to 100%)
            Text(
                text = "Pill Opacity: ${(currentOpacity * 100).toInt()}%",
                style = ClayTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = ClayTheme.colors.ink
            )
            Spacer(modifier = Modifier.height(6.dp))
            ClaySlider(
                value = currentOpacity,
                onValueChange = { scope.launch { settingsStore.setOverlayOpacity(it) } },
                valueRange = 0.2f..1.0f
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Reset Position Clay Button
            ClaySecondaryButton(
                onClick = onResetPosition,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "RESET PILL POSITION TO TOP",
                    style = ClayTheme.typography.titleSmall
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Detection Mode Picker Clay Card
        ClayCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "DETECTION MODE",
                style = ClayTheme.typography.dossierTag,
                color = ClayTheme.colors.inkMuted
            )
            Spacer(modifier = Modifier.height(8.dp))

            DetectionMode.entries.forEach { mode ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { scope.launch { settingsStore.setDetectionMode(mode) } }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ClayRadioButton(
                        selected = currentMode == mode,
                        onClick = { scope.launch { settingsStore.setDetectionMode(mode) } }
                    )
                    Spacer(modifier = Modifier.padding(horizontal = 6.dp))
                    Text(
                        text = when (mode) {
                            DetectionMode.AUTO -> "Auto (Scroll with 30s Time Fallback)"
                            DetectionMode.SCROLL_ONLY -> "Scroll Only (Physical Swipes)"
                            DetectionMode.TIME_ONLY -> "Time Only (1 reel per 20 seconds)"
                        },
                        style = ClayTheme.typography.bodySmall,
                        color = if (currentMode == mode) ClayTheme.colors.primaryText else ClayTheme.colors.ink
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Calibration Diagnostic Clay Card
        ClayCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "DIAGNOSTIC CALIBRATION",
                style = ClayTheme.typography.dossierTag,
                color = ClayTheme.colors.inkMuted
            )
            Spacer(modifier = Modifier.height(8.dp))
            Column {
                Text(
                    text = "Reels not counting? Fix it",
                    style = ClayTheme.typography.cardTitle,
                    color = ClayTheme.colors.ink
                )
                Text(
                    text = "Guided 5-swipe test to verify detection layer and active method.",
                    style = ClayTheme.typography.cardSubtitle,
                    color = ClayTheme.colors.inkMuted
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            ClaySecondaryButton(
                onClick = { showCalibrationDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "RUN CALIBRATION TEST →",
                    style = ClayTheme.typography.titleSmall
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Device Battery & Autostart Guide Clay Card
        ClayCard(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onNavigateBatteryGuide() }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "OEM BATTERY & AUTOSTART GUIDE",
                        style = ClayTheme.typography.dossierTag,
                        color = ClayTheme.colors.primaryText
                    )
                    Text(
                        text = "Prevent background termination on Samsung, Xiaomi, etc.",
                        style = ClayTheme.typography.cardSubtitle,
                        color = ClayTheme.colors.inkMuted
                    )
                }
                Text(
                    text = "OPEN →",
                    style = ClayTheme.typography.badgeLabel,
                    color = ClayTheme.colors.primaryText
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Specimen Collection Card
        ClayCard(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onNavigateCollection() }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "SPECIMEN COLLECTION",
                        style = ClayTheme.typography.dossierTag,
                        color = ClayTheme.colors.primaryText
                    )
                    Text(
                        text = "Inspect earned milestone stamps and laboratory protocols.",
                        style = ClayTheme.typography.cardSubtitle,
                        color = ClayTheme.colors.inkMuted
                    )
                }
                Text(
                    text = "VIEW →",
                    style = ClayTheme.typography.badgeLabel,
                    color = ClayTheme.colors.primaryText
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Permission Help Card
        ClayCard(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showPermissionHelpDialog = true }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "PERMISSION HELP",
                        style = ClayTheme.typography.dossierTag,
                        color = ClayTheme.colors.primaryText
                    )
                    Text(
                        text = "Animated interactive setup guides for Accessibility, Overlay, Battery, and Restricted settings.",
                        style = ClayTheme.typography.cardSubtitle,
                        color = ClayTheme.colors.inkMuted
                    )
                }
                Text(
                    text = "GUIDE →",
                    style = ClayTheme.typography.badgeLabel,
                    color = ClayTheme.colors.primaryText
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Daily Limit Mode & Configuration Clay Card
        ClayCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "DAILY LIMIT MODE",
                style = ClayTheme.typography.dossierTag,
                color = ClayTheme.colors.inkMuted,
                modifier = Modifier.semantics { heading() }
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ClayChip(
                    label = "Shared Limit",
                    selected = limitMode == LimitMode.SHARED,
                    onClick = { scope.launch { settingsStore.setLimitMode(LimitMode.SHARED) } },
                    modifier = Modifier.weight(1f)
                )
                ClayChip(
                    label = "Per-App Limits",
                    selected = limitMode == LimitMode.PER_APP,
                    onClick = { scope.launch { settingsStore.setLimitMode(LimitMode.PER_APP) } },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            if (limitMode == LimitMode.SHARED) {
                Text(
                    text = "Shared limit: $dailyLimit total reels/shorts per day across all enabled apps.",
                    style = ClayTheme.typography.cardSubtitle,
                    color = ClayTheme.colors.inkMuted
                )
                Spacer(modifier = Modifier.height(12.dp))
                ClaySecondaryButton(
                    onClick = onNavigateLimitSettings,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "CHANGE SHARED LIMIT →",
                        style = ClayTheme.typography.titleSmall
                    )
                }
            } else {
                Text(
                    text = "Each app has its own independent daily limit, soft warning (80%), and soft block (100%).",
                    style = ClayTheme.typography.cardSubtitle,
                    color = ClayTheme.colors.inkMuted
                )
                Spacer(modifier = Modifier.height(10.dp))
                ShortFormApp.entries.forEach { app ->
                    val appLimit = perAppLimits[app] ?: app.defaultDailyLimit
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${app.displayName} (${app.badgeCode})",
                            style = ClayTheme.typography.bodyMedium,
                            color = ClayTheme.colors.ink,
                            modifier = Modifier.weight(1f)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ClayChip(
                                label = "-10",
                                selected = false,
                                onClick = {
                                    scope.launch { settingsStore.setAppDailyLimit(app, (appLimit - 10).coerceAtLeast(20)) }
                                }
                            )
                            Text(
                                text = "$appLimit",
                                style = ClayTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = ClayTheme.colors.primaryText
                            )
                            ClayChip(
                                label = "+10",
                                selected = false,
                                onClick = {
                                    scope.launch { settingsStore.setAppDailyLimit(app, (appLimit + 10).coerceAtMost(500)) }
                                }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // About & Legal Clay Card
        ClayCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateAbout() }
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "About & Licenses",
                    style = ClayTheme.typography.bodyMedium,
                    color = ClayTheme.colors.ink
                )
                Text(
                    text = "v1.0.0 →",
                    style = ClayTheme.typography.cardSubtitle,
                    color = ClayTheme.colors.inkMuted
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { IntentHelper.openPrivacyPolicy(context) }
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Privacy Policy",
                    style = ClayTheme.typography.bodyMedium,
                    color = ClayTheme.colors.ink
                )
                Text(
                    text = "Offline Only ↗",
                    style = ClayTheme.typography.dossierTag,
                    color = ClayTheme.colors.primaryText
                )
            }
        }

        if (com.brainrotcounter.app.BuildConfig.DEBUG) {
            Spacer(modifier = Modifier.height(16.dp))
            ClayCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "DIAGNOSTIC EVIDENCE LAB (DEBUG)",
                    style = ClayTheme.typography.dossierTag,
                    color = ClayTheme.colors.dangerText
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Capture real-device node trees (depth ≤ 8) and record 10-swipe event streams to verify Instagram view IDs and indices without reading text.",
                    style = ClayTheme.typography.cardSubtitle,
                    color = ClayTheme.colors.inkMuted
                )
                Spacer(modifier = Modifier.height(12.dp))
                ClaySecondaryButton(
                    onClick = onNavigateEvidenceCapture,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "OPEN EVIDENCE CAPTURE TOOL →",
                        style = ClayTheme.typography.titleSmall
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                ClaySecondaryButton(
                    onClick = onNavigateBrainPreview,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "PREVIEW BRAIN CHARACTERS (ALL SIZES) →",
                        style = ClayTheme.typography.titleSmall
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                ClaySecondaryButton(
                    onClick = onNavigateCollectionPreview,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "PREVIEW COLLECTION TILES (ALL STATES) →",
                        style = ClayTheme.typography.titleSmall
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                ClaySecondaryButton(
                    onClick = onNavigatePermissionGuidePreview,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "PREVIEW PERMISSION GUIDES (MOCK PHONE) →",
                        style = ClayTheme.typography.titleSmall
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Danger Zone: Delete All Data Clay Pillow Button
        ClayDangerButton(
            onClick = { showDeleteConfirm = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "DELETE ALL MY DATA",
                style = ClayTheme.typography.titleMedium
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    if (showDeleteConfirm) {
        ClayDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = "Erase Observation Archive?",
            confirmButton = {
                ClayDangerButton(
                    onClick = {
                        showDeleteConfirm = false
                        onClearAllData()
                    }
                ) {
                    Text(text = "ERASE EVERYTHING")
                }
            },
            dismissButton = {
                ClaySecondaryButton(onClick = { showDeleteConfirm = false }) {
                    Text(text = "CANCEL")
                }
            }
        ) {
            Text(
                text = "This will permanently delete all daily counts, streaks, and reset your preferences. This action cannot be undone.",
                style = ClayTheme.typography.bodySmall,
                color = ClayTheme.colors.ink
            )
        }
    }

    if (showCalibrationDialog) {
        CalibrationDialog(
            reelCounter = reelCounter,
            onDismiss = { showCalibrationDialog = false }
        )
    }

    if (showPermissionHelpDialog) {
        com.brainrotcounter.app.ui.components.PermissionHelpDialog(
            onDismiss = { showPermissionHelpDialog = false }
        )
    }
}
