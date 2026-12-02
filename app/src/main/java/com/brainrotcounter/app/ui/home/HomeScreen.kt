package com.brainrotcounter.app.ui.home

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brainrotcounter.app.data.local.DailyCountEntity
import com.brainrotcounter.app.data.local.HourlyCountEntity
import com.brainrotcounter.app.data.preferences.LimitMode
import com.brainrotcounter.app.domain.BrainState
import com.brainrotcounter.app.domain.HealthCalculator
import com.brainrotcounter.app.domain.SpecimenRank
import com.brainrotcounter.app.domain.detection.ShortFormApp
import com.brainrotcounter.app.ui.brain.BrainCharacter
import com.brainrotcounter.app.ui.brain.BrainDetailLevel
import com.brainrotcounter.app.ui.components.ClayButton
import com.brainrotcounter.app.ui.components.ClayButtonStyle
import com.brainrotcounter.app.ui.components.ClayCard
import com.brainrotcounter.app.ui.components.ClayChip
import com.brainrotcounter.app.ui.components.ClayDial
import com.brainrotcounter.app.ui.components.ClayDialog
import com.brainrotcounter.app.ui.components.ClayIntegrityBar
import com.brainrotcounter.app.ui.components.ClaySecondaryButton
import com.brainrotcounter.app.ui.components.ClayStatCard
import com.brainrotcounter.app.ui.components.LabTabPosition
import com.brainrotcounter.app.ui.components.RubberStampBadge
import com.brainrotcounter.app.ui.components.StampBadge
import com.brainrotcounter.app.ui.components.rememberClaySpring
import com.brainrotcounter.app.ui.theme.ClayTheme
import com.brainrotcounter.app.ui.theme.TextTiredLight
import com.brainrotcounter.app.ui.theme.WorkSansFontFamily
import com.brainrotcounter.app.ui.theme.clay
import com.brainrotcounter.app.util.DateUtils
import com.brainrotcounter.app.util.ServiceStatus

