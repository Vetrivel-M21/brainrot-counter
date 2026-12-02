package com.brainrotcounter.app.domain.detection

import com.brainrotcounter.app.domain.DetectionConfig

enum class DetectionConfidence {
    HIGH,
    MEDIUM,
    LOW
}

data class DetectionResult(
    val inReels: Boolean,
    val layer: Int, // 1..4 (or 0 if not in short-form)
    val confidence: DetectionConfidence,
    val matchedId: String? = null,
    val reason: String = "",
    val app: ShortFormApp = ShortFormApp.INSTAGRAM
)

interface Clock {
    fun currentTimeMillis(): Long
}

object SystemClock : Clock {
    override fun currentTimeMillis(): Long = System.currentTimeMillis()
}

/**
 * Layered Short-Form Screen Detector (Instagram Reels, TikTok, YouTube Shorts).
 *
 * Layer 1: Known IDs (HIGH confidence) - Match must be visible and cover >= 70% height and >= 80% width.
 * Layer 2: Structural (MEDIUM/LOW confidence) - Visible, scrollable ViewPager2/RecyclerView node passing profile structural & exclusion rules.
 * Layer 3: Learned IDs (MEDIUM confidence) - Matches validated package-scoped learned IDs.
 * Layer 4: Time fallback (LOW confidence) - When structural/ID layers do not match.
 *
 * Battery & Throttling:
 * - Leading-edge throttle with trailing run (250 ms), keyed per app.
 * - Depth <= 8, node budget <= 200 nodes.
 * - Never reads text or contentDescription.
 */
