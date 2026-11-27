package com.brainrotcounter.app.ui.stats

import com.brainrotcounter.app.ui.theme.ClayTheme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brainrotcounter.app.data.local.DailyCountEntity
import com.brainrotcounter.app.domain.BrainState
import com.brainrotcounter.app.ui.components.ClayCard
import com.brainrotcounter.app.ui.theme.BrainFreshColor
import com.brainrotcounter.app.ui.theme.BrainRottenColor
import com.brainrotcounter.app.ui.theme.BrainTiredColor
import com.brainrotcounter.app.ui.theme.BrainZombieColor
import com.brainrotcounter.app.ui.theme.ClayFoggy
import com.brainrotcounter.app.ui.theme.InkLight
import com.brainrotcounter.app.ui.theme.InkMutedLight
import com.brainrotcounter.app.ui.theme.LabGreen
import com.brainrotcounter.app.ui.theme.LineLight
import com.brainrotcounter.app.ui.theme.StampRed
import com.brainrotcounter.app.ui.theme.TooltipYellowBackground
import com.brainrotcounter.app.ui.theme.TooltipYellowBorder
import com.brainrotcounter.app.ui.theme.clayHighlight
import com.brainrotcounter.app.ui.theme.clayShade
import java.time.LocalDate

/**
 * Hero Row with count-up animation, goal ring, and delta vs yesterday.
 */
@Composable
fun HeroProgressRow(
    todayCount: Int,
    dailyLimit: Int,
    yesterdayCount: Int?
) {
    val animatedCount by animateIntAsState(
        targetValue = todayCount,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "TodayCountAnimation"
    )

    val progressFraction = (todayCount.toFloat() / dailyLimit.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val brainState = BrainState.fromCount(todayCount)

    val ringColor = when (brainState) {
        BrainState.FRESH -> LabGreen
        BrainState.TIRED -> BrainTiredColor
        BrainState.FOGGY -> ClayFoggy
        BrainState.ROTTEN -> BrainRottenColor
        BrainState.ZOMBIE -> StampRed
    }

    val deltaText: String
    val deltaColor: Color
    if (yesterdayCount != null) {
        val delta = todayCount - yesterdayCount
        when {
            delta < 0 -> {
                deltaText = "↓ ${-delta} fewer vs yesterday"
                deltaColor = LabGreen
            }
            delta > 0 -> {
                deltaText = "↑ +$delta vs yesterday"
                deltaColor = if (todayCount > dailyLimit) StampRed else BrainTiredColor
            }
            else -> {
                deltaText = "= Same as yesterday"
                deltaColor = ClayTheme.colors.inkMuted
            }
        }
    } else {
        deltaText = "First day recorded"
        deltaColor = ClayTheme.colors.inkMuted
    }

    ClayCard(
        modifier = Modifier.semantics {
            contentDescription = "Today's reel count is $todayCount out of daily limit $dailyLimit. $deltaText."
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left: Progress Ring
            Box(
                modifier = Modifier.size(86.dp),
                contentAlignment = Alignment.Center
            ) {
                val ringTrack = ClayTheme.colors.outline
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeW = 8.dp.toPx()
                    val diameter = size.minDimension - strokeW
                    val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                    val arcSize = Size(diameter, diameter)

                    // Track
                    drawArc(
                        color = ringTrack,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )

                    // Active Arc
                    drawArc(
                        color = ringColor,
                        startAngle = -90f,
                        sweepAngle = progressFraction * 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${(progressFraction * 100).toInt()}%",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = ClayTheme.colors.ink
                    )
                    Text(
                        text = "OF LIMIT",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp),
                        color = ClayTheme.colors.inkMuted
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Right: Counts & Delta Badge
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "TODAY'S OBSERVATION",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp),
                    color = ClayTheme.colors.inkMuted
                )
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "$animatedCount",
                        style = MaterialTheme.typography.displayMedium.copy(fontSize = 38.sp),
                        color = ClayTheme.colors.ink
                    )
                    Text(
                        text = " / $dailyLimit reels",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                        color = ClayTheme.colors.inkMuted,
                        modifier = Modifier.padding(bottom = 6.dp, start = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = deltaText,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
                        color = deltaColor
                    )
                }
            }
        }
    }
}

/**
 * 7-Day / 30-Day Staggered Bar Chart with tap tooltips and limit line.
 */
