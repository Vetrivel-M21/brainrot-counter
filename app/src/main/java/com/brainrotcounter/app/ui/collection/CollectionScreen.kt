package com.brainrotcounter.app.ui.collection

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brainrotcounter.app.data.local.DailyCountEntity
import com.brainrotcounter.app.data.local.HourlyCountEntity
import com.brainrotcounter.app.data.preferences.SettingsStore
import com.brainrotcounter.app.data.repository.DailyCountRepository
import com.brainrotcounter.app.domain.Achievement
import com.brainrotcounter.app.domain.AchievementProgress
import com.brainrotcounter.app.domain.SpecimenRank
import com.brainrotcounter.app.ui.components.AchievementInkIcon
import com.brainrotcounter.app.ui.components.ClayCard
import com.brainrotcounter.app.ui.components.ClayDialog
import com.brainrotcounter.app.ui.components.ClaySecondaryButton
import com.brainrotcounter.app.ui.components.InkArrowBackIcon
import com.brainrotcounter.app.ui.components.InkCheckIcon
import com.brainrotcounter.app.ui.components.InkLockIcon
import com.brainrotcounter.app.ui.components.RubberStampBadge
import com.brainrotcounter.app.ui.theme.ClayTheme
import com.brainrotcounter.app.ui.theme.WorkSansFontFamily
import com.brainrotcounter.app.ui.theme.clay
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Specimen Collection Screen (Pass 6 Phase 3).
 * 3 sections: Daily habits, Streaks, Explore.
 * 2-column grid of tactile clay tiles (min 128dp height, 16dp gaps).
 * Detailed inspection dialog with ClayDialog (not Material AlertDialog).
 * Stamp slam animation (1.4 -> 1.0, 220ms bounce) on new unlock.
 */
