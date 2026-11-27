package com.brainrotcounter.app.ui.stats

import com.brainrotcounter.app.ui.theme.ClayTheme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import com.brainrotcounter.app.ui.theme.ClayTired
import com.brainrotcounter.app.ui.theme.TextTiredLight
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brainrotcounter.app.data.local.HourlyCountEntity
import com.brainrotcounter.app.ui.components.InkMoonIcon
import com.brainrotcounter.app.ui.components.InkSunIcon
import com.brainrotcounter.app.ui.theme.BrainTiredColor
import com.brainrotcounter.app.ui.theme.InkMutedLight
import com.brainrotcounter.app.ui.theme.LabGreen
import com.brainrotcounter.app.util.DateUtils

/**
 * 24h x 7d Matrix Heatmap drawn on Canvas.
 */
@Composable
fun HourlyHeatmap(
    hourlyCounts: List<HourlyCountEntity>
) {
    // 7 rows (days 0..6), 24 columns (hours 0..23)
    val daysList = remember { (0..6).map { DateUtils.getDateDaysAgo(it.toLong()) }.reversed() }

    // Map: (date to (hour to count))
    val matrix = remember(hourlyCounts, daysList) {
        val map = mutableMapOf<Pair<String, Int>, Int>()
        for (item in hourlyCounts) {
            map[Pair(item.date, item.hour)] = item.count
        }
        map
    }

    // Compute late night ratio (10pm to 4am)
    val (lateNightCount, totalCount) = remember(hourlyCounts) {
        var late = 0
        var total = 0
        for (item in hourlyCounts) {
            total += item.count
            if (item.hour >= 22 || item.hour <= 4) {
                late += item.count
            }
        }
        Pair(late, total)
    }

    val lateNightPct = if (totalCount > 0) ((lateNightCount.toFloat() / totalCount.toFloat()) * 100).toInt() else 0

    Column(
        modifier = Modifier.semantics {
            contentDescription = "Hourly scroll heatmap across 7 days. $lateNightPct% of scrolling occurred late at night."
        }
    ) {
        // Hour labels header (12a, 6a, 12p, 6p, 11p)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "12a", style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp), color = ClayTheme.colors.inkMuted)
            Text(text = "6a", style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp), color = ClayTheme.colors.inkMuted)
            Text(text = "12p", style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp), color = ClayTheme.colors.inkMuted)
            Text(text = "6p", style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp), color = ClayTheme.colors.inkMuted)
            Text(text = "11p", style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp), color = ClayTheme.colors.inkMuted)
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Heatmap Grid
        val emptyCellColor = ClayTheme.colors.cardSecondary.copy(alpha = 0.5f)
        val midCellColor = ClayTheme.colors.ink.copy(alpha = 0.68f)
        val highCellColor = ClayTheme.colors.ink
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
        ) {
            val labelWidth = 24.dp.toPx()
            val gridW = size.width - labelWidth
            val cellW = gridW / 24f
            val cellH = size.height / 7f

            daysList.forEachIndexed { rowIdx, dateStr ->
                for (hour in 0..23) {
                    val count = matrix[Pair(dateStr, hour)] ?: 0
                    val cellColor = when {
                        count == 0 -> emptyCellColor
                        count in 1..4 -> LabGreen.copy(alpha = 0.28f)
                        count in 5..14 -> LabGreen.copy(alpha = 0.65f)
                        count in 15..29 -> midCellColor
                        else -> highCellColor
                    }

                    val x = labelWidth + hour * cellW
                    val y = rowIdx * cellH

                    drawRoundRect(
                        color = cellColor,
                        topLeft = Offset(x + 1f, y + 1f),
                        size = Size(cellW - 2f, cellH - 2f),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Heatmap Takeaway Note (Vector ink icons instead of emoji)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (lateNightPct > 25) {
                    InkMoonIcon(tint = BrainTiredColor, size = 16.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Late-night scrolling: $lateNightPct% of total",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp),
                        color = if (ClayTheme.colors.isDark) ClayTired else TextTiredLight
                    )
                } else {
                    InkSunIcon(tint = LabGreen, size = 16.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Balanced daytime scrolling pattern",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp),
                        color = LabGreen
                    )
                }
            }

            // Mini Legend
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Less ", style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp), color = ClayTheme.colors.inkMuted)
                Box(modifier = Modifier.size(10.dp).background(ClayTheme.colors.cardSecondary, RoundedCornerShape(2.dp)).border(0.5.dp, InkMutedLight, RoundedCornerShape(2.dp)))
                Spacer(modifier = Modifier.width(3.dp))
                Box(modifier = Modifier.size(10.dp).background(LabGreen.copy(alpha = 0.35f), RoundedCornerShape(2.dp)))
                Spacer(modifier = Modifier.width(3.dp))
                Box(modifier = Modifier.size(10.dp).background(LabGreen.copy(alpha = 0.75f), RoundedCornerShape(2.dp)))
                Spacer(modifier = Modifier.width(3.dp))
                Box(modifier = Modifier.size(10.dp).background(ClayTheme.colors.ink, RoundedCornerShape(2.dp)))
                Text(text = " More", style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp), color = ClayTheme.colors.inkMuted)
            }
        }
    }
}
