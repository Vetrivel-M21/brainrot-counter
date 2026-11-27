package com.brainrotcounter.app.domain.detection

import android.graphics.Rect
import com.brainrotcounter.app.domain.DetectionConfig

enum class DetectionConfidence {
    HIGH,
    MEDIUM,
    LOW
}

data class DetectionResult(
    val inReels: Boolean,
    val layer: Int, // 1..4 (or 0 if not in Reels)
    val confidence: DetectionConfidence,
    val matchedId: String? = null,
    val reason: String = ""
)

interface Clock {
    fun currentTimeMillis(): Long
}

object SystemClock : Clock {
    override fun currentTimeMillis(): Long = System.currentTimeMillis()
}

/**
 * Layered "In Reels" Screen Detector.
 *
 * Layer 1: Known IDs (HIGH confidence) - Match must be visible and cover >= 70% height and >= 80% width.
 * Layer 2: Structural (MEDIUM/LOW confidence) - Visible, scrollable ViewPager2/RecyclerView node >= 85% width and height passing exclusion rules.
 * Layer 3: Learned IDs (MEDIUM confidence) - Matches validated learned IDs.
 * Layer 4: Time fallback (LOW confidence) - When structural/ID layers do not match.
 *
 * Battery & Throttling:
 * - Leading-edge throttle with trailing run (250 ms).
 * - Caches last result for 250 ms (never walks tree twice per event).
 * - Depth <= 8, node budget <= 200 nodes.
 * - 100% unit-testable via AccessibleNode abstraction.
 */