@Composable
fun CollectionScreen(
    history: List<DailyCountEntity> = emptyList(),
    activeDates: Set<String> = emptySet(),
    dailyLimit: Int = 100,
    repository: DailyCountRepository? = null,
    settingsStore: SettingsStore? = null,
    onNavigateBack: () -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    val dailyCounts = remember(history) { history.associate { it.date to it.count } }
    var hourlyCounts by remember { mutableStateOf<List<HourlyCountEntity>>(emptyList()) }

    val existingUnlocks by (repository?.getAchievementUnlocksFlow() ?: flowOf(emptyList())).collectAsStateWithLifecycle(initialValue = emptyList())
    val existingUnlocksMap = remember(existingUnlocks) { existingUnlocks.associateBy { it.id } }

    val quizCompleted by (settingsStore?.onboardingDoneFlow ?: flowOf(true)).collectAsStateWithLifecycle(initialValue = true)
    val documentarySwaps by (settingsStore?.documentarySwapsFlow ?: flowOf(0)).collectAsStateWithLifecycle(initialValue = 0)
    val isOverlayHidden by (settingsStore?.overlayHiddenFlow ?: flowOf(false)).collectAsStateWithLifecycle(initialValue = false)
    val zenModeStartTime by (settingsStore?.zenModeStartTimeFlow ?: flowOf(0L)).collectAsStateWithLifecycle(initialValue = 0L)
    val reducedMotion by (settingsStore?.reducedMotionFlow ?: flowOf(false)).collectAsStateWithLifecycle(initialValue = false)

    LaunchedEffect(repository) {
        if (repository != null) {
            hourlyCounts = repository.getAllHourlyCounts()
        }
    }

    val achievementsProgress = remember(
        activeDates, dailyCounts, hourlyCounts, quizCompleted, documentarySwaps, isOverlayHidden, zenModeStartTime, dailyLimit, existingUnlocksMap
    ) {
        Achievement.evaluate(
            activeDates = activeDates,
            dailyCounts = dailyCounts,
            hourlyCounts = hourlyCounts,
            documentarySwaps = documentarySwaps,
            isOverlayHidden = isOverlayHidden,
            zenModeStartTime = zenModeStartTime,
            dailyLimit = dailyLimit,
            isGoalSet = quizCompleted,
            existingUnlocks = existingUnlocksMap
        )
    }

    val unlockedCount = achievementsProgress.count { it.value.unlocked }
    val totalCount = Achievement.entries.size
    val underLimitStreak = remember(activeDates, dailyCounts, dailyLimit) {
        SpecimenRank.computeCalendarStreak(activeDates, dailyCounts, dailyLimit)
    }
    val currentRank = remember(underLimitStreak) { SpecimenRank.fromStreak(underLimitStreak) }

    // Next goal line: find closest locked achievement with highest progress fraction
    val nextGoalLine = remember(achievementsProgress) {
        val locked = achievementsProgress.filter { !it.value.unlocked }
        if (locked.isEmpty()) {
            "All laboratory specimen stamps collected!"
        } else {
            val closest = locked.maxByOrNull { it.value.progressFraction }?.key ?: locked.keys.first()
            val prog = achievementsProgress[closest]!!
            "Next: ${closest.title}, ${prog.current} / ${prog.target}"
        }
    }

    var inspectingAchievement by remember { mutableStateOf<Achievement?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ClayTheme.colors.background)
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // Top Navigation Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable { onNavigateBack() },
                contentAlignment = Alignment.Center
            ) {
                InkArrowBackIcon(tint = ClayTheme.colors.ink, size = 24.dp)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "SPECIMEN LOGBOOK",
                    style = ClayTheme.typography.dossierTag,
                    color = ClayTheme.colors.inkMuted
                )
                Text(
                    text = "Milestone Collection",
                    style = ClayTheme.typography.screenTitle,
                    color = ClayTheme.colors.ink,
                    modifier = Modifier.semantics { heading() }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Header Card: Rank badge + title, progress ring with n/9, next goal
        ClayCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left: Rank & Title
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "CURRENT SPECIMEN RANK",
                        style = ClayTheme.typography.dossierTag,
                        color = ClayTheme.colors.inkMuted
                    )
                    Text(
                        text = currentRank.title,
                        style = ClayTheme.typography.sectionHeader,
                        color = ClayTheme.colors.ink
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = nextGoalLine,
                        style = ClayTheme.typography.cardSubtitle.copy(fontWeight = FontWeight.SemiBold),
                        color = ClayTheme.colors.primaryText
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Right: Circular Progress Ring (n / 9)
                Box(
                    modifier = Modifier.size(80.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val ringTrackColor = ClayTheme.colors.outline
                    val ringFillColor = ClayTheme.colors.primary
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeW = 7.dp.toPx()
                        val diameter = size.minDimension - strokeW
                        val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                        val arcSize = Size(diameter, diameter)
                        val progressFraction = (unlockedCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f)

                        // Track
                        drawArc(
                            color = ringTrackColor,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeW, cap = StrokeCap.Round)
                        )
                        // Active Arc
                        drawArc(
                            color = ringFillColor,
                            startAngle = -90f,
                            sweepAngle = progressFraction * 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeW, cap = StrokeCap.Round)
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$unlockedCount / $totalCount",
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold),
                            color = ClayTheme.colors.ink
                        )
                        Text(
                            text = "STAMPS",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp),
                            color = ClayTheme.colors.inkMuted
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Empty/New-user friendly banner if 0 stamps unlocked
        if (unlockedCount == 0) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ClayTheme.colors.cardSecondary.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                Text(
                    text = "Welcome to the Specimen Logbook. Complete daily observation milestones to collect laboratory stamps.",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                    color = ClayTheme.colors.inkMuted
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Section 1: Daily habits
        CollectionSection(
            heading = "DAILY HABITS",
            achievements = listOf(Achievement.FIRST_SAMPLE, Achievement.CLEAN_SLATE, Achievement.GOAL_SETTER),
            achievementsProgress = achievementsProgress,
            reducedMotion = reducedMotion,
            onTileClick = { inspectingAchievement = it },
            onSeenAnimationDone = { ach ->
                scope.launch {
                    repository?.markAchievementSeen(ach.id)
                }
            }
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Section 2: Streaks
        CollectionSection(
            heading = "STREAKS",
            achievements = listOf(Achievement.UNDER_UNDER, Achievement.GOLDEN_WEEK, Achievement.NIGHT_OWL_CURED),
            achievementsProgress = achievementsProgress,
            reducedMotion = reducedMotion,
            onTileClick = { inspectingAchievement = it },
            onSeenAnimationDone = { ach ->
                scope.launch {
                    repository?.markAchievementSeen(ach.id)
                }
            }
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Section 3: Explore
        CollectionSection(
            heading = "EXPLORE",
            achievements = listOf(Achievement.DOCUMENTARY_SWAP, Achievement.LAB_VETERAN, Achievement.ZEN_MODE),
            achievementsProgress = achievementsProgress,
            reducedMotion = reducedMotion,
            onTileClick = { inspectingAchievement = it },
            onSeenAnimationDone = { ach ->
                scope.launch {
                    repository?.markAchievementSeen(ach.id)
                }
            }
        )

        Spacer(modifier = Modifier.height(24.dp))
    }

    // Detail Inspection Modal (ClayDialog)
    if (inspectingAchievement != null) {
        val ach = inspectingAchievement!!
        val progress = achievementsProgress[ach] ?: AchievementProgress(unlocked = false, current = 0, target = ach.target)
        val isUnlocked = progress.unlocked

        val unlockDateStr = remember(progress.unlockedAt) {
            progress.unlockedAt?.let { epochMs ->
                val sdf = SimpleDateFormat("d MMM yyyy", Locale.getDefault())
                sdf.format(Date(epochMs))
            } ?: "Unlocked"
        }

        ClayDialog(
            onDismissRequest = { inspectingAchievement = null },
            title = ach.title,
            confirmButton = {
                ClaySecondaryButton(onClick = { inspectingAchievement = null }) {
                    Text(text = "CLOSE", style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp), color = ClayTheme.colors.ink)
                }
            }
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Big Medallion (72dp)
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clay(
                            elevation = if (isUnlocked) 6.dp else (-2).dp,
                            color = if (isUnlocked) ClayTheme.colors.success.copy(alpha = 0.15f) else ClayTheme.colors.cardSecondary,
                            cornerRadius = 20.dp,
                            isDark = ClayTheme.colors.isDark,
                            hairlineColor = ClayTheme.colors.hairline,
                            clayEdgeColor = ClayTheme.colors.clayEdge,
                            cardSecondaryColor = ClayTheme.colors.cardSecondary,
                            shadowColor = ClayTheme.colors.shadowColor
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    AchievementInkIcon(
                        iconKey = ach.iconKey,
                        tint = if (isUnlocked) ClayTheme.colors.success else ClayTheme.colors.inkMuted,
                        size = 36.dp
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Stamp code & Status
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = ach.stampCode,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                        color = ClayTheme.colors.inkMuted
                    )
                    Text(
                        text = if (isUnlocked) "UNLOCKED ($unlockDateStr)" else "LOCKED (${progress.current} / ${progress.target})",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                        color = if (isUnlocked) ClayTheme.colors.successText else ClayTheme.colors.inkMuted
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Requirement
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "REQUIREMENT:",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                        color = ClayTheme.colors.inkMuted
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = ach.requirement,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
                        color = ClayTheme.colors.ink
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Progress Bar
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "PROGRESS:",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp),
                            color = ClayTheme.colors.inkMuted
                        )
                        Text(
                            text = "${progress.current} / ${progress.target}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                            color = if (isUnlocked) ClayTheme.colors.successText else ClayTheme.colors.ink
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .background(ClayTheme.colors.cardSecondary, RoundedCornerShape(4.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progress.progressFraction)
                                .height(8.dp)
                                .background(if (isUnlocked) ClayTheme.colors.success else ClayTheme.colors.inkMuted, RoundedCornerShape(4.dp))
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Short Laboratory Note
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "LABORATORY NOTE:",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                        color = ClayTheme.colors.inkMuted
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = ach.description,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, fontFamily = FontFamily.Serif),
                        color = ClayTheme.colors.ink
                    )
                }
            }
        }
    }
}

