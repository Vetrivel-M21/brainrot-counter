package com.brainrotcounter.app

import com.brainrotcounter.app.data.local.DailyCountDao
import com.brainrotcounter.app.data.local.DailyCountEntity
import com.brainrotcounter.app.data.repository.DailyCountRepository
import com.brainrotcounter.app.domain.CountingMethod
import com.brainrotcounter.app.domain.DetectionMode
import com.brainrotcounter.app.domain.ReelCounter
import com.brainrotcounter.app.domain.detection.Clock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ReelCounterFakeClock(var currentTime: Long = 1_000_000L) : Clock {
    override fun currentTimeMillis(): Long = currentTime
    fun advanceBy(millis: Long) {
        currentTime += millis
    }
}

class ReelCounterFakeDao : DailyCountDao {
    private val store = mutableMapOf<String, DailyCountEntity>()

    override fun getDailyCount(date: String): Flow<DailyCountEntity?> = flowOf(store[date])

    override suspend fun getDailyCountDirect(date: String): DailyCountEntity? = store[date]

    override fun getRecentCounts(limit: Int): Flow<List<DailyCountEntity>> =
        flowOf(store.values.toList())

    override suspend fun getRecentCountsDirect(limit: Int): List<DailyCountEntity> =
        store.values.toList()

    override suspend fun upsert(entity: DailyCountEntity) {
        store[entity.date] = entity
    }

    override suspend fun incrementCount(date: String, peakState: String): Int {
        val cur = store[date]?.count ?: 0
        store[date] = DailyCountEntity(date = date, count = cur + 1, peakState = peakState)
        return cur + 1
    }

    override suspend fun addTime(date: String, seconds: Long) {
        val cur = store[date]
        if (cur != null) {
            store[date] = cur.copy(timeInReelsSec = cur.timeInReelsSec + seconds)
        }
    }

    override suspend fun clearAll() {
        store.clear()
    }
}

class ReelCounterTest {

    private lateinit var fakeClock: ReelCounterFakeClock
    private lateinit var fakeDao: ReelCounterFakeDao
    private lateinit var repository: DailyCountRepository
    private lateinit var testScope: TestScope
    private lateinit var counter: ReelCounter

    @Before
    fun setUp() {
        fakeClock = ReelCounterFakeClock(currentTime = 100_000L)
        fakeDao = ReelCounterFakeDao()
        repository = DailyCountRepository(dao = fakeDao, settingsStore = null)
        testScope = TestScope()
        counter = ReelCounter(repository = repository, clock = fakeClock, scope = testScope)
    }

    @Test
    fun `scroll while NOT in Reels is ignored`() = testScope.runTest {
        counter.setInReelsState(false)
        val counted = counter.onScroll(fromIndex = 0, toIndex = 1)
        assertFalse(counted)
    }

    @Test
    fun `primary index method counts distinct reels and increments`() = testScope.runTest {
        counter.setInReelsState(true)

        // Swipe 1: 0 -> 1 (counted)
        assertTrue(counter.onScroll(fromIndex = 0, toIndex = 1))
        assertEquals(CountingMethod.SCROLL_INDEX, counter.activeMethod)
        assertEquals(1, counter.state.value.highestIndexInSession)

        // Swipe 2: 1 -> 2 after 800ms (counted)
        fakeClock.advanceBy(800L)
        assertTrue(counter.onScroll(fromIndex = 1, toIndex = 2))
        assertEquals(2, counter.state.value.highestIndexInSession)
    }

    @Test
    fun `scroll-backs to lower index are ignored`() = testScope.runTest {
        counter.setInReelsState(true)

        // Swiped to index 1 and 2
        assertTrue(counter.onScroll(fromIndex = 0, toIndex = 1))
        fakeClock.advanceBy(800L)
        assertTrue(counter.onScroll(fromIndex = 1, toIndex = 2))
        assertEquals(2, counter.state.value.highestIndexInSession)

        // Scroll BACK to index 1: must NOT count, sets baseline to 1
        fakeClock.advanceBy(800L)
        val backCounted = counter.onScroll(fromIndex = 2, toIndex = 1)
        assertFalse("Scrollback to index 1 must NOT count", backCounted)
        assertEquals(1, counter.state.value.lastSettledIndex)

        // Scroll BACK to index 0: must NOT count, sets baseline to 0
        fakeClock.advanceBy(800L)
        val backToZero = counter.onScroll(fromIndex = 1, toIndex = 0)
        assertFalse("Scrollback to index 0 must NOT count", backToZero)
        assertEquals(0, counter.state.value.lastSettledIndex)

        // Moving forward from 0 to 1 counts forward from new baseline
        fakeClock.advanceBy(800L)
        val forwardFromZero = counter.onScroll(fromIndex = 0, toIndex = 1)
        assertTrue("Forward from lower baseline must count", forwardFromZero)
        assertEquals(1, counter.state.value.lastSettledIndex)
    }

