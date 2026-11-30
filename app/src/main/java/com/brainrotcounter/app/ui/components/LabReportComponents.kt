package com.brainrotcounter.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brainrotcounter.app.ui.theme.ClayTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.material3.LocalContentColor
import com.brainrotcounter.app.ui.theme.InkLight
import com.brainrotcounter.app.ui.theme.LabGreen
import com.brainrotcounter.app.ui.theme.PaperLight
import com.brainrotcounter.app.ui.theme.StampRed
import com.brainrotcounter.app.ui.theme.SurfaceLight

/**
 * Specimen report card with warm paper background, 1.5dp ink border, and hard offset shadow.
 */
@Composable
fun SpecimenCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = ClayTheme.colors.cardPrimary,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(modifier = modifier.semantics(mergeDescendants = true) {}) {
        // Hard offset shadow (no blur, tactile paper feel)
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 3.dp, y = 3.dp)
                .background(ClayTheme.colors.shadowColor.copy(alpha = 0.25f), shape = RoundedCornerShape(6.dp))
        )
        // Paper Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(backgroundColor, shape = RoundedCornerShape(6.dp))
                .border(1.5.dp, ClayTheme.colors.outline, shape = RoundedCornerShape(6.dp))
                .padding(16.dp),
            content = content
        )
    }
}

/**
 * Vintage rubber stamp diagnosis badge with double border and slight slant.
 */
@Composable
fun StampBadge(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = StampRed,
    rotation: Float = -2.5f
) {
    Box(
        modifier = modifier
            .rotate(rotation)
            .border(2.dp, color, RoundedCornerShape(4.dp))
            .padding(2.dp)
            .border(1.dp, color.copy(alpha = 0.6f), RoundedCornerShape(2.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text.uppercase(),
            color = color,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp, letterSpacing = 1.5.sp)
        )
    }
}

/**
 * Clinical thermometer / ruler health meter drawn on Canvas.
 */
@Composable
fun HealthRuler(
    healthPercent: Int,
    modifier: Modifier = Modifier,
    barColor: Color = LabGreen
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "BRAIN INTEGRITY:",
                style = MaterialTheme.typography.labelSmall,
                color = ClayTheme.colors.ink
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "$healthPercent%",
                style = MaterialTheme.typography.labelLarge,
                color = barColor
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        val rulerTickColor = ClayTheme.colors.ink.copy(alpha = 0.5f)
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp)
                .border(1.5.dp, ClayTheme.colors.outline, RoundedCornerShape(4.dp))
                .background(ClayTheme.colors.cardSecondary, RoundedCornerShape(4.dp))
        ) {
            val totalWidth = size.width
            val totalHeight = size.height
            val progressWidth = (healthPercent.coerceIn(0, 100) / 100f) * totalWidth

            // Active bar fill
            if (progressWidth > 0) {
                drawRect(
                    color = barColor,
                    size = Size(progressWidth, totalHeight)
                )
            }

            // Ruler tick marks (every 10%)
            for (i in 1..9) {
                val tickX = totalWidth * (i / 10f)
                val isMajor = i % 2 == 0
                val tickHeight = if (isMajor) totalHeight * 0.5f else totalHeight * 0.3f
                drawLine(
                    color = rulerTickColor,
                    start = Offset(tickX, 0f),
                    end = Offset(tickX, tickHeight),
                    strokeWidth = 1.5f
                )
            }
        }
    }
}