class ReelsScreenDetector(
    private val knownIds: List<String> = DetectionConfig.REELS_CONTAINER_VIEW_IDS,
    private val learnedIdsSupplier: () -> Set<String> = { emptySet() },
    private val clock: Clock = SystemClock,
    private val screenWidthSupplier: () -> Int = { 1080 },
    private val screenHeightSupplier: () -> Int = { 2400 }
) {

    companion object {
        const val THROTTLE_MS = 250L
        const val MAX_DEPTH = 8
        const val MAX_NODE_BUDGET = 200

        // Home feed, explore, and stories structural exclusion patterns
        private val EXCLUSION_VIEW_ID_SUBSTRINGS = listOf(
            "feed_recycler_view",
            "main_feed",
            "action_bar_container",
            "tab_bar",
            "explore_grid",
            "search_results",
            "reel_viewer_tall_story_container",
            "story_progress_bar"
        )
    }

    private var cachedResult: DetectionResult? = null
    private var lastInspectionTimeMs: Long = 0L
    private var hasPendingTrailingRun: Boolean = false

    /**
     * Inspects active window tree to detect if current screen is Instagram Reels.
     * Uses leading-edge throttle with trailing run at 250 ms.
     */
    fun detectScreen(rootSupplier: () -> AccessibleNode?): DetectionResult {
        val now = clock.currentTimeMillis()
        val timeSinceLast = now - lastInspectionTimeMs

        // If within 250ms throttle window, return cached result and mark trailing run pending
        if (timeSinceLast < THROTTLE_MS && cachedResult != null) {
            hasPendingTrailingRun = true
            return cachedResult!!
        }

        // Window elapsed or first call: execute tree inspection
        val root = rootSupplier()
        return try {
            val result = executeTreeInspection(root)
            cachedResult = result
            lastInspectionTimeMs = now
            hasPendingTrailingRun = false
            result
        } finally {
            root?.recycle()
        }
    }

    /**
     * Force a fresh inspection bypassing the throttle cache (useful for tests or window state transitions).
     */
    fun forceInspect(rootSupplier: () -> AccessibleNode?): DetectionResult {
        val root = rootSupplier()
        return try {
            val result = executeTreeInspection(root)
            cachedResult = result
            lastInspectionTimeMs = clock.currentTimeMillis()
            hasPendingTrailingRun = false
            result
        } finally {
            root?.recycle()
        }
    }

    /**
     * Evaluates trailing run if pending and 250ms has elapsed.
     */
    fun pollTrailingRun(rootSupplier: () -> AccessibleNode?): DetectionResult? {
        val now = clock.currentTimeMillis()
        if (hasPendingTrailingRun && (now - lastInspectionTimeMs) >= THROTTLE_MS) {
            return detectScreen(rootSupplier)
        }
        return null
    }

    private fun executeTreeInspection(root: AccessibleNode?): DetectionResult {
        if (root == null) {
            return DetectionResult(
                inReels = false,
                layer = 0,
                confidence = DetectionConfidence.LOW,
                reason = "Null root node"
            )
        }

        val screenW = screenWidthSupplier().coerceAtLeast(1)
        val screenH = screenHeightSupplier().coerceAtLeast(1)

        val inspectionContext = InspectionContext(
            screenWidth = screenW,
            screenHeight = screenH,
            nodeCount = 0
        )

        // Traversal state
        var layer1Match: String? = null
        var layer2CandidateId: String? = null
        var layer3Match: String? = null
        var isExcludedByNonReelsPattern = false

        walkTree(root, depth = 0, context = inspectionContext) { node ->
            val bounds = node.boundsInScreen
            val widthRatio = bounds.width.toFloat() / screenW
            val heightRatio = bounds.height.toFloat() / screenH
            val viewId = node.viewIdResourceName?.lowercase()
            val className = node.className.orEmpty()

            // Check exclusion patterns
            if (viewId != null) {
                for (exclusion in EXCLUSION_VIEW_ID_SUBSTRINGS) {
                    if (viewId.contains(exclusion)) {
                        isExcludedByNonReelsPattern = true
                    }
                }
            }

            // Layer 1: Known IDs (Confirmed in Step 1)
            // Must be visible, cover >= 70% height and >= 80% width
            if (layer1Match == null && node.isVisibleToUser && widthRatio >= 0.80f && heightRatio >= 0.70f) {
                if (viewId != null) {
                    for (known in knownIds) {
                        if (viewId.contains(known.lowercase())) {
                            layer1Match = node.viewIdResourceName
                            break
                        }
                    }
                }
            }

            // Layer 3: Learned IDs
            if (layer3Match == null && node.isVisibleToUser && widthRatio >= 0.80f && heightRatio >= 0.70f) {
                if (viewId != null) {
                    val learned = learnedIdsSupplier()
                    for (lid in learned) {
                        if (viewId.contains(lid.lowercase())) {
                            layer3Match = node.viewIdResourceName
                            break
                        }
                    }
                }
            }

            // Layer 2: Structural Match
            // Visible, scrollable ViewPager2/RecyclerView-like node covering >= 85% width and height
            if (layer2CandidateId == null &&
                node.isVisibleToUser &&
                node.isScrollable &&
                widthRatio >= 0.85f &&
                heightRatio >= 0.85f
            ) {
                val isPagerOrRecycler = className.contains("ViewPager", ignoreCase = true) ||
                        className.contains("RecyclerView", ignoreCase = true) ||
                        className.contains("ViewGroup", ignoreCase = true)

                if (isPagerOrRecycler) {
                    layer2CandidateId = node.viewIdResourceName ?: "structural_full_screen_pager"
                }
            }
        }

        // Decide in priority order: Layer 1 -> Layer 2 -> Layer 3 -> Layer 4
        if (layer1Match != null) {
            return DetectionResult(
                inReels = true,
                layer = 1,
                confidence = DetectionConfidence.HIGH,
                matchedId = layer1Match,
                reason = "Matched confirmed Reels ID: $layer1Match"
            )
        }

        if (layer2CandidateId != null && !isExcludedByNonReelsPattern) {
            return DetectionResult(
                inReels = true,
                layer = 2,
                confidence = DetectionConfidence.MEDIUM,
                matchedId = layer2CandidateId,
                reason = "Matched full-screen scrollable pager structure: $layer2CandidateId"
            )
        }

        if (layer3Match != null) {
            return DetectionResult(
                inReels = true,
                layer = 3,
                confidence = DetectionConfidence.MEDIUM,
                matchedId = layer3Match,
                reason = "Matched learned Reels ID: $layer3Match"
            )
        }

        // Layer 4: Fallback (No ID or structure match)
        return DetectionResult(
            inReels = false,
            layer = 4,
            confidence = DetectionConfidence.LOW,
            reason = if (isExcludedByNonReelsPattern) "Matched non-Reels exclusion pattern" else "No Reels ID or full-screen pager structure found"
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

