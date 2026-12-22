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

    val ALL_PROFILES: List<AppDetectionProfile> = listOf(INSTAGRAM)

    val ALL_SUPPORTED_PACKAGES: Set<String> = ALL_PROFILES.flatMap { it.packageNames }.toSet()

    fun forPackage(packageName: String?): AppDetectionProfile? {
        if (packageName.isNullOrBlank()) return null
        return ALL_PROFILES.firstOrNull { packageName in it.packageNames }
    }

    fun forApp(app: ShortFormApp): AppDetectionProfile = INSTAGRAM
}

