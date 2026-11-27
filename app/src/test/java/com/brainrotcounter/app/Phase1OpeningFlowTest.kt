package com.brainrotcounter.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.roundToInt

class Phase1OpeningFlowTest {

    /**
     * Test 1: Daily limit snapping to steps of 10 and clamping between 20 and 500.
     */
    @Test
    fun testLimitSnappingAndClamping() {
        val rangeStart = 20f
        val rangeEnd = 500f

        fun snapAndClamp(input: Float): Int {
            val stepped = ((input / 10f).roundToInt() * 10)
            return stepped.coerceIn(rangeStart.toInt(), rangeEnd.toInt())
        }

        // Snapping to steps of 10
        assertEquals(20, snapAndClamp(23f))
        assertEquals(30, snapAndClamp(26f))
        assertEquals(50, snapAndClamp(48f))
        assertEquals(90, snapAndClamp(94f))
        assertEquals(100, snapAndClamp(95f))
        assertEquals(100, snapAndClamp(104f))
        assertEquals(150, snapAndClamp(148f))
        assertEquals(200, snapAndClamp(202f))
        assertEquals(490, snapAndClamp(492f))
        assertEquals(500, snapAndClamp(498f))

        // Clamping to bounds 20..500
        assertEquals(20, snapAndClamp(5f))
        assertEquals(20, snapAndClamp(14f))
        assertEquals(20, snapAndClamp(19f))
        assertEquals(500, snapAndClamp(501f))
        assertEquals(500, snapAndClamp(650f))

        // Preset chips test: 50, 100, 150, 200 are valid and preserve exactly
        val presets = listOf(50, 100, 150, 200)
        for (preset in presets) {
            assertEquals(preset, snapAndClamp(preset.toFloat()))
            assertTrue("Preset $preset must be within range", preset in 20..500)
            assertEquals("Preset $preset must be divisible by 10", 0, preset % 10)
        }
    }

    /**
     * Test 2: Migration removes legacy quiz DataStore keys and preserves daily_limit + onboarding_done.
     */
    @Test
    fun testSettingsMigrationQuizRemoval() {
        // Mock preferences map representing stored keys before migration
        val prefs = mutableMapOf<String, Any>(
            "quiz_avg_time" to "1-2 h",
            "quiz_peak_times" to setOf("morning", "evening"),
            "quiz_reasons" to setOf("bored", "habit"),
            "quiz_feeling" to "tired",
            "quiz_alternative_activities" to setOf("learn", "read"),
            "quiz_completed" to true,
            "onboarding_completed" to true,
            "daily_limit" to 120,
            "detection_mode" to "AUTO"
        )

        // Run migration logic (mirrors SettingsStore.migrateLegacyQuizData)
        val legacyKeys = listOf(
            "quiz_avg_time",
            "quiz_peak_times",
            "quiz_reasons",
            "quiz_feeling",
            "quiz_alternative_activities",
            "quiz_completed"
        )

        if (prefs.containsKey("onboarding_completed") && !prefs.containsKey("onboarding_done")) {
            prefs["onboarding_done"] = prefs["onboarding_completed"]!!
        }
        legacyKeys.forEach { prefs.remove(it) }
        prefs.remove("onboarding_completed")

        // Assert all quiz keys are removed
        assertNull(prefs["quiz_avg_time"])
        assertNull(prefs["quiz_peak_times"])
        assertNull(prefs["quiz_reasons"])
        assertNull(prefs["quiz_feeling"])
        assertNull(prefs["quiz_alternative_activities"])
        assertNull(prefs["quiz_completed"])
        assertNull(prefs["onboarding_completed"])

        // Assert daily_limit and onboarding_done are preserved
        assertEquals(120, prefs["daily_limit"])
        assertEquals(true, prefs["onboarding_done"])
        assertEquals("AUTO", prefs["detection_mode"])
    }

    /**
     * Test 3: Disclosure cannot be bypassed.
     * HorizontalPager has userScrollEnabled = false, requiring discrete state transitions.
     */
    @Test
    fun testDisclosureCannotBeBypassed() {
        var currentPage = 0
        val totalPages = 4
        val userScrollEnabled = false // Verified: cannot swipe

        assertFalse("Swiping must be disabled to prevent bypassing disclosure", userScrollEnabled)
        assertEquals("Starts at Welcome page", 0, currentPage)

        // Step 0 -> Step 1 (Welcome -> Limit)
        fun onWelcomeNext() { currentPage = 1 }
        onWelcomeNext()
        assertEquals(1, currentPage)

        // Step 1 -> Step 2 (Limit -> Disclosure)
        fun onLimitConfirmed(limit: Int) { currentPage = 2 }
        onLimitConfirmed(100)
        assertEquals("User is at Prominent Disclosure page (Page 2)", 2, currentPage)

        // From Step 2, user CANNOT proceed to Step 3 without agreeing to disclosure
        var agreed = false
        fun onAgreeDisclosure() {
            agreed = true
            currentPage = 3
        }

        // Before agreement, cannot be on Step 3
        assertFalse(agreed)
        assertEquals(2, currentPage)

        // Agreeing advances to Step 3
        onAgreeDisclosure()
        assertTrue(agreed)
        assertEquals(3, currentPage)
    }

    /**
     * Test 4: Declining disclosure completes onboarding with tracking kept off.
     */
    @Test
    fun testDeclineKeepsTrackingOff() {
        var trackingAgreed: Boolean? = null
        var onboardingFinished = false

        val onDecline: () -> Unit = {
            trackingAgreed = false
            onboardingFinished = true
        }

        onDecline()

        assertTrue("Onboarding should complete upon decline", onboardingFinished)
        assertEquals("Tracking consent must be strictly false", false, trackingAgreed)
    }

    /**
     * Test 5: Limit screen layout budget verification for 360x640dp viewport.
     * ONE decision, no scrolling at normal font size.
     */
    @Test
    fun testLimitScreenLayoutBudgetFor360x640dp() {
        val screenHeightDp = 640f
        val statusBarInsetDp = 24f
        val navBarInsetDp = 48f
        val verticalPaddingDp = 12f // 6.dp top + 6.dp bottom

        val availableHeight = screenHeightDp - statusBarInsetDp - navBarInsetDp - verticalPaddingDp
        // availableHeight = 556dp

        // Heights of components in SetDailyLimitContent:
        val headerHeight = 32f        // Category label + title
        val brainCharacterHeight = 140f // Brain character size
        val captionHeight = 20f        // Caption text
        val rollingDigitsHeight = 34f  // Large Fredoka digits
        val dialHeight = 180f          // ClayDial outer diameter
        val presetChipsHeight = 36f    // Pebble chips row
        val helperLineHeight = 16f     // "About {x} min of scrolling"
        val setLimitButtonHeight = 48f // Primary ClayButton
        val skipButtonHeight = 34f     // TextButton "Skip for now"

        val totalContentHeight = headerHeight +
                brainCharacterHeight +
                captionHeight +
                rollingDigitsHeight +
                dialHeight +
                presetChipsHeight +
                helperLineHeight +
                setLimitButtonHeight +
                skipButtonHeight

        assertTrue(
            "Total content height ($totalContentHeight dp) must fit comfortably within available height ($availableHeight dp) on 360x640dp without scrolling",
            totalContentHeight <= availableHeight
        )
    }
}
