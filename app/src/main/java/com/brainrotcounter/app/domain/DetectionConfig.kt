package com.brainrotcounter.app.domain

/**
 * Configuration parameters for Instagram Reels detection and timing thresholds.
 * View IDs can be updated as Instagram changes internal layouts without touching business logic.
 */
object DetectionConfig {

    const val INSTAGRAM_PACKAGE_NAME = "com.instagram.android"
    const val TIKTOK_PACKAGE_NAME = "com.zhiliaoapp.musically"
    const val TIKTOK_TRILL_PACKAGE_NAME = "com.ss.android.ugc.trill"
    const val YOUTUBE_PACKAGE_NAME = "com.google.android.youtube"

    val SUPPORTED_PACKAGE_NAMES = setOf(
        INSTAGRAM_PACKAGE_NAME,
        TIKTOK_PACKAGE_NAME,
        TIKTOK_TRILL_PACKAGE_NAME,
        YOUTUBE_PACKAGE_NAME
    )

    /**
     * Resource ID substrings for Instagram Reels ViewPagers / Clips containers.
     * Note: IDs to be confirmed on device via debug node dump.
     */
    val REELS_CONTAINER_VIEW_IDS = listOf(
        "clips_viewer_view_pager",
        "clips_viewer",
        "clips_view_pager",
        "reel_viewer_view_pager",
        "clips_swipe_refresh_container",
        "clips_media_container"
    )

    /**
     * Minimum gap between counted scroll events to prevent swipe bounce or continuous scroll triggers.
     */
    const val SCROLL_DEBOUNCE_MS = 700L

    /**
     * If user remains in Reels without any counted scroll for this duration, switch to fallback time counting.
     */
    const val FALLBACK_INACTIVITY_THRESHOLD_MS = 30_000L // 30 seconds

    /**
     * In fallback time mode, award 1 reel for every 20 seconds spent in Reels.
     */
    const val FALLBACK_REEL_INTERVAL_MS = 20_000L // 20 seconds

    /**
     * Minimum interval for overlay UI updates.
     */
    const val OVERLAY_UPDATE_THROTTLE_MS = 150L

    /**
     * Known Indian payment and banking app package names for safety checks.
     */
    val PAYMENT_BANKING_PACKAGE_NAMES = setOf(
        "com.google.android.apps.nbu.paisa.user", // Google Pay
        "com.phonepe.app",                       // PhonePe
        "net.one97.paytm",                       // Paytm
        "in.org.npci.upiapp",                    // BHIM UPI
        "com.sbi.lotusintouch",                  // YONO SBI
        "com.csam.icici.bank.imobile",           // iMobile Pay (ICICI)
        "com.msf.kopl",                          // Kotak 811
        "com.snapwork.hdfc"                      // HDFC MobileBanking
    )
}

enum class DetectionMode {
    AUTO,        // Scroll detection with automatic time fallback after 30s inactivity
    SCROLL_ONLY, // Only count physical scroll events
    TIME_ONLY    // Count 1 reel every 20s while in Reels window
}

