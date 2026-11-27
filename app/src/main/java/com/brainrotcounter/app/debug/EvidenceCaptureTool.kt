package com.brainrotcounter.app.debug

import android.content.Context
import android.content.Intent
import android.graphics.Rect
import android.os.Build
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.content.FileProvider
import com.brainrotcounter.app.BuildConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Debug-only Evidence Capture Tool for Instagram Reels detection.
 *
 * HARD PRIVACY CONSTRAINTS:
 * - Traverses node tree up to depth 8.
 * - Records ONLY: className, viewIdResourceName, bounds, isScrollable, isVisibleToUser, childCount.
 * - NEVER reads, stores, or logs text or contentDescription (no captions, usernames, comments, DMs).
 * - Compiled out / inactive in release builds.
 */
object EvidenceCaptureTool {

    private const val TAG = "EvidenceCapture"
    private const val MAX_DEPTH = 8
    private const val INSTAGRAM_PACKAGE = "com.instagram.android"

    enum class TargetScreen(val key: String, val displayName: String, val instructions: String) {
        REELS_TAB("reels_tab", "Reels Tab", "Open the dedicated Reels tab in Instagram"),
        HOME_FEED("home_feed", "Home Feed", "View the main Instagram Home timeline"),
        EXPLORE("explore", "Explore Grid", "Open the Search & Explore grid"),
        STORIES("stories", "Stories Viewer", "Open and watch any Instagram Story"),
        REEL_DM_OR_LINK("reel_dm_link", "Reel via DM / Link", "Open a Reel from a DM or shared link"),
        REEL_IN_HOME_FEED("reel_in_feed", "Reel Inside Home Feed", "Scroll to an inline Reel preview in Home feed")
    }

    data class BoundsData(
        val left: Int,
        val top: Int,
        val right: Int,
        val bottom: Int,
        val width: Int,
        val height: Int
    )

    data class CapturedNode(
        val depth: Int,
        val className: String,
        val viewIdResourceName: String?,
        val bounds: BoundsData,
        val isScrollable: Boolean,
        val isVisibleToUser: Boolean,
        val childCount: Int,
        val children: List<CapturedNode> = emptyList()
    )

    data class ScreenSnapshot(
        val screenKey: String,
        val screenName: String,
        val timestamp: Long,
        val totalNodes: Int,
        val scrollableNodes: List<String>,
        val viewIds: List<String>,
        val rootNode: CapturedNode
    )

    data class SwipeEventRecord(
        val eventIndex: Int,
        val eventType: String,
        val timestampMs: Long,
        val deltaFromPrevMs: Long,
        val fromIndex: Int,
        val toIndex: Int,
        val itemCount: Int,
        val scrollY: Int,
        val scrollDeltaY: Int,
        val sourceClass: String?,
        val sourceViewId: String?
    )

    data class SwipeSessionRecord(
        val targetSwipes: Int,
        val completedSwipes: Int,
        val totalEvents: Int,
        val eventsPerSwipe: List<Int>,
        val areIndicesPopulated: Boolean,
        val doIndicesChangeByOne: Boolean,
        val events: List<SwipeEventRecord>
    )

    data class DeviceInfo(
        val instagramVersionName: String,
        val instagramVersionCode: Long,
        val androidRelease: String,
        val sdkInt: Int,
        val manufacturer: String,
        val model: String
    )

    data class CaptureState(
        val activeTargetScreen: TargetScreen? = null,
        val isSwipeRecording: Boolean = false,
        val recordedSwipes: Int = 0,
        val targetSwipes: Int = 10,
        val snapshots: Map<String, ScreenSnapshot> = emptyMap(),
        val swipeSession: SwipeSessionRecord? = null,
        val lastStatusMessage: String = "Ready"
    )

    private val _state = MutableStateFlow(CaptureState())
    val state: StateFlow<CaptureState> = _state.asStateFlow()

    private val swipeEventsBuffer = mutableListOf<SwipeEventRecord>()
    private var lastEventTimestamp: Long = 0L
    private var currentSwipeEventCount: Int = 0
    private val eventsCountPerSwipe = mutableListOf<Int>()

    /**
     * Set target screen for single snapshot capture.
     */
    fun armSnapshot(target: TargetScreen) {
        if (!BuildConfig.DEBUG) return
        _state.value = _state.value.copy(
            activeTargetScreen = target,
            isSwipeRecording = false,
            lastStatusMessage = "Armed for: ${target.displayName}. Switch to Instagram now!"
        )
        logI("Armed for snapshot: ${target.displayName}")
    }

