package com.brainrotcounter.app.ui.stats

import com.brainrotcounter.app.ui.theme.ClayTheme

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brainrotcounter.app.data.local.DailyCountEntity
import com.brainrotcounter.app.data.local.HourlyCountEntity
import com.brainrotcounter.app.data.local.SessionEntity
import com.brainrotcounter.app.ui.components.ClayCard
import com.brainrotcounter.app.ui.components.InkClockIcon
import com.brainrotcounter.app.ui.components.InkLightningIcon
import com.brainrotcounter.app.ui.components.InkTargetIcon
import com.brainrotcounter.app.ui.theme.InkLight
import com.brainrotcounter.app.ui.theme.InkMutedLight

/**
 * Three Local Deterministic Insight Cards.
 */
@Composable
fun DeterministicInsightsSection(
    history: List<DailyCountEntity>,
    hourlyCounts: List<HourlyCountEntity>,
    sessions: List<SessionEntity>,
    dailyLimit: Int,
    underLimitStreak: Int = 0
) {
    // 1. Peak Hour Calculation
    val peakHourInsight = remember(hourlyCounts) {
        if (hourlyCounts.isEmpty()) {
            "Evenly distributed"
        } else {
            val hourMap = mutableMapOf<Int, Int>()
            var total = 0
            for (item in hourlyCounts) {
                hourMap[item.hour] = (hourMap[item.hour] ?: 0) + item.count
                total += item.count
            }
            val peakEntry = hourMap.maxByOrNull { it.value }
            if (peakEntry != null && peakEntry.value > 0) {
                val h = peakEntry.key
                val displayHour = when (h) {
                    0 -> "12 AM"
                    in 1..11 -> "$h AM"
                    12 -> "12 PM"
                    else -> "${h - 12} PM"
                }
                val pct = if (total > 0) ((peakEntry.value.toFloat() / total.toFloat()) * 100).toInt() else 0
                "$displayHour ($pct% of reels)"
            } else {
                "Evenly distributed"
            }
        }
    }

    // 2. Average Session Length
    val avgSessionInsight = remember(sessions) {
        if (sessions.isEmpty()) {
            "~12 min, 14 reels"
        } else {
            val valid = sessions.filter { it.endEpochMs > it.startEpochMs }
            if (valid.isNotEmpty()) {
                val avgDurationSec = valid.map { (it.endEpochMs - it.startEpochMs) / 1000L }.average()
                val avgReels = valid.map { it.reelCount }.average()
                val mins = (avgDurationSec / 60.0).toInt().coerceAtLeast(1)
                "$mins min, ${avgReels.toInt()} reels"
            } else {
                "~12 min, 14 reels"
            }
        }
    }

    // 3. Scroll Velocity (reels/min)
    val velocityInsight = remember(history, sessions) {
        val totalSec = history.sumOf { it.timeInReelsSec }
        val totalReels = history.sumOf { it.count }
        if (totalSec >= 60L && totalReels > 0) {
            val mins = totalSec / 60.0
            val vel = (totalReels / mins)
            String.format(java.util.Locale.US, "%.1f reels / min", vel)
        } else {
            "~1.6 reels / min"
        }
    }

    Column {
        Text(
            text = "SPECIMEN DIAGNOSTIC METRICS",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp),
            color = ClayTheme.colors.inkMuted,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            InsightCard(
                label = "PEAK SCROLL HOUR",
                value = peakHourInsight,
                icon = { InkClockIcon(tint = ClayTheme.colors.ink, size = 18.dp) },
                modifier = Modifier.weight(1f)
            )
            InsightCard(
                label = "AVG SESSION",
                value = avgSessionInsight,
                icon = { InkClockIcon(tint = ClayTheme.colors.ink, size = 18.dp) },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            InsightCard(
                label = "SCROLL VELOCITY",
                value = velocityInsight,
                icon = { InkLightningIcon(tint = ClayTheme.colors.ink, size = 18.dp) },
                modifier = Modifier.weight(1f)
            )
            InsightCard(
                label = "LIMIT STREAK",
                value = "$underLimitStreak days on goal",
                icon = { InkTargetIcon(tint = ClayTheme.colors.ink, size = 18.dp) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun InsightCard(
    label: String,
    value: String,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    ClayCard(modifier = modifier, contentPadding = 12.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            icon()
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp),
                color = ClayTheme.colors.inkMuted
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold),
            color = ClayTheme.colors.ink
        )
    }
}
