package com.brainrotcounter.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brainrotcounter.app.ui.theme.ClayTheme
import com.brainrotcounter.app.ui.theme.FredokaFontFamily
import com.brainrotcounter.app.ui.theme.HighlighterYellow
import com.brainrotcounter.app.ui.theme.InkOutline
import com.brainrotcounter.app.ui.theme.InkText
import com.brainrotcounter.app.ui.theme.InkTextMuted
import com.brainrotcounter.app.ui.theme.LabGreen
import com.brainrotcounter.app.ui.theme.StampRed
import com.brainrotcounter.app.ui.theme.WorkSansFontFamily
import kotlinx.coroutines.delay

enum class PermissionGuideType {
    ACCESSIBILITY,
    OVERLAY,
    BATTERY,
    RESTRICTED_SETTINGS
}

data class GuideStepData(
    val stepIndex: Int,
    val totalSteps: Int,
    val title: String,
    val instruction: String,
    val talkBackDescription: String
)

@Composable
fun PermissionGuide(
    type: PermissionGuideType,
    modifier: Modifier = Modifier,
    reduceMotion: Boolean = false,
    initialStep: Int = 0,
    onStepChanged: ((Int) -> Unit)? = null
) {
    val steps = remember(type) { getGuideSteps(type) }
    var currentStep by remember(type, initialStep) { mutableIntStateOf(initialStep.coerceIn(0, steps.lastIndex)) }
    var isAutoPlaying by remember { mutableStateOf(!reduceMotion) }

    // Auto-advance every ~2.5s if motion is not reduced and autoplay is active
    LaunchedEffect(currentStep, isAutoPlaying, reduceMotion) {
        if (!reduceMotion && isAutoPlaying) {
            delay(2500)
            val next = (currentStep + 1) % steps.size
            currentStep = next
            onStepChanged?.invoke(next)
        }
    }

    val stepData = steps[currentStep]
    val palette = ClayTheme.colors

    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                contentDescription = stepData.talkBackDescription
            },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Step Banner / Progress Title
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "STEP ${stepData.stepIndex} OF ${stepData.totalSteps}",
                fontFamily = WorkSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 1.sp,
                color = palette.green
            )
            Text(
                text = stepData.title,
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = palette.ink
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = stepData.instruction,
            fontFamily = WorkSansFontFamily,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            color = palette.inkMuted,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (reduceMotion) {
            // Static Numbered Step Cards with Arrows (No Motion)
            StaticStepCardsView(
                steps = steps,
                currentStep = currentStep,
                onSelectStep = {
                    currentStep = it
                    onStepChanged?.invoke(it)
                }
            )
        } else {
            // Animated Generic Mock Phone View
            MockPhoneFrame(
                type = type,
                currentStep = currentStep,
                modifier = Modifier
                    .width(220.dp)
                    .height(260.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Step Indicator Dots and Playback Controls (Prev, Next, Replay)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Prev Button
                ClaySecondaryButton(
                    onClick = {
                        isAutoPlaying = false
                        currentStep = (currentStep - 1).coerceAtLeast(0)
                        onStepChanged?.invoke(currentStep)
                    },
                    enabled = currentStep > 0,
                    modifier = Modifier.size(width = 72.dp, height = 36.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text(text = "PREV", fontFamily = FredokaFontFamily, fontSize = 12.sp)
                }

                // Discrete Step Dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(steps.size) { index ->
                        val isSelected = currentStep == index
                        Box(
                            modifier = Modifier
                                .size(if (isSelected) 10.dp else 7.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) palette.green else palette.inkMuted.copy(alpha = 0.35f))
                                .clickable {
                                    isAutoPlaying = false
                                    currentStep = index
                                    onStepChanged?.invoke(index)
                                }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    // Replay Button
                    ClaySecondaryButton(
                        onClick = {
                            currentStep = 0
                            isAutoPlaying = true
                            onStepChanged?.invoke(0)
                        },
                        modifier = Modifier.size(width = 68.dp, height = 36.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text(text = "REPLAY", fontFamily = FredokaFontFamily, fontSize = 12.sp)
                    }

                    // Next Button
                    ClaySecondaryButton(
                        onClick = {
                            isAutoPlaying = false
                            currentStep = (currentStep + 1) % steps.size
                            onStepChanged?.invoke(currentStep)
                        },
                        modifier = Modifier.size(width = 72.dp, height = 36.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text(text = "NEXT", fontFamily = FredokaFontFamily, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

/**
 * Reduce-animations view: Static numbered step cards connected with directional arrows.
 */
@Composable
private fun StaticStepCardsView(
    steps: List<GuideStepData>,
    currentStep: Int,
    onSelectStep: (Int) -> Unit
) {
    val palette = ClayTheme.colors

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        steps.forEachIndexed { index, step ->
            val isCurrent = currentStep == index
            ClayCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectStep(index) },
                backgroundColor = if (isCurrent) palette.cardSecondary else palette.cardPrimary,
                withBorder = isCurrent
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(if (isCurrent) palette.green else palette.inkMuted.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${step.stepIndex}",
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = if (isCurrent) palette.cardPrimary else palette.ink
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = step.title,
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = palette.ink
                        )
                        Text(
                            text = step.instruction,
                            fontFamily = WorkSansFontFamily,
                            fontSize = 12.sp,
                            color = palette.inkMuted
                        )
                    }
                    if (index < steps.lastIndex) {
                        Text(
                            text = "↓",
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = palette.inkMuted
                        )
                    }
                }
            }
        }
    }
}

/**
 * Generic mock phone drawn with Compose:
 * - Rounded phone frame
 * - Mock status bar (clock, camera notch, battery/wifi)
 * - Header bar
 * - Settings list rows with target highlighted
 * - Gentle pulsing ring (< 2 Hz)
 * - Animated finger / tap marker
 * - Spring animated toggle / confirm dialog
 */
@Composable
private fun MockPhoneFrame(
    type: PermissionGuideType,
    currentStep: Int,
    modifier: Modifier = Modifier
) {
    val palette = ClayTheme.colors

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(palette.cardPrimary)
            .border(2.5.dp, palette.ink.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
            .padding(6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(16.dp))
                .background(palette.background)
        ) {
            // Mock Phone Status Bar
            MockStatusBar()

            // Mock Screen Content depending on type and currentStep
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                when (type) {
                    PermissionGuideType.ACCESSIBILITY -> AccessibilityMockScreen(currentStep)
                    PermissionGuideType.OVERLAY -> OverlayMockScreen(currentStep)
                    PermissionGuideType.BATTERY -> BatteryMockScreen(currentStep)
                    PermissionGuideType.RESTRICTED_SETTINGS -> RestrictedSettingsMockScreen(currentStep)
                }
            }
        }
    }
}

@Composable
private fun MockStatusBar() {
    val palette = ClayTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.cardSecondary.copy(alpha = 0.5f))
            .padding(horizontal = 10.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "10:00",
            fontFamily = WorkSansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = palette.ink
        )
        // Camera Notch / Speaker punch
        Box(
            modifier = Modifier
                .size(width = 24.dp, height = 5.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(palette.ink.copy(alpha = 0.4f))
        )
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(palette.ink))
            Box(modifier = Modifier.size(width = 10.dp, height = 6.dp).clip(RoundedCornerShape(2.dp)).background(palette.ink))
        }
    }
}

