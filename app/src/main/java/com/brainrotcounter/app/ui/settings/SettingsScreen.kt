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
import com.brainrotcounter.app.data.preferences.SettingsStore
import com.brainrotcounter.app.domain.DetectionMode
import com.brainrotcounter.app.ui.components.ClayButton
import com.brainrotcounter.app.ui.components.ClayButtonStyle
import com.brainrotcounter.app.ui.components.ClayCard
import com.brainrotcounter.app.ui.components.ClayDangerButton
import com.brainrotcounter.app.ui.components.ClayDialog
import com.brainrotcounter.app.ui.components.ClayRadioButton
import com.brainrotcounter.app.ui.components.ClaySecondaryButton
import com.brainrotcounter.app.ui.components.ClaySlider
import com.brainrotcounter.app.ui.components.ClaySwitch
import com.brainrotcounter.app.ui.theme.FredokaFontFamily
import com.brainrotcounter.app.ui.theme.ClayTheme
import com.brainrotcounter.app.ui.theme.InkText
import com.brainrotcounter.app.ui.theme.InkTextMuted
import com.brainrotcounter.app.ui.theme.LabGreen
import com.brainrotcounter.app.ui.theme.PaperBackground
import com.brainrotcounter.app.ui.theme.StampRed
import com.brainrotcounter.app.ui.theme.WorkSansFontFamily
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
            fontFamily = WorkSansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            letterSpacing = 1.sp,
            color = ClayTheme.colors.inkMuted
        )
        Text(
            text = "Settings",
            fontFamily = FredokaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 26.sp,
            color = ClayTheme.colors.ink,
            modifier = Modifier.semantics { heading() }
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Banking & Payment Safety (UPI / Google Pay) Clay Card
        ClayCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "BANKING & PAYMENT SAFETY (UPI / GPAY)",
                fontFamily = WorkSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 1.sp,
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
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 17.sp,
                        color = ClayTheme.colors.ink
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Removes floating overlay and halts event processing so Google Pay, PhonePe, and banking apps proceed with zero conflict.",
                        fontFamily = WorkSansFontFamily,
                        fontSize = 13.sp,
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
                fontFamily = WorkSansFontFamily,
                fontSize = 12.sp,
                color = ClayTheme.colors.inkMuted
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Floating Pill Configuration Clay Card
        ClayCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "FLOATING PILL CONFIGURATION",
                fontFamily = WorkSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 1.sp,
                color = ClayTheme.colors.inkMuted
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Hide overlay switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Hide Floating Pill",
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color = ClayTheme.colors.ink
                    )
                    Text(
                        text = "Counting continues quietly in the background.",
                        fontFamily = WorkSansFontFamily,
                        fontSize = 12.sp,
                        color = ClayTheme.colors.inkMuted
                    )
                }
                Spacer(modifier = Modifier.padding(horizontal = 8.dp))
                ClaySwitch(
                    checked = isOverlayHidden,
                    onCheckedChange = { scope.launch { settingsStore.setOverlayHidden(it) } }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Size Tactile Clay Slider (40dp to 96dp)
            Text(
                text = "Pill Size: ${currentSizeDp}dp",
                fontFamily = WorkSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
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
                fontFamily = WorkSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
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
                    fontFamily = FredokaFontFamily,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Detection Mode Picker Clay Card
        ClayCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "DETECTION MODE",
                fontFamily = WorkSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 1.sp,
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
                        fontFamily = WorkSansFontFamily,
                        fontSize = 14.sp,
                        color = if (currentMode == mode) LabGreen else ClayTheme.colors.ink
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Calibration Diagnostic Clay Card
        ClayCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "DIAGNOSTIC CALIBRATION",
                fontFamily = WorkSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 1.sp,
                color = ClayTheme.colors.inkMuted
            )
            Spacer(modifier = Modifier.height(8.dp))
            Column {
                Text(
                    text = "Reels not counting? Fix it",
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 17.sp,
                    color = ClayTheme.colors.ink
                )
                Text(
                    text = "Guided 5-swipe test to verify detection layer and active method.",
                    fontFamily = WorkSansFontFamily,
                    fontSize = 13.sp,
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
                    fontFamily = FredokaFontFamily,
                    fontSize = 14.sp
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
                        fontFamily = WorkSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 1.sp,
                        color = LabGreen
                    )
                    Text(
                        text = "Prevent background termination on Samsung, Xiaomi, etc.",
                        fontFamily = WorkSansFontFamily,
                        fontSize = 13.sp,
                        color = ClayTheme.colors.inkMuted
                    )
                }
                Text(
                    text = "OPEN →",
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = LabGreen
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
                        fontFamily = WorkSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 1.sp,
                        color = LabGreen
                    )
                    Text(
                        text = "Inspect earned milestone stamps and laboratory protocols.",
                        fontFamily = WorkSansFontFamily,
                        fontSize = 13.sp,
                        color = ClayTheme.colors.inkMuted
                    )
                }
                Text(
                    text = "VIEW →",
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = LabGreen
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
                        fontFamily = WorkSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 1.sp,
                        color = LabGreen
                    )
                    Text(
                        text = "Animated interactive setup guides for Accessibility, Overlay, Battery, and Restricted settings.",
                        fontFamily = WorkSansFontFamily,
                        fontSize = 13.sp,
                        color = ClayTheme.colors.inkMuted
                    )
                }
                Text(
                    text = "GUIDE →",
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = LabGreen
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Daily Limit Configuration Clay Card
        ClayCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "DAILY REEL CEILING",
                fontFamily = WorkSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 1.sp,
                color = ClayTheme.colors.inkMuted
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Current limit: $dailyLimit reels per day. Tap below to adjust your daily ceiling with the rotary dial.",
                fontFamily = WorkSansFontFamily,
                fontSize = 13.sp,
                color = ClayTheme.colors.inkMuted
            )
            Spacer(modifier = Modifier.height(12.dp))
            ClaySecondaryButton(
                onClick = onNavigateLimitSettings,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "CHANGE DAILY LIMIT →",
                    fontFamily = FredokaFontFamily,
                    fontSize = 14.sp
                )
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
                    fontFamily = WorkSansFontFamily,
                    fontSize = 15.sp,
                    color = ClayTheme.colors.ink
                )
                Text(
                    text = "v1.0.0 →",
                    fontFamily = WorkSansFontFamily,
                    fontSize = 13.sp,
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
                    fontFamily = WorkSansFontFamily,
                    fontSize = 15.sp,
                    color = ClayTheme.colors.ink
                )
                Text(
                    text = "Offline Only ↗",
                    fontFamily = WorkSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = LabGreen
                )
            }
        }

        if (com.brainrotcounter.app.BuildConfig.DEBUG) {
            Spacer(modifier = Modifier.height(16.dp))
            ClayCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "DIAGNOSTIC EVIDENCE LAB (DEBUG)",
                    fontFamily = WorkSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    letterSpacing = 1.sp,
                    color = StampRed
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Capture real-device node trees (depth ≤ 8) and record 10-swipe event streams to verify Instagram view IDs and indices without reading text.",
                    fontFamily = WorkSansFontFamily,
                    fontSize = 13.sp,
                    color = ClayTheme.colors.inkMuted
                )
                Spacer(modifier = Modifier.height(12.dp))
                ClaySecondaryButton(
                    onClick = onNavigateEvidenceCapture,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "OPEN EVIDENCE CAPTURE TOOL →",
                        fontFamily = FredokaFontFamily,
                        fontSize = 14.sp
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                ClaySecondaryButton(
                    onClick = onNavigateBrainPreview,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "PREVIEW BRAIN CHARACTERS (ALL SIZES) →",
                        fontFamily = FredokaFontFamily,
                        fontSize = 14.sp
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                ClaySecondaryButton(
                    onClick = onNavigateCollectionPreview,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "PREVIEW COLLECTION TILES (ALL STATES) →",
                        fontFamily = FredokaFontFamily,
                        fontSize = 14.sp
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                ClaySecondaryButton(
                    onClick = onNavigatePermissionGuidePreview,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "PREVIEW PERMISSION GUIDES (MOCK PHONE) →",
                        fontFamily = FredokaFontFamily,
                        fontSize = 14.sp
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
                fontFamily = FredokaFontFamily,
                fontSize = 16.sp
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
                fontFamily = WorkSansFontFamily,
                fontSize = 14.sp,
                lineHeight = 20.sp,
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
