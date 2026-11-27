package com.brainrotcounter.app

import com.brainrotcounter.app.data.local.DailyCountEntity
import com.brainrotcounter.app.data.repository.DailyCountRepository
import com.brainrotcounter.app.util.DateUtils
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import java.time.LocalDate

class DateRolloverTest {

    @Test
    fun `DateUtils format pattern matches standard yyyy-MM-dd`() {
        val testDate = LocalDate.of(2026, 11, 24)
        val formatted = DateUtils.formatDate(testDate)
        assertEquals("2026-11-24", formatted)

        val leapYearDate = LocalDate.of(2024, 2, 29)
        assertEquals("2024-02-29", DateUtils.formatDate(leapYearDate))
    }

    @Test
    fun `database isolates records by date across midnight rollover`() = runTest {
        val fakeDao = ReelCounterFakeDao()
        val repo = DailyCountRepository(dao = fakeDao)

        // Day 1
        fakeDao.upsert(DailyCountEntity(date = "2026-11-23", count = 42, peakState = "FRESH"))

        // Day 2 (rollover)
        fakeDao.upsert(DailyCountEntity(date = "2026-11-24", count = 0, peakState = "FRESH"))

        val day1 = fakeDao.getDailyCountDirect("2026-11-23")
        val day2 = fakeDao.getDailyCountDirect("2026-11-24")

        assertNotNull(day1)
        assertNotNull(day2)
        assertEquals(42, day1?.count)
        assertEquals(0, day2?.count)
        assertNotEquals(day1?.date, day2?.date)
    }
}

