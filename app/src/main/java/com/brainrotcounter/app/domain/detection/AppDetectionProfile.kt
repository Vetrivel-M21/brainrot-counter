package com.brainrotcounter.app.domain.detection

/**
 * Supported short-form video apps.
 */
enum class ShortFormApp(
    val id: String,
    val displayName: String,
    val badgeCode: String,
    val packageNames: Set<String>,
    val defaultDailyLimit: Int = 100
) {
    INSTAGRAM(
        id = "instagram",
        displayName = "Instagram Reels",
        badgeCode = "IG",
        packageNames = setOf("com.instagram.android"),
        defaultDailyLimit = 100
    ),
    TIKTOK(
        id = "tiktok",
        displayName = "TikTok",
        badgeCode = "TT",
        packageNames = setOf("com.zhiliaoapp.musically", "com.ss.android.ugc.trill"),
        defaultDailyLimit = 100
    ),
    YOUTUBE(
        id = "youtube",
        displayName = "YouTube Shorts",
        badgeCode = "YT",
        packageNames = setOf("com.google.android.youtube"),
        defaultDailyLimit = 100
    );

    companion object {
        fun fromId(id: String?): ShortFormApp? = entries.firstOrNull { it.id == id }
        fun fromPackage(packageName: String?): ShortFormApp? {
            if (packageName.isNullOrBlank()) return null
            return entries.firstOrNull { packageName in it.packageNames }
        }
    }
}

data class StructuralRules(
    val minWidthRatio: Float = 0.85f,
    val minHeightRatio: Float = 0.85f,
    val allowViewPager: Boolean = true,
    val allowRecyclerView: Boolean = true,
    val allowViewGroup: Boolean = true
)

data class TimeFallbackConfig(
    val inactivityThresholdMs: Long = 30_000L,
    val reelIntervalMs: Long = 20_000L
)

/**
 * Package-scoped 4-layer detection profile for a short-form video app.
 * Strictly structural / resource-ID only; never reads text or contentDescription.
 */
data class AppDetectionProfile(
    val app: ShortFormApp,
    val packageNames: Set<String>,
    val knownIds: List<String>,
    val exclusionIds: List<String>,
    val structuralRules: StructuralRules = StructuralRules(),
    val timeFallbackConfig: TimeFallbackConfig = TimeFallbackConfig()
)

object AppDetectionProfiles {

    val INSTAGRAM = AppDetectionProfile(
        app = ShortFormApp.INSTAGRAM,
        packageNames = ShortFormApp.INSTAGRAM.packageNames,
        knownIds = listOf(
            "clips_viewer_view_pager",
            "clips_viewer",
            "clips_view_pager",
            "reel_viewer_view_pager",
            "clips_swipe_refresh_container",
            "clips_media_container"
        ),
        exclusionIds = listOf(
            "feed_recycler_view",
            "main_feed",
            "action_bar_container",
            "tab_bar",
            "explore_grid",
            "search_results",
            "reel_viewer_tall_story_container",
            "story_progress_bar"
        )
    )

    val TIKTOK = AppDetectionProfile(
        app = ShortFormApp.TIKTOK,
        packageNames = ShortFormApp.TIKTOK.packageNames,
        knownIds = listOf(
            "viewpager",
            "feed_pager",
            "vertical_view_pager",
            "aweme_view_pager",
            "video_pager",
            "player_view_pager",
            "full_screen_feed"
        ),
        exclusionIds = listOf(
            "search_result",
            "discover",
            "inbox",
            "profile_pager",
            "comment_list",
            "chat_list",
            "bottom_tab_bar",
            "publish_container"
        )
    )

    val YOUTUBE = AppDetectionProfile(
        app = ShortFormApp.YOUTUBE,
        packageNames = ShortFormApp.YOUTUBE.packageNames,
        knownIds = listOf(
            "reel_watch_pager",
            "reel_recycler",
            "shorts_player",
            "reel_player_page_container",
            "reel_watch_fragment_root",
            "shorts_pivot_button",
            "reel_player_overlay"
        ),
        exclusionIds = listOf(
            "watch_list",
            "results",
            "browse_recycle_view",
            "home_feed",
            "engagement_panel",
            "watch_while_time_bar",
            "miniplayer",
            "search_results"
        )
    )

    val ALL_PROFILES: List<AppDetectionProfile> = listOf(INSTAGRAM, TIKTOK, YOUTUBE)

    val ALL_SUPPORTED_PACKAGES: Set<String> = ALL_PROFILES.flatMap { it.packageNames }.toSet()

    fun forPackage(packageName: String?): AppDetectionProfile? {
        if (packageName.isNullOrBlank()) return null
        return ALL_PROFILES.firstOrNull { packageName in it.packageNames }
    }

    fun forApp(app: ShortFormApp): AppDetectionProfile = when (app) {
        ShortFormApp.INSTAGRAM -> INSTAGRAM
        ShortFormApp.TIKTOK -> TIKTOK
        ShortFormApp.YOUTUBE -> YOUTUBE
    }
}