/**
 * Section with small heading and 2-column grid of achievement tiles.
 */
@Composable
private fun CollectionSection(
    heading: String,
    achievements: List<Achievement>,
    achievementsProgress: Map<Achievement, AchievementProgress>,
    reducedMotion: Boolean,
    onTileClick: (Achievement) -> Unit,
    onSeenAnimationDone: (Achievement) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = heading,
            fontFamily = WorkSansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            letterSpacing = 1.sp,
            color = ClayTheme.colors.inkMuted
        )
        Spacer(modifier = Modifier.height(10.dp))

        // 2-column grid with 16dp spacing
        for (i in achievements.indices step 2) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                val ach1 = achievements[i]
                val prog1 = achievementsProgress[ach1] ?: AchievementProgress(unlocked = false, current = 0, target = ach1.target)
                AchievementCollectionTile(
                    achievement = ach1,
                    progress = prog1,
                    reducedMotion = reducedMotion,
                    modifier = Modifier.weight(1f),
                    onClick = { onTileClick(ach1) },
                    onSeenAnimationDone = { onSeenAnimationDone(ach1) }
                )

                if (i + 1 < achievements.size) {
                    val ach2 = achievements[i + 1]
                    val prog2 = achievementsProgress[ach2] ?: AchievementProgress(unlocked = false, current = 0, target = ach2.target)
                    AchievementCollectionTile(
                        achievement = ach2,
                        progress = prog2,
                        reducedMotion = reducedMotion,
                        modifier = Modifier.weight(1f),
                        onClick = { onTileClick(ach2) },
                        onSeenAnimationDone = { onSeenAnimationDone(ach2) }
                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

/**
 * Individual Achievement Tile in the 2-column collection grid.
 * Min height: 128dp. 56dp medallion. Touch target >= 48dp.
 * Supports stamp slam animation (1.4 -> 1.0, 220ms bounce) on newly unlocked unseen stamp.
 */
@Composable
fun AchievementCollectionTile(
    achievement: Achievement,
    progress: AchievementProgress,
    reducedMotion: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onSeenAnimationDone: () -> Unit = {}
) {
    val isUnlocked = progress.unlocked
    val isUnseen = isUnlocked && !progress.isSeen

    // Subtle clay stamp bounce animation: 0.92 -> 1.02 -> 1.0 (never overflows grid bounds)
    val stampScale = remember { Animatable(1f) }

    LaunchedEffect(isUnseen, reducedMotion) {
        if (isUnseen && !reducedMotion) {
            stampScale.snapTo(0.92f)
            stampScale.animateTo(
                targetValue = 1.02f,
                animationSpec = tween(durationMillis = 140, easing = FastOutSlowInEasing)
            )
            stampScale.animateTo(
                targetValue = 1.0f,
                animationSpec = tween(durationMillis = 80, easing = FastOutSlowInEasing)
            )
            onSeenAnimationDone()
        } else {
            stampScale.snapTo(1.0f)
            if (isUnseen) {
                onSeenAnimationDone()
            }
        }
    }

    val unlockDateLabel = remember(progress.unlockedAt) {
        progress.unlockedAt?.let { epochMs ->
            val sdf = SimpleDateFormat("d MMM", Locale.getDefault())
            sdf.format(Date(epochMs))
        } ?: "Unlocked"
    }

    val talkBackDesc = if (isUnlocked) {
        "${achievement.title}, unlocked on $unlockDateLabel"
    } else {
        "${achievement.title}, locked, ${progress.current} of ${progress.target}"
    }

    val triggerStampHaptic = com.brainrotcounter.app.ui.components.rememberClayHaptic(medium = true)
    ClayCard(
        modifier = modifier
            .heightIn(min = 140.dp)
            .scale(stampScale.value)
            .semantics { contentDescription = talkBackDesc }
            .clickable {
                triggerStampHaptic()
                onClick()
            },
        contentPadding = 12.dp
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // Clay Medallion (56dp)
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clay(
                            elevation = if (isUnlocked) 5.dp else (-2).dp,
                            color = if (isUnlocked) ClayTheme.colors.success.copy(alpha = 0.16f) else ClayTheme.colors.cardSecondary,
                            cornerRadius = 16.dp,
                            isDark = ClayTheme.colors.isDark,
                            hairlineColor = ClayTheme.colors.hairline,
                            clayEdgeColor = ClayTheme.colors.clayEdge,
                            cardSecondaryColor = ClayTheme.colors.cardSecondary,
                            shadowColor = ClayTheme.colors.shadowColor
                        )
                        .then(
                            if (isUnlocked) Modifier.border(1.5.dp, ClayTheme.colors.success, RoundedCornerShape(16.dp))
                            else Modifier
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    AchievementInkIcon(
                        iconKey = achievement.iconKey,
                        tint = if (isUnlocked) ClayTheme.colors.success else ClayTheme.colors.inkMuted,
                        size = 28.dp
                    )
                }

                // Top right status indicator (Lock icon for locked, Check for unlocked)
                if (isUnlocked) {
                    Box(
                        modifier = Modifier
                            .background(ClayTheme.colors.success.copy(alpha = 0.2f), CircleShape)
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        InkCheckIcon(tint = ClayTheme.colors.success, size = 14.dp)
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .background(ClayTheme.colors.cardSecondary, CircleShape)
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        InkLockIcon(tint = ClayTheme.colors.inkMuted, size = 14.dp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Title (>= 15sp)
            Text(
                text = achievement.title,
                style = ClayTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = if (isUnlocked) ClayTheme.colors.ink else ClayTheme.colors.inkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Status line (>= 12sp)
            if (isUnlocked) {
                Text(
                    text = "Unlocked $unlockDateLabel",
                    style = ClayTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = ClayTheme.colors.successText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Locked",
                            style = ClayTheme.typography.labelSmall,
                            color = ClayTheme.colors.inkMuted
                        )
                        Text(
                            text = "${progress.current} / ${progress.target}",
                            style = ClayTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = ClayTheme.colors.inkMuted
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .background(ClayTheme.colors.cardSecondary, RoundedCornerShape(2.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progress.progressFraction)
                                .height(4.dp)
                                .background(ClayTheme.colors.inkMuted, RoundedCornerShape(2.dp))
                        )
                    }
                }
            }
        }
    }
}
