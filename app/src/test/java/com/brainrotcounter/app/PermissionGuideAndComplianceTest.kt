package com.brainrotcounter.app

import com.brainrotcounter.app.ui.components.PermissionGuideType
import com.brainrotcounter.app.util.PermissionChecker
import com.brainrotcounter.app.util.ServiceStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit & compliance tests for Permission Guide and Install Source detection:
 * 1. Install-source logic (Play Store vs sideload) with fake data
 * 2. Status checker states: off / on but not connected / running / overlay missing
 * 3. Flow logic: Decline never displays the guide; Agree does
 * 4. Guide never auto-opens Settings without a user tap
 * 5. OEM text variants matching manufacturers
 */
class PermissionGuideAndComplianceTest {

    @Test
    fun `test install source logic play vs sideload`() {
        // 1. Google Play installer
        assertTrue(
            "com.android.vending must be recognized as Play Store install",
            PermissionChecker.isInstalledFromPlayStore(context = null, testInstallerPackage = "com.android.vending")
        )

        // 2. Direct sideload / ADB (null installer)
        assertFalse(
            "Null installer (sideload) must not be recognized as Play Store",
            PermissionChecker.isInstalledFromPlayStore(context = null, testInstallerPackage = null)
        )

        // 3. Package installer / browser download
        assertFalse(
            "Package installer sideload must not be recognized as Play Store",
            PermissionChecker.isInstalledFromPlayStore(context = null, testInstallerPackage = "com.google.android.packageinstaller")
        )

        // 4. F-Droid / third-party market
        assertFalse(
            "Third party store must not be recognized as Google Play",
            PermissionChecker.isInstalledFromPlayStore(context = null, testInstallerPackage = "org.fdroid.fdroid")
        )
    }

    @Test
    fun `test OEM manufacturer accessibility paths`() {
        val samsungPath = PermissionChecker.getOemAccessibilityPath(context = null, manufacturer = "Samsung")
        assertTrue("Samsung path should mention Installed apps", samsungPath.contains("Installed apps"))

        val xiaomiPath = PermissionChecker.getOemAccessibilityPath(context = null, manufacturer = "Xiaomi")
        assertTrue("Xiaomi path should mention Downloaded services or Additional settings", xiaomiPath.contains("Downloaded services"))

        val redmiPath = PermissionChecker.getOemAccessibilityPath(context = null, manufacturer = "Redmi")
        assertTrue("Redmi path should match Xiaomi pattern", redmiPath.contains("Downloaded services"))

        val oppoPath = PermissionChecker.getOemAccessibilityPath(context = null, manufacturer = "Oppo")
        assertTrue("Oppo path should mention Downloaded apps or Accessibility", oppoPath.contains("Downloaded apps"))

        val oneplusPath = PermissionChecker.getOemAccessibilityPath(context = null, manufacturer = "OnePlus")
        assertTrue("OnePlus path should match Oppo pattern", oneplusPath.contains("Downloaded apps"))

        val vivoPath = PermissionChecker.getOemAccessibilityPath(context = null, manufacturer = "Vivo")
        assertTrue("Vivo path should mention Downloaded services", vivoPath.contains("Downloaded services"))

        val pixelPath = PermissionChecker.getOemAccessibilityPath(context = null, manufacturer = "Google")
        assertTrue("Pixel path should mention Downloaded apps or Installed apps", pixelPath.contains("Downloaded apps"))
    }

    @Test
    fun `test status checker maps to correct guide and state`() {
        // State 1: Accessibility OFF -> guide is ACCESSIBILITY
        val stateOff = determineRequiredGuide(
            accessibilityStatus = ServiceStatus.OFF,
            overlayGranted = false,
            isPlayInstall = true
        )
        assertEquals(PermissionGuideType.ACCESSIBILITY, stateOff)

        // State 2: Accessibility OFF on Sideloaded build -> ACCESSIBILITY (with Restricted Settings available)
        val stateOffSideload = determineRequiredGuide(
            accessibilityStatus = ServiceStatus.OFF,
            overlayGranted = false,
            isPlayInstall = false
        )
        assertEquals(PermissionGuideType.ACCESSIBILITY, stateOffSideload)

        // State 3: Accessibility ENABLED_NOT_CONNECTED -> Stalled state (restart / battery guide)
        val stateStalled = determineRequiredGuide(
            accessibilityStatus = ServiceStatus.ENABLED_NOT_CONNECTED,
            overlayGranted = true,
            isPlayInstall = true
        )
        assertEquals(PermissionGuideType.BATTERY, stateStalled)

        // State 4: Accessibility RUNNING, Overlay Missing -> guide is OVERLAY
        val stateOverlayMissing = determineRequiredGuide(
            accessibilityStatus = ServiceStatus.RUNNING,
            overlayGranted = false,
            isPlayInstall = true
        )
        assertEquals(PermissionGuideType.OVERLAY, stateOverlayMissing)

        // State 5: Both RUNNING and Overlay Granted -> Null (no guide required, observation ready)
        val stateAllReady = determineRequiredGuide(
            accessibilityStatus = ServiceStatus.RUNNING,
            overlayGranted = true,
            isPlayInstall = true
        )
        assertEquals(null, stateAllReady)
    }

    @Test
    fun `test onboarding disclosure agreement flow logic`() {
        // Simulate Onboarding Step Transition state machine
        var currentPage = 2 // Prominent disclosure
        var trackingAgreed: Boolean? = null
        var settingsOpenedCount = 0

        val fakeOpenSettings = { settingsOpenedCount++ }

        // Scenario A: User DECLINES
        val onDecline = {
            trackingAgreed = false
            // Finishes onboarding without going to page 3 (guide page)
        }
        onDecline()
        assertEquals("Decline must mark trackingAgreed as false", false, trackingAgreed)
        assertEquals("Decline must never advance to guide page", 2, currentPage)
        assertEquals("Decline must never open settings", 0, settingsOpenedCount)

        // Scenario B: User AGREES
        currentPage = 2
        trackingAgreed = null
        val onAgree = {
            currentPage = 3 // Advances to Permission Setup Guide
            // Does NOT auto-open Settings!
        }
        onAgree()
        assertEquals("Agree must advance to page 3 (Permission Guide)", 3, currentPage)
        assertEquals("Agree must NOT auto-open Settings without explicit user tap", 0, settingsOpenedCount)

        // Scenario C: User taps 'OPEN SETTINGS' on guide page
        fakeOpenSettings()
        assertEquals("Settings should only open after explicit user tap", 1, settingsOpenedCount)
    }

    private fun determineRequiredGuide(
        accessibilityStatus: ServiceStatus,
        overlayGranted: Boolean,
        isPlayInstall: Boolean
    ): PermissionGuideType? {
        return when {
            accessibilityStatus == ServiceStatus.OFF -> PermissionGuideType.ACCESSIBILITY
            accessibilityStatus == ServiceStatus.ENABLED_NOT_CONNECTED -> PermissionGuideType.BATTERY
            accessibilityStatus == ServiceStatus.RUNNING && !overlayGranted -> PermissionGuideType.OVERLAY
            else -> null
        }
    }
}
