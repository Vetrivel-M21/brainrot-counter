package com.brainrotcounter.app

import com.brainrotcounter.app.data.repository.DailyCountRepository
import com.brainrotcounter.app.domain.CountingMethod
import com.brainrotcounter.app.domain.DetectionConfig
import com.brainrotcounter.app.domain.ReelCounter
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ReelsSessionAndCountingBugTest {

    private lateinit var fakeClock: ReelCounterFakeClock
    private lateinit var fakeDao: ReelCounterFakeDao
    private lateinit var repository: DailyCountRepository
    private lateinit var testScope: TestScope
    private lateinit var counter: ReelCounter

    @Before
    fun setUp() {
        fakeClock = ReelCounterFakeClock(1_000_000L)
        fakeDao = ReelCounterFakeDao()
        repository = DailyCountRepository(dao = fakeDao, settingsStore = null)
        testScope = TestScope()
        counter = ReelCounter(repository = repository, clock = fakeClock, scope = testScope)
    }

    @Test
    fun `first swipe after entering Reels is counted with no warm-up skipped`() = runTest {
        counter.setInReelsState(true)
        fakeClock.advanceBy(100L)

        // First event is a forward swipe from 0 to 1
        val counted = counter.onScroll(fromIndex = 0, toIndex = 1)
        assertTrue("First forward swipe must be counted immediately", counted)
        assertEquals(1, counter.state.value.consecutiveSwipesInSession)
        assertEquals(1, counter.state.value.lastSettledIndex)
        assertTrue(counter.state.value.lastCountReason.startsWith("counted:index"))
    }

    @Test
    fun `initial view establishes baseline then first forward swipe counts`() = runTest {
        counter.setInReelsState(true)
        fakeClock.advanceBy(100L)

        // Initial view event on reel 0 (static, from=0, to=0)
        val baselineResult = counter.onScroll(fromIndex = 0, toIndex = 0)
        assertFalse("Initial static view must not increment count", baselineResult)
        assertEquals(0, counter.state.value.lastSettledIndex)
        assertTrue(counter.state.value.lastCountReason.startsWith("baseline set"))

        // User swipes forward to reel 1
        fakeClock.advanceBy(800L)
        val firstSwipeResult = counter.onScroll(fromIndex = 0, toIndex = 1)
        assertTrue("First swipe after baseline must count", firstSwipeResult)
        assertEquals(1, counter.state.value.lastSettledIndex)
        assertEquals(1, counter.state.value.consecutiveSwipesInSession)
    }

    @Test
    fun `leave and return with lower index - first forward swipe counts without being blocked by old maximum`() = runTest {
        // Session 1: User scrolls up to reel 15
        counter.setInReelsState(true)
        fakeClock.advanceBy(100L)
        counter.onScroll(fromIndex = 0, toIndex = 1)
        fakeClock.advanceBy(800L)
        counter.onScroll(fromIndex = 1, toIndex = 15) // fast-forward or viewed up to 15
        assertEquals(15, counter.state.value.highestIndexInSession)

        // User presses Home or leaves Instagram -> session ends
        counter.endSession("watchdog_left_instagram")
        assertFalse(counter.isInReels)
        assertEquals(-1, counter.state.value.highestIndexInSession)
        assertEquals(-1, counter.state.value.lastSettledIndex)

        // User reopens Instagram Reels: pager restarts at index 0!
        fakeClock.advanceBy(5_000L)
        counter.setInReelsState(true)

        // Baseline at 0
        counter.onScroll(fromIndex = 0, toIndex = 0)
        assertEquals(0, counter.state.value.lastSettledIndex)

        // Swipe forward from 0 to 1: MUST COUNT! (Under old buggy code this failed because 1 <= 15)
        fakeClock.advanceBy(800L)
        val counted = counter.onScroll(fromIndex = 0, toIndex = 1)
        assertTrue("Forward swipe in fresh session must count even when lower than previous session max", counted)
        assertEquals(1, counter.state.value.lastSettledIndex)
    }

    @Test
    fun `index drop to 0 then plus 1 counts (pager reset or scroll back)`() = runTest {
        counter.setInReelsState(true)
        fakeClock.advanceBy(100L)

        // Scroll to reel 5
        counter.onScroll(fromIndex = 0, toIndex = 1)
        fakeClock.advanceBy(800L)
        counter.onScroll(fromIndex = 1, toIndex = 5)
        assertEquals(5, counter.state.value.lastSettledIndex)

        // Index drops back to 2 (scroll back)
        fakeClock.advanceBy(800L)
        val dropResult = counter.onScroll(fromIndex = 5, toIndex = 2)
        assertFalse("Index drop must not increment count", dropResult)
        assertEquals(2, counter.state.value.lastSettledIndex)
        assertTrue(counter.state.value.lastCountReason.contains("baseline reset"))

        // Forward swipe from 2 to 3 MUST COUNT!
        fakeClock.advanceBy(800L)
        val forwardResult = counter.onScroll(fromIndex = 2, toIndex = 3)
        assertTrue("Forward swipe from lower baseline must count", forwardResult)
        assertEquals(3, counter.state.value.lastSettledIndex)
    }

    @Test
    fun `session reset clears highest index and baseline`() = runTest {
        counter.setInReelsState(true)
        fakeClock.advanceBy(100L)
        counter.onScroll(fromIndex = 0, toIndex = 8)
        assertEquals(8, counter.state.value.lastSettledIndex)
        assertEquals(8, counter.state.value.highestIndexInSession)

        counter.endSession("test_reset")
        assertFalse(counter.isInReels)
        assertEquals(-1, counter.state.value.highestIndexInSession)
        assertEquals(-1, counter.state.value.lastSettledIndex)
        assertEquals(-1, counter.state.value.baselineIndex)
        assertEquals(0, counter.state.value.consecutiveSwipesInSession)
    }

    @Test
    fun `watchdog consecutive miss evaluation`() {
        var consecutiveMisses = 0
        var sessionEnded = false

        fun evaluateActivePackage(pkg: String?) {
            if (pkg == null || pkg != DetectionConfig.INSTAGRAM_PACKAGE_NAME) {
                consecutiveMisses++
                if (consecutiveMisses >= 2) {
                    sessionEnded = true
                }
            } else {
                consecutiveMisses = 0
            }
        }

        // 1st miss (e.g. transient window transition null)
        evaluateActivePackage(null)
        assertEquals(1, consecutiveMisses)
        assertFalse("One transient miss must not end the session", sessionEnded)

        // Return to Instagram
        evaluateActivePackage(DetectionConfig.INSTAGRAM_PACKAGE_NAME)
        assertEquals("Valid Instagram package resets miss counter", 0, consecutiveMisses)
        assertFalse(sessionEnded)

        // 1st miss: user presses Home (launcher foreground)
        evaluateActivePackage("com.google.android.apps.nexuslauncher")
        assertEquals(1, consecutiveMisses)
        assertFalse(sessionEnded)

        // 2nd consecutive miss (after 1500ms): launcher still foreground
        evaluateActivePackage("com.google.android.apps.nexuslauncher")
        assertEquals(2, consecutiveMisses)
        assertTrue("Two consecutive misses must end session and hide overlay", sessionEnded)
    }

    @Test
    fun `screen off ends session and blocks future counting`() = runTest {
        counter.setInReelsState(true)
        fakeClock.advanceBy(100L)
        counter.onScroll(fromIndex = 0, toIndex = 1)

        // Screen turns off
        counter.setScreenState(false)
        counter.endSession("screen_off")
        assertFalse(counter.isInReels)

        // Attempt scroll while screen is off
        fakeClock.advanceBy(800L)
        val counted = counter.onScroll(fromIndex = 1, toIndex = 2)
        assertFalse("Must not count when screen is off or not in reels", counted)
    }

    @Test
    fun `time fallback never fires while scroll counting is active`() = runTest {
        counter.setInReelsState(true)

        // User swipes every 2 seconds for 40 seconds
        for (i in 1..20) {
            fakeClock.advanceBy(2_000L)
            counter.onScroll(fromIndex = i - 1, toIndex = i)
            val fallbackTriggered = counter.onHeartbeat()
            assertFalse("Time fallback must never trigger while active scrolling occurs", fallbackTriggered)
        }

        // Stop scrolling for 31 seconds
        fakeClock.advanceBy(31_000L)
        val fallbackFired = counter.onHeartbeat()
        assertTrue("Time fallback should fire after 30s inactivity", fallbackFired)
        assertEquals(CountingMethod.TIME_ESTIMATE, counter.state.value.activeMethod)
    }

    @Test
    fun `settled swipe method counts from the very first swipe when indices are empty`() = runTest {
        counter.setInReelsState(true)
        fakeClock.advanceBy(100L)

        // Indices empty (-1)
        val firstSettled = counter.onScroll(fromIndex = -1, toIndex = -1)
        assertTrue("First settled swipe must count immediately", firstSettled)
        assertEquals(CountingMethod.SETTLED_SWIPE, counter.state.value.activeMethod)

        // Debounce check
        fakeClock.advanceBy(300L)
        val tooFast = counter.onScroll(fromIndex = -1, toIndex = -1)
        assertFalse("Swipe within 700ms debounce must be ignored", tooFast)

        // Valid second settled swipe
        fakeClock.advanceBy(800L)
        val secondSettled = counter.onScroll(fromIndex = -1, toIndex = -1)
        assertTrue("Second settled swipe after 700ms must count", secondSettled)
    }
}