/**
 * ACCESSIBILITY Mock Screen:
 * 1. Mock "Accessibility" list -> target "Installed apps / Downloaded apps" with pulsing ring & tap.
 * 2. Target "BrainRot Counter" row.
 * 3. Toggle flips to ON with spring animation.
 * 4. Confirm dialog: highlight "Allow" / "OK".
 */
@Composable
private fun AccessibilityMockScreen(step: Int) {
    val palette = ClayTheme.colors

    Column(modifier = Modifier.fillMaxWidth()) {
        // App / Screen Title Bar
        Text(
            text = when (step) {
                0 -> "Accessibility"
                1 -> "Installed apps"
                else -> "BrainRot Counter"
            },
            fontFamily = FredokaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = palette.ink
        )
        Spacer(modifier = Modifier.height(6.dp))

        when (step) {
            0 -> {
                // Step 1: Mock Accessibility List
                MockSettingRow(label = "TalkBack", isTarget = false)
                Spacer(modifier = Modifier.height(4.dp))
                MockSettingRow(
                    label = "Installed apps",
                    sublabel = "Downloaded services",
                    isTarget = true,
                    showPulsingRing = true,
                    showTapMarker = true
                )
                Spacer(modifier = Modifier.height(4.dp))
                MockSettingRow(label = "Display size and text", isTarget = false)
                Spacer(modifier = Modifier.height(4.dp))
                MockSettingRow(label = "Interaction controls", isTarget = false)
            }
            1 -> {
                // Step 2: Installed Apps List
                MockSettingRow(label = "System Service", isTarget = false)
                Spacer(modifier = Modifier.height(4.dp))
                MockSettingRow(
                    label = "BrainRot Counter",
                    sublabel = "Off",
                    isTarget = true,
                    showPulsingRing = true,
                    showTapMarker = true
                )
                Spacer(modifier = Modifier.height(4.dp))
                MockSettingRow(label = "Other Helper", isTarget = false)
            }
            2 -> {
                // Step 3: Toggle flips ON with spring animation
                MockToggleRow(
                    label = "Use BrainRot Counter",
                    isOn = true,
                    showTapMarker = true
                )
                Spacer(modifier = Modifier.height(6.dp))
                MockSettingRow(label = "BrainRot Counter shortcut", isTarget = false)
            }
            3 -> {
                // Step 4: Confirm Dialog with "Allow" highlighted
                MockToggleRow(
                    label = "Use BrainRot Counter",
                    isOn = true,
                    showTapMarker = false
                )
                Spacer(modifier = Modifier.height(8.dp))
                MockConfirmDialog(
                    title = "Allow BrainRot Counter?",
                    confirmLabel = "Allow",
                    dismissLabel = "Deny"
                )
            }
        }
    }
}

