package com.brainrotcounter.app.ui.theme

import android.graphics.BlurMaskFilter
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Calculates a lighter tint by approximately +12% lightness for clay top-left inner highlights.
 */
fun Color.clayHighlight(factor: Float = 0.12f): Color {
    val r = (red + (1f - red) * factor).coerceIn(0f, 1f)
    val g = (green + (1f - green) * factor).coerceIn(0f, 1f)
    val b = (blue + (1f - blue) * factor).coerceIn(0f, 1f)
    return Color(r, g, b, alpha)
}

/**
 * Calculates a darker tint by approximately -10% lightness for clay bottom-right inner shades.
 */
fun Color.clayShade(factor: Float = 0.10f): Color {
    val r = (red * (1f - factor)).coerceIn(0f, 1f)
    val g = (green * (1f - factor)).coerceIn(0f, 1f)
    val b = (blue * (1f - factor)).coerceIn(0f, 1f)
    return Color(r, g, b, alpha)
}

/**
 * Core Claymorphic Surface Modifier:
 * 1. Base Fill with surface color
 * 2. Top-left inner highlight (+12% tint)
 * 3. Bottom-right inner shade (-10% tint)
 * 4. Cached warm brown outer soft shadow (offset 0/6dp, blur 14dp @ 18% alpha) + contact shadow (offset 0/2dp @ 14% alpha)
 * 5. Optional 1dp ink outline for input/selected contrast
 * 6. Supports debossed (pressed-in) state for stat cards, sliders, and progress bars
 */
fun Modifier.clay(
    elevation: Dp = 6.dp,
    color: Color = ClayCardPrimary,
    cornerRadius: Dp = 24.dp,
    isDebossed: Boolean = false,
    withBorder: Boolean = false,
    borderColor: Color = InkOutline,
    borderWidth: Dp = 1.dp,
    shadowColor: Color = ClayShadowColor
): Modifier = this.drawWithCache {
    val cornerRadiusPx = cornerRadius.toPx()
    val elevationPx = elevation.toPx()
    val highlightColor = color.clayHighlight(0.12f)
    val shadeColor = color.clayShade(0.10f)

    // Pre-configured native paints for cached shadow drawing
    val softShadowPaint = Paint().apply {
        isAntiAlias = true
        this.color = shadowColor.copy(alpha = 0.16f).toArgb()
        if (elevationPx > 0 && !isDebossed) {
            maskFilter = BlurMaskFilter(14.dp.toPx(), BlurMaskFilter.Blur.NORMAL)
        }
    }

    val contactShadowPaint = Paint().apply {
        isAntiAlias = true
        this.color = shadowColor.copy(alpha = 0.14f).toArgb()
        if (elevationPx > 0 && !isDebossed) {
            maskFilter = BlurMaskFilter(4.dp.toPx(), BlurMaskFilter.Blur.NORMAL)
        }
    }

    // Gradient brush for soft molded clay volume
    val clayGradientBrush = if (!isDebossed) {
        Brush.linearGradient(
            colors = listOf(
                highlightColor,
                color,
                color,
                shadeColor
            ),
            start = Offset(0f, 0f),
            end = Offset(size.width, size.height)
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                shadeColor,
                color,
                color,
                highlightColor
            ),
            start = Offset(0f, 0f),
            end = Offset(size.width, size.height)
        )
    }

    onDrawBehind {
        val width = size.width
        val height = size.height
        if (width <= 0 || height <= 0) return@onDrawBehind

        // 1. Draw Cached Outer Shadows (only when embossed and elevation > 0)
        if (elevationPx > 0 && !isDebossed) {
            drawIntoCanvas { canvas ->
                val nativeCanvas = canvas.nativeCanvas

                // Outer soft shadow: offset (0, 6dp)
                nativeCanvas.drawRoundRect(
                    0f,
                    6.dp.toPx(),
                    width,
                    height + 6.dp.toPx(),
                    cornerRadiusPx,
                    cornerRadiusPx,
                    softShadowPaint
                )

                // Contact shadow: offset (0, 2dp)
                nativeCanvas.drawRoundRect(
                    0f,
                    2.dp.toPx(),
                    width,
                    height + 2.dp.toPx(),
                    cornerRadiusPx,
                    cornerRadiusPx,
                    contactShadowPaint
                )
            }
        }

        // 2. Base Fill with soft clay volume gradient
        drawRoundRect(
            brush = clayGradientBrush,
            size = size,
            cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx)
        )

        // 3. Molded Clay Edge Bevel (Top-Left Highlight & Bottom-Right Shade)
        val strokeWidth = 2.5.dp.toPx()
        val bevelBrush = if (!isDebossed) {
            Brush.linearGradient(
                colors = listOf(
                    highlightColor.copy(alpha = 0.85f),
                    Color.Transparent,
                    shadeColor.copy(alpha = 0.70f)
                ),
                start = Offset(0f, 0f),
                end = Offset(width, height)
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    shadeColor.copy(alpha = 0.85f),
                    Color.Transparent,
                    highlightColor.copy(alpha = 0.60f)
                ),
                start = Offset(0f, 0f),
                end = Offset(width, height)
            )
        }

        drawRoundRect(
            brush = bevelBrush,
            size = Size(width - strokeWidth, height - strokeWidth),
            topLeft = Offset(strokeWidth / 2, strokeWidth / 2),
            cornerRadius = CornerRadius(cornerRadiusPx - strokeWidth / 2, cornerRadiusPx - strokeWidth / 2),
            style = Stroke(width = strokeWidth)
        )

        // 4. Inset shadow for debossed surfaces
        if (isDebossed) {
            val debossTopShadow = Brush.verticalGradient(
                colors = listOf(
                    shadowColor.copy(alpha = 0.20f),
                    Color.Transparent
                ),
                startY = 0f,
                endY = 6.dp.toPx()
            )
            drawRoundRect(
                brush = debossTopShadow,
                size = Size(width, 6.dp.toPx()),
                cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx)
            )
        }

        // 5. Optional 1dp ink outline where contrast needs it
        if (withBorder) {
            drawRoundRect(
                color = borderColor,
                size = size,
                cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx),
                style = Stroke(width = borderWidth.toPx())
            )
        }
    }
}