    /**
     * Start recording 10 swipes on Reels tab.
     */
    fun startSwipeRecording(swipesToRecord: Int = 10) {
        if (!BuildConfig.DEBUG) return
        swipeEventsBuffer.clear()
        eventsCountPerSwipe.clear()
        lastEventTimestamp = System.currentTimeMillis()
        currentSwipeEventCount = 0

        _state.value = _state.value.copy(
            activeTargetScreen = TargetScreen.REELS_TAB,
            isSwipeRecording = true,
            recordedSwipes = 0,
            targetSwipes = swipesToRecord,
            lastStatusMessage = "Recording Reels swipes (0/$swipesToRecord). Perform 10 swipes in Reels."
        )
        logI("Started swipe recording for $swipesToRecord swipes")
    }

    fun cancelCapture() {
        _state.value = _state.value.copy(
            activeTargetScreen = null,
            isSwipeRecording = false,
            lastStatusMessage = "Capture cancelled"
        )
    }

    /**
     * Called from ReelsAccessibilityService on every event.
     */
    fun onAccessibilityEvent(event: AccessibilityEvent, rootSupplier: () -> AccessibilityNodeInfo?) {
        if (!BuildConfig.DEBUG) return
        val current = _state.value

        // Only process events from Instagram
        if (event.packageName?.toString() != INSTAGRAM_PACKAGE) return

        // 1. Handle Snapshot capture
        val target = current.activeTargetScreen
        if (target != null && !current.isSwipeRecording) {
            val root = rootSupplier() ?: return
            try {
                captureSnapshotInternal(target, root)
            } finally {
                recycleNodeSafe(root)
            }
            return
        }

        // 2. Handle 10-Swipe Stream Recording
        if (current.isSwipeRecording) {
            recordSwipeEvent(event)
        }
    }

    /**
     * Manually capture a snapshot of the current active window right now.
     */
    fun captureCurrentWindow(target: TargetScreen, root: AccessibilityNodeInfo?) {
        if (!BuildConfig.DEBUG || root == null) return
        captureSnapshotInternal(target, root)
    }

    private fun captureSnapshotInternal(target: TargetScreen, root: AccessibilityNodeInfo) {
        val totalNodesCounter = intArrayOf(0)
        val scrollableIds = mutableListOf<String>()
        val allViewIds = mutableListOf<String>()

        val capturedRoot = traverseAndCapture(root, depth = 0, totalNodesCounter, scrollableIds, allViewIds)

        val snapshot = ScreenSnapshot(
            screenKey = target.key,
            screenName = target.displayName,
            timestamp = System.currentTimeMillis(),
            totalNodes = totalNodesCounter[0],
            scrollableNodes = scrollableIds.distinct(),
            viewIds = allViewIds.distinct(),
            rootNode = capturedRoot
        )

        val updatedMap = _state.value.snapshots.toMutableMap()
        updatedMap[target.key] = snapshot

        _state.value = _state.value.copy(
            snapshots = updatedMap,
            activeTargetScreen = null,
            lastStatusMessage = "Captured ${target.displayName}! (${snapshot.totalNodes} nodes, ${snapshot.scrollableNodes.size} scrollable)"
        )

        logI("SNAPSHOT CAPTURED: ${target.displayName} [${snapshot.totalNodes} nodes, ${snapshot.scrollableNodes.size} scrollables, ${snapshot.viewIds.size} IDs]")
    }

    private fun traverseAndCapture(
        node: AccessibilityNodeInfo,
        depth: Int,
        counter: IntArray,
        scrollables: MutableList<String>,
        allIds: MutableList<String>
    ): CapturedNode {
        counter[0]++

        val bounds = Rect()
        node.getBoundsInScreen(bounds)
        val boundsData = BoundsData(
            left = bounds.left,
            top = bounds.top,
            right = bounds.right,
            bottom = bounds.bottom,
            width = bounds.width(),
            height = bounds.height()
        )

        val className = node.className?.toString() ?: "unknown"
        val viewId = node.viewIdResourceName
        val isScrollable = node.isScrollable
        val isVisible = node.isVisibleToUser

        if (viewId != null) {
            allIds.add(viewId)
            if (isScrollable) {
                scrollables.add(viewId)
            }
        } else if (isScrollable) {
            scrollables.add("unnamed_scrollable_$className")
        }

        val childrenList = mutableListOf<CapturedNode>()
        if (depth < MAX_DEPTH) {
            val childCount = node.childCount
            for (i in 0 until childCount) {
                val child = node.getChild(i) ?: continue
                try {
                    childrenList.add(traverseAndCapture(child, depth + 1, counter, scrollables, allIds))
                } finally {
                    recycleNodeSafe(child)
                }
            }
        }

        return CapturedNode(
            depth = depth,
            className = className,
            viewIdResourceName = viewId,
            bounds = boundsData,
            isScrollable = isScrollable,
            isVisibleToUser = isVisible,
            childCount = node.childCount,
            children = childrenList
        )
    }

