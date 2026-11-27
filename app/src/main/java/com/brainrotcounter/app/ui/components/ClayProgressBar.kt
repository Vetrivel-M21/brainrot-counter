package com.brainrotcounter.app.ui.components

import com.brainrotcounter.app.ui.theme.ClayTheme

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brainrotcounter.app.ui.theme.ClayCardSecondary
import com.brainrotcounter.app.ui.theme.FredokaFontFamily
import com.brainrotcounter.app.ui.theme.InkText
import com.brainrotcounter.app.ui.theme.InkTextMuted
import com.brainrotcounter.app.ui.theme.LabGreen
import com.brainrotcounter.app.ui.theme.WorkSansFontFamily
import com.brainrotcounter.app.ui.theme.clay
import com.brainrotcounter.app.ui.theme.clayHighlight

/**
 * Tactile Clay Progress Bar:
 * - Debossed outer tube (isDebossed = true)
 * - Molded clay fill with a soft highlight line along the top edge
 */
@Composable
fun ClayProgressBar(
    progress: Float, // 0.0f .. 1.0f
    modifier: Modifier = Modifier,
    fillColor: Color = ClayTheme.colors.green,
    trackColor: Color = ClayTheme.colors.cardSecondary,
    height: Dp = 16.dp,
    cornerRadius: Dp = height / 2
) {
    val springFloat = rememberClaySpring<Float>(dampingRatio = 0.70f)
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = springFloat,
        label = "clayProgress"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clay(
                elevation = 2.dp,
                color = trackColor,
                cornerRadius = cornerRadius,
                isDebossed = true,
                shadowColor = ClayTheme.colors.shadowColor
            )
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(height)) {
            val totalWidth = size.width
            val totalHeight = size.height
            val fillWidth = totalWidth * animatedProgress
            val radiusPx = cornerRadius.toPx()

            if (fillWidth > 2f) {
                // 1. Base Fill
                val fillHighlight = fillColor.clayHighlight(0.14f)
                val fillBrush = Brush.verticalGradient(
                    colors = listOf(
                        fillHighlight,
                        fillColor
                    ),
                    startY = 0f,
                    endY = totalHeight
                )

                drawRoundRect(
                    brush = fillBrush,
                    topLeft = Offset(0f, 0f),
                    size = Size(fillWidth, totalHeight),
                    cornerRadius = CornerRadius(radiusPx, radiusPx)
                )

                // 2. Soft Highlight Line along the top
                val highlightLineBrush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.45f),
                        Color.White.copy(alpha = 0.20f),
                        Color.Transparent
                    ),
                    startX = 0f,
                    endX = fillWidth
                )

                drawLine(
                    brush = highlightLineBrush,
                    start = Offset(radiusPx * 0.5f, 2.dp.toPx()),
                    end = Offset((fillWidth - radiusPx * 0.5f).coerceAtLeast(radiusPx * 0.5f), 2.dp.toPx()),
                    strokeWidth = 2.dp.toPx()
                )
            }
        }
    }
}

/**
 * Specimen Brain Integrity Progress Meter:
 * Clinical debossed tube with live clay fill, integrity percentage, and ruler tick lines.
 */
@Composable
fun ClayIntegrityBar(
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
                text = "BRAIN INTEGRITY",
                fontFamily = WorkSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 1.sp,
                color = ClayTheme.colors.inkMuted
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "$healthPercent%",
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                color = barColor
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        ClayProgressBar(
            progress = healthPercent / 100f,
            fillColor = barColor,
            height = 20.dp
        )
    }
}