@Composable
fun HomeScreen(
    todayCount: Int,
    accessibilityStatus: ServiceStatus,
    isOverlayEnabled: Boolean,
    dailyLimit: Int = 100,
    limitMode: LimitMode = LimitMode.SHARED,
    enabledApps: Set<ShortFormApp> = ShortFormApp.entries.toSet(),
    perAppLimits: Map<ShortFormApp, Int> = ShortFormApp.entries.associateWith { it.defaultDailyLimit },
    appCounts: Map<ShortFormApp, Int> = ShortFormApp.entries.associateWith { 0 },
    history: List<DailyCountEntity> = emptyList(),
    activeDates: Set<String> = emptySet(),
    hourlyCounts: List<HourlyCountEntity> = emptyList(),
    isTrackingPaused: Boolean = false,
    isEstimated: Boolean = false,
    onEnableAccessibility: () -> Unit,
    onEnableOverlay: () -> Unit,
    onTogglePauseTracking: () -> Unit = {},
    onUpdateDailyLimit: (Int) -> Unit = {},
    onNavigateCollection: () -> Unit = {}
) {
    val brainState = BrainState.fromCount(todayCount)
    val healthPercent = HealthCalculator.calculateHealth(todayCount)
    val scrollState = rememberScrollState()
    val triggerStampHaptic = com.brainrotcounter.app.ui.components.rememberClayHaptic(medium = true)
    val triggerStateHaptic = com.brainrotcounter.app.ui.components.rememberClayHaptic(medium = false)
    var previousBrainState by remember { mutableStateOf(brainState) }
    LaunchedEffect(brainState) {
        if (brainState != previousBrainState) {
            previousBrainState = brainState
            triggerStateHaptic()
        }
    }
    var showLimitDialog by remember { mutableStateOf(false) }
    var showPermissionHelp by remember { mutableStateOf(false) }
    var permissionHelpInitialType by remember { mutableStateOf(com.brainrotcounter.app.ui.components.PermissionGuideType.ACCESSIBILITY) }

    val dailyCounts = remember(history) { history.associate { it.date to it.count } }
    val underLimitStreak = remember(activeDates, dailyCounts, dailyLimit) {
        SpecimenRank.computeCalendarStreak(
            activeDates = activeDates,
            dailyCounts = dailyCounts,
            dailyLimit = dailyLimit
        )
    }
    val currentRank = remember(underLimitStreak) { SpecimenRank.fromStreak(underLimitStreak) }
    val (daysUnderThisWeek, totalRecordedThisWeek) = remember(history, dailyLimit) {
        SpecimenRank.calculateDaysUnderLimitThisWeek(history, dailyLimit)
    }
    val reelFreeEvenings = remember(hourlyCounts) {
        val sevenDays = (0..6).map { DateUtils.getDateDaysAgo(it.toLong()) }
        sevenDays.count { date ->
            val eveningReels = hourlyCounts.filter { it.date == date && it.hour >= 20 }.sumOf { it.count }
            eveningReels == 0
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ClayTheme.colors.background)
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Specimen Header with Rubber Stamp Rank
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "SPECIMEN DOSSIER",
                    style = ClayTheme.typography.dossierTag,
                    color = ClayTheme.colors.inkMuted
                )
                Text(
                    text = "Daily Observation",
                    style = ClayTheme.typography.screenTitle,
                    color = ClayTheme.colors.ink,
                    modifier = Modifier.semantics { heading() }
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                        triggerStampHaptic()
                        onNavigateCollection()
                    }
            ) {
                RubberStampBadge(rank = currentRank, rotation = -3f)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Tactile Clay Goal Ring encircling the Clay Brain Character
        Box(
            modifier = Modifier
                .size(244.dp)
                .clickable { showLimitDialog = true },
            contentAlignment = Alignment.Center
        ) {
            val progress = (todayCount.toFloat() / dailyLimit.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
            val springFloat = rememberClaySpring<Float>(dampingRatio = 0.70f)
            val animatedProgress by animateFloatAsState(
                targetValue = progress,
                animationSpec = springFloat,
                label = "homeRingProgress"
            )

            val ringColor = when {
                todayCount > dailyLimit -> ClayTheme.colors.danger
                todayCount >= (dailyLimit * 0.8f) -> ClayTheme.colors.tired
                else -> ClayTheme.colors.primary
            }

            val debossedTrackColor = ClayTheme.colors.cardSecondary
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeW = 8.dp.toPx()
                val diameter = size.minDimension - strokeW
                val topLeft = Offset(strokeW / 2f, strokeW / 2f)
                val arcSize = Size(diameter, diameter)

                // Debossed background track
                drawArc(
                    color = debossedTrackColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                )

                // Active clay progress arc
                drawArc(
                    color = ringColor,
                    startAngle = -90f,
                    sweepAngle = animatedProgress * 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                )
            }

            // Tactile Clay Center Pillow for Brain Character
            val palette = ClayTheme.colors
            Box(
                modifier = Modifier
                    .size(214.dp)
                    .clay(
                        elevation = 6.dp,
                        color = palette.cardPrimary,
                        cornerRadius = 107.dp,
                        shadowColor = palette.shadowColor,
                        isDark = palette.isDark,
                        hairlineColor = palette.hairline,
                        clayEdgeColor = palette.clayEdge,
                        cardSecondaryColor = palette.cardSecondary
                    ),
                contentAlignment = Alignment.Center
            ) {
                BrainCharacter(
                    brainState = brainState,
                    detailLevel = BrainDetailLevel.HIGH,
                    contentDescription = "Brain companion",
                    stateDescription = "Brain: ${brainState.title.lowercase()}, $todayCount reels today",
                    modifier = Modifier.size(190.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Goal Ring Progress Caption (tap to adjust ceiling)
        Row(
            modifier = Modifier
                .clickable { showLimitDialog = true }
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$todayCount / $dailyLimit today",
                style = ClayTheme.typography.cardTitle,
                color = when {
                    todayCount > dailyLimit -> ClayTheme.colors.dangerText
                    todayCount >= (dailyLimit * 0.8f) -> if (ClayTheme.colors.isDark) ClayTheme.colors.tired else TextTiredLight
                    else -> ClayTheme.colors.ink
                }
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "(Adjust Goal)",
                style = ClayTheme.typography.dossierTag,
                color = ClayTheme.colors.primaryText
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Permission Missing Help Card / Quiet "Turn on tracking later" Row
        val isPermissionMissing = accessibilityStatus != ServiceStatus.RUNNING || !isOverlayEnabled
        if (isPermissionMissing) {
            ClayCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        permissionHelpInitialType = if (accessibilityStatus != ServiceStatus.RUNNING) {
                            com.brainrotcounter.app.ui.components.PermissionGuideType.ACCESSIBILITY
                        } else {
                            com.brainrotcounter.app.ui.components.PermissionGuideType.OVERLAY
                        }
                        showPermissionHelp = true
                    },
                tabLabel = "PERMISSION HELP",
                tabPosition = LabTabPosition.TOP_RIGHT,
                withBorder = true
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            StampBadge(
                                text = when (accessibilityStatus) {
                                    ServiceStatus.RUNNING -> "OVERLAY OFF"
                                    ServiceStatus.ENABLED_NOT_CONNECTED -> "SERVICE STALLED"
                                    ServiceStatus.OFF -> "TRACKING OFF"
                                },
                                color = if (accessibilityStatus == ServiceStatus.ENABLED_NOT_CONNECTED) {
                                    if (ClayTheme.colors.isDark) ClayTheme.colors.tired else TextTiredLight
                                } else {
                                    ClayTheme.colors.dangerText
                                }
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = when (accessibilityStatus) {
                                ServiceStatus.RUNNING -> "Floating brain requires display over other apps."
                                ServiceStatus.ENABLED_NOT_CONNECTED -> "Service stopped by system. Tap to view restart guide."
                                ServiceStatus.OFF -> "Turn on tracking later. Tap to view step-by-step guide."
                            },
                            style = ClayTheme.typography.cardSubtitle,
                            color = ClayTheme.colors.inkMuted
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    ClaySecondaryButton(
                        onClick = {
                            permissionHelpInitialType = if (accessibilityStatus != ServiceStatus.RUNNING) {
                                com.brainrotcounter.app.ui.components.PermissionGuideType.ACCESSIBILITY
                            } else {
                                com.brainrotcounter.app.ui.components.PermissionGuideType.OVERLAY
                            }
                            showPermissionHelp = true
                        }
                    ) {
                        Text(
                            text = "GUIDE →",
                            style = ClayTheme.typography.badgeLabel
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
        }

        // Main Observation Dossier Clay Card
        ClayCard(
            modifier = Modifier.fillMaxWidth(),
            tabLabel = "SPECIMEN #${todayCount.toString().padStart(3, '0')}",
            tabPosition = LabTabPosition.TOP_RIGHT
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "REELS OBSERVED TODAY",
                        style = ClayTheme.typography.dossierTag,
                        color = ClayTheme.colors.inkMuted
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "$todayCount",
                            style = ClayTheme.typography.displayLarge.copy(fontSize = 42.sp),
                            color = ClayTheme.colors.ink
                        )
                        if (isEstimated) {
                            Spacer(modifier = Modifier.width(8.dp))
                            StampBadge(text = "ESTIMATED", color = ClayTheme.colors.inkMuted)
                        }
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "CONDITION",
                        style = ClayTheme.typography.dossierTag,
                        color = ClayTheme.colors.inkMuted
                    )
                    Text(
                        text = brainState.title,
                        style = ClayTheme.typography.sectionHeader,
                        color = ClayTheme.colors.ink
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tactile Debossed Brain Integrity Bar
            ClayIntegrityBar(
                healthPercent = healthPercent,
                barColor = when {
                    healthPercent > 60 -> ClayTheme.colors.success
                    healthPercent > 30 -> ClayTheme.colors.tired
                    else -> ClayTheme.colors.danger
                }
            )

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "\"${brainState.message}\"",
                style = ClayTheme.typography.bodySmall,
                color = ClayTheme.colors.inkMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Multi-App Today Breakdown Clay Card
        ClayCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "TODAY BY PLATFORM",
                    style = ClayTheme.typography.dossierTag,
                    color = ClayTheme.colors.inkMuted
                )
                Text(
                    text = if (limitMode == LimitMode.PER_APP) "PER-APP LIMITS" else "SHARED LIMIT",
                    style = ClayTheme.typography.badgeLabel,
                    color = ClayTheme.colors.primaryText
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ShortFormApp.entries.forEach { app ->
                    val count = appCounts[app] ?: 0
                    val isEnabled = app in enabledApps
                    val appLimit = perAppLimits[app] ?: app.defaultDailyLimit
                    val isOver = limitMode == LimitMode.PER_APP && count >= appLimit
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .background(ClayTheme.colors.cardSecondary, RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = app.badgeCode,
                            style = ClayTheme.typography.badgeLabel,
                            color = if (isEnabled) ClayTheme.colors.primaryText else ClayTheme.colors.inkMuted
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (limitMode == LimitMode.PER_APP) "$count / $appLimit" else "$count",
                            style = ClayTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = when {
                                !isEnabled -> ClayTheme.colors.inkMuted
                                isOver -> ClayTheme.colors.dangerText
                                else -> ClayTheme.colors.ink
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Discipline & Streak Clay Card
        ClayCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "DISCIPLINE & STREAK PATTERNS",
                style = ClayTheme.typography.dossierTag,
                color = ClayTheme.colors.inkMuted
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "DAYS UNDER LIMIT",
                        style = ClayTheme.typography.dossierTag,
                        color = ClayTheme.colors.inkMuted
                    )
                    Text(
                        text = "$daysUnderThisWeek / $totalRecordedThisWeek days",
                        style = ClayTheme.typography.sectionTitle,
                        color = ClayTheme.colors.successText
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "REEL-FREE EVENINGS",
                        style = ClayTheme.typography.dossierTag,
                        color = ClayTheme.colors.inkMuted
                    )
                    Text(
                        text = "$reelFreeEvenings / 7 nights",
                        style = ClayTheme.typography.sectionTitle,
                        color = ClayTheme.colors.ink
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = if (todayCount > dailyLimit)
                    "Specimen had a heavy day. Fresh sample starts tomorrow."
                else
                    "Consistent focus. Specimen stability nominal.",
                style = ClayTheme.typography.cardSubtitle,
                color = ClayTheme.colors.inkMuted
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Tracking & Payment Safety Clay Card (UPI / Banking)
        ClayCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "TRACKING & PAYMENT SAFETY",
                        style = ClayTheme.typography.dossierTag,
                        color = ClayTheme.colors.inkMuted
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isTrackingPaused) "Tracking Paused" else "Active Monitoring",
                        style = ClayTheme.typography.titleMedium,
                        color = if (isTrackingPaused) ClayTheme.colors.dangerText else ClayTheme.colors.successText
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isTrackingPaused)
                            "Overlay removed from screen. Banking & UPI apps (GPay, PhonePe) can run cleanly."
                        else
                            "Pause if banking or UPI apps block payments while Accessibility is active.",
                        style = ClayTheme.typography.labelSmall,
                        color = ClayTheme.colors.inkMuted
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                ClayButton(
                    onClick = onTogglePauseTracking,
                    style = if (isTrackingPaused) ClayButtonStyle.PRIMARY else ClayButtonStyle.SECONDARY
                ) {
                    Text(text = if (isTrackingPaused) "RESUME" else "PAUSE")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // System Observation Status Clay Card
        ClayCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "SYSTEM OBSERVATION STATUS",
                style = ClayTheme.typography.dossierTag,
                color = ClayTheme.colors.inkMuted
            )
            Spacer(modifier = Modifier.height(10.dp))

            // Accessibility Status
            AccessibilityStatusRow(
                status = accessibilityStatus,
                onEnable = onEnableAccessibility
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Overlay Status
            PermissionRow(
                label = "Floating Pill Window",
                isEnabled = isOverlayEnabled,
                onEnable = onEnableOverlay
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    // Tactile Goal Edit Clay Dialog (Featuring Rotary Clay Dial with Pillow Center Marker)
    if (showLimitDialog) {
        var tempLimit by remember { mutableIntStateOf(dailyLimit) }

        ClayDialog(
            onDismissRequest = { showLimitDialog = false },
            title = "Adjust Daily Reel Ceiling",
            confirmButton = {
                ClayButton(
                    onClick = {
                        showLimitDialog = false
                        onUpdateDailyLimit(tempLimit)
                    }
                ) {
                    Text(text = "SAVE CEILING")
                }
            },
            dismissButton = {
                ClaySecondaryButton(onClick = { showLimitDialog = false }) {
                    Text(text = "CANCEL")
                }
            }
        ) {
            Text(
                text = "Dial your personal daily threshold. The floating brain and laboratory dossier will pace your focus accordingly.",
                fontFamily = WorkSansFontFamily,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = ClayTheme.colors.inkMuted
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Rotary Clay Dial with Pillow Center Marker
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                ClayDial(
                    value = tempLimit,
                    onValueChange = { tempLimit = it },
                    size = 200.dp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Quick Preset Clay Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                listOf(50, 75, 100, 150, 200).forEach { limitOpt ->
                    ClayChip(
                        label = "$limitOpt",
                        selected = tempLimit == limitOpt,
                        onClick = { tempLimit = limitOpt }
                    )
                }
            }
        }
    }

    if (showPermissionHelp) {
        com.brainrotcounter.app.ui.components.PermissionHelpDialog(
            initialType = permissionHelpInitialType,
            onDismiss = { showPermissionHelp = false }
        )
    }
}

@Composable
private fun AccessibilityStatusRow(
    status: ServiceStatus,
    onEnable: () -> Unit
) {
    val (dotColor, textColor, statusText, actionText) = when (status) {
        ServiceStatus.RUNNING -> Quad(ClayTheme.colors.success, ClayTheme.colors.successText, "ACTIVE", null)
        ServiceStatus.ENABLED_NOT_CONNECTED -> Quad(ClayTheme.colors.tired, if (ClayTheme.colors.isDark) ClayTheme.colors.tired else TextTiredLight, "STALLED", "RESTART")
        ServiceStatus.OFF -> Quad(ClayTheme.colors.danger, ClayTheme.colors.dangerText, "OFF", "ENABLE")
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(dotColor, CircleShape)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Accessibility Tracker",
                style = ClayTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = ClayTheme.colors.ink
            )
        }
        if (actionText != null) {
            ClaySecondaryButton(
                onClick = onEnable
            ) {
                Text(text = actionText, style = ClayTheme.typography.badgeLabel)
            }
        } else {
            Text(
                text = statusText,
                style = ClayTheme.typography.badgeLabel,
                color = textColor
            )
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
private fun PermissionRow(
    label: String,
    isEnabled: Boolean,
    onEnable: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(if (isEnabled) ClayTheme.colors.success else ClayTheme.colors.danger, CircleShape)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = ClayTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = ClayTheme.colors.ink
            )
        }
        if (!isEnabled) {
            ClaySecondaryButton(
                onClick = onEnable
            ) {
                Text(text = "ENABLE", style = ClayTheme.typography.badgeLabel)
            }
        } else {
            Text(
                text = "ACTIVE",
                style = ClayTheme.typography.badgeLabel,
                color = ClayTheme.colors.successText
            )
        }
    }
}