@Composable
fun AnimatedBarChart(
    displayList: List<DailyCountEntity>,
    dailyLimit: Int,
    maxCount: Int
) {
    var selectedIndex by remember { mutableStateOf<Int?>(null) }
    val animProgress = remember { Animatable(0f) }

    LaunchedEffect(displayList.size) {
        selectedIndex = null
        animProgress.snapTo(0f)
        animProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing)
        )
    }

    val selectedEntity = selectedIndex?.let { displayList.getOrNull(it) }

    Column(
        modifier = Modifier.semantics {
            contentDescription = "Bar chart displaying daily reel count for the last ${displayList.size} days."
        }
    ) {
        // Selected Tooltip Banner
        if (selectedEntity != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TooltipYellowBackground, RoundedCornerShape(4.dp))
                    .border(1.dp, TooltipYellowBorder, RoundedCornerShape(4.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Date: ${selectedEntity.date}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp),
                        color = ClayTheme.colors.ink
                    )
                    Text(
                        text = "${selectedEntity.count} reels (${if (selectedEntity.count > dailyLimit) "Over Limit" else "Under Limit"})",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                        color = if (selectedEntity.count > dailyLimit) StampRed else LabGreen
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
        ) {
            val gridLineColor = ClayTheme.colors.outline
            val selectedBarColor = ClayTheme.colors.ink
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(displayList) {
                        detectTapGestures { offset ->
                            if (displayList.isNotEmpty()) {
                                val colW = size.width / displayList.size.toFloat()
                                val clickedIdx = (offset.x / colW).toInt().coerceIn(0, displayList.size - 1)
                                selectedIndex = if (selectedIndex == clickedIdx) null else clickedIdx
                            }
                        }
                    }
            ) {
                val w = size.width
                val h = size.height

                // Horizontal Ruled Notebook Lines
                val numGrid = 4
                for (i in 0..numGrid) {
                    val y = h * (i / numGrid.toFloat())
                    drawLine(
                        color = gridLineColor,
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1f
                    )
                }

                // Daily Limit Dashed Line
                val limitY = h - (dailyLimit.toFloat() / maxCount.toFloat()) * h
                if (limitY in 0f..h) {
                    drawLine(
                        color = StampRed.copy(alpha = 0.6f),
                        start = Offset(0f, limitY),
                        end = Offset(w, limitY),
                        strokeWidth = 1.8.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                    )
                }

                // Staggered Bars
                if (displayList.isNotEmpty()) {
                    val stepW = w / displayList.size.toFloat()
                    val barW = (stepW * 0.68f).coerceAtLeast(3f)

                    displayList.forEachIndexed { i, entity ->
                        val targetBarH = (entity.count.toFloat() / maxCount.toFloat()) * h
                        val barH = targetBarH * animProgress.value
                        val x = i * stepW + (stepW - barW) / 2f
                        val y = h - barH

                        val isOver = entity.count > dailyLimit
                        val isSelected = (selectedIndex == i)

                        val barColor = when {
                            isSelected -> selectedBarColor
                            isOver -> StampRed
                            else -> LabGreen
                        }

                        // Clay Column Bar with soft vertical gradient and soft top highlight
                        val colHighlight = barColor.clayHighlight(0.14f)
                        val colShade = barColor.clayShade(0.10f)
                        val columnBrush = androidx.compose.ui.graphics.Brush.verticalGradient(
                            colors = listOf(colHighlight, barColor, colShade),
                            startY = y,
                            endY = h
                        )
                        val radiusPx = (barW / 2f).coerceAtMost(6.dp.toPx())

                        drawRoundRect(
                            brush = columnBrush,
                            topLeft = Offset(x, y),
                            size = Size(barW, barH),
                            cornerRadius = CornerRadius(radiusPx, radiusPx)
                        )

                        // Soft highlight line along the rounded top edge
                        if (barH > 4f) {
                            drawLine(
                                color = Color.White.copy(alpha = 0.50f),
                                start = Offset(x + radiusPx * 0.4f, y + 1.5.dp.toPx()),
                                end = Offset(x + barW - radiusPx * 0.4f, y + 1.5.dp.toPx()),
                                strokeWidth = 1.8.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }

                        // Over Limit Stamp Mark
                        if (isOver && animProgress.value > 0.8f) {
                            drawLine(
                                color = StampRed,
                                start = Offset(x + barW / 2f, (y - 5.dp.toPx()).coerceAtLeast(2f)),
                                end = Offset(x + barW / 2f, (y - 1.dp.toPx()).coerceAtLeast(4f)),
                                strokeWidth = 2.dp.toPx()
                            )
                        }
                    }
                }
            }
        }

        // Bottom X-Axis Date Indicators
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (displayList.size <= 7) {
                displayList.forEach { item ->
                    val dayStr = try {
                        val d = LocalDate.parse(item.date)
                        d.dayOfWeek.name.take(3)
                    } catch (_: Exception) {
                        item.date.takeLast(2)
                    }
                    Text(
                        text = dayStr,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp),
                        color = ClayTheme.colors.inkMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                Text(text = displayList.firstOrNull()?.date ?: "", style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp), color = ClayTheme.colors.inkMuted)
                Text(text = "← 30-Day Range →", style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp), color = ClayTheme.colors.inkMuted)
                Text(text = displayList.lastOrNull()?.date ?: "", style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp), color = ClayTheme.colors.inkMuted)
            }
        }
    }
}
