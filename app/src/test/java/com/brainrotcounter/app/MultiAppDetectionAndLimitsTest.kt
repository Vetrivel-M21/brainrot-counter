package com.brainrotcounter.app

import com.brainrotcounter.app.domain.BrainState
import com.brainrotcounter.app.domain.DetectionConfig
import com.brainrotcounter.app.domain.detection.AccessibleNode
import com.brainrotcounter.app.domain.detection.AppDetectionProfiles
import com.brainrotcounter.app.domain.detection.DetectionConfidence
import com.brainrotcounter.app.domain.detection.LearnedIdValidator
import com.brainrotcounter.app.domain.detection.NodeBounds
import com.brainrotcounter.app.domain.detection.ReelsScreenDetector
import com.brainrotcounter.app.domain.detection.ShortFormApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MultiAppDetectionAndLimitsTest {

    private class FakeNode(
        override val viewIdResourceName: String? = null,
        override val className: String? = "android.widget.FrameLayout",
        override val isVisibleToUser: Boolean = true,
        override val isScrollable: Boolean = false,
        override val boundsInScreen: NodeBounds = NodeBounds(0, 0, 1080, 2400),
        private val children: List<FakeNode> = emptyList()
    ) : AccessibleNode {
        override val childCount: Int get() = children.size
        override fun getChild(index: Int): AccessibleNode? = children.getOrNull(index)
        override fun recycle() {}
    }

    @Test
    fun `AppDetectionProfiles resolves all supported packages and ignores unknown packages`() {
        assertEquals(ShortFormApp.INSTAGRAM, AppDetectionProfiles.forPackage("com.instagram.android")?.app)
        assertEquals(ShortFormApp.TIKTOK, AppDetectionProfiles.forPackage("com.zhiliaoapp.musically")?.app)
        assertEquals(ShortFormApp.TIKTOK, AppDetectionProfiles.forPackage("com.ss.android.ugc.trill")?.app)
        assertEquals(ShortFormApp.YOUTUBE, AppDetectionProfiles.forPackage("com.google.android.youtube")?.app)
        assertNull(AppDetectionProfiles.forPackage("com.android.settings"))
        assertNull(AppDetectionProfiles.forPackage(null))
    }

    @Test
    fun `ReelsScreenDetector detects TikTok and YouTube Shorts via profile known IDs and respects exclusions`() {
        val detector = ReelsScreenDetector(screenWidthSupplier = { 1080 }, screenHeightSupplier = { 2400 })

        val tiktokRoot = FakeNode(
            children = listOf(
                FakeNode(
                    viewIdResourceName = "com.zhiliaoapp.musically:id/feed_pager",
                    className = "androidx.viewpager.widget.ViewPager",
                    isScrollable = true
                )
            )
        )
        val ttResult = detector.forceInspect(AppDetectionProfiles.TIKTOK, "com.zhiliaoapp.musically") { tiktokRoot }
        assertTrue(ttResult.inReels)
        assertEquals(1, ttResult.layer)
        assertEquals(DetectionConfidence.HIGH, ttResult.confidence)
        assertEquals(ShortFormApp.TIKTOK, ttResult.app)

        val ytShortsRoot = FakeNode(
            children = listOf(
                FakeNode(
                    viewIdResourceName = "com.google.android.youtube:id/reel_watch_pager",
                    className = "androidx.viewpager.widget.ViewPager",
                    isScrollable = true
                )
            )
        )
        val ytResult = detector.forceInspect(AppDetectionProfiles.YOUTUBE, "com.google.android.youtube") { ytShortsRoot }
        assertTrue(ytResult.inReels)
        assertEquals(1, ytResult.layer)
        assertEquals(ShortFormApp.YOUTUBE, ytResult.app)

        val ytHomeRoot = FakeNode(
            children = listOf(
                FakeNode(
                    viewIdResourceName = "com.google.android.youtube:id/browse_recycle_view",
                    className = "androidx.recyclerview.widget.RecyclerView",
                    isScrollable = true
                )
            )
        )
        val ytHomeResult = detector.forceInspect(AppDetectionProfiles.YOUTUBE, "com.google.android.youtube") { ytHomeRoot }
        assertFalse(ytHomeResult.inReels)
    }

    @Test
    fun `LearnedIdValidator is strictly package-scoped`() {
        val validator = LearnedIdValidator(settingsStore = null)
        val ttPkg = DetectionConfig.TIKTOK_PACKAGE_NAME
        val igPkg = DetectionConfig.INSTAGRAM_PACKAGE_NAME

        // Promote a TikTok-only learned ID across 3 sessions, 5 swipes
        for (s in 1L..3L) {
            for (i in 1..2) {
                validator.onCountedSwipeInReels(ttPkg, "tt_custom_pager", isFullScreen = true, sessionId = s)
            }
        }

        assertTrue(validator.learnedIdsForPackage(ttPkg).contains("tt_custom_pager"))
        assertFalse(validator.learnedIdsForPackage(igPkg).contains("tt_custom_pager"))

        // Non-short-form inspection on Instagram must not demote TikTok's learned ID
        validator.onNonReelsScreenInspected(igPkg, listOf("tt_custom_pager"))
        assertTrue(validator.learnedIdsForPackage(ttPkg).contains("tt_custom_pager"))
    }

    @Test
    fun `BrainState fromUsage reflects per-app usage against limit`() {
        assertEquals(BrainState.FRESH, BrainState.fromUsage(10, 50))
        assertEquals(BrainState.TIRED, BrainState.fromUsage(25, 50))  // 50%
        assertEquals(BrainState.FOGGY, BrainState.fromUsage(40, 50))  // 80% soft warning
        assertEquals(BrainState.ROTTEN, BrainState.fromUsage(50, 50)) // 100% soft block
        assertEquals(BrainState.ZOMBIE, BrainState.fromUsage(75, 50)) // 150%
        assertNotNull(AppDetectionProfiles.forApp(ShortFormApp.TIKTOK))
    }
}