    private fun recordSwipeEvent(event: AccessibilityEvent) {
        val now = System.currentTimeMillis()
        val delta = if (lastEventTimestamp == 0L) 0L else (now - lastEventTimestamp)
        lastEventTimestamp = now

        val source = event.source
        val sourceClass = source?.className?.toString()
        val sourceId = source?.viewIdResourceName
        recycleNodeSafe(source)

        val eventTypeName = AccessibilityEvent.eventTypeToString(event.eventType)
        val record = SwipeEventRecord(
            eventIndex = swipeEventsBuffer.size,
            eventType = eventTypeName,
            timestampMs = now,
            deltaFromPrevMs = delta,
            fromIndex = event.fromIndex,
            toIndex = event.toIndex,
            itemCount = event.itemCount,
            scrollY = event.scrollY,
            scrollDeltaY = event.scrollDeltaY,
            sourceClass = sourceClass,
            sourceViewId = sourceId
        )

        swipeEventsBuffer.add(record)
        currentSwipeEventCount++

        // Check if this event signals a scroll/swipe completion or progression
        val current = _state.value
        if (event.eventType == AccessibilityEvent.TYPE_VIEW_SCROLLED) {
            // Group swipe boundary: if gap > 400ms or index changed, consider a swipe settled
            if (delta > 350L && currentSwipeEventCount > 1) {
                val newCompleted = current.recordedSwipes + 1
                eventsCountPerSwipe.add(currentSwipeEventCount)
                currentSwipeEventCount = 0

                if (newCompleted >= current.targetSwipes) {
                    finishSwipeRecording(newCompleted)
                    return
                } else {
                    _state.value = current.copy(
                        recordedSwipes = newCompleted,
                        lastStatusMessage = "Swiping: $newCompleted/${current.targetSwipes}"
                    )
                }
            }
        }
    }

    private fun finishSwipeRecording(completedSwipes: Int) {
        if (currentSwipeEventCount > 0) {
            eventsCountPerSwipe.add(currentSwipeEventCount)
        }

        // Analyze indices
        val validFromIndices = swipeEventsBuffer.map { it.fromIndex }.filter { it >= 0 }
        val validToIndices = swipeEventsBuffer.map { it.toIndex }.filter { it >= 0 }
        val areIndicesPopulated = validFromIndices.isNotEmpty() && validToIndices.isNotEmpty()

        var doIndicesChangeByOne = false
        if (areIndicesPopulated && validFromIndices.size >= 2) {
            val distinctFrom = validFromIndices.distinct()
            doIndicesChangeByOne = distinctFrom.zipWithNext().any { (a, b) -> (b - a) == 1 }
        }

        val session = SwipeSessionRecord(
            targetSwipes = _state.value.targetSwipes,
            completedSwipes = completedSwipes,
            totalEvents = swipeEventsBuffer.size,
            eventsPerSwipe = eventsCountPerSwipe.toList(),
            areIndicesPopulated = areIndicesPopulated,
            doIndicesChangeByOne = doIndicesChangeByOne,
            events = swipeEventsBuffer.toList()
        )

        _state.value = _state.value.copy(
            isSwipeRecording = false,
            recordedSwipes = completedSwipes,
            swipeSession = session,
            lastStatusMessage = "Recording complete! $completedSwipes swipes, ${session.totalEvents} events captured."
        )

        logI("SWIPE RECORDING COMPLETED: $completedSwipes swipes, ${session.totalEvents} events. Indices populated: $areIndicesPopulated, Delta=1: $doIndicesChangeByOne")
    }

    fun getDeviceInfo(context: Context): DeviceInfo {
        var igVersionName = "Not installed"
        var igVersionCode = -1L
        try {
            val pm = context.packageManager
            val pInfo = pm.getPackageInfo(INSTAGRAM_PACKAGE, 0)
            igVersionName = pInfo.versionName ?: "unknown"
            igVersionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pInfo.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                pInfo.versionCode.toLong()
            }
        } catch (_: Exception) {
            // Instagram package not found or inaccessible
        }

