package com.brainrotcounter.app.ui.debug

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.brainrotcounter.app.debug.EvidenceCaptureTool
import com.brainrotcounter.app.ui.components.SpecimenCard
import com.brainrotcounter.app.ui.components.StampBadge
import com.brainrotcounter.app.ui.theme.ClayTheme

@Composable
fun EvidenceCaptureScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val state by EvidenceCaptureTool.state.collectAsStateWithLifecycle()
    val liveState by com.brainrotcounter.app.debug.ReelsDiagnostics.liveState.collectAsStateWithLifecycle()
    val deviceInfo = remember { EvidenceCaptureTool.getDeviceInfo(context) }
    var showReportDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ClayTheme.colors.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = ClayTheme.colors.ink
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "SPECIMEN CAPTURE // STEP 1",
                    style = MaterialTheme.typography.labelSmall,
                    color = ClayTheme.colors.danger
                )
                Text(
                    text = "Reels Evidence Tool",
                    style = MaterialTheme.typography.headlineMedium,
                    color = ClayTheme.colors.ink
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Live Status Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, ClayTheme.colors.ink, RoundedCornerShape(4.dp))
                .background(ClayTheme.colors.cardPrimary)
                .padding(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = ClayTheme.colors.success,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = state.lastStatusMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ClayTheme.colors.ink
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Real-Time Live Diagnostic Monitor (Step 1)
        SpecimenCard {
            Text(text = "LIVE DETECTION & SERVICE MONITOR", style = MaterialTheme.typography.labelSmall, color = ClayTheme.colors.danger)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "Real-time service telemetry (Step 1 diagnosis)", style = MaterialTheme.typography.bodySmall, color = ClayTheme.colors.inkMuted)
            Spacer(modifier = Modifier.height(10.dp))
            InfoRow("Foreground Package", "${liveState.lastSeenPackage} ${if (liveState.isRootNull) "[root=null]" else "[root=present]"}")
            InfoRow("Last Event", "${liveState.lastEventType} (${liveState.lastEventClassName})")
            InfoRow("In Reels Status", if (liveState.inReels) "YES (Layer ${liveState.detectorLayer}, ${liveState.confidence})" else "NO")
            InfoRow("Matched Layout ID", liveState.matchedId ?: "none")
            InfoRow("Session ID", liveState.sessionId.toString())
            InfoRow("Indices", "Current: ${liveState.currentIndex} | Baseline: ${liveState.baselineIndex} | Highest: ${liveState.highestIndex}")
            InfoRow("Last Count Reason", liveState.lastCountReason)
            InfoRow("Time to 1st Reel", if (liveState.timeToFirstCountMs >= 0) "${liveState.timeToFirstCountMs} ms" else "awaiting first swipe")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Device & Environment Info Card
        SpecimenCard {
            Text(text = "DEVICE & INSTAGRAM FACTS", style = MaterialTheme.typography.labelSmall, color = ClayTheme.colors.inkMuted)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "Real-device environment facts", style = MaterialTheme.typography.bodySmall, color = ClayTheme.colors.inkMuted)
            Spacer(modifier = Modifier.height(10.dp))
            InfoRow("Android Version", "${deviceInfo.androidRelease} (API ${deviceInfo.sdkInt})")
            InfoRow("Hardware Model", "${deviceInfo.manufacturer} ${deviceInfo.model}")
            InfoRow("Instagram Version", deviceInfo.instagramVersionName)
            InfoRow("Instagram Version Code", deviceInfo.instagramVersionCode.toString())
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 1. Structural Snapshots Card
        SpecimenCard {
            Text(text = "1. SCREEN SNAPSHOTS (NODE TREE ≤ 8)", style = MaterialTheme.typography.labelSmall, color = ClayTheme.colors.inkMuted)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "Purely structural facts. ZERO text or contentDescription.", style = MaterialTheme.typography.bodySmall, color = ClayTheme.colors.inkMuted)
            Spacer(modifier = Modifier.height(12.dp))

            EvidenceCaptureTool.TargetScreen.entries.forEach { screen ->
                val snapshot = state.snapshots[screen.key]
                val isCaptured = snapshot != null
                val isArmed = state.activeTargetScreen == screen && !state.isSwipeRecording

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .border(
                            width = 1.dp,
                            color = if (isArmed) ClayTheme.colors.danger else if (isCaptured) ClayTheme.colors.success else ClayTheme.colors.hairline,
                            shape = RoundedCornerShape(4.dp)
                        )
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = screen.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                fontSize = 16.sp,
                                color = ClayTheme.colors.ink
                            )
                            Text(
                                text = screen.instructions,
                                style = MaterialTheme.typography.bodySmall,
                                color = ClayTheme.colors.inkMuted
                            )
                        }

                        if (isCaptured) {
                            StampBadge("CAPTURED", color = ClayTheme.colors.success)
                        } else if (isArmed) {
                            StampBadge("ARMED", color = ClayTheme.colors.danger)
                        }
                    }

                    if (isCaptured && snapshot != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Nodes: ${snapshot.totalNodes} | Scrollables: ${snapshot.scrollableNodes.size} | IDs: ${snapshot.viewIds.size}",
                            style = MaterialTheme.typography.bodySmall,
                            color = ClayTheme.colors.inkMuted
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = {
                            if (isArmed) {
                                EvidenceCaptureTool.cancelCapture()
                            } else {
                                EvidenceCaptureTool.armSnapshot(screen)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = if (isArmed) ClayTheme.colors.danger else ClayTheme.colors.ink
                        )
                    ) {
                        Text(if (isArmed) "Cancel Arming" else if (isCaptured) "Re-Capture Snapshot" else "Arm for Snapshot")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 2. 10-Swipe Stream Recorder Card
        SpecimenCard {
            Text(text = "2. 10-SWIPE EVENT RECORDER (REELS TAB)", style = MaterialTheme.typography.labelSmall, color = ClayTheme.colors.inkMuted)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "Inspect all AccessibilityEvents per swipe & index consistency.", style = MaterialTheme.typography.bodySmall, color = ClayTheme.colors.inkMuted)
            Spacer(modifier = Modifier.height(12.dp))

            val session = state.swipeSession
            val isRecording = state.isSwipeRecording

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Progress: ${state.recordedSwipes} / ${state.targetSwipes} swipes",
                        style = MaterialTheme.typography.titleMedium,
                        color = ClayTheme.colors.ink
                    )
                    Text(
                        text = if (isRecording) "Swiping active in Reels..." else if (session != null) "Recording complete" else "Ready to record",
                        style = MaterialTheme.typography.bodySmall,
                        color = ClayTheme.colors.inkMuted
                    )
                }

                if (session != null) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = ClayTheme.colors.success,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            if (session != null) {
                Spacer(modifier = Modifier.height(10.dp))
                InfoRow("Total Events Captured", session.totalEvents.toString())
                InfoRow("Indices Populated (from/to)", if (session.areIndicesPopulated) "YES" else "NO")
                InfoRow("Do Indices Move by +1?", if (session.doIndicesChangeByOne) "YES" else "NO")
                val avgEvents = if (session.completedSwipes > 0) session.totalEvents / session.completedSwipes else 0
                InfoRow("Avg Events per Swipe", "~$avgEvents events")
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    if (isRecording) {
                        EvidenceCaptureTool.cancelCapture()
                    } else {
                        EvidenceCaptureTool.startSwipeRecording(10)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isRecording) ClayTheme.colors.danger else ClayTheme.colors.success
                )
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (isRecording) "Stop Swipe Recording" else "Start 10-Swipe Recording")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 3. Export & Findings Report Card
        SpecimenCard {
            Text(text = "3. FINDINGS REPORT & EXPORT", style = MaterialTheme.typography.labelSmall, color = ClayTheme.colors.inkMuted)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "Export evidence report file to share or review on device.", style = MaterialTheme.typography.bodySmall, color = ClayTheme.colors.inkMuted)
            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    EvidenceCaptureTool.exportAndShare(context)
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = ClayTheme.colors.ink)
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Export & Share Evidence Report")
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = {
                    showReportDialog = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("View Report in App")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    // Markdown Findings Viewer Dialog
    if (showReportDialog) {
        val reportText = remember { EvidenceCaptureTool.generateFindingsReportMarkdown(context) }
        Dialog(onDismissRequest = { showReportDialog = false }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(8.dp),
                color = ClayTheme.colors.background,
                border = BorderStroke(2.dp, ClayTheme.colors.ink)
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = "EVIDENCE REPORT PREVIEW",
                        style = MaterialTheme.typography.titleMedium,
                        color = ClayTheme.colors.ink
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = reportText,
                        style = MaterialTheme.typography.bodySmall,
                        color = ClayTheme.colors.ink
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { showReportDialog = false },
                        modifier = Modifier.align(Alignment.End),
                        colors = ButtonDefaults.buttonColors(containerColor = ClayTheme.colors.ink)
                    ) {
                        Text("Close")
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = ClayTheme.colors.inkMuted
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = ClayTheme.colors.ink
        )
    }
}
