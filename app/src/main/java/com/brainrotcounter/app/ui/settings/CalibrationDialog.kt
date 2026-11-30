package com.brainrotcounter.app.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brainrotcounter.app.domain.CountingMethod
import com.brainrotcounter.app.domain.ReelCounter
import com.brainrotcounter.app.ui.components.ClayButton
import com.brainrotcounter.app.ui.components.ClayButtonStyle
import com.brainrotcounter.app.ui.components.ClayCard
import com.brainrotcounter.app.ui.components.ClayDialog
import com.brainrotcounter.app.ui.components.ClayProgressBar
import com.brainrotcounter.app.ui.components.ClaySecondaryButton
import com.brainrotcounter.app.ui.components.StampBadge
import com.brainrotcounter.app.ui.theme.FredokaFontFamily
import com.brainrotcounter.app.ui.theme.ClayTheme
import com.brainrotcounter.app.ui.theme.InkText
import com.brainrotcounter.app.ui.theme.InkTextMuted
import com.brainrotcounter.app.ui.theme.LabGreen
import com.brainrotcounter.app.ui.theme.StampRed
import com.brainrotcounter.app.ui.theme.WorkSansFontFamily

/**
 * Step 5 Guided Calibration Flow: "Reels not counting? Fix it".
 * Walks user through swiping 5 reels, reports live method, and verifies counting.
 */
@Composable
fun CalibrationDialog(
    reelCounter: ReelCounter?,
    onDismiss: () -> Unit
) {
    val counterState by (reelCounter?.state ?: remember { kotlinx.coroutines.flow.MutableStateFlow(com.brainrotcounter.app.domain.ReelCounterState()) }).collectAsStateWithLifecycle()

    var isCalibrating by remember { mutableStateOf(false) }
    var startSwipeCount by remember { mutableIntStateOf(0) }
    val currentSwipes = (counterState.consecutiveSwipesInSession - startSwipeCount).coerceAtLeast(0)
    val isComplete = currentSwipes >= 5

    ClayDialog(
        onDismissRequest = onDismiss,
        title = "Diagnostic Calibration",
        confirmButton = {
            ClayButton(
                onClick = {
                    isCalibrating = true
                    startSwipeCount = counterState.consecutiveSwipesInSession
                },
                style = if (isCalibrating) ClayButtonStyle.DANGER else ClayButtonStyle.PRIMARY
            ) {
                Text(text = if (isCalibrating) "RESET TEST" else "START TEST")
            }
        },
        dismissButton = {
            ClaySecondaryButton(onClick = onDismiss) {
                Text(text = "CLOSE")
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "REELS DETECTION VERIFICATION",
                    fontFamily = WorkSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    letterSpacing = 1.sp,
                    color = StampRed
                )
                StampBadge(
                    text = if (isComplete) "VERIFIED" else if (isCalibrating) "TESTING" else "IDLE",
                    color = if (isComplete) LabGreen else if (isCalibrating) StampRed else ClayTheme.colors.inkMuted
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Guided Steps Clay Card
            ClayCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = 2.dp,
                contentPadding = 12.dp
            ) {
                Text(
                    text = "HOW TO CALIBRATE:",
                    fontFamily = WorkSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = ClayTheme.colors.ink
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "1. Tap 'START TEST' below.\n2. Open Instagram and go to the Reels tab.\n3. Swipe 5 reels upward.\n4. Return here to inspect verified results.",
                    fontFamily = WorkSansFontFamily,
                    fontSize = 13.sp,
                    color = ClayTheme.colors.inkMuted,
                    lineHeight = 18.sp
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Active Counting Method
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Active Counting Method:",
                    fontFamily = WorkSansFontFamily,
                    fontSize = 13.sp,
                    color = ClayTheme.colors.inkMuted
                )
                Text(
                    text = counterState.activeMethod.displayName,
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = if (counterState.activeMethod == CountingMethod.TIME_ESTIMATE) StampRed else LabGreen
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Swipes Recorded
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Test Swipes Recorded:",
                    fontFamily = WorkSansFontFamily,
                    fontSize = 13.sp,
                    color = ClayTheme.colors.inkMuted
                )
                Text(
                    text = "$currentSwipes / 5",
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = ClayTheme.colors.ink
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Progress Bar
            ClayProgressBar(
                progress = (currentSwipes / 5f).coerceIn(0f, 1f),
                fillColor = if (isComplete) LabGreen else StampRed,
                height = 12.dp
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Result Banner
            if (isComplete) {
                ClayCard(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = 2.dp,
                    contentPadding = 12.dp
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = LabGreen,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "CALIBRATION PASSED",
                                fontFamily = WorkSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = LabGreen
                            )
                            Text(
                                text = "Reels counting verified with 5 successful swipes via ${counterState.activeMethod.displayName}.",
                                fontFamily = WorkSansFontFamily,
                                fontSize = 12.sp,
                                color = ClayTheme.colors.ink
                            )
                        }
                    }
                }
            } else if (isCalibrating && !counterState.isInReels) {
                ClayCard(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = 2.dp,
                    contentPadding = 12.dp
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = StampRed,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Waiting for you to open Instagram Reels...",
                            fontFamily = WorkSansFontFamily,
                            fontSize = 13.sp,
                            color = ClayTheme.colors.ink
                        )
                    }
                }
            }
        }
    }
}
