package com.brainrotcounter.app

import android.graphics.Canvas
import com.brainrotcounter.app.domain.BrainState
import com.brainrotcounter.app.ui.brain.BrainAnimationEngine
import com.brainrotcounter.app.ui.brain.BrainDetailLevel
import com.brainrotcounter.app.ui.brain.BrainRenderer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BrainRendererTest {

    @Test
    fun testAllStatesHaveCompliantThemeColors() {
        // Clay Lab state clay colors (pastel but readable)
        assertEquals(0xFFF4A3B8, BrainState.FRESH.tintHex)
        assertEquals(0xFFE0B25A, BrainState.TIRED.tintHex)
        assertEquals(0xFFA9B0B8, BrainState.FOGGY.tintHex)
        assertEquals(0xFF8DB24A, BrainState.ROTTEN.tintHex)
        assertEquals(0xFFB8473E, BrainState.ZOMBIE.tintHex)
    }

    @Test
    fun testAllStatesComputeValidAnimationState() {
        for (state in BrainState.entries) {
            val anim = BrainAnimationEngine.computeState(
                timeMs = 1500L,
                brainState = state,
                reduceAnimations = false
            )
            assertNotNull("Anim state should not be null for $state", anim)
            assertTrue("Breath scale must be >= 1.0", anim.breathScale >= 1.0f)
            assertTrue("Breath scale must be <= 1.03", anim.breathScale <= 1.03f)
        }
    }

    @Test
    fun testReduceAnimationsFreezesToStillPose() {
        for (state in BrainState.entries) {
            val anim = BrainAnimationEngine.computeState(
                timeMs = 2000L,
                brainState = state,
                reduceAnimations = true
            )
            assertTrue("Must freeze to still pose", anim.isStillPose)
            assertEquals("Head sway must be 0", 0.0f, anim.headSwayAngle, 0.001f)
            assertEquals("Twitch offset must be 0", 0.0f, anim.twitchOffsetX, 0.001f)
            assertEquals("Breath scale must be 1.0", 1.0f, anim.breathScale, 0.001f)
        }
    }

    @Test
    fun testTapReactionTriggersAndDecays() {
        val tapTime = 1000L
        val immediateAnim = BrainAnimationEngine.computeState(
            timeMs = 1000L,
            brainState = BrainState.FRESH,
            lastTapTimeMs = tapTime
        )
        assertEquals(1.0f, immediateAnim.tapReactionProgress, 0.01f)

        val halfwayAnim = BrainAnimationEngine.computeState(
            timeMs = 1225L,
            brainState = BrainState.FRESH,
            lastTapTimeMs = tapTime
        )
        assertTrue(halfwayAnim.tapReactionProgress in 0.4f..0.6f)

        val expiredAnim = BrainAnimationEngine.computeState(
            timeMs = 1600L,
            brainState = BrainState.FRESH,
            lastTapTimeMs = tapTime
        )
        assertEquals(0.0f, expiredAnim.tapReactionProgress, 0.001f)
    }

    @Test
    fun testSignatureStateFeatures() {
        // Tired yawn and sway
        val tiredAnim = BrainAnimationEngine.computeState(
            timeMs = 1000L,
            brainState = BrainState.TIRED
        )
        assertTrue(tiredAnim.headSwayAngle != 0.0f)

        // Foggy spiral rotation
        val foggyAnim = BrainAnimationEngine.computeState(
            timeMs = 2500L,
            brainState = BrainState.FOGGY
        )
        assertTrue(foggyAnim.spiralAngleRad > 0.0f)

        // Rotten fly orbit
        val rottenAnim = BrainAnimationEngine.computeState(
            timeMs = 1200L,
            brainState = BrainState.ROTTEN
        )
        assertTrue(rottenAnim.flyOrbitAngleRad > 0.0f)

        // Zombie micro-twitch exists
        val zombieAnim = BrainAnimationEngine.computeState(
            timeMs = 45L,
            brainState = BrainState.ZOMBIE
        )
        assertNotNull(zombieAnim.twitchOffsetX)
    }

    @Test
    fun testRendererExecutionAcrossAllSizesAndStates() {
        val mockCanvas = Canvas()
        val sizes = listOf(48f, 96f, 220f)
        val details = listOf(BrainDetailLevel.LOW, BrainDetailLevel.MEDIUM, BrainDetailLevel.HIGH)

        for (state in BrainState.entries) {
            val anim = BrainAnimationEngine.computeState(timeMs = 1000L, brainState = state)
            for (size in sizes) {
                for (detail in details) {
                    // Test light theme
                    BrainRenderer.drawBrain(
                        canvas = mockCanvas,
                        width = size,
                        height = size,
                        state = state,
                        anim = anim,
                        detail = detail,
                        isNight = false
                    )

                    // Test night theme
                    BrainRenderer.drawBrain(
                        canvas = mockCanvas,
                        width = size,
                        height = size,
                        state = state,
                        anim = anim,
                        detail = detail,
                        isNight = true
                    )
                }
            }
        }
    }
}
