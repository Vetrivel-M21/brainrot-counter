package com.brainrotcounter.app

import com.brainrotcounter.app.data.local.DailyCountEntity
import com.brainrotcounter.app.data.local.HourlyCountEntity
import com.brainrotcounter.app.domain.Achievement
import com.brainrotcounter.app.domain.SpecimenRank
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AchievementsAndRanksTest {

    @Test
    fun testSpecimenRanksProgression() {
        assertEquals(SpecimenRank.LAB_INTERN, SpecimenRank.fromStreak(0))
        assertEquals(SpecimenRank.LAB_INTERN, SpecimenRank.fromStreak(2))
        assertEquals(SpecimenRank.RESEARCH_ASSISTANT, SpecimenRank.fromStreak(3))
        assertEquals(SpecimenRank.RESEARCH_ASSISTANT, SpecimenRank.fromStreak(6))
        assertEquals(SpecimenRank.STAFF_SCIENTIST, SpecimenRank.fromStreak(7))
        assertEquals(SpecimenRank.STAFF_SCIENTIST, SpecimenRank.fromStreak(13))
        assertEquals(SpecimenRank.SENIOR_INVESTIGATOR, SpecimenRank.fromStreak(14))
        assertEquals(SpecimenRank.SENIOR_INVESTIGATOR, SpecimenRank.fromStreak(29))
        assertEquals(SpecimenRank.CHIEF_PATHOLOGIST, SpecimenRank.fromStreak(30))
        assertEquals(SpecimenRank.CHIEF_PATHOLOGIST, SpecimenRank.fromStreak(100))
    }

    @Test
    fun testDaysUnderLimitThisWeekCalculation() {
        val history = listOf(
            DailyCountEntity(date = "2026-11-25", count = 40),
            DailyCountEntity(date = "2026-11-24", count = 120), // over limit
            DailyCountEntity(date = "2026-11-23", count = 90),
            DailyCountEntity(date = "2026-11-22", count = 50),
            DailyCountEntity(date = "2026-11-21", count = 60)
        )
        val (underLimit, total) = SpecimenRank.calculateDaysUnderLimitThisWeek(history, dailyLimit = 100)
        assertEquals(4, underLimit)
        assertEquals(5, total)
    }

    @Test
    fun testAchievementEvaluationAllNine() {
        val history = (0 until 14).map { idx ->
            DailyCountEntity(
                date = "2026-11-${25 - idx}",
                count = if (idx == 10) 0 else 50
            )
        }

        val hourly = listOf(
            HourlyCountEntity(date = "2026-11-25", hour = 14, count = 20),
            HourlyCountEntity(date = "2026-11-24", hour = 15, count = 30),
            HourlyCountEntity(date = "2026-11-23", hour = 16, count = 20)
        )

        val unlocked = Achievement.evaluate(
            history = history,
            hourlyCounts = hourly,
            quizCompleted = true,
            documentarySwaps = 3,
            isOverlayHidden = true,
            zenModeStartTime = 1000L,
            dailyLimit = 100,
            currentTimeMs = 1000L + (25 * 3600 * 1000L) // 25 hours later
        )

        assertTrue("First Sample should be unlocked", unlocked[Achievement.FIRST_SAMPLE] == true)
        assertTrue("Clean Slate should be unlocked (day 10 has 0 reels)", unlocked[Achievement.CLEAN_SLATE] == true)
        assertTrue("Under Under should be unlocked", unlocked[Achievement.UNDER_UNDER] == true)
        assertTrue("Golden Week should be unlocked", unlocked[Achievement.GOLDEN_WEEK] == true)
        assertTrue("Night Owl Cured should be unlocked (no late reels on recent 3 days)", unlocked[Achievement.NIGHT_OWL_CURED] == true)
        assertTrue("Documentary Swap should be unlocked (3 swaps)", unlocked[Achievement.DOCUMENTARY_SWAP] == true)
        assertTrue("Self Aware should be unlocked", unlocked[Achievement.SELF_AWARE] == true)
        assertTrue("Lab Veteran should be unlocked (14 days)", unlocked[Achievement.LAB_VETERAN] == true)
        assertTrue("Zen Mode should be unlocked (25h hidden)", unlocked[Achievement.ZEN_MODE] == true)
    }

    @Test
    fun testLockedAchievementsForNewUser() {
        val emptyHistory = emptyList<DailyCountEntity>()
        val emptyHourly = emptyList<HourlyCountEntity>()

        val unlocked = Achievement.evaluate(
            history = emptyHistory,
            hourlyCounts = emptyHourly,
            quizCompleted = false,
            documentarySwaps = 0,
            isOverlayHidden = false,
            zenModeStartTime = 0L,
            dailyLimit = 100
        )

        assertFalse(unlocked[Achievement.FIRST_SAMPLE] == true)
        assertFalse(unlocked[Achievement.CLEAN_SLATE] == true)
        assertFalse(unlocked[Achievement.UNDER_UNDER] == true)
        assertFalse(unlocked[Achievement.GOLDEN_WEEK] == true)
        assertFalse(unlocked[Achievement.DOCUMENTARY_SWAP] == true)
        assertFalse(unlocked[Achievement.SELF_AWARE] == true)
        assertFalse(unlocked[Achievement.LAB_VETERAN] == true)
        assertFalse(unlocked[Achievement.ZEN_MODE] == true)
    }
}
