package com.brainrotcounter.app.domain

import com.brainrotcounter.app.data.local.AchievementUnlockEntity
import com.brainrotcounter.app.data.local.DailyCountEntity
import com.brainrotcounter.app.data.local.HourlyCountEntity
import com.brainrotcounter.app.util.DateUtils
import java.time.LocalDate

/**
 * Progress model for specimen logbook achievements.
 * Exposes current and target progress (e.g. "2 / 3 days") for UI stamps.
 */
data class AchievementProgress(
    val unlocked: Boolean,
    val current: Int,
    val target: Int,
    val unlockedAt: Long? = null,
    val isSeen: Boolean = false
) {
    val progressFraction: Float
        get() = if (target <= 0) 1f else (current.toFloat() / target.toFloat()).coerceIn(0f, 1f)

    val progressDisplay: String
        get() = "$current / $target"
}

/**
 * Specimen logbook achievements.
 * Local, quiet, no social, no popups or push notifications.
 * Once unlocked, an achievement is persisted in Room and never re-locks.
 */
enum class Achievement(
    val id: String,
    val title: String,
    val stampCode: String,
    val requirement: String,
    val description: String,
    val iconKey: String,
    val target: Int
) {
    FIRST_SAMPLE(
        id = "first_sample",
        title = "First Sample",
        stampCode = "STAMP-01",
        requirement = "Count your first reel in the lab.",
        description = "Observation initialized. Your first specimen logged.",
        iconKey = "first_sample",
        target = 1
    ),
    CLEAN_SLATE(
        id = "clean_slate",
        title = "Clean Slate",
        stampCode = "STAMP-02",
        requirement = "Log 1 full completed day with 0 reels.",
        description = "A full completed day without watching short videos.",
        iconKey = "clean_slate",
        target = 1
    ),
    UNDER_UNDER(
        id = "under_under",
        title = "Under Under",
        stampCode = "STAMP-03",
        requirement = "3 consecutive days under your reel limit.",
        description = "Consistent moderation maintained across three straight days.",
        iconKey = "under_under",
        target = 3
    ),
    GOLDEN_WEEK(
        id = "golden_week",
        title = "Golden Week",
        stampCode = "STAMP-04",
        requirement = "7 consecutive days under your reel limit.",
        description = "One entire week below your daily limit.",
        iconKey = "golden_week",
        target = 7
    ),
    NIGHT_OWL_CURED(
        id = "night_owl_cured",
        title = "Night Owl Cured",
        stampCode = "STAMP-05",
        requirement = "3 consecutive days with no reels after 10 PM.",
        description = "No late-night scrolling recorded for three straight nights.",
        iconKey = "night_owl_cured",
        target = 3
    ),
    DOCUMENTARY_SWAP(
        id = "documentary_swap",
        title = "Documentary Swap",
        stampCode = "STAMP-06",
        requirement = "Choose a Watch Instead antidote 3 times.",
        description = "Swapped short feeds for thoughtful long-form videos or movement.",
        iconKey = "documentary_swap",
        target = 3
    ),
    GOAL_SETTER(
        id = "goal_setter",
        title = "Goal Setter",
        stampCode = "STAMP-07",
        requirement = "Set your daily limit",
        description = "Calibrated your daily scrolling target with the rotary dial.",
        iconKey = "goal_setter",
        target = 1
    ),
    LAB_VETERAN(
        id = "lab_veteran",
        title = "Lab Veteran",
        stampCode = "STAMP-08",
        requirement = "Accumulate 14 days of logged observation.",
        description = "Two weeks of laboratory monitoring data archived.",
        iconKey = "lab_veteran",
        target = 14
    ),
    ZEN_MODE(
        id = "zen_mode",
        title = "Zen Mode",
        stampCode = "STAMP-09",
        requirement = "Keep 'Hide floating counter' enabled for 24 hours.",
        description = "Tracked mindfully in the background without floating visual cues.",
        iconKey = "zen_mode",
        target = 24
    );

    companion object {
        // Alias for backwards compatibility with any legacy references
        val SELF_AWARE: Achievement get() = GOAL_SETTER

        /**
         * Calendar-aware evaluation returning numeric [AchievementProgress] for every achievement.
         * Once unlocked in [existingUnlocks], an achievement never re-locks.
         */
        fun evaluate(
            activeDates: Set<String>,
            dailyCounts: Map<String, Int>,
            hourlyCounts: List<HourlyCountEntity>,
            documentarySwaps: Int,
            isOverlayHidden: Boolean,
            zenModeStartTime: Long,
            dailyLimit: Int,
            isGoalSet: Boolean = true,
            existingUnlocks: Map<String, AchievementUnlockEntity> = emptyMap(),
            today: LocalDate = LocalDate.now(),
            currentTimeMs: Long = System.currentTimeMillis()
        ): Map<Achievement, AchievementProgress> {
            val results = mutableMapOf<Achievement, AchievementProgress>()
            val todayStr = today.format(DateUtils.dateFormatter)

            // Calendar streak computed over completed days (date < today)
            val calendarStreak = SpecimenRank.computeCalendarStreak(
                activeDates = activeDates,
                dailyCounts = dailyCounts,
                dailyLimit = dailyLimit,
                today = today
            )

            for (ach in entries) {
                // 1. If already persisted as unlocked, NEVER re-lock
                val existing = existingUnlocks[ach.id]
                if (existing != null) {
                    results[ach] = AchievementProgress(
                        unlocked = true,
                        current = ach.target,
                        target = ach.target,
                        unlockedAt = existing.unlockedAt,
                        isSeen = existing.seen
                    )
                    continue
                }

                // 2. Evaluate dynamically based on rules
                val (isUnlocked, currentVal) = when (ach) {
                    FIRST_SAMPLE -> {
                        val totalReels = dailyCounts.values.sum()
                        val unlocked = totalReels > 0
                        unlocked to if (unlocked) 1 else 0
                    }
                    CLEAN_SLATE -> {
                        // A COMPLETED, tracked day with count == 0. Never today.
                        val cleanCompletedDay = activeDates.any { dateStr ->
                            val isCompletedDay = try {
                                LocalDate.parse(dateStr, DateUtils.dateFormatter).isBefore(today)
                            } catch (_: Exception) {
                                dateStr < todayStr
                            }
                            isCompletedDay && (dailyCounts[dateStr] ?: 0) == 0
                        }
                        cleanCompletedDay to if (cleanCompletedDay) 1 else 0
                    }
                    UNDER_UNDER -> {
                        (calendarStreak >= 3) to calendarStreak.coerceAtMost(3)
                    }
                    GOLDEN_WEEK -> {
                        (calendarStreak >= 7) to calendarStreak.coerceAtMost(7)
                    }
                    NIGHT_OWL_CURED -> {
                        // 3 consecutive completed tracked days with no counted reels from 22:00 to 04:59
                        val lateNightDates = hourlyCounts
                            .filter { (it.hour in 22..23 || it.hour in 0..4) && it.count > 0 }
                            .map { it.date }
                            .toSet()

                        var consecutiveCleanNights = 0
                        var d = today.minusDays(1)
                        while (true) {
                            val dateStr = d.format(DateUtils.dateFormatter)
                            if (!activeDates.contains(dateStr)) break // Gap day breaks streak
                            if (!lateNightDates.contains(dateStr)) {
                                consecutiveCleanNights++
                                d = d.minusDays(1)
                            } else {
                                break // Had late-night reels on this completed day
                            }
                        }
                        (consecutiveCleanNights >= 3) to consecutiveCleanNights.coerceAtMost(3)
                    }
                    DOCUMENTARY_SWAP -> {
                        (documentarySwaps >= 3) to documentarySwaps.coerceAtMost(3)
                    }
                    GOAL_SETTER -> {
                        isGoalSet to if (isGoalSet) 1 else 0
                    }
                    LAB_VETERAN -> {
                        val distinctTracked = activeDates.size
                        (distinctTracked >= 14) to distinctTracked.coerceAtMost(14)
                    }
                    ZEN_MODE -> {
                        val zenHours = if (isOverlayHidden && zenModeStartTime > 0L) {
                            ((currentTimeMs - zenModeStartTime) / (3600 * 1000L)).toInt()
                        } else 0
                        (isOverlayHidden && zenHours >= 24) to zenHours.coerceAtMost(24)
                    }
                }

                results[ach] = AchievementProgress(
                    unlocked = isUnlocked,
                    current = currentVal,
                    target = ach.target,
                    unlockedAt = if (isUnlocked) currentTimeMs else null,
                    isSeen = false
                )
            }

            return results
        }

        /**
         * Convenience overload for legacy call sites providing history entities.
         */
        fun evaluate(
            history: List<DailyCountEntity>,
            hourlyCounts: List<HourlyCountEntity>,
            quizCompleted: Boolean,
            documentarySwaps: Int,
            isOverlayHidden: Boolean,
            zenModeStartTime: Long,
            dailyLimit: Int,
            today: LocalDate = if (history.isNotEmpty()) {
                try {
                    val maxDate = history.maxOf { LocalDate.parse(it.date, DateUtils.dateFormatter) }
                    val now = LocalDate.now()
                    if (maxDate.isBefore(now)) maxDate.plusDays(1) else now
                } catch (_: Exception) {
                    LocalDate.now()
                }
            } else LocalDate.now(),
            currentTimeMs: Long = System.currentTimeMillis()
        ): Map<Achievement, Boolean> {
            val activeDates = history.map { it.date }.toSet()
            val dailyCounts = history.associate { it.date to it.count }
            val progressMap = evaluate(
                activeDates = activeDates,
                dailyCounts = dailyCounts,
                hourlyCounts = hourlyCounts,
                documentarySwaps = documentarySwaps,
                isOverlayHidden = isOverlayHidden,
                zenModeStartTime = zenModeStartTime,
                dailyLimit = dailyLimit,
                isGoalSet = quizCompleted,
                today = today,
                currentTimeMs = currentTimeMs
            )
            return progressMap.mapValues { it.value.unlocked }
        }
    }
}