    @Test
    fun `rapid sub-events during a single swipe are counted only once`() = testScope.runTest {
        counter.setInReelsState(true)

        // Initial scroll event
        assertTrue(counter.onScroll(fromIndex = 0, toIndex = 1))

        // 10 rapid events firing during the same swipe at 20ms intervals
        for (i in 1..10) {
            fakeClock.advanceBy(20L)
            val subEventCounted = counter.onScroll(fromIndex = 0, toIndex = 1)
            assertFalse("Sub-events during swipe must not double count", subEventCounted)
        }
    }

    @Test
    fun `secondary method counts settled swipe when indices are empty`() = testScope.runTest {
        counter.setInReelsState(true)

        // First swipe without indices (-1)
        val counted1 = counter.onScroll(fromIndex = -1, toIndex = -1)
        assertTrue(counted1)
        assertEquals(CountingMethod.SETTLED_SWIPE, counter.activeMethod)

        // Rapid events during same swipe: ignored
        fakeClock.advanceBy(100L)
        assertFalse(counter.onScroll(fromIndex = -1, toIndex = -1))

        // Next swipe after debounce: counted
        fakeClock.advanceBy(800L)
        assertTrue(counter.onScroll(fromIndex = -1, toIndex = -1))
    }

    @Test
    fun `session reset after 10 seconds allows counting from index 0 again`() = testScope.runTest {
        counter.setInReelsState(true)

        // User views reels 0 -> 1 -> 2
        assertTrue(counter.onScroll(fromIndex = 0, toIndex = 1))
        fakeClock.advanceBy(800L)
        assertTrue(counter.onScroll(fromIndex = 1, toIndex = 2))
        assertEquals(2, counter.state.value.highestIndexInSession)

        // User leaves Reels for 5 seconds (< 10 seconds timeout)
        counter.setInReelsState(false)
        fakeClock.advanceBy(5_000L)
        counter.setInReelsState(true)

        // Session was preserved: scroll to index 1 is still rejected
        fakeClock.advanceBy(800L)
        assertFalse("Session preserved under 10s: scroll-back rejected", counter.onScroll(fromIndex = 2, toIndex = 1))

        // User leaves Reels for 15 seconds (> 10 seconds timeout)
        counter.setInReelsState(false)
        fakeClock.advanceBy(15_000L)
        counter.setInReelsState(true)

        // New session started: highest index reset to -1, so index 0 -> 1 counts again!
        assertEquals(-1, counter.state.value.highestIndexInSession)
        fakeClock.advanceBy(800L)
        val newSessionCounted = counter.onScroll(fromIndex = 0, toIndex = 1)
        assertTrue("New session after 10s allows counting from 0 again", newSessionCounted)
        assertEquals(1, counter.state.value.highestIndexInSession)
    }

    @Test
    fun `time fallback activates after 30s inactivity and cancels on physical swipe`() = testScope.runTest {
        counter.setInReelsState(true)
        counter.detectionMode = DetectionMode.AUTO

        // Initial scroll
        assertTrue(counter.onScroll(fromIndex = 0, toIndex = 1))
        assertFalse(counter.isFallbackActive)

        // Advance 25 seconds (less than 30s): no fallback count
        fakeClock.advanceBy(25_000L)
        assertFalse(counter.onHeartbeat())
        assertFalse(counter.isFallbackActive)

        // Advance 6 more seconds (total 31s): fallback activates (+1 per 20s)
        fakeClock.advanceBy(6_000L)
        assertTrue(counter.onHeartbeat())
        assertTrue(counter.isFallbackActive)
        assertEquals(CountingMethod.TIME_ESTIMATE, counter.activeMethod)

        // Physical swipe arrives: disengages time fallback immediately
        fakeClock.advanceBy(800L)
        val physicalSwipe = counter.onScroll(fromIndex = 1, toIndex = 2)
        assertTrue(physicalSwipe)
        assertFalse("Physical swipe must disengage fallback", counter.isFallbackActive)
        assertEquals(CountingMethod.SCROLL_INDEX, counter.activeMethod)
    }

    @Test
    fun `screen off or app background stops all counting`() = testScope.runTest {
        counter.setInReelsState(true)

        // Screen turned off
        counter.setScreenState(false)
        assertFalse("Must not count when screen is off", counter.onScroll(fromIndex = 0, toIndex = 1))
        fakeClock.advanceBy(35_000L)
        assertFalse("Must not fallback count when screen is off", counter.onHeartbeat())

        // Screen turned on, but app in background
        counter.setScreenState(true)
        counter.setAppForegroundState(false)
        assertFalse("Must not count when app is in background", counter.onScroll(fromIndex = 0, toIndex = 1))
        assertFalse("Must not fallback count when app is in background", counter.onHeartbeat())

        // Both active: counts normally
        counter.setAppForegroundState(true)
        assertTrue("Counts when foreground and screen on", counter.onScroll(fromIndex = 0, toIndex = 1))
    }
}
