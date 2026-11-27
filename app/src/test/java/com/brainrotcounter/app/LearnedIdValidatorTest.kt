package com.brainrotcounter.app

import com.brainrotcounter.app.domain.detection.LearnedIdValidator
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class LearnedIdValidatorTest {

    private lateinit var testScope: TestScope
    private lateinit var validator: LearnedIdValidator

    @Before
    fun setUp() {
        testScope = TestScope()
        validator = LearnedIdValidator(settingsStore = null, scope = testScope)
    }

    @Test
    fun `candidate requires 5 consecutive swipes across 3 sessions before promotion`() = testScope.runTest {
        val candidate = "com.instagram.android:id/new_clips_pager"

        // Session 1: 2 swipes
        validator.onCountedSwipeInReels(candidate, isFullScreen = true, sessionId = 1L)
        validator.onCountedSwipeInReels(candidate, isFullScreen = true, sessionId = 1L)
        assertFalse(validator.learnedIds.value.contains(candidate))

        // Session 2: 2 swipes (total 4 swipes, 2 sessions)
        validator.onCountedSwipeInReels(candidate, isFullScreen = true, sessionId = 2L)
        validator.onCountedSwipeInReels(candidate, isFullScreen = true, sessionId = 2L)
        assertFalse(validator.learnedIds.value.contains(candidate))

        // Session 3: 1 swipe (total 5 swipes, 3 sessions) -> Promotion triggers!
        validator.onCountedSwipeInReels(candidate, isFullScreen = true, sessionId = 3L)
        assertTrue("Candidate meeting all criteria should be promoted", validator.learnedIds.value.contains(candidate))
    }

    @Test
    fun `candidate fails promotion if not full screen`() = testScope.runTest {
        val candidate = "com.instagram.android:id/small_preview_pager"

        // 6 swipes across 4 sessions, but isFullScreen is false
        for (session in 1L..4L) {
            validator.onCountedSwipeInReels(candidate, isFullScreen = false, sessionId = session)
            validator.onCountedSwipeInReels(candidate, isFullScreen = false, sessionId = session)
        }

        assertFalse("Non-fullscreen node must never be promoted", validator.learnedIds.value.contains(candidate))
    }

    @Test
    fun `candidate is disqualified if seen on non-Reels screen`() = testScope.runTest {
        val candidate = "com.instagram.android:id/shared_recycler_view"

        // 4 swipes on Reels across 2 sessions
        validator.onCountedSwipeInReels(candidate, isFullScreen = true, sessionId = 1L)
        validator.onCountedSwipeInReels(candidate, isFullScreen = true, sessionId = 1L)
        validator.onCountedSwipeInReels(candidate, isFullScreen = true, sessionId = 2L)
        validator.onCountedSwipeInReels(candidate, isFullScreen = true, sessionId = 2L)

        // Same ID observed on Home Feed (non-Reels)
        validator.onNonReelsScreenInspected(listOf(candidate))

        // 5th swipe in Session 3: must NOT be promoted because it appeared on non-Reels screen
        validator.onCountedSwipeInReels(candidate, isFullScreen = true, sessionId = 3L)
        assertFalse("ID seen on non-Reels screen must be permanently disqualified", validator.learnedIds.value.contains(candidate))
    }

    @Test
    fun `already learned ID is demoted if seen on non-Reels screen`() = testScope.runTest {
        val candidate = "com.instagram.android:id/v4_clips_pager"

        // Promote candidate (5 swipes, 3 sessions)
        validator.onCountedSwipeInReels(candidate, isFullScreen = true, sessionId = 1L)
        validator.onCountedSwipeInReels(candidate, isFullScreen = true, sessionId = 1L)
        validator.onCountedSwipeInReels(candidate, isFullScreen = true, sessionId = 2L)
        validator.onCountedSwipeInReels(candidate, isFullScreen = true, sessionId = 2L)
        validator.onCountedSwipeInReels(candidate, isFullScreen = true, sessionId = 3L)
        assertTrue(validator.learnedIds.value.contains(candidate))

        // Later seen on Stories/Explore screen -> demoted immediately!
        validator.onNonReelsScreenInspected(listOf(candidate))
        assertFalse("Demoted ID must be removed from learned list", validator.learnedIds.value.contains(candidate))
    }

    @Test
    fun `learned IDs capped at 10 dropping oldest`() = testScope.runTest {
        // Promote 12 distinct IDs
        for (i in 1..12) {
            val id = "com.instagram.android:id/pager_$i"
            for (session in 1L..3L) {
                validator.onCountedSwipeInReels(id, isFullScreen = true, sessionId = session)
                validator.onCountedSwipeInReels(id, isFullScreen = true, sessionId = session)
            }
        }

        val learned = validator.learnedIds.value
        assertEquals("Learned list must be capped at 10", 10, learned.size)
        assertFalse("Oldest ID (pager_1) should have been dropped", learned.contains("com.instagram.android:id/pager_1"))
        assertFalse("Oldest ID (pager_2) should have been dropped", learned.contains("com.instagram.android:id/pager_2"))
        assertTrue("Latest ID (pager_12) must be present", learned.contains("com.instagram.android:id/pager_12"))
    }

    @Test
    fun `clearAll removes all learned IDs and candidates`() = testScope.runTest {
        val id = "com.instagram.android:id/pager_test"
        for (session in 1L..3L) {
            validator.onCountedSwipeInReels(id, isFullScreen = true, sessionId = session)
            validator.onCountedSwipeInReels(id, isFullScreen = true, sessionId = session)
        }
        assertTrue(validator.learnedIds.value.contains(id))

        validator.clearAllLearnedIds()
        assertTrue("Learned set must be empty after clear", validator.learnedIds.value.isEmpty())
    }
}

