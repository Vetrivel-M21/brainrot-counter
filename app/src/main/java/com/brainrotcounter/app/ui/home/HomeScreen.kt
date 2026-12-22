package com.brainrotcounter.app.ui.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.brainrotcounter.app.data.local.DailyCountEntity
import com.brainrotcounter.app.data.local.HourlyCountEntity
import com.brainrotcounter.app.data.preferences.LimitMode
import com.brainrotcounter.app.data.preferences.SettingsStore
import com.brainrotcounter.app.data.repository.DailyCountRepository
import com.brainrotcounter.app.domain.Achievement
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
import com.brainrotcounter.app.ui.components.ClayProgressBar
import com.brainrotcounter.app.ui.components.ClaySecondaryButton
import com.brainrotcounter.app.ui.components.LabTabPosition
import com.brainrotcounter.app.ui.components.PermissionGuideType
import com.brainrotcounter.app.ui.components.PermissionHelpDialog
import com.brainrotcounter.app.ui.components.RubberStampBadge
import com.brainrotcounter.app.ui.components.StampBadge
import com.brainrotcounter.app.ui.components.rememberClayHaptic
import com.brainrotcounter.app.ui.components.rememberClaySpring
import com.brainrotcounter.app.ui.components.rememberReduceMotion
import com.brainrotcounter.app.ui.theme.ClayTheme
import com.brainrotcounter.app.ui.theme.TextTiredLight
import com.brainrotcounter.app.ui.theme.WorkSansFontFamily
import com.brainrotcounter.app.ui.theme.clay
import com.brainrotcounter.app.util.InviteShareHelper
import com.brainrotcounter.app.util.ServiceStatus
import kotlinx.coroutines.flow.flowOf

private data class HomeMilestoneItem(
    val tag: String,
    val title: String,
    val progressLabel: String,
    val progressFraction: Float,
    val talkBack: String
)

