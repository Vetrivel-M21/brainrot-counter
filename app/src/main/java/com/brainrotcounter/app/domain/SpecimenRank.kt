package com.brainrotcounter.app.domain

import com.brainrotcounter.app.data.local.DailyCountEntity
import com.brainrotcounter.app.util.DateUtils
import java.time.LocalDate

/**
 * Specimen rank based on streaks of days under the chosen reel limit.
 * Purely for entertainment and motivation in the Brain Lab Report aesthetic.
 */
enum class SpecimenRank(
    val title: String,
    val minDaysUnderLimit: Int,
    val maxDaysUnderLimit: Int,
    val rankCode: String,
    val description: String
) {
    LAB_INTERN(
        title = "Lab Intern",
        minDaysUnderLimit = 0,
        maxDaysUnderLimit = 2,
        rankCode = "RANK-LVL-1",
        description = "Initial observation baseline. Establishing screen boundaries."
    ),
    RESEARCH_ASSISTANT(
        title = "Research Assistant",
        minDaysUnderLimit = 3,
        maxDaysUnderLimit = 6,
        rankCode = "RANK-LVL-2",
        description = "Demonstrated baseline discipline. Consistent control over scrolling sessions."
    ),
    STAFF_SCIENTIST(
        title = "Staff Scientist",
        minDaysUnderLimit = 7,
        maxDaysUnderLimit = 13,
        rankCode = "RANK-LVL-3",
        description = "One full week within laboratory ceilings. Strong cognitive protection."
    ),
    SENIOR_INVESTIGATOR(
        title = "Senior Investigator",
        minDaysUnderLimit = 14,
        maxDaysUnderLimit = 29,
        rankCode = "RANK-LVL-4",
        description = "Fortnight of intentional screen habits. Consistent mindful boundaries."
    ),
    CHIEF_PATHOLOGIST(
        title = "Chief Pathologist",
        minDaysUnderLimit = 30,
        maxDaysUnderLimit = Int.MAX_VALUE,
        rankCode = "RANK-LVL-5",
        description = "Master specimen log. Exceptional digital autonomy and focus."
    );

    companion object {
        fun fromStreak(daysUnderLimit: Int): SpecimenRank {
            return when {
                daysUnderLimit >= 30 -> CHIEF_PATHOLOGIST
                daysUnderLimit >= 14 -> SENIOR_INVESTIGATOR
                daysUnderLimit >= 7 -> STAFF_SCIENTIST
                daysUnderLimit >= 3 -> RESEARCH_ASSISTANT
                else -> LAB_INTERN
            }
        }

        /**
         * Calculates consecutive completed days under dailyLimit by calendar DATE.
         * - Evaluated over completed days only (date < today).
         * - A day must be present in activeDates to be counted. A missing active day breaks the streak.
         * - For any active day without a daily_counts entry, count defaults to 0.
         */
        fun computeCalendarStreak(
            activeDates: Set<String>,
            dailyCounts: Map<String, Int>,
            dailyLimit: Int,
            today: LocalDate = LocalDate.now()
        ): Int {
            var streak = 0
            var d = today.minusDays(1)
            while (true) {
                val dateStr = d.format(DateUtils.dateFormatter)
                if (!activeDates.contains(dateStr)) {
                    break // Missing tracking day breaks streak
                }
                val count = dailyCounts[dateStr] ?: 0 // Tracked with no reels = 0
                if (count <= dailyLimit) {
                    streak++
                    d = d.minusDays(1)
                } else {
                    break // Over limit breaks streak
                }
            }
            return streak
        }

        fun calculateDaysUnderLimitThisWeek(history: List<DailyCountEntity>, dailyLimit: Int): Pair<Int, Int> {
            val weekEntries = history.take(7)
            val underLimitCount = weekEntries.count { it.count <= dailyLimit }
            return Pair(underLimitCount, weekEntries.size.coerceAtLeast(1))
        }
    }
}
