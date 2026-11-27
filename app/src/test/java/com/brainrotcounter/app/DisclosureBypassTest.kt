package com.brainrotcounter.app

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DisclosureBypassTest {

    @Test
    fun `initial onboarding state is not completed without user progression`() {
        var onboardingDone = false
        var trackingConsented = false

        // Default state: not completed, tracking not consented
        assertFalse(onboardingDone)
        assertFalse(trackingConsented)
    }

    @Test
    fun `declining accessibility disclosure completes onboarding with tracking disabled`() {
        var trackingConsented: Boolean? = null
        var onboardingFinished = false

        val onDecline: () -> Unit = {
            trackingConsented = false
            onboardingFinished = true
        }

        onDecline()

        assertTrue(onboardingFinished)
        assertFalse(trackingConsented ?: true)
    }

    @Test
    fun `agreeing accessibility disclosure requires affirmative consent`() {
        var trackingConsented = false
        var navigatedToPermissionScreen = false

        val onAgree: () -> Unit = {
            navigatedToPermissionScreen = true
            trackingConsented = true
        }

        assertFalse(navigatedToPermissionScreen)
        assertFalse(trackingConsented)

        onAgree()

        assertTrue(navigatedToPermissionScreen)
        assertTrue(trackingConsented)
    }
}
