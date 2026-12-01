package com.brainrotcounter.app.ui.theme

import android.graphics.BlurMaskFilter
import android.graphics.Paint
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
 * - Light (Candy Clay): white/clay card + 1px hairline + 3dp clayEdge bottom edge + soft violet shadow,
 *   with a subtle shade toward cardSecondary at the bottom-right so white cards show volume.
 * - Night (Neon Night): 1px hairline instead of shadow; optional restrained glow (primary ~25% alpha, ~12dp)
 *   only when glowColor is provided (primary button, selected chip/nav item, progress fill).
 */
fun Modifier.clay(
    elevation: Dp = 6.dp,
    color: Color = CandyCardPrimary,
    cornerRadius: Dp = 24.dp,
    isDebossed: Boolean = false,
    withBorder: Boolean = false,
    borderColor: Color = CandyOutline,
    borderWidth: Dp = 1.dp,
    shadowColor: Color = CandyShadowColor,
    isDark: Boolean = false,
    hairlineColor: Color = if (isDark) NightHairline else CandyHairline,
    clayEdgeColor: Color = CandyClayEdge,
    cardSecondaryColor: Color = CandyCardSecondary,
    glowColor: Color? = null
): Modifier = this.drawWithCache {
    val cornerRadiusPx = cornerRadius.toPx()
    val elevationPx = elevation.toPx()
    val edgeDepthPx = if (!isDark && elevationPx > 0 && !isDebossed) 3.dp.toPx() else 0f
    val highlightColor = color.clayHighlight(if (isDark) 0.06f else 0.12f)
    val shadeColor = if (!isDark && color == CandyCardPrimary) {
        cardSecondaryColor
    } else {
        color.clayShade(0.10f)
    }

    val softShadowPaint = if (!isDark && elevationPx > 0 && !isDebossed) {
        Paint().apply {
            isAntiAlias = true
            this.color = shadowColor.copy(alpha = 0.16f).toArgb()
            maskFilter = BlurMaskFilter(14.dp.toPx(), BlurMaskFilter.Blur.NORMAL)
        }
    } else null

    val contactShadowPaint = if (!isDark && elevationPx > 0 && !isDebossed) {
        Paint().apply {
            isAntiAlias = true
            this.color = shadowColor.copy(alpha = 0.14f).toArgb()
            maskFilter = BlurMaskFilter(4.dp.toPx(), BlurMaskFilter.Blur.NORMAL)
        }
    } else null

    val nightGlowPaint = if (isDark && glowColor != null && elevationPx > 0 && !isDebossed) {
        Paint().apply {
            isAntiAlias = true
            this.color = glowColor.copy(alpha = 0.25f).toArgb()
            maskFilter = BlurMaskFilter(12.dp.toPx(), BlurMaskFilter.Blur.NORMAL)
        }
    } else null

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

        // 1. Outer shadow (Light) or restrained glow (Night)
        if (elevationPx > 0 && !isDebossed) {
            if (!isDark && softShadowPaint != null && contactShadowPaint != null) {
                drawIntoCanvas { canvas ->
                    val nativeCanvas = canvas.nativeCanvas
                    nativeCanvas.drawRoundRect(
                        0f,
                        6.dp.toPx(),
                        width,
                        height + 6.dp.toPx(),
                        cornerRadiusPx,
                        cornerRadiusPx,
                        softShadowPaint
                    )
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
            } else if (isDark && nightGlowPaint != null) {
                drawIntoCanvas { canvas ->
                    canvas.nativeCanvas.drawRoundRect(
                        0f,
                        0f,
                        width,
                        height,
                        cornerRadiusPx,
                        cornerRadiusPx,
                        nightGlowPaint
                    )
                }
            }
        }

        // 1b. Light 3dp clayEdge bottom edge
        if (edgeDepthPx > 0f) {
            drawRoundRect(
                color = clayEdgeColor,
                topLeft = Offset(0f, edgeDepthPx),
                size = Size(width, height),
                cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx)
            )
        }

        // 2. Base Fill with soft clay volume gradient
        drawRoundRect(
            brush = clayGradientBrush,
            size = size,
            cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx)
        )

        // 3. Molded Clay Edge Bevel
        if (!isDark) {
            val strokeWidth = 2.dp.toPx()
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
                cornerRadius = CornerRadius(
                    (cornerRadiusPx - strokeWidth / 2).coerceAtLeast(0f),
                    (cornerRadiusPx - strokeWidth / 2).coerceAtLeast(0f)
                ),
                style = Stroke(width = strokeWidth)
            )
        }

        // 4. Inset shadow for debossed surfaces
        if (isDebossed) {
            val debossTopShadow = Brush.verticalGradient(
                colors = listOf(
                    shadowColor.copy(alpha = if (isDark) 0.40f else 0.16f),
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

        // 5. 1px hairline on all cards, or explicit border when requested
        if (withBorder) {
            drawRoundRect(
                color = borderColor,
                size = size,
                cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx),
                style = Stroke(width = borderWidth.toPx())
            )
        } else {
            drawRoundRect(
                color = hairlineColor,
                size = size,
                cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx),
                style = Stroke(width = 1f)
            )
        }
    }
}
