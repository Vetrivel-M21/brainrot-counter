package com.brainrotcounter.app

import com.brainrotcounter.app.data.local.AchievementUnlockEntity
import com.brainrotcounter.app.data.local.HourlyCountEntity
import com.brainrotcounter.app.domain.Achievement
import com.brainrotcounter.app.domain.SpecimenRank
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class Phase2AchievementLogicTest {

    private val fakeToday = LocalDate.of(2026, 11, 25)

    @Test
    fun testNonConsecutiveDaysDoNotFormStreak() {
        // Active on Nov 24 and Nov 22. Nov 23 was untracked (gap).
        val activeDates = setOf("2026-11-24", "2026-11-22")
        val dailyCounts = mapOf(
            "2026-11-24" to 20,
            "2026-11-22" to 20
        )

        val streak = SpecimenRank.computeCalendarStreak(
            activeDates = activeDates,
            dailyCounts = dailyCounts,
            dailyLimit = 100,
            today = fakeToday
        )

        // Only Nov 24 counts. Gap at Nov 23 breaks the streak.
        assertEquals(1, streak)
    }

    @Test
    fun testTrackedDayWithMissingCountRowCountsAsZero() {
        // Active on Nov 24, Nov 23, Nov 22.
        // Nov 23 and Nov 22 have no daily_counts row (user opened app / service connected but watched 0 reels).
        val activeDates = setOf("2026-11-24", "2026-11-23", "2026-11-22")
        val dailyCounts = mapOf(
            "2026-11-24" to 30
            // Nov 23 and Nov 22 missing from dailyCounts
        )

        val streak = SpecimenRank.computeCalendarStreak(
            activeDates = activeDates,
            dailyCounts = dailyCounts,
            dailyLimit = 100,
            today = fakeToday
        )

        // Count defaults to 0 for tracked days with missing row, so 0 <= 100 -> streak continues!
        assertEquals(3, streak)
    }

    @Test
    fun testUntrackedDayBreaksStreak() {
        val activeDates = setOf("2026-11-24", "2026-11-22", "2026-11-21")
        val dailyCounts = mapOf(
            "2026-11-24" to 10,
            "2026-11-22" to 10,
            "2026-11-21" to 10
        )

        val streak = SpecimenRank.computeCalendarStreak(
            activeDates = activeDates,
            dailyCounts = dailyCounts,
            dailyLimit = 100,
            today = fakeToday
        )

        // Breaks at Nov 23
        assertEquals(1, streak)
    }

    @Test
    fun testTodayNeverCountsTowardStreakOrCleanSlate() {
        // Today is Nov 25. User has 0 reels today.
        // Yesterday (Nov 24) had 20 reels.
        val activeDates = setOf("2026-11-25", "2026-11-24")
        val dailyCounts = mapOf(
            "2026-11-25" to 0,
            "2026-11-24" to 20
        )

        val streak = SpecimenRank.computeCalendarStreak(
            activeDates = activeDates,
            dailyCounts = dailyCounts,
            dailyLimit = 100,
            today = fakeToday
        )

        // Today is not counted in streak. Only completed days (Nov 24) count.
        assertEquals(1, streak)

        val achievements = Achievement.evaluate(
            activeDates = activeDates,
            dailyCounts = dailyCounts,
            hourlyCounts = emptyList(),
            documentarySwaps = 0,
            isOverlayHidden = false,
            zenModeStartTime = 0L,
            dailyLimit = 100,
            isGoalSet = true,
            today = fakeToday
        )

        // Clean Slate requires a COMPLETED day with count == 0. Today with count == 0 must NOT unlock it!
        val cleanSlate = achievements[Achievement.CLEAN_SLATE]!!
        assertFalse("Clean Slate must not unlock from today's in-progress count", cleanSlate.unlocked)
        assertEquals(0, cleanSlate.current)
    }

    @Test
    fun testCleanSlateDoesNotUnlockOnDayOne() {
        // First launch on Nov 25. User tracked today, count is 0.
        val activeDates = setOf("2026-11-25")
        val dailyCounts = mapOf("2026-11-25" to 0)

        val achievementsDay1 = Achievement.evaluate(
            activeDates = activeDates,
            dailyCounts = dailyCounts,
            hourlyCounts = emptyList(),
            documentarySwaps = 0,
            isOverlayHidden = false,
            zenModeStartTime = 0L,
            dailyLimit = 100,
            isGoalSet = true,
            today = fakeToday
        )

        assertFalse("Clean Slate must not unlock on day one", achievementsDay1[Achievement.CLEAN_SLATE]!!.unlocked)

        // After midnight rollover to Nov 26: Nov 25 is now a completed day with count == 0!
        val tomorrow = fakeToday.plusDays(1)
        val activeDatesTomorrow = setOf("2026-11-25", "2026-11-26")
        val dailyCountsTomorrow = mapOf("2026-11-25" to 0, "2026-11-26" to 0)

        val achievementsDay2 = Achievement.evaluate(
            activeDates = activeDatesTomorrow,
            dailyCounts = dailyCountsTomorrow,
            hourlyCounts = emptyList(),
            documentarySwaps = 0,
            isOverlayHidden = false,
            zenModeStartTime = 0L,
            dailyLimit = 100,
            isGoalSet = true,
            today = tomorrow
        )

        assertTrue("Clean Slate unlocks once day one is completed with 0 reels", achievementsDay2[Achievement.CLEAN_SLATE]!!.unlocked)
        assertEquals(1, achievementsDay2[Achievement.CLEAN_SLATE]!!.current)
    }

    @Test
    fun testUnlocksPersistOnceUnlocked() {
        // An achievement stored in achievement_unlocks must never re-lock
        val existingUnlocks = mapOf(
            Achievement.UNDER_UNDER.id to AchievementUnlockEntity(
                id = Achievement.UNDER_UNDER.id,
                unlockedAt = 123456789L,
                seen = true
            )
        )

        // Even with 0 streak and no history, it stays unlocked!
        val progressMap = Achievement.evaluate(
            activeDates = emptySet(),
            dailyCounts = emptyMap(),
            hourlyCounts = emptyList(),
            documentarySwaps = 0,
            isOverlayHidden = false,
            zenModeStartTime = 0L,
            dailyLimit = 100,
            isGoalSet = false,
            existingUnlocks = existingUnlocks,
            today = fakeToday
        )

        val underUnder = progressMap[Achievement.UNDER_UNDER]!!
        assertTrue("Persisted achievement must stay unlocked", underUnder.unlocked)
        assertEquals(Achievement.UNDER_UNDER.target, underUnder.current)
        assertEquals(123456789L, underUnder.unlockedAt)
        assertTrue(underUnder.isSeen)
    }

    @Test
    fun testAllNineAchievementProgressValues() {
        // Streak of 2 days: Nov 24 (50), Nov 23 (50)
        val activeDates = (1..10).map { "2026-11-${25 - it}" }.toSet() // 10 active dates
        val dailyCounts = activeDates.associateWith { 50 }.toMutableMap().apply {
            put("2026-11-22", 150) // breaks streak at 2 days
        }
        val hourlyCounts = listOf(
            HourlyCountEntity(date = "2026-11-24", hour = 14, count = 20),
            HourlyCountEntity(date = "2026-11-23", hour = 15, count = 30),
            HourlyCountEntity(date = "2026-11-22", hour = 23, count = 10) // late night on Nov 22
        )

        val progress = Achievement.evaluate(
            activeDates = activeDates,
            dailyCounts = dailyCounts,
            hourlyCounts = hourlyCounts,
            documentarySwaps = 2,
            isOverlayHidden = true,
            zenModeStartTime = 1000L,
            dailyLimit = 100,
            isGoalSet = true,
            today = fakeToday,
            currentTimeMs = 1000L + (12 * 3600 * 1000L) // 12 hours
        )

        // 1. FIRST_SAMPLE: 1 / 1 (reels > 0)
        assertEquals("1 / 1", progress[Achievement.FIRST_SAMPLE]!!.progressDisplay)
        assertTrue(progress[Achievement.FIRST_SAMPLE]!!.unlocked)

        // 2. CLEAN_SLATE: 0 / 1 (all completed tracked days have count > 0)
        assertEquals("0 / 1", progress[Achievement.CLEAN_SLATE]!!.progressDisplay)
        assertFalse(progress[Achievement.CLEAN_SLATE]!!.unlocked)

        // 3. UNDER_UNDER: 2 / 3 days (streak is 2)
        assertEquals("2 / 3", progress[Achievement.UNDER_UNDER]!!.progressDisplay)
        assertFalse(progress[Achievement.UNDER_UNDER]!!.unlocked)

        // 4. GOLDEN_WEEK: 2 / 7 days (streak is 2)
        assertEquals("2 / 7", progress[Achievement.GOLDEN_WEEK]!!.progressDisplay)
        assertFalse(progress[Achievement.GOLDEN_WEEK]!!.unlocked)

        // 5. NIGHT_OWL_CURED: 2 / 3 days (Nov 24 and Nov 23 clean, Nov 22 had 23:00 reels)
        assertEquals("2 / 3", progress[Achievement.NIGHT_OWL_CURED]!!.progressDisplay)
        assertFalse(progress[Achievement.NIGHT_OWL_CURED]!!.unlocked)

        // 6. DOCUMENTARY_SWAP: 2 / 3
        assertEquals("2 / 3", progress[Achievement.DOCUMENTARY_SWAP]!!.progressDisplay)
        assertFalse(progress[Achievement.DOCUMENTARY_SWAP]!!.unlocked)

        // 7. GOAL_SETTER: 1 / 1
        assertEquals("1 / 1", progress[Achievement.GOAL_SETTER]!!.progressDisplay)
        assertTrue(progress[Achievement.GOAL_SETTER]!!.unlocked)

        // 8. LAB_VETERAN: 10 / 14
        assertEquals("10 / 14", progress[Achievement.LAB_VETERAN]!!.progressDisplay)
        assertFalse(progress[Achievement.LAB_VETERAN]!!.unlocked)

        // 9. ZEN_MODE: 12 / 24 hours
        assertEquals("12 / 24", progress[Achievement.ZEN_MODE]!!.progressDisplay)
        assertFalse(progress[Achievement.ZEN_MODE]!!.unlocked)
    }

    @Test
    fun testNightOwlCuredEvaluation() {
        // 3 consecutive completed tracked days with 0 reels between 22:00 and 04:59
        val activeDates = setOf("2026-11-24", "2026-11-23", "2026-11-22")
        val dailyCounts = mapOf("2026-11-24" to 20, "2026-11-23" to 20, "2026-11-22" to 20)

        // Reels only during daytime (14:00, 15:00, 16:00)
        val cleanHourly = listOf(
            HourlyCountEntity(date = "2026-11-24", hour = 14, count = 20),
            HourlyCountEntity(date = "2026-11-23", hour = 15, count = 20),
            HourlyCountEntity(date = "2026-11-22", hour = 16, count = 20)
        )

        val progressClean = Achievement.evaluate(
            activeDates = activeDates,
            dailyCounts = dailyCounts,
            hourlyCounts = cleanHourly,
            documentarySwaps = 0,
            isOverlayHidden = false,
            zenModeStartTime = 0L,
            dailyLimit = 100,
            today = fakeToday
        )
        val nightOwlClean = progressClean[Achievement.NIGHT_OWL_CURED]!!
        assertTrue("Night Owl Cured unlocks after 3 clean nights", nightOwlClean.unlocked)
        assertEquals("3 / 3", nightOwlClean.progressDisplay)

        // If Nov 23 had late-night reels at 23:00
        val dirtyHourly = listOf(
            HourlyCountEntity(date = "2026-11-24", hour = 14, count = 20),
            HourlyCountEntity(date = "2026-11-23", hour = 23, count = 5),
            HourlyCountEntity(date = "2026-11-22", hour = 16, count = 20)
        )
        val progressDirty = Achievement.evaluate(
            activeDates = activeDates,
            dailyCounts = dailyCounts,
            hourlyCounts = dirtyHourly,
            documentarySwaps = 0,
            isOverlayHidden = false,
            zenModeStartTime = 0L,
            dailyLimit = 100,
            today = fakeToday
        )
        val nightOwlDirty = progressDirty[Achievement.NIGHT_OWL_CURED]!!
        assertFalse("Night Owl Cured fails when late-night scrolling occurs", nightOwlDirty.unlocked)
        assertEquals(1, nightOwlDirty.current) // only Nov 24 was clean
    }

    @Test
    fun testMonthBoundaryAndLeapYearCalendarStreaks() {
        // Test date crossing from Nov 03 down to Oct 30 (crossing month boundary)
        val testToday = LocalDate.of(2026, 11, 3)
        val activeDates = setOf(
            "2026-11-02",
            "2026-11-01",
            "2026-10-31",
            "2026-10-30"
        )
        val dailyCounts = activeDates.associateWith { 10 }

        val streak = SpecimenRank.computeCalendarStreak(
            activeDates = activeDates,
            dailyCounts = dailyCounts,
            dailyLimit = 100,
            today = testToday
        )

        assertEquals(4, streak)

        // Test leap year: 2024 was leap year (Feb 29 exists)
        val leapToday = LocalDate.of(2024, 3, 2)
        val leapActive = setOf(
            "2024-03-01",
            "2024-02-29",
            "2024-02-28"
        )
        val leapCounts = leapActive.associateWith { 5 }

        val leapStreak = SpecimenRank.computeCalendarStreak(
            activeDates = leapActive,
            dailyCounts = leapCounts,
            dailyLimit = 100,
            today = leapToday
        )

        assertEquals(3, leapStreak)
    }
}
