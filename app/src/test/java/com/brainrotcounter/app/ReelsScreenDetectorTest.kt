package com.brainrotcounter.app

import com.brainrotcounter.app.domain.detection.Clock
import com.brainrotcounter.app.domain.detection.DetectionConfidence
import com.brainrotcounter.app.domain.detection.FakeAccessibleNode
import com.brainrotcounter.app.domain.detection.NodeBounds
import com.brainrotcounter.app.domain.detection.ReelsScreenDetector
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ReelsScreenDetectorTest {

    private class FakeClock(var currentTime: Long = 10_000L) : Clock {
        override fun currentTimeMillis(): Long = currentTime
        fun advanceBy(ms: Long) { currentTime += ms }
    }

    private lateinit var clock: FakeClock
    private val knownIds = listOf("clips_viewer_view_pager", "clips_viewer")
    private var learnedIds: Set<String> = emptySet()
    private lateinit var detector: ReelsScreenDetector

    @Before
    fun setUp() {
        clock = FakeClock()
        learnedIds = emptySet()
        detector = ReelsScreenDetector(
            knownIds = knownIds,
            learnedIdsSupplier = { learnedIds },
            clock = clock,
            screenWidthSupplier = { 1080 },
            screenHeightSupplier = { 2400 }
        )
    }

    @Test
    fun testLayer1KnownIdMatchHighConfidence() {
        // Node has known ID clips_viewer_view_pager, visible, covers full screen
        val reelsNode = FakeAccessibleNode(
            className = "androidx.viewpager2.widget.ViewPager2",
            viewIdResourceName = "com.instagram.android:id/clips_viewer_view_pager",
            isVisibleToUser = true,
            isScrollable = true,
            boundsInScreen = NodeBounds(0, 0, 1080, 2400)
        )

        val root = FakeAccessibleNode(
            className = "android.widget.FrameLayout",
            viewIdResourceName = "android:id/content",
            isVisibleToUser = true,
            isScrollable = false,
            boundsInScreen = NodeBounds(0, 0, 1080, 2400),
            children = listOf(reelsNode)
        )

        val result = detector.detectScreen { root }

        assertTrue("Should detect inReels", result.inReels)
        assertEquals(1, result.layer)
        assertEquals(DetectionConfidence.HIGH, result.confidence)
        assertEquals("com.instagram.android:id/clips_viewer_view_pager", result.matchedId)
    }

    @Test
    fun testLayer2StructuralMatchWhenIdIsUnknown() {
        // Unknown ID (e.g. after Instagram obfuscation update), but full screen scrollable ViewPager2
        val unknownPagerNode = FakeAccessibleNode(
            className = "androidx.viewpager2.widget.ViewPager2",
            viewIdResourceName = "com.instagram.android:id/obfuscated_v342_pager",
            isVisibleToUser = true,
            isScrollable = true,
            boundsInScreen = NodeBounds(0, 0, 1080, 2400)
        )

        val root = FakeAccessibleNode(
            className = "android.widget.FrameLayout",
            isVisibleToUser = true,
            isScrollable = false,
            boundsInScreen = NodeBounds(0, 0, 1080, 2400),
            children = listOf(unknownPagerNode)
        )

        val result = detector.detectScreen { root }

        assertTrue("Should detect inReels via structural layer", result.inReels)
        assertEquals(2, result.layer)
        assertEquals(DetectionConfidence.MEDIUM, result.confidence)
        assertEquals("com.instagram.android:id/obfuscated_v342_pager", result.matchedId)
    }

    @Test
    fun testHomeFeedExclusionMustNotMatch() {
        // Home feed has feed_recycler_view - must trigger exclusion and NOT be detected as Reels
        val homeFeedNode = FakeAccessibleNode(
            className = "androidx.recyclerview.widget.RecyclerView",
            viewIdResourceName = "com.instagram.android:id/feed_recycler_view",
            isVisibleToUser = true,
            isScrollable = true,
            boundsInScreen = NodeBounds(0, 100, 1080, 2400)
        )

        val root = FakeAccessibleNode(
            className = "android.widget.FrameLayout",
            isVisibleToUser = true,
            boundsInScreen = NodeBounds(0, 0, 1080, 2400),
            children = listOf(homeFeedNode)
        )

        val result = detector.detectScreen { root }

        assertFalse("Home feed must NOT match as Reels", result.inReels)
        assertEquals(4, result.layer)
        assertEquals(DetectionConfidence.LOW, result.confidence)
        assertTrue(result.reason.contains("exclusion"))
    }

    @Test
    fun testLayer3LearnedIdMatchWhenLayer1Fails() {
        learnedIds = setOf("learned_clips_container")

        val learnedNode = FakeAccessibleNode(
            className = "android.view.ViewGroup",
            viewIdResourceName = "com.instagram.android:id/learned_clips_container",
            isVisibleToUser = true,
            isScrollable = false, // Even if scrollable flag is false, learned ID matches
            boundsInScreen = NodeBounds(0, 0, 1080, 2000) // Covers > 70% height and > 80% width
        )

        val root = FakeAccessibleNode(
            className = "android.widget.FrameLayout",
            isVisibleToUser = true,
            boundsInScreen = NodeBounds(0, 0, 1080, 2400),
            children = listOf(learnedNode)
        )

        val result = detector.detectScreen { root }

        assertTrue("Should detect inReels via learned ID", result.inReels)
        assertEquals(3, result.layer)
        assertEquals(DetectionConfidence.MEDIUM, result.confidence)
        assertEquals("com.instagram.android:id/learned_clips_container", result.matchedId)
    }

    @Test
    fun testNoIdAndNoStructureReturnsFallbackLayer4() {
        // Empty text or small buttons only
        val smallNode = FakeAccessibleNode(
            className = "android.widget.Button",
            viewIdResourceName = "com.instagram.android:id/like_button",
            isVisibleToUser = true,
            isScrollable = false,
            boundsInScreen = NodeBounds(100, 100, 200, 200)
        )

        val root = FakeAccessibleNode(
            className = "android.widget.FrameLayout",
            isVisibleToUser = true,
            boundsInScreen = NodeBounds(0, 0, 1080, 2400),
            children = listOf(smallNode)
        )

        val result = detector.detectScreen { root }

        assertFalse("Should NOT detect inReels", result.inReels)
        assertEquals(4, result.layer)
        assertEquals(DetectionConfidence.LOW, result.confidence)
    }

    @Test
    fun testKnownIdFailsIfCoverageIsTooSmall() {
        // Node with known ID, but bounds are tiny (< 70% height and < 80% width)
        val tinyNode = FakeAccessibleNode(
            className = "androidx.viewpager2.widget.ViewPager2",
            viewIdResourceName = "com.instagram.android:id/clips_viewer_view_pager",
            isVisibleToUser = true,
            isScrollable = true,
            boundsInScreen = NodeBounds(0, 0, 300, 300) // Tiny thumbnail
        )

        val root = FakeAccessibleNode(
            className = "android.widget.FrameLayout",
            isVisibleToUser = true,
            boundsInScreen = NodeBounds(0, 0, 1080, 2400),
            children = listOf(tinyNode)
        )

        val result = detector.detectScreen { root }

        assertFalse("Small thumbnail must NOT trigger Layer 1 Reels detection", result.inReels)
        assertEquals(4, result.layer)
    }

    @Test
    fun testThrottleReturnsCachedResultWithin250Ms() {
        var walkCount = 0
        val root = FakeAccessibleNode(
            className = "androidx.viewpager2.widget.ViewPager2",
            viewIdResourceName = "com.instagram.android:id/clips_viewer_view_pager",
            boundsInScreen = NodeBounds(0, 0, 1080, 2400)
        )

        // First call at t = 10_000ms
        val res1 = detector.detectScreen {
            walkCount++
            root
        }
        assertEquals(1, walkCount)
        assertTrue(res1.inReels)

        // Rapid second call at t = 10_100ms (+100ms < 250ms throttle)
        clock.advanceBy(100L)
        val res2 = detector.detectScreen {
            walkCount++
            root
        }

        // Must return cached result without walking tree again
        assertEquals("Tree must not be walked within 250ms throttle", 1, walkCount)
        assertTrue(res2.inReels)

        // After throttle window passes (t = 10_300ms, +200ms)
        clock.advanceBy(200L)
        val res3 = detector.detectScreen {
            walkCount++
            root
        }

        // Leading edge throttle allows new inspection
        assertEquals("Tree should be re-inspected after 250ms window", 2, walkCount)
        assertTrue(res3.inReels)
    }

    @Test
    fun testThrottleNeverStarvesUnderConstantStream() {
        var walkCount = 0
        val root = FakeAccessibleNode(
            className = "androidx.viewpager2.widget.ViewPager2",
            viewIdResourceName = "com.instagram.android:id/clips_viewer_view_pager",
            boundsInScreen = NodeBounds(0, 0, 1080, 2400)
        )

        // Initial event at t = 0
        detector.detectScreen {
            walkCount++
            root
        }
        assertEquals(1, walkCount)

        // Stream of events firing every 20ms for 200ms (all within 250ms window)
        for (i in 1..10) {
            clock.advanceBy(20L)
            detector.detectScreen {
                walkCount++
                root
            }
        }
        // Still within 250ms (total time = 200ms), only initial walk happened
        assertEquals(1, walkCount)

        // Advance past the 250ms throttle window
        clock.advanceBy(60L)

        // Trailing run triggers now!
        val trailingResult = detector.pollTrailingRun {
            walkCount++
            root
        }

        assertNotNull("Trailing run should be evaluated after 250ms", trailingResult)
        assertEquals(2, walkCount)
    }
}