/**
 * OVERLAY Mock Screen:
 * 1. Mock list with "BrainRot Counter".
 * 2. Toggle "Allow display over other apps" flips ON.
 * 3. Success checkmark stamp.
 */
@Composable
private fun OverlayMockScreen(step: Int) {
    val palette = ClayTheme.colors

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Display over other apps",
            fontFamily = FredokaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = palette.ink
        )
        Spacer(modifier = Modifier.height(6.dp))

        when (step) {
            0 -> {
                // Step 1: App row in list
                MockSettingRow(label = "Android System", isTarget = false)
                Spacer(modifier = Modifier.height(4.dp))
                MockSettingRow(
                    label = "BrainRot Counter",
                    sublabel = "Not allowed",
                    isTarget = true,
                    showPulsingRing = true,
                    showTapMarker = true
                )
                Spacer(modifier = Modifier.height(4.dp))
                MockSettingRow(label = "Chrome", isTarget = false)
            }
            1 -> {
                // Step 2: Toggle flips ON
                MockToggleRow(
                    label = "Allow display over other apps",
                    isOn = true,
                    showTapMarker = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Allows floating brain pill to overlay reels.",
                    fontFamily = WorkSansFontFamily,
                    fontSize = 12.sp,
                    color = palette.inkMuted
                )
            }
            2 -> {
                // Step 3: Success checkmark stamp
                MockToggleRow(
                    label = "Allow display over other apps",
                    isOn = true,
                    showTapMarker = false
                )
                Spacer(modifier = Modifier.height(14.dp))
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.green.copy(alpha = 0.15f))
                            .border(2.dp, palette.green, RoundedCornerShape(12.dp))
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        InkCheckIcon(modifier = Modifier.size(24.dp), tint = palette.green)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "PERMISSION GRANTED",
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = palette.green
                        )
                    }
                }
            }
        }
    }
}

/**
 * BATTERY Mock Screen:
 * 1. App Info > Battery.
 * 2. Unrestricted / No restrictions selected.
 */
