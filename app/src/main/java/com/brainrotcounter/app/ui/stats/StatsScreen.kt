package com.brainrotcounter.app.ui.stats

import com.brainrotcounter.app.ui.theme.ClayTheme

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.mutableIntStateOf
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
import com.brainrotcounter.app.ui.components.rememberClayHaptic
import androidx.compose.foundation.shape.RoundedCornerShape
import com.brainrotcounter.app.data.local.DailyCountEntity
import com.brainrotcounter.app.data.local.HourlyCountEntity
import com.brainrotcounter.app.data.local.SessionEntity
import com.brainrotcounter.app.data.preferences.LimitMode
import com.brainrotcounter.app.data.preferences.SettingsStore
import com.brainrotcounter.app.data.repository.DailyCountRepository
import com.brainrotcounter.app.domain.Achievement
import com.brainrotcounter.app.domain.SpecimenRank
import com.brainrotcounter.app.domain.detection.ShortFormApp
import com.brainrotcounter.app.ui.components.AchievementInkIcon
import com.brainrotcounter.app.ui.components.ClayCard
import com.brainrotcounter.app.ui.components.ClayChip
import com.brainrotcounter.app.ui.components.ClaySecondaryButton
import com.brainrotcounter.app.ui.components.RubberStampBadge
import com.brainrotcounter.app.ui.theme.clay
import com.brainrotcounter.app.util.DateUtils
import kotlinx.coroutines.flow.flowOf

