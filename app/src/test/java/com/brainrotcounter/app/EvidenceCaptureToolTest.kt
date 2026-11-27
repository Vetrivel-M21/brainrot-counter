package com.brainrotcounter.app

import com.brainrotcounter.app.debug.EvidenceCaptureTool
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class EvidenceCaptureToolTest {

    @Before
    fun setUp() {
        EvidenceCaptureTool.cancelCapture()
    }

    @Test
    fun testArmingSnapshotSetsTarget() {
        EvidenceCaptureTool.armSnapshot(EvidenceCaptureTool.TargetScreen.REELS_TAB)
        val state = EvidenceCaptureTool.state.value

        assertEquals(EvidenceCaptureTool.TargetScreen.REELS_TAB, state.activeTargetScreen)
        assertFalse(state.isSwipeRecording)
        assertTrue(state.lastStatusMessage.contains("Reels Tab"))
    }

    @Test
    fun testStartSwipeRecordingInitializesState() {
        EvidenceCaptureTool.startSwipeRecording(10)
        val state = EvidenceCaptureTool.state.value

        assertTrue(state.isSwipeRecording)
        assertEquals(10, state.targetSwipes)
        assertEquals(0, state.recordedSwipes)
        assertEquals(EvidenceCaptureTool.TargetScreen.REELS_TAB, state.activeTargetScreen)
    }

    @Test
    fun testCancelCaptureResetsActiveState() {
        EvidenceCaptureTool.armSnapshot(EvidenceCaptureTool.TargetScreen.STORIES)
        EvidenceCaptureTool.cancelCapture()
        val state = EvidenceCaptureTool.state.value

        assertEquals(null, state.activeTargetScreen)
        assertFalse(state.isSwipeRecording)
    }

    @Test
    fun testCapturedNodeSchemaEnforcesPrivacy() {
        // Assert that CapturedNode does not contain any field for text, caption, or contentDescription
        val nodeFields = EvidenceCaptureTool.CapturedNode::class.java.declaredFields.map { it.name }

        assertFalse("Must never contain 'text'", nodeFields.contains("text"))
        assertFalse("Must never contain 'contentDescription'", nodeFields.contains("contentDescription"))
        assertFalse("Must never contain 'caption'", nodeFields.contains("caption"))
        assertFalse("Must never contain 'username'", nodeFields.contains("username"))
        assertFalse("Must never contain 'message'", nodeFields.contains("message"))

        assertTrue("Must contain className", nodeFields.contains("className"))
        assertTrue("Must contain viewIdResourceName", nodeFields.contains("viewIdResourceName"))
        assertTrue("Must contain bounds", nodeFields.contains("bounds"))
        assertTrue("Must contain isScrollable", nodeFields.contains("isScrollable"))
        assertTrue("Must contain isVisibleToUser", nodeFields.contains("isVisibleToUser"))
        assertTrue("Must contain childCount", nodeFields.contains("childCount"))
    }

    @Test
    fun testBoundsDataCalculations() {
        val bounds = EvidenceCaptureTool.BoundsData(
            left = 0,
            top = 100,
            right = 1080,
            bottom = 2400,
            width = 1080,
            height = 2300
        )

        assertEquals(1080, bounds.width)
        assertEquals(2300, bounds.height)
        assertEquals(0, bounds.left)
        assertEquals(100, bounds.top)
    }

    @Test
    fun testTargetScreenDisplayNames() {
        assertEquals("Reels Tab", EvidenceCaptureTool.TargetScreen.REELS_TAB.displayName)
        assertEquals("Home Feed", EvidenceCaptureTool.TargetScreen.HOME_FEED.displayName)
        assertEquals("Explore Grid", EvidenceCaptureTool.TargetScreen.EXPLORE.displayName)
        assertEquals("Stories Viewer", EvidenceCaptureTool.TargetScreen.STORIES.displayName)
        assertEquals("Reel via DM / Link", EvidenceCaptureTool.TargetScreen.REEL_DM_OR_LINK.displayName)
        assertEquals("Reel Inside Home Feed", EvidenceCaptureTool.TargetScreen.REEL_IN_HOME_FEED.displayName)
    }
}

