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
import com.brainrotcounter.app.domain.BrainState
import com.brainrotcounter.app.domain.HealthCalculator
import com.brainrotcounter.app.domain.SpecimenRank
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
import com.brainrotcounter.app.ui.theme.BrainTiredColor
import com.brainrotcounter.app.ui.theme.ClayTired
import com.brainrotcounter.app.ui.theme.TextTiredLight
import com.brainrotcounter.app.ui.theme.ClayCardPrimary
import com.brainrotcounter.app.ui.theme.ClayCardSecondary
import com.brainrotcounter.app.ui.theme.FredokaFontFamily
import com.brainrotcounter.app.ui.theme.InkLight
import com.brainrotcounter.app.ui.theme.InkMutedLight
import com.brainrotcounter.app.ui.theme.InkText
import com.brainrotcounter.app.ui.theme.InkTextMuted
import com.brainrotcounter.app.ui.theme.LabGreen
import com.brainrotcounter.app.ui.theme.LineLight
import com.brainrotcounter.app.ui.theme.PaperBackground
import com.brainrotcounter.app.ui.theme.PaperLight
import com.brainrotcounter.app.ui.theme.StampRed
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
                    fontFamily = WorkSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    letterSpacing = 1.sp,
                    color = ClayTheme.colors.inkMuted
                )
                Text(
                    text = "Daily Observation",
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    color = ClayTheme.colors.ink,
                    modifier = Modifier.semantics { heading() }
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onNavigateCollection() }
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
                todayCount > dailyLimit -> StampRed
                todayCount >= (dailyLimit * 0.8f) -> BrainTiredColor
                else -> LabGreen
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
            Box(
                modifier = Modifier
                    .size(214.dp)
                    .clay(
                        elevation = 6.dp,
                        color = ClayTheme.colors.cardPrimary,
                        cornerRadius = 107.dp,
                        shadowColor = ClayTheme.colors.shadowColor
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
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 17.sp,
                color = when {
                    todayCount > dailyLimit -> StampRed
                    todayCount >= (dailyLimit * 0.8f) -> if (ClayTheme.colors.isDark) ClayTired else TextTiredLight
                    else -> ClayTheme.colors.ink
                }
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "(Adjust Goal)",
                fontFamily = WorkSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = LabGreen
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
                                color = if (accessibilityStatus == ServiceStatus.ENABLED_NOT_CONNECTED) (if (ClayTheme.colors.isDark) ClayTired else TextTiredLight) else StampRed
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = when (accessibilityStatus) {
                                ServiceStatus.RUNNING -> "Floating brain requires display over other apps."
                                ServiceStatus.ENABLED_NOT_CONNECTED -> "Service stopped by system. Tap to view restart guide."
                                ServiceStatus.OFF -> "Turn on tracking later. Tap to view step-by-step guide."
                            },
                            fontFamily = WorkSansFontFamily,
                            fontSize = 13.sp,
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
                            fontFamily = FredokaFontFamily,
                            fontSize = 12.sp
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
                        fontFamily = WorkSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 1.sp,
                        color = ClayTheme.colors.inkMuted
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "$todayCount",
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 42.sp,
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
                        fontFamily = WorkSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 1.sp,
                        color = ClayTheme.colors.inkMuted
                    )
                    Text(
                        text = brainState.title,
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 20.sp,
                        color = ClayTheme.colors.ink
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tactile Debossed Brain Integrity Bar
            ClayIntegrityBar(
                healthPercent = healthPercent,
                barColor = when {
                    healthPercent > 60 -> LabGreen
                    healthPercent > 30 -> BrainTiredColor
                    else -> StampRed
                }
            )

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "\"${brainState.message}\"",
                fontFamily = WorkSansFontFamily,
                fontSize = 14.sp,
                color = ClayTheme.colors.inkMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Discipline & Streak Clay Card
        ClayCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "DISCIPLINE & STREAK PATTERNS",
                fontFamily = WorkSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 1.sp,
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
                        fontFamily = WorkSansFontFamily,
                        fontSize = 12.sp,
                        color = ClayTheme.colors.inkMuted
                    )
                    Text(
                        text = "$daysUnderThisWeek / $totalRecordedThisWeek days",
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp,
                        color = LabGreen
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "REEL-FREE EVENINGS",
                        fontFamily = WorkSansFontFamily,
                        fontSize = 12.sp,
                        color = ClayTheme.colors.inkMuted
                    )
                    Text(
                        text = "$reelFreeEvenings / 7 nights",
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp,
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
                fontFamily = WorkSansFontFamily,
                fontSize = 13.sp,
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
                        fontFamily = WorkSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 1.sp,
                        color = ClayTheme.colors.inkMuted
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isTrackingPaused) "Tracking Paused" else "Active Monitoring",
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color = if (isTrackingPaused) StampRed else LabGreen
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isTrackingPaused)
                            "Overlay removed from screen. Banking & UPI apps (GPay, PhonePe) can run cleanly."
                        else
                            "Pause if banking or UPI apps block payments while Accessibility is active.",
                        fontFamily = WorkSansFontFamily,
                        fontSize = 12.sp,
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
                fontFamily = WorkSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 1.sp,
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
    val (dotColor, statusText, actionText) = when (status) {
        ServiceStatus.RUNNING -> Triple(LabGreen, "ACTIVE", null)
        ServiceStatus.ENABLED_NOT_CONNECTED -> Triple(ClayTired, "STALLED", "RESTART")
        ServiceStatus.OFF -> Triple(StampRed, "OFF", "ENABLE")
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
                fontFamily = WorkSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                color = ClayTheme.colors.ink
            )
        }
        if (actionText != null) {
            ClaySecondaryButton(
                onClick = onEnable
            ) {
                Text(text = actionText, fontSize = 12.sp)
            }
        } else {
            Text(
                text = statusText,
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = dotColor
            )
        }
    }
}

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
                    .background(if (isEnabled) LabGreen else StampRed, CircleShape)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                fontFamily = WorkSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                color = ClayTheme.colors.ink
            )
        }
        if (!isEnabled) {
            ClaySecondaryButton(
                onClick = onEnable
            ) {
                Text(text = "ENABLE", fontSize = 12.sp)
            }
        } else {
            Text(
                text = "ACTIVE",
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = LabGreen
            )
        }
    }
}