@Composable
fun StatsScreen(
    history: List<DailyCountEntity>,
    activeDates: Set<String> = emptySet(),
    dailyLimit: Int = 100,
    limitMode: LimitMode = LimitMode.SHARED,
    enabledApps: Set<ShortFormApp> = ShortFormApp.entries.toSet(),
    perAppLimits: Map<ShortFormApp, Int> = ShortFormApp.entries.associateWith { it.defaultDailyLimit },
    appCounts: Map<ShortFormApp, Int> = ShortFormApp.entries.associateWith { 0 },
    repository: DailyCountRepository? = null,
    settingsStore: SettingsStore? = null,
    onNavigateCollection: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    val triggerStampHaptic = rememberClayHaptic(medium = true)

    var selectedRangeDays by remember { mutableIntStateOf(7) }
    var hourlyCounts by remember { mutableStateOf<List<HourlyCountEntity>>(emptyList()) }
    var sessions by remember { mutableStateOf<List<SessionEntity>>(emptyList()) }

    val dailyCounts = remember(history) { history.associate { it.date to it.count } }
    val existingUnlocks by (repository?.getAchievementUnlocksFlow() ?: flowOf(emptyList())).collectAsStateWithLifecycle(initialValue = emptyList())
    val existingUnlocksMap = remember(existingUnlocks) { existingUnlocks.associateBy { it.id } }

    val quizCompleted by (settingsStore?.onboardingDoneFlow ?: flowOf(true)).collectAsStateWithLifecycle(initialValue = true)
    val documentarySwaps by (settingsStore?.documentarySwapsFlow ?: flowOf(0)).collectAsStateWithLifecycle(initialValue = 0)
    val isOverlayHidden by (settingsStore?.overlayHiddenFlow ?: flowOf(false)).collectAsStateWithLifecycle(initialValue = false)
    val zenModeStartTime by (settingsStore?.zenModeStartTimeFlow ?: flowOf(0L)).collectAsStateWithLifecycle(initialValue = 0L)

    // Query hourly records and sessions for analytics
    LaunchedEffect(repository) {
        if (repository != null) {
            val sevenDaysAgo = DateUtils.getDateDaysAgo(7)
            repository.getHourlyCountsSince(sevenDaysAgo).collect {
                hourlyCounts = it
            }
        }
    }

    LaunchedEffect(repository) {
        if (repository != null) {
            sessions = repository.getAllSessions()
        }
    }

    val todayDate = DateUtils.getTodayDate()
    val todayEntity = history.find { it.date == todayDate } ?: DailyCountEntity(date = todayDate, count = 0)
    val yesterdayDate = DateUtils.getDateDaysAgo(1)
    val yesterdayEntity = history.find { it.date == yesterdayDate }

    val displayList = remember(history, selectedRangeDays) {
        val countNeeded = selectedRangeDays
        val list = mutableListOf<DailyCountEntity>()
        for (i in 0 until countNeeded) {
            val d = DateUtils.getDateDaysAgo(i.toLong())
            val existing = history.find { it.date == d }
            list.add(existing ?: DailyCountEntity(date = d, count = 0))
        }
        list.reversed()
    }

    val maxCount = (displayList.maxOfOrNull { it.count } ?: 50).coerceAtLeast(dailyLimit + 20)
    val underLimitStreak = remember(activeDates, dailyCounts, dailyLimit) {
        SpecimenRank.computeCalendarStreak(activeDates, dailyCounts, dailyLimit)
    }

    val unlockedCount = remember(
        activeDates, dailyCounts, hourlyCounts, quizCompleted, documentarySwaps, isOverlayHidden, zenModeStartTime, dailyLimit, existingUnlocksMap
    ) {
        val progressMap = Achievement.evaluate(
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
        progressMap.count { it.value.unlocked }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ClayTheme.colors.background)
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // Dossier Header with Rubber Stamp
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "LAB OBSERVATION ARCHIVE",
                    style = ClayTheme.typography.dossierTag,
                    color = ClayTheme.colors.inkMuted
                )
                Text(
                    text = "Analytics & Trends",
                    style = ClayTheme.typography.screenTitle,
                    color = ClayTheme.colors.ink,
                    modifier = Modifier.semantics { heading() }
                )
            }
            Box(modifier = Modifier.clickable {
                triggerStampHaptic()
                onNavigateCollection()
            }) {
                RubberStampBadge(rank = SpecimenRank.fromStreak(underLimitStreak), rotation = -3f)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        // 1. Hero Progress Row: Count-up, Goal Ring, vs Yesterday Delta
        HeroProgressRow(
            todayCount = todayEntity.count,
            dailyLimit = dailyLimit,
            yesterdayCount = yesterdayEntity?.count
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 1b. Per-App Today Breakdown
        ClayCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PLATFORM BREAKDOWN (TODAY)",
                    style = ClayTheme.typography.dossierTag,
                    color = ClayTheme.colors.inkMuted
                )
                Text(
                    text = if (limitMode == LimitMode.PER_APP) "PER-APP" else "SHARED",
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
                    val limit = perAppLimits[app] ?: app.defaultDailyLimit
                    val isEnabled = app in enabledApps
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
                            text = if (limitMode == LimitMode.PER_APP) "$count / $limit" else "$count",
                            style = ClayTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (isEnabled) ClayTheme.colors.ink else ClayTheme.colors.inkMuted
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 2. Bar Chart Section (7 Days vs 30 Days)
        ClayCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "REELS OBSERVED ($selectedRangeDays DAYS)",
                    style = ClayTheme.typography.dossierTag,
                    color = ClayTheme.colors.inkMuted
                )
                // Range Toggle Clay Chips
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ClayChip(
                        label = "7D",
                        selected = selectedRangeDays == 7,
                        onClick = { selectedRangeDays = 7 }
                    )
                    ClayChip(
                        label = "30D",
                        selected = selectedRangeDays == 30,
                        onClick = { selectedRangeDays = 30 }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Animated Bar Chart drawn with Canvas
            AnimatedBarChart(
                displayList = displayList,
                dailyLimit = dailyLimit,
                maxCount = maxCount
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 3. "When You Scroll" 24h x 7d Dot-Matrix Heatmap
        ClayCard {
            Text(
                text = "SCROLL ACTIVITY MATRIX (24H × 7D)",
                style = ClayTheme.typography.dossierTag,
                color = ClayTheme.colors.inkMuted
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Darker ink = heavier scroll volume. Pinpoints late-night habit zones.",
                style = ClayTheme.typography.cardSubtitle,
                color = ClayTheme.colors.inkMuted
            )
            Spacer(modifier = Modifier.height(12.dp))

            HourlyHeatmap(hourlyCounts = hourlyCounts)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 4. Three Deterministic Insight Cards
        DeterministicInsightsSection(
            history = history,
            hourlyCounts = hourlyCounts,
            sessions = sessions,
            dailyLimit = dailyLimit,
            underLimitStreak = underLimitStreak
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 5. Specimen Collection Summary Tile (Replaces SpecimenLogbookSection)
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clay(
                                elevation = 4.dp,
                                color = ClayTheme.colors.primary.copy(alpha = 0.16f),
                                cornerRadius = 14.dp,
                                isDark = ClayTheme.colors.isDark,
                                hairlineColor = ClayTheme.colors.hairline,
                                clayEdgeColor = ClayTheme.colors.clayEdge,
                                cardSecondaryColor = ClayTheme.colors.cardSecondary,
                                shadowColor = ClayTheme.colors.shadowColor
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        AchievementInkIcon(iconKey = "lab_veteran", tint = ClayTheme.colors.primary, size = 26.dp)
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "SPECIMEN COLLECTION",
                            style = ClayTheme.typography.dossierTag,
                            color = ClayTheme.colors.inkMuted
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Milestones ($unlockedCount / ${Achievement.entries.size})",
                            style = ClayTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = ClayTheme.colors.ink
                        )
                    }
                }

                ClaySecondaryButton(
                    onClick = { onNavigateCollection() }
                ) {
                    Text(
                        text = "VIEW ALL →",
                        style = ClayTheme.typography.badgeLabel,
                        color = ClayTheme.colors.ink
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 6. Data Export (CSV via Share Sheet)
        ClayCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "EXPORT ARCHIVE", style = ClayTheme.typography.dossierTag, color = ClayTheme.colors.inkMuted)
                    Text(text = "Export observation log (CSV)", style = ClayTheme.typography.titleMedium, color = ClayTheme.colors.ink)
                    Text(
                        text = "Clean CSV of daily counts and hourly buckets. Stays 100% on device.",
                        style = ClayTheme.typography.cardSubtitle,
                        color = ClayTheme.colors.inkMuted
                    )
                }
                ClaySecondaryButton(
                    onClick = {
                        exportArchiveCsv(context, history, hourlyCounts)
                    }
                ) {
                    Text(text = "EXPORT ↗", style = ClayTheme.typography.badgeLabel, color = ClayTheme.colors.ink)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