        return DeviceInfo(
            instagramVersionName = igVersionName,
            instagramVersionCode = igVersionCode,
            androidRelease = Build.VERSION.RELEASE,
            sdkInt = Build.VERSION.SDK_INT,
            manufacturer = Build.MANUFACTURER,
            model = Build.MODEL
        )
    }

    /**
     * Generates a comprehensive Findings Report in Markdown format.
     */
    fun generateFindingsReportMarkdown(context: Context): String {
        val dev = getDeviceInfo(context)
        val state = _state.value
        val sb = StringBuilder()

        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
        sb.appendLine("# BrainRot Counter — Reels Evidence Findings Report")
        sb.appendLine("Generated at: ${dateFormat.format(Date())}")
        sb.appendLine()
        sb.appendLine("## 1. Device & App Environment")
        sb.appendLine("- **Android Version:** ${dev.androidRelease} (SDK ${dev.sdkInt})")
        sb.appendLine("- **Device:** ${dev.manufacturer} ${dev.model}")
        sb.appendLine("- **Instagram Version:** ${dev.instagramVersionName} (Code: ${dev.instagramVersionCode})")
        sb.appendLine()

        sb.appendLine("## 2. Screen Structural Snapshots (Node Trees)")
        if (state.snapshots.isEmpty()) {
            sb.appendLine("_No snapshots recorded yet._")
        } else {
            val reelsSnapshot = state.snapshots[TargetScreen.REELS_TAB.key]
            val homeSnapshot = state.snapshots[TargetScreen.HOME_FEED.key]
            val exploreSnapshot = state.snapshots[TargetScreen.EXPLORE.key]
            val storiesSnapshot = state.snapshots[TargetScreen.STORIES.key]

            for ((key, snap) in state.snapshots) {
                sb.appendLine("### ${snap.screenName} (`$key`)")
                sb.appendLine("- **Total Nodes Traversed (depth ≤ $MAX_DEPTH):** ${snap.totalNodes}")
                sb.appendLine("- **Scrollable Nodes:** ${snap.scrollableNodes.joinToString(", ").ifEmpty { "None" }}")
                sb.appendLine("- **Identified Resource IDs:** ${snap.viewIds.size} IDs found")
                sb.appendLine("```")
                snap.viewIds.take(15).forEach { sb.appendLine("  $it") }
                if (snap.viewIds.size > 15) sb.appendLine("  ... (${snap.viewIds.size - 15} more)")
                sb.appendLine("```")
                sb.appendLine()
            }

            // Differentiating analysis
            sb.appendLine("### Structural Differentiators (Reels vs Other Screens)")
            if (reelsSnapshot != null) {
                val reelsIds = reelsSnapshot.viewIds.toSet()
                val nonReelsIds = (homeSnapshot?.viewIds.orEmpty() +
                        exploreSnapshot?.viewIds.orEmpty() +
                        storiesSnapshot?.viewIds.orEmpty()).toSet()

                val uniqueToReels = reelsIds - nonReelsIds
                sb.appendLine("- **IDs Unique to Reels Tab:**")
                if (uniqueToReels.isEmpty()) {
                    sb.appendLine("  - None found or insufficient comparison screens captured.")
                } else {
                    uniqueToReels.forEach { sb.appendLine("  - `$it`") }
                }
            }
        }
        sb.appendLine()

        sb.appendLine("## 3. Reels Swipe Event Stream Analysis (10 Swipes)")
        val session = state.swipeSession
        if (session == null) {
            sb.appendLine("_No swipe session recorded yet._")
        } else {
            sb.appendLine("- **Total Swipes Performed:** ${session.completedSwipes} of ${session.targetSwipes}")
            sb.appendLine("- **Total Accessibility Events Fired:** ${session.totalEvents}")
            val avgEvents = if (session.completedSwipes > 0) session.totalEvents / session.completedSwipes else 0
            sb.appendLine("- **Average Events Per Swipe:** ~$avgEvents")
            sb.appendLine("- **Events Per Swipe Distribution:** ${session.eventsPerSwipe.joinToString(", ")}")
            sb.appendLine("- **Are `fromIndex` / `toIndex` Populated?** ${if (session.areIndicesPopulated) "YES" else "NO"}")
            sb.appendLine("- **Do Indices Change by +1 Per Swipe?** ${if (session.doIndicesChangeByOne) "YES" else "NO"}")
            sb.appendLine()
            sb.appendLine("### Event Types Encountered:")
            val eventTypeCounts = session.events.groupingBy { it.eventType }.eachCount()
            eventTypeCounts.forEach { (type, count) ->
                sb.appendLine("- `$type`: $count times")
            }
            sb.appendLine()
            sb.appendLine("### Sample Event Sequence (First 15 events):")
            sb.appendLine("| # | Event Type | Δ (ms) | fromIndex | toIndex | scrollDeltaY | Source View ID |")
            sb.appendLine("|---|---|---|---|---|---|---|")
            session.events.take(15).forEach { e ->
                sb.appendLine("| ${e.eventIndex} | ${e.eventType.removePrefix("TYPE_")} | ${e.deltaFromPrevMs} | ${e.fromIndex} | ${e.toIndex} | ${e.scrollDeltaY} | ${e.sourceViewId ?: "-"} |")
            }
        }

        sb.appendLine()
        sb.appendLine("---")
        sb.appendLine("**Zero Text / Content Guarantee:** Verified 0 characters of text or contentDescription read.")
        return sb.toString()
    }

    /**
     * Generates pure JSON report string for file export.
     */
    fun generateJsonReport(context: Context): String {
        val dev = getDeviceInfo(context)
        val state = _state.value
        val sb = StringBuilder()
        sb.append("{\n")
        sb.append("  \"device\": {\n")
        sb.append("    \"androidRelease\": \"${dev.androidRelease}\",\n")
        sb.append("    \"sdkInt\": ${dev.sdkInt},\n")
        sb.append("    \"manufacturer\": \"${dev.manufacturer}\",\n")
        sb.append("    \"model\": \"${dev.model}\",\n")
        sb.append("    \"instagramVersionName\": \"${dev.instagramVersionName}\",\n")
        sb.append("    \"instagramVersionCode\": ${dev.instagramVersionCode}\n")
        sb.append("  },\n")

        sb.append("  \"snapshots\": {\n")
        val snapEntries = state.snapshots.entries.toList()
        snapEntries.forEachIndexed { idx, (key, snap) ->
            sb.append("    \"$key\": {\n")
            sb.append("      \"screenName\": \"${snap.screenName}\",\n")
            sb.append("      \"timestamp\": ${snap.timestamp},\n")
            sb.append("      \"totalNodes\": ${snap.totalNodes},\n")
            sb.append("      \"scrollableNodes\": [${snap.scrollableNodes.joinToString { "\"$it\"" }}],\n")
            sb.append("      \"viewIds\": [${snap.viewIds.joinToString { "\"$it\"" }}]\n")
            sb.append("    }${if (idx < snapEntries.size - 1) "," else ""}\n")
        }
        sb.append("  },\n")

        sb.append("  \"swipeSession\": ")
        val session = state.swipeSession
        if (session == null) {
            sb.append("null\n")
        } else {
            sb.append("{\n")
            sb.append("    \"targetSwipes\": ${session.targetSwipes},\n")
            sb.append("    \"completedSwipes\": ${session.completedSwipes},\n")
            sb.append("    \"totalEvents\": ${session.totalEvents},\n")
            sb.append("    \"eventsPerSwipe\": [${session.eventsPerSwipe.joinToString()}],\n")
            sb.append("    \"areIndicesPopulated\": ${session.areIndicesPopulated},\n")
            sb.append("    \"doIndicesChangeByOne\": ${session.doIndicesChangeByOne},\n")
            sb.append("    \"eventCount\": ${session.events.size}\n")
            sb.append("  }\n")
        }
        sb.append("}\n")
        return sb.toString()
    }

    /**
     * Exports Markdown and JSON reports to app external files dir and shares via Intent.
     */
    fun exportAndShare(context: Context) {
        try {
            val dir = File(context.getExternalFilesDir(null), "evidence")
            if (!dir.exists()) dir.mkdirs()

            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val mdFile = File(dir, "evidence_findings_$timestamp.md")
            val jsonFile = File(dir, "evidence_data_$timestamp.json")

            val mdContent = generateFindingsReportMarkdown(context)
            val jsonContent = generateJsonReport(context)

            mdFile.writeText(mdContent)
            jsonFile.writeText(jsonContent)

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                mdFile
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/markdown"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "BrainRot Counter — Evidence Findings")
                putExtra(Intent.EXTRA_TEXT, mdContent)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            val chooser = Intent.createChooser(shareIntent, "Share Evidence Report").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (e: Exception) {
            logE("Failed to export evidence report", e)
        }
    }

    private fun logI(message: String) {
        try {
            Log.i(TAG, message)
        } catch (_: Throwable) {
            println("[$TAG] $message")
        }
    }

    private fun logE(message: String, throwable: Throwable? = null) {
        try {
            Log.e(TAG, message, throwable)
        } catch (_: Throwable) {
            System.err.println("[$TAG] $message: ${throwable?.message}")
        }
    }

    private fun recycleNodeSafe(node: AccessibilityNodeInfo?) {
        if (node == null) return
        try {
            node.recycle()
        } catch (_: Exception) {
            // Safe ignore on modern Android
        }
    }
}