class ReelsScreenDetector(
    private val knownIds: List<String> = DetectionConfig.REELS_CONTAINER_VIEW_IDS,
    private val learnedIdsSupplier: () -> Set<String> = { emptySet() },
    private val learnedIdsByPackageSupplier: ((String) -> Set<String>)? = null,
    private val clock: Clock = SystemClock,
    private val screenWidthSupplier: () -> Int = { 1080 },
    private val screenHeightSupplier: () -> Int = { 2400 }
) {

    companion object {
        const val THROTTLE_MS = 250L
        const val MAX_DEPTH = 8
        const val MAX_NODE_BUDGET = 200
    }

    private val defaultInstagramProfile = AppDetectionProfiles.INSTAGRAM.copy(knownIds = knownIds)

    private var cachedApp: ShortFormApp? = null
    private var cachedResult: DetectionResult? = null
    private var lastInspectionTimeMs: Long = 0L
    private var hasPendingTrailingRun: Boolean = false

    fun detectScreen(rootSupplier: () -> AccessibleNode?): DetectionResult =
        detectScreen(defaultInstagramProfile, null, rootSupplier)

    fun detectScreen(
        profile: AppDetectionProfile,
        activePackage: String? = null,
        rootSupplier: () -> AccessibleNode?
    ): DetectionResult {
        val now = clock.currentTimeMillis()
        val timeSinceLast = now - lastInspectionTimeMs

        if (cachedApp == profile.app && timeSinceLast < THROTTLE_MS && cachedResult != null) {
            hasPendingTrailingRun = true
            return cachedResult!!
        }

        val root = rootSupplier()
        return try {
            val pkg = activePackage ?: profile.packageNames.first()
            val result = executeTreeInspection(profile, pkg, root)
            cachedApp = profile.app
            cachedResult = result
            lastInspectionTimeMs = now
            hasPendingTrailingRun = false
            result
        } finally {
            root?.recycle()
        }
    }

    fun forceInspect(rootSupplier: () -> AccessibleNode?): DetectionResult =
        forceInspect(defaultInstagramProfile, null, rootSupplier)

    fun forceInspect(
        profile: AppDetectionProfile,
        activePackage: String? = null,
        rootSupplier: () -> AccessibleNode?
    ): DetectionResult {
        val root = rootSupplier()
        return try {
            val pkg = activePackage ?: profile.packageNames.first()
            val result = executeTreeInspection(profile, pkg, root)
            cachedApp = profile.app
            cachedResult = result
            lastInspectionTimeMs = clock.currentTimeMillis()
            hasPendingTrailingRun = false
            result
        } finally {
            root?.recycle()
        }
    }

    fun pollTrailingRun(rootSupplier: () -> AccessibleNode?): DetectionResult? =
        pollTrailingRun(defaultInstagramProfile, null, rootSupplier)

    fun pollTrailingRun(
        profile: AppDetectionProfile,
        activePackage: String? = null,
        rootSupplier: () -> AccessibleNode?
    ): DetectionResult? {
        val now = clock.currentTimeMillis()
        if (hasPendingTrailingRun && cachedApp == profile.app && (now - lastInspectionTimeMs) >= THROTTLE_MS) {
            return detectScreen(profile, activePackage, rootSupplier)
        }
        return null
    }

    private fun executeTreeInspection(
        profile: AppDetectionProfile,
        activePackage: String,
        root: AccessibleNode?
    ): DetectionResult {
        if (root == null) {
            return DetectionResult(
                inReels = false,
                layer = 0,
                confidence = DetectionConfidence.LOW,
                reason = "Null root node",
                app = profile.app
            )
        }

        val screenW = screenWidthSupplier().coerceAtLeast(1)
        val screenH = screenHeightSupplier().coerceAtLeast(1)
        val inspectionContext = InspectionContext(
            screenWidth = screenW,
            screenHeight = screenH,
            nodeCount = 0
        )

        val learnedIds = learnedIdsByPackageSupplier?.invoke(activePackage)
            ?: if (profile.app == ShortFormApp.INSTAGRAM) learnedIdsSupplier() else emptySet()

        var layer1Match: String? = null
        var layer2CandidateId: String? = null
        var layer3Match: String? = null
        var isExcludedByNonReelsPattern = false

        val rules = profile.structuralRules

        walkTree(root, depth = 0, context = inspectionContext) { node ->
            val bounds = node.boundsInScreen
            val widthRatio = bounds.width.toFloat() / screenW
            val heightRatio = bounds.height.toFloat() / screenH
            val viewId = node.viewIdResourceName?.lowercase()
            val className = node.className.orEmpty()

            if (viewId != null) {
                for (exclusion in profile.exclusionIds) {
                    if (viewId.contains(exclusion.lowercase())) {
                        isExcludedByNonReelsPattern = true
                    }
                }
            }

            // Layer 1: Known IDs
            if (layer1Match == null && node.isVisibleToUser && widthRatio >= 0.80f && heightRatio >= 0.70f) {
                if (viewId != null) {
                    for (known in profile.knownIds) {
                        if (viewId.contains(known.lowercase())) {
                            layer1Match = node.viewIdResourceName
                            break
                        }
                    }
                }
            }

            // Layer 3: Package-Scoped Learned IDs
            if (layer3Match == null && node.isVisibleToUser && widthRatio >= 0.80f && heightRatio >= 0.70f) {
                if (viewId != null) {
                    for (lid in learnedIds) {
                        if (viewId.contains(lid.lowercase())) {
                            layer3Match = node.viewIdResourceName
                            break
                        }
                    }
                }
            }

            // Layer 2: Structural Match
            if (layer2CandidateId == null &&
                node.isVisibleToUser &&
                node.isScrollable &&
                widthRatio >= rules.minWidthRatio &&
                heightRatio >= rules.minHeightRatio
            ) {
                val isPagerOrRecycler =
                    (rules.allowViewPager && className.contains("ViewPager", ignoreCase = true)) ||
                    (rules.allowRecyclerView && className.contains("RecyclerView", ignoreCase = true)) ||
                    (rules.allowViewGroup && className.contains("ViewGroup", ignoreCase = true))

                if (isPagerOrRecycler) {
                    layer2CandidateId = node.viewIdResourceName ?: "structural_full_screen_pager"
                }
            }
        }

        if (layer1Match != null) {
            return DetectionResult(
                inReels = true,
                layer = 1,
                confidence = DetectionConfidence.HIGH,
                matchedId = layer1Match,
                reason = "Matched confirmed ${profile.app.displayName} ID: $layer1Match",
                app = profile.app
            )
        }

        if (layer2CandidateId != null && !isExcludedByNonReelsPattern) {
            return DetectionResult(
                inReels = true,
                layer = 2,
                confidence = DetectionConfidence.MEDIUM,
                matchedId = layer2CandidateId,
                reason = "Matched full-screen scrollable pager structure: $layer2CandidateId",
                app = profile.app
            )
        }

        if (layer3Match != null) {
            return DetectionResult(
                inReels = true,
                layer = 3,
                confidence = DetectionConfidence.MEDIUM,
                matchedId = layer3Match,
                reason = "Matched learned ${profile.app.displayName} ID: $layer3Match",
                app = profile.app
            )
        }

        return DetectionResult(
            inReels = false,
            layer = 4,
            confidence = DetectionConfidence.LOW,
            reason = if (isExcludedByNonReelsPattern) {
                "Matched non-short-form exclusion pattern for ${profile.app.displayName}"
            } else {
                "No ${profile.app.displayName} ID or full-screen pager structure found"
            },
            app = profile.app
        )
    }

    private class InspectionContext(
        val screenWidth: Int,
        val screenHeight: Int,
        var nodeCount: Int
    )

    private fun walkTree(
        node: AccessibleNode,
        depth: Int,
        context: InspectionContext,
        visitor: (AccessibleNode) -> Unit
    ) {
        context.nodeCount++
        visitor(node)

        if (depth >= MAX_DEPTH || context.nodeCount >= MAX_NODE_BUDGET) {
            return
        }

        val childCount = node.childCount
        for (i in 0 until childCount) {
            val child = node.getChild(i) ?: continue
            try {
                walkTree(child, depth + 1, context, visitor)
            } finally {
                child.recycle()
            }
        }
    }
}
