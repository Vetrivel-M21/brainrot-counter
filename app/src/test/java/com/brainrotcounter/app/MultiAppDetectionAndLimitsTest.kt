package com.brainrotcounter.app

import com.brainrotcounter.app.data.preferences.LimitMode
import com.brainrotcounter.app.data.preferences.RestrictionMode
import com.brainrotcounter.app.domain.BrainState
import com.brainrotcounter.app.domain.LimitUsagePolicy
import com.brainrotcounter.app.domain.detection.AppDetectionProfiles
import com.brainrotcounter.app.domain.detection.ShortFormApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MultiAppDetectionAndLimitsTest {

    @Test
    fun `AppDetectionProfiles resolves only Instagram and ignores TikTok, YouTube, and unknown packages`() {
        assertEquals(ShortFormApp.INSTAGRAM, AppDetectionProfiles.forPackage("com.instagram.android")?.app)
        assertNull(AppDetectionProfiles.forPackage("com.zhiliaoapp.musically"))
        assertNull(AppDetectionProfiles.forPackage("com.ss.android.ugc.trill"))
        assertNull(AppDetectionProfiles.forPackage("com.google.android.youtube"))
        assertNull(AppDetectionProfiles.forPackage("com.android.settings"))
        assertNull(AppDetectionProfiles.forPackage(null))
    }

    @Test
    fun `BrainState fromUsage reflects usage against limit`() {
        assertEquals(BrainState.FRESH, BrainState.fromUsage(10, 50))
        assertEquals(BrainState.TIRED, BrainState.fromUsage(25, 50))
        assertEquals(BrainState.FOGGY, BrainState.fromUsage(40, 50))
        assertEquals(BrainState.ROTTEN, BrainState.fromUsage(50, 50))
        assertEquals(BrainState.ZOMBIE, BrainState.fromUsage(75, 50))
        assertNotNull(AppDetectionProfiles.forApp(ShortFormApp.INSTAGRAM))
    }

    @Test
    fun `LimitUsagePolicy evaluates SHARED and PER_APP modes`() {
        val sharedUsage = LimitUsagePolicy.evaluate(
            limitMode = LimitMode.SHARED,
            restrictionMode = RestrictionMode.SOFT_BLOCK,
            appCount = 5,
            totalCount = 85,
            sharedLimit = 100,
            perAppLimit = 50
        )
        assertEquals(85, sharedUsage.displayCount)
        assertEquals(100, sharedUsage.activeLimit)
        assertEquals(BrainState.FOGGY, sharedUsage.brainState)
        assertTrue(sharedUsage.isNearLimit)
        assertFalse(sharedUsage.isSoftBlocked)

        val perAppUsage = LimitUsagePolicy.evaluate(
            limitMode = LimitMode.PER_APP,
            restrictionMode = RestrictionMode.SOFT_BLOCK,
            appCount = 10,
            totalCount = 120,
            sharedLimit = 100,
            perAppLimit = 50
        )
        assertEquals(10, perAppUsage.displayCount)
        assertEquals(50, perAppUsage.activeLimit)
        assertEquals(BrainState.FRESH, perAppUsage.brainState)
        assertFalse(perAppUsage.isSoftBlocked)
    }

    @Test
    fun `LimitUsagePolicy enforces SOFT_BLOCK and leaves WARN_ONLY unblocked`() {
        assertTrue(
            LimitUsagePolicy.shouldSoftBlock(
                limitMode = LimitMode.SHARED,
                restrictionMode = RestrictionMode.SOFT_BLOCK,
                appCount = 5,
                totalCount = 100,
                sharedLimit = 100,
                perAppLimit = 50
            )
        )
        assertFalse(
            LimitUsagePolicy.shouldSoftBlock(
                limitMode = LimitMode.SHARED,
                restrictionMode = RestrictionMode.WARN_ONLY,
                appCount = 120,
                totalCount = 120,
                sharedLimit = 100,
                perAppLimit = 50
            )
        )
    }
}