@Composable
private fun BatteryMockScreen(step: Int) {
    val palette = ClayTheme.colors

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "App battery usage",
            fontFamily = FredokaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = palette.ink
        )
        Spacer(modifier = Modifier.height(6.dp))

        when (step) {
            0 -> {
                MockSettingRow(
                    label = "App battery usage",
                    sublabel = "Optimized",
                    isTarget = true,
                    showPulsingRing = true,
                    showTapMarker = true
                )
                Spacer(modifier = Modifier.height(4.dp))
                MockSettingRow(label = "Storage & cache", isTarget = false)
                Spacer(modifier = Modifier.height(4.dp))
                MockSettingRow(label = "Mobile data", isTarget = false)
            }
            1 -> {
                MockRadioRow(
                    label = "Unrestricted",
                    sublabel = "Allow app to run in background without restrictions",
                    isSelected = true,
                    showTapMarker = true
                )
                Spacer(modifier = Modifier.height(4.dp))
                MockRadioRow(
                    label = "Optimized",
                    sublabel = "Optimize based on usage",
                    isSelected = false,
                    showTapMarker = false
                )
                Spacer(modifier = Modifier.height(4.dp))
                MockRadioRow(
                    label = "Restricted",
                    sublabel = "Restrict background activity",
                    isSelected = false,
                    showTapMarker = false
                )
            }
        }
    }
}

/**
 * RESTRICTED SETTINGS Mock Screen (for Sideloaded / Non-Play Installs):
 * 1. App Info > Three-dot menu at top right.
 * 2. Dropdown menu > "Allow restricted settings" highlighted.
 * 3. Device unlock confirmation prompt (PIN / Fingerprint).
 */
@Composable
private fun RestrictedSettingsMockScreen(step: Int) {
    val palette = ClayTheme.colors

    Column(modifier = Modifier.fillMaxWidth()) {
        // App Info Header with Three-Dot Menu
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "App info",
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = palette.ink
            )
            // Three Dots Icon
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(if (step == 0) HighlighterYellow.copy(alpha = 0.5f) else Color.Transparent),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "⋮",
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = palette.ink
                )
                if (step == 0) {
                    PulsingTapMarker()
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        when (step) {
            0 -> {
                // Step 1: App Info page with three dots highlighted
                MockSettingRow(label = "BrainRot Counter", sublabel = "v1.0.0", isTarget = false)
                Spacer(modifier = Modifier.height(4.dp))
                MockSettingRow(label = "Permissions", isTarget = false)
                Spacer(modifier = Modifier.height(4.dp))
                MockSettingRow(label = "Notifications", isTarget = false)
            }
            1 -> {
                // Step 2: Dropdown menu showing "Allow restricted settings"
                MockSettingRow(label = "BrainRot Counter", isTarget = false)
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(palette.cardPrimary)
                        .border(1.5.dp, palette.green, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Allow restricted settings",
                            fontFamily = WorkSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = palette.ink
                        )
                        PulsingTapMarker()
                    }
                }
            }
            2 -> {
                // Step 3: PIN / Fingerprint confirm dialog
                Spacer(modifier = Modifier.height(8.dp))
                MockConfirmDialog(
                    title = "Confirm with PIN or biometric",
                    confirmLabel = "Confirm",
                    dismissLabel = "Cancel"
                )
            }
        }
    }
}

// ----------------------------------------------------------------------------
// Reusable Mock Phone UI Building Blocks
// ----------------------------------------------------------------------------

@Composable
private fun MockSettingRow(
    label: String,
    sublabel: String? = null,
    isTarget: Boolean,
    showPulsingRing: Boolean = false,
    showTapMarker: Boolean = false
) {
    val palette = ClayTheme.colors

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (isTarget) palette.cardSecondary else palette.cardPrimary.copy(alpha = 0.5f))
            .border(
                width = if (isTarget) 1.5.dp else 0.5.dp,
                color = if (isTarget) palette.green else palette.outline.copy(alpha = 0.2f),
                shape = RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    fontFamily = WorkSansFontFamily,
                    fontWeight = if (isTarget) FontWeight.Bold else FontWeight.Normal,
                    fontSize = 12.sp,
                    color = if (isTarget) palette.ink else palette.inkMuted
                )
                if (sublabel != null) {
                    Text(
                        text = sublabel,
                        fontFamily = WorkSansFontFamily,
                        fontSize = 12.sp,
                        color = palette.inkMuted
                    )
                }
            }

            if (showTapMarker) {
                PulsingTapMarker(showRing = showPulsingRing)
            }
        }
    }
}

