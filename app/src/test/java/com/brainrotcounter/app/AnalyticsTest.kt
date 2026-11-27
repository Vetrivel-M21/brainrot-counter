package com.brainrotcounter.app

import com.brainrotcounter.app.data.local.DailyCountEntity
import com.brainrotcounter.app.data.local.HourlyCountEntity
import com.brainrotcounter.app.data.local.SessionEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AnalyticsTest {

    @Test
    fun testUnderLimitStreakCalculation() {
        val history = listOf(
            DailyCountEntity(date = "2026-11-25", count = 40),
            DailyCountEntity(date = "2026-11-24", count = 80),
            DailyCountEntity(date = "2026-11-23", count = 100),
            DailyCountEntity(date = "2026-11-22", count = 140), // Over limit!
            DailyCountEntity(date = "2026-11-21", count = 30)
        )
        val limit = 100

        var streak = 0
        for (item in history) {
            if (item.count <= limit) {
                streak++
            } else {
                break
            }
        }

        assertEquals(3, streak)
    }

    @Test
    fun testPeakHourIdentification() {
        val hourly = listOf(
            HourlyCountEntity(date = "2026-11-25", hour = 9, count = 5),
            HourlyCountEntity(date = "2026-11-25", hour = 14, count = 12),
            HourlyCountEntity(date = "2026-11-25", hour = 23, count = 33) // Peak
        )

        val hourMap = mutableMapOf<Int, Int>()
        var total = 0
        for (item in hourly) {
            hourMap[item.hour] = (hourMap[item.hour] ?: 0) + item.count
            total += item.count
        }

        val peak = hourMap.maxByOrNull { it.value }
        assertEquals(23, peak?.key)
        assertEquals(33, peak?.value)
        assertEquals(50, total) // 5 + 12 + 33

        val pct = ((peak!!.value.toFloat() / total.toFloat()) * 100).toInt()
        assertEquals(66, pct)
    }

    @Test
    fun testLateNightRatio() {
        val hourly = listOf(
            HourlyCountEntity(date = "2026-11-25", hour = 2, count = 20),  // late night
            HourlyCountEntity(date = "2026-11-25", hour = 12, count = 10), // day
            HourlyCountEntity(date = "2026-11-25", hour = 23, count = 20)  // late night
        )

        var late = 0
        var total = 0
        for (item in hourly) {
            total += item.count
            if (item.hour >= 22 || item.hour <= 4) {
                late += item.count
            }
        }

        assertEquals(50, total)
        assertEquals(40, late)
        val pct = ((late.toFloat() / total.toFloat()) * 100).toInt()
        assertEquals(80, pct)
        assertTrue(pct > 25)
    }

    @Test
    fun testAverageSessionLengthCalculation() {
        val sessions = listOf(
            SessionEntity(startEpochMs = 1000L, endEpochMs = 61000L, reelCount = 10, method = "scroll"),    // 60s
            SessionEntity(startEpochMs = 100000L, endEpochMs = 220000L, reelCount = 20, method = "scroll") // 120s
        )

        val valid = sessions.filter { it.endEpochMs > it.startEpochMs }
        val avgDurationSec = valid.map { (it.endEpochMs - it.startEpochMs) / 1000L }.average()
        val avgReels = valid.map { it.reelCount }.average()

        assertEquals(90.0, avgDurationSec, 0.01)
        assertEquals(15.0, avgReels, 0.01)
    }
}