@Composable
fun HomeScreen(
    todayCount: Int,
    accessibilityStatus: ServiceStatus,
    isOverlayEnabled: Boolean,
    isOverlayHidden: Boolean = false,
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
    repository: DailyCountRepository? = null,
    settingsStore: SettingsStore? = null,
    onEnableAccessibility: () -> Unit,
    onEnableOverlay: () -> Unit,
    onTogglePauseTracking: () -> Unit = {},
    onUpdateDailyLimit: (Int) -> Unit = {},
    onNavigateCollection: () -> Unit = {},
    onNavigateWatch: () -> Unit = {}
) {
    val context = LocalContext.current
    val brainState = BrainState.fromCount(todayCount)
    val healthPercent = HealthCalculator.calculateHealth(todayCount)
    val scrollState = rememberScrollState()
    val reduceMotion = rememberReduceMotion()
    val triggerStampHaptic = rememberClayHaptic(medium = true)
    val triggerStateHaptic = rememberClayHaptic(medium = false)
    var previousBrainState by remember { mutableStateOf(brainState) }
    LaunchedEffect(brainState) {
        if (brainState != previousBrainState) {
            previousBrainState = brainState
            triggerStateHaptic()
        }
    }
    var showLimitDialog by remember { mutableStateOf(false) }
    var showPermissionHelp by remember { mutableStateOf(false) }
    var permissionHelpInitialType by remember { mutableStateOf(PermissionGuideType.ACCESSIBILITY) }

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

    val existingUnlocks by (repository?.getAchievementUnlocksFlow() ?: flowOf(emptyList())).collectAsStateWithLifecycle(initialValue = emptyList())
    val existingUnlocksMap = remember(existingUnlocks) { existingUnlocks.associateBy { it.id } }
    var loadedHourlyCounts by remember(hourlyCounts) { mutableStateOf(hourlyCounts) }
    LaunchedEffect(repository) {
        if (repository != null && hourlyCounts.isEmpty()) {
            loadedHourlyCounts = repository.getAllHourlyCounts()
        }
    }
    val documentarySwaps by (settingsStore?.documentarySwapsFlow ?: flowOf(0)).collectAsStateWithLifecycle(initialValue = 0)
    val zenModeStartTime by (settingsStore?.zenModeStartTimeFlow ?: flowOf(0L)).collectAsStateWithLifecycle(initialValue = 0L)

    val milestoneItems = remember(
        underLimitStreak,
        currentRank,
        activeDates,
        dailyCounts,
        loadedHourlyCounts,
        documentarySwaps,
        isOverlayHidden,
        zenModeStartTime,
        dailyLimit,
        existingUnlocksMap
    ) {
        val nextRank = SpecimenRank.entries.firstOrNull { it.minDaysUnderLimit > underLimitStreak }
        val rankMilestone = if (nextRank != null) {
            val frac = (underLimitStreak.toFloat() / nextRank.minDaysUnderLimit.coerceAtLeast(1)).coerceIn(0f, 1f)
            HomeMilestoneItem(
                tag = "NEXT RANK",
                title = nextRank.title,
                progressLabel = "$underLimitStreak / ${nextRank.minDaysUnderLimit} days",
                progressFraction = frac,
                talkBack = "Next rank ${nextRank.title}, $underLimitStreak of ${nextRank.minDaysUnderLimit} days under limit"
            )
        } else {
            HomeMilestoneItem(
                tag = "MAX RANK",
                title = currentRank.title,
                progressLabel = "$underLimitStreak day streak",
                progressFraction = 1f,
                talkBack = "Top rank ${currentRank.title} achieved with $underLimitStreak day streak"
            )
        }

        val achProgress = Achievement.evaluate(
            activeDates = activeDates,
            dailyCounts = dailyCounts,
            hourlyCounts = loadedHourlyCounts,
            documentarySwaps = documentarySwaps,
            isOverlayHidden = isOverlayHidden,
            zenModeStartTime = zenModeStartTime,
            dailyLimit = dailyLimit,
            isGoalSet = true,
            existingUnlocks = existingUnlocksMap
        )
        val nextAch = achProgress.filter { !it.value.unlocked }.maxByOrNull { it.value.progressFraction }
        val achMilestone = if (nextAch != null) {
            HomeMilestoneItem(
                tag = "NEXT STAMP",
                title = nextAch.key.title,
                progressLabel = "${nextAch.value.current} / ${nextAch.value.target}",
                progressFraction = nextAch.value.progressFraction,
                talkBack = "Next achievement ${nextAch.key.title}, ${nextAch.value.current} of ${nextAch.value.target}"
            )
        } else {
            HomeMilestoneItem(
                tag = "STAMPS",
                title = "All Stamps Earned",
                progressLabel = "${Achievement.entries.size} / ${Achievement.entries.size}",
                progressFraction = 1f,
                talkBack = "All ${Achievement.entries.size} achievement stamps earned"
            )
        }

        val streakTarget = when {
            underLimitStreak < 3 -> 3
            underLimitStreak < 7 -> 7
            underLimitStreak < 14 -> 14
            else -> 30
        }
        val streakMilestone = HomeMilestoneItem(
            tag = "STREAK",
            title = "$underLimitStreak-Day Streak",
            progressLabel = "$underLimitStreak / $streakTarget days",
            progressFraction = (underLimitStreak.toFloat() / streakTarget).coerceIn(0f, 1f),
            talkBack = "Current streak $underLimitStreak days toward $streakTarget day goal"
        )

        listOf(rankMilestone, achMilestone, streakMilestone)
    }

    val isPermissionMissing = accessibilityStatus != ServiceStatus.RUNNING || !isOverlayEnabled

    Scaffold(
        containerColor = ClayTheme.colors.background,
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ClayTheme.colors.background)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val pauseLabel = if (isTrackingPaused) "Resume tracking" else "Pause tracking (before paying)"
                val pauseTalkBack = if (isTrackingPaused) {
                    "Resume tracking. Re-enables reel counting and floating overlay."
                } else {
                    "Pause tracking before paying. Pauses reel counting and removes overlay for payment apps."
                }
                ClayButton(
                    onClick = onTogglePauseTracking,
                    style = if (isTrackingPaused) ClayButtonStyle.PRIMARY else ClayButtonStyle.SECONDARY,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .semantics { contentDescription = pauseTalkBack }
                ) {
                    Text(
                        text = pauseLabel,
                        style = ClayTheme.typography.titleMedium
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isTrackingPaused) {
                        "Tracking paused and overlay hidden."
                    } else {
                        "Pauses counting & hides overlay for GPay / UPI."
                    },
                    style = ClayTheme.typography.labelSmall,
                    color = ClayTheme.colors.inkMuted,
                    textAlign = TextAlign.Center
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Header: App title and rubber-stamp rank badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "SPECIMEN DOSSIER",
                        style = ClayTheme.typography.dossierTag,
                        color = ClayTheme.colors.inkMuted
                    )
                    Text(
                        text = "BrainRot Counter",
                        style = ClayTheme.typography.screenTitle,
                        color = ClayTheme.colors.ink,
                        modifier = Modifier.semantics { heading() }
                    )
                }
                Box(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            triggerStampHaptic()
                            onNavigateCollection()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    RubberStampBadge(rank = currentRank, rotation = -3f)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 2. Status card shown first when the app opens ("Tracker active" card)
            val statusDotColor = when {
                isPermissionMissing -> ClayTheme.colors.danger
                isTrackingPaused -> ClayTheme.colors.tired
                else -> ClayTheme.colors.success
            }
            val statusCardBg = if (isTrackingPaused) {
                ClayTheme.colors.tired.copy(alpha = 0.14f)
            } else {
                ClayTheme.colors.cardPrimary
            }
            val trackingStateText = when {
                isTrackingPaused -> "Paused"
                accessibilityStatus == ServiceStatus.OFF -> "Tracking off"
                accessibilityStatus == ServiceStatus.ENABLED_NOT_CONNECTED -> "Service stalled"
                else -> "Active, tracking reels"
            }
            val overlayStateText = when {
                !isOverlayEnabled -> "Overlay off"
                isTrackingPaused || isOverlayHidden -> "Overlay off"
                else -> "Overlay active"
            }
            val statusTalkBack = "Tracker status: $trackingStateText. $overlayStateText. Today's count: $todayCount reels."

            ClayCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = false) {
                        contentDescription = statusTalkBack
                    },
                backgroundColor = statusCardBg,
                withBorder = isTrackingPaused || isPermissionMissing
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .background(statusDotColor, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isTrackingPaused) "Tracker paused" else if (isPermissionMissing) "Setup needed" else "Tracker active",
                                style = ClayTheme.typography.cardTitle,
                                color = ClayTheme.colors.ink
                            )
                            Text(
                                text = "$trackingStateText • $overlayStateText",
                                style = ClayTheme.typography.cardSubtitle,
                                color = ClayTheme.colors.inkMuted
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "$todayCount",
                            style = ClayTheme.typography.sectionHeader,
                            color = ClayTheme.colors.ink
                        )
                        Text(
                            text = "reels today",
                            style = ClayTheme.typography.labelSmall,
                            color = ClayTheme.colors.inkMuted
                        )
                    }
                }

                if (isPermissionMissing) {
                    Spacer(modifier = Modifier.height(12.dp))
                    if (accessibilityStatus != ServiceStatus.RUNNING) {
                        MissingPermissionRow(
                            label = if (accessibilityStatus == ServiceStatus.ENABLED_NOT_CONNECTED) "Accessibility stalled" else "Accessibility service",
                            buttonLabel = if (accessibilityStatus == ServiceStatus.ENABLED_NOT_CONNECTED) "RESTART" else "ENABLE",
                            onClick = onEnableAccessibility
                        )
                    }
                    if (!isOverlayEnabled) {
                        Spacer(modifier = Modifier.height(8.dp))
                        MissingPermissionRow(
                            label = "Display over apps",
                            buttonLabel = "ENABLE",
                            onClick = onEnableOverlay
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    ClaySecondaryButton(
                        onClick = {
                            permissionHelpInitialType = if (accessibilityStatus != ServiceStatus.RUNNING) {
                                PermissionGuideType.ACCESSIBILITY
                            } else {
                                PermissionGuideType.OVERLAY
                            }
                            showPermissionHelp = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text(text = "SETUP GUIDE →", style = ClayTheme.typography.badgeLabel)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 3. Living brain with the goal ring and the live count (visual hero)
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

                    drawArc(
                        color = debossedTrackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )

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
                        modifier = Modifier
                            .size(190.dp)
                            .alpha(if (isTrackingPaused) 0.55f else 1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .clickable { showLimitDialog = true }
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedContent(
                    targetState = todayCount,
                    transitionSpec = {
                        if (reduceMotion) {
                            fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                        } else {
                            (slideInVertically { -it / 2 } + fadeIn(tween(180))) togetherWith
                                (slideOutVertically { it / 2 } + fadeOut(tween(140)))
                        }
                    },
                    label = "homeOdometerCount"
                ) { countValue ->
                    Text(
                        text = "$countValue / $dailyLimit today",
                        style = ClayTheme.typography.cardTitle,
                        color = when {
                            todayCount > dailyLimit -> ClayTheme.colors.dangerText
                            todayCount >= (dailyLimit * 0.8f) -> if (ClayTheme.colors.isDark) ClayTheme.colors.tired else TextTiredLight
                            else -> ClayTheme.colors.ink
                        }
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "(Adjust Goal)",
                    style = ClayTheme.typography.dossierTag,
                    color = ClayTheme.colors.primaryText
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            ClayCard(
                modifier = Modifier.fillMaxWidth(),
                tabLabel = "SPECIMEN #${todayCount.toString().padStart(3, '0')}",
                tabPosition = LabTabPosition.TOP_RIGHT
            ) {
                if (history.isEmpty() && todayCount == 0) {
                    Text(
                        text = "FIRST DAY IN THE LAB",
                        style = ClayTheme.typography.dossierTag,
                        color = ClayTheme.colors.primaryText
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "No history recorded yet. Watch a reel to start your first observation.",
                        style = ClayTheme.typography.bodySmall,
                        color = ClayTheme.colors.inkMuted
                    )
                } else {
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
                                    style = ClayTheme.typography.displayLarge.copy(fontSize = 36.sp),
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

                    Spacer(modifier = Modifier.height(12.dp))
                    ClayIntegrityBar(
                        healthPercent = healthPercent,
                        barColor = when {
                            healthPercent > 60 -> ClayTheme.colors.success
                            healthPercent > 30 -> ClayTheme.colors.tired
                            else -> ClayTheme.colors.danger
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 4. Milestones section on Home
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "MILESTONES",
                        style = ClayTheme.typography.dossierTag,
                        color = ClayTheme.colors.inkMuted,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(
                        text = "See all →",
                        style = ClayTheme.typography.badgeLabel,
                        color = ClayTheme.colors.primaryText,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .clickable { onNavigateCollection() }
                            .padding(horizontal = 8.dp, vertical = 14.dp)
                    )
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(milestoneItems) { item ->
                        ClayCard(
                            modifier = Modifier
                                .width(200.dp)
                                .semantics(mergeDescendants = true) {
                                    contentDescription = item.talkBack
                                }
                                .clickable { onNavigateCollection() },
                            contentPadding = 12.dp
                        ) {
                            Text(
                                text = item.tag,
                                style = ClayTheme.typography.dossierTag,
                                color = ClayTheme.colors.primaryText
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = item.title,
                                style = ClayTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = ClayTheme.colors.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = item.progressLabel,
                                style = ClayTheme.typography.labelSmall,
                                color = ClayTheme.colors.inkMuted
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            ClayProgressBar(
                                progress = item.progressFraction,
                                fillColor = ClayTheme.colors.primary,
                                height = 8.dp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                ClayCard(modifier = Modifier.fillMaxWidth(), contentPadding = 12.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Days under limit this week",
                            style = ClayTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = ClayTheme.colors.ink
                        )
                        Text(
                            text = "$daysUnderThisWeek / $totalRecordedThisWeek days",
                            style = ClayTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = ClayTheme.colors.successText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 5. Watch Instead suggestion (one compact card)
            ClayCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateWatch() }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "WATCH INSTEAD",
                            style = ClayTheme.typography.dossierTag,
                            color = ClayTheme.colors.primaryText
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Swap short loops for a full documentary or deep dive.",
                            style = ClayTheme.typography.cardSubtitle,
                            color = ClayTheme.colors.inkMuted
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    ClaySecondaryButton(
                        onClick = onNavigateWatch,
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text(text = "OPEN →", style = ClayTheme.typography.badgeLabel)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 6. Invite Friends (bottom of Home, non-intrusive)
            ClayCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { InviteShareHelper.shareAppInvite(context) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "INVITE FRIENDS",
                            style = ClayTheme.typography.dossierTag,
                            color = ClayTheme.colors.primaryText
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Challenge friends to track their daily reels offline.",
                            style = ClayTheme.typography.cardSubtitle,
                            color = ClayTheme.colors.inkMuted
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    ClaySecondaryButton(
                        onClick = { InviteShareHelper.shareAppInvite(context) },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text(text = "SHARE →", style = ClayTheme.typography.badgeLabel)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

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
                    },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(text = "SAVE CEILING")
                }
            },
            dismissButton = {
                ClaySecondaryButton(
                    onClick = { showLimitDialog = false },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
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
        PermissionHelpDialog(
            initialType = permissionHelpInitialType,
            onDismiss = { showPermissionHelp = false }
        )
    }
}

@Composable
private fun MissingPermissionRow(
    label: String,
    buttonLabel: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(ClayTheme.colors.danger, CircleShape)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = ClayTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = ClayTheme.colors.ink
            )
        }
        ClaySecondaryButton(
            onClick = onClick,
            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
        ) {
            Text(text = buttonLabel, style = ClayTheme.typography.badgeLabel)
        }
    }
}