@Composable
private fun MockToggleRow(
    label: String,
    isOn: Boolean,
    showTapMarker: Boolean = false
) {
    val palette = ClayTheme.colors

    // Spring animation for toggle switch thumb
    val toggleOffset by animateFloatAsState(
        targetValue = if (isOn) 18f else 0f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessLow),
        label = "MockToggleSpring"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(palette.cardSecondary)
            .border(1.5.dp, palette.green, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontFamily = WorkSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = palette.ink,
                modifier = Modifier.weight(1f)
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                // Mock Switch Pill
                Box(
                    modifier = Modifier
                        .size(width = 38.dp, height = 20.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isOn) palette.green else palette.inkMuted.copy(alpha = 0.35f))
                        .padding(2.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Box(
                        modifier = Modifier
                            .padding(start = toggleOffset.dp)
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(palette.cardPrimary)
                    )
                }

                if (showTapMarker) {
                    Spacer(modifier = Modifier.width(4.dp))
                    PulsingTapMarker()
                }
            }
        }
    }
}

@Composable
private fun MockRadioRow(
    label: String,
    sublabel: String,
    isSelected: Boolean,
    showTapMarker: Boolean
) {
    val palette = ClayTheme.colors

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) palette.cardSecondary else palette.cardPrimary.copy(alpha = 0.4f))
            .border(
                width = if (isSelected) 1.5.dp else 0.5.dp,
                color = if (isSelected) palette.green else palette.outline.copy(alpha = 0.2f),
                shape = RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 8.dp, vertical = 5.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    fontFamily = WorkSansFontFamily,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    fontSize = 12.sp,
                    color = palette.ink
                )
                Text(
                    text = sublabel,
                    fontFamily = WorkSansFontFamily,
                    fontSize = 12.sp,
                    color = palette.inkMuted
                )
            }

            // Radio Circle
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, if (isSelected) palette.green else palette.inkMuted, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(palette.green)
                    )
                }
            }

            if (showTapMarker) {
                Spacer(modifier = Modifier.width(4.dp))
                PulsingTapMarker()
            }
        }
    }
}

@Composable
private fun MockConfirmDialog(
    title: String,
    confirmLabel: String,
    dismissLabel: String
) {
    val palette = ClayTheme.colors

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(palette.cardSecondary)
            .border(2.dp, palette.outline, RoundedCornerShape(12.dp))
            .padding(10.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = title,
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                color = palette.ink
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Needs permission to observe reel swipes on device.",
                fontFamily = WorkSansFontFamily,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                color = palette.inkMuted
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Text(
                    text = dismissLabel,
                    fontFamily = WorkSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = palette.inkMuted
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(palette.green)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = confirmLabel,
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = palette.cardPrimary
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        PulsingTapMarker(showRing = false, tint = palette.cardPrimary)
                    }
                }
            }
        }
    }
}

/**
 * Gentle pulsing ring (< 2 Hz) with tap circle marker.
 */
@Composable
private fun PulsingTapMarker(
    showRing: Boolean = true,
    tint: Color? = null
) {
    val palette = ClayTheme.colors
    val markerColor = tint ?: palette.green

    // Infinite gentle pulse under 2 Hz (period 1000 ms = 1 Hz)
    val infiniteTransition = rememberInfiniteTransition(label = "PulsingRingTransition")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PulseScale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PulseAlpha"
    )

    Box(
        modifier = Modifier.size(24.dp),
        contentAlignment = Alignment.Center
    ) {
        if (showRing) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .scale(pulseScale)
                    .border(1.5.dp, markerColor.copy(alpha = pulseAlpha), CircleShape)
            )
        }
        // Inner Tap Finger Indicator (Tactile clay touch circle)
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(markerColor)
                .border(1.dp, palette.cardPrimary, CircleShape)
        )
    }
}

// ----------------------------------------------------------------------------
// Guide Steps Definitions
// ----------------------------------------------------------------------------

private fun getGuideSteps(type: PermissionGuideType): List<GuideStepData> {
    return when (type) {
        PermissionGuideType.ACCESSIBILITY -> listOf(
            GuideStepData(
                stepIndex = 1,
                totalSteps = 4,
                title = "Open Installed Apps",
                instruction = "In Accessibility settings, tap 'Installed apps' (or 'Downloaded apps').",
                talkBackDescription = "Step 1 of 4: In Accessibility settings, find and tap Installed apps or Downloaded apps"
            ),
            GuideStepData(
                stepIndex = 2,
                totalSteps = 4,
                title = "Select BrainRot Counter",
                instruction = "Find and tap 'BrainRot Counter' in the installed services list.",
                talkBackDescription = "Step 2 of 4: Find and tap BrainRot Counter in the list"
            ),
            GuideStepData(
                stepIndex = 3,
                totalSteps = 4,
                title = "Toggle Switch ON",
                instruction = "Tap the switch to turn 'Use BrainRot Counter' ON.",
                talkBackDescription = "Step 3 of 4: Turn the toggle switch to ON"
            ),
            GuideStepData(
                stepIndex = 4,
                totalSteps = 4,
                title = "Confirm & Allow",
                instruction = "Tap 'Allow' (or 'OK') in the system dialog to activate the counter.",
                talkBackDescription = "Step 4 of 4: Tap Allow in the system confirmation dialog"
            )
        )
        PermissionGuideType.OVERLAY -> listOf(
            GuideStepData(
                stepIndex = 1,
                totalSteps = 3,
                title = "Find BrainRot Counter",
                instruction = "Locate 'BrainRot Counter' in the 'Display over other apps' list.",
                talkBackDescription = "Step 1 of 3: Find BrainRot Counter in Display over other apps"
            ),
            GuideStepData(
                stepIndex = 2,
                totalSteps = 3,
                title = "Allow Display Over Apps",
                instruction = "Switch 'Allow display over other apps' to ON.",
                talkBackDescription = "Step 2 of 3: Switch Allow display over other apps to ON"
            ),
            GuideStepData(
                stepIndex = 3,
                totalSteps = 3,
                title = "Permission Granted",
                instruction = "The floating companion pill is now permitted over reels.",
                talkBackDescription = "Step 3 of 3: Permission granted, companion pill is ready"
            )
        )
        PermissionGuideType.BATTERY -> listOf(
            GuideStepData(
                stepIndex = 1,
                totalSteps = 2,
                title = "App Battery Usage",
                instruction = "In App Info, tap 'Battery' or 'App battery usage'.",
                talkBackDescription = "Step 1 of 2: In App Info, open App battery usage"
            ),
            GuideStepData(
                stepIndex = 2,
                totalSteps = 2,
                title = "Select Unrestricted",
                instruction = "Choose 'Unrestricted' or 'No restrictions' so the counter is never stopped in background.",
                talkBackDescription = "Step 2 of 2: Select Unrestricted background usage"
            )
        )
        PermissionGuideType.RESTRICTED_SETTINGS -> listOf(
            GuideStepData(
                stepIndex = 1,
                totalSteps = 3,
                title = "Open App Info Menu",
                instruction = "In App Info, tap the three dots (⋮) in the top-right corner.",
                talkBackDescription = "Step 1 of 3: Tap the three dots menu in App Info"
            ),
            GuideStepData(
                stepIndex = 2,
                totalSteps = 3,
                title = "Allow Restricted Settings",
                instruction = "Tap 'Allow restricted settings' in the dropdown menu.",
                talkBackDescription = "Step 2 of 3: Tap Allow restricted settings in the dropdown menu"
            ),
            GuideStepData(
                stepIndex = 3,
                totalSteps = 3,
                title = "Verify Device Unlock",
                instruction = "Confirm with your phone PIN or fingerprint to permit accessibility setup.",
                talkBackDescription = "Step 3 of 3: Confirm with device PIN or fingerprint"
            )
        )
    }
}
