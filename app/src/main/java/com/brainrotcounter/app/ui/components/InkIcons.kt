package com.brainrotcounter.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.brainrotcounter.app.ui.theme.ClayTheme
import com.brainrotcounter.app.ui.theme.InkLight
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom 24dp ink vector paths for the bottom navigation bar.
 * Outline style with 1.5dp stroke and slightly rounded caps matching the Brain Lab Report theme.
 */

@Composable
fun InkNavHomeIcon(
    modifier: Modifier = Modifier,
    tint: Color = ClayTheme.colors.ink,
    size: Dp = 24.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = this.size.width
        val h = this.size.height

        // Brain left hemisphere
        val leftPath = Path().apply {
            moveTo(w * 0.5f, h * 0.22f)
            cubicTo(w * 0.32f, h * 0.12f, w * 0.12f, h * 0.26f, w * 0.14f, h * 0.52f)
            cubicTo(w * 0.10f, h * 0.68f, w * 0.24f, h * 0.88f, w * 0.5f, h * 0.88f)
        }
        drawPath(leftPath, tint, style = stroke)

        // Brain right hemisphere
        val rightPath = Path().apply {
            moveTo(w * 0.5f, h * 0.22f)
            cubicTo(w * 0.68f, h * 0.12f, w * 0.88f, h * 0.26f, w * 0.86f, h * 0.52f)
            cubicTo(w * 0.90f, h * 0.68f, w * 0.76f, h * 0.88f, w * 0.5f, h * 0.88f)
        }
        drawPath(rightPath, tint, style = stroke)

        // Longitudinal center split
        drawLine(tint, Offset(w * 0.5f, h * 0.22f), Offset(w * 0.5f, h * 0.88f), strokeWidth = 1.2.dp.toPx(), cap = StrokeCap.Round)

        // Left and right fold gyri
        val fold1 = Path().apply {
            moveTo(w * 0.24f, h * 0.46f)
            cubicTo(w * 0.34f, h * 0.40f, w * 0.36f, h * 0.56f, w * 0.46f, h * 0.52f)
        }
        drawPath(fold1, tint, style = stroke)

        val fold2 = Path().apply {
            moveTo(w * 0.76f, h * 0.46f)
            cubicTo(w * 0.66f, h * 0.40f, w * 0.64f, h * 0.56f, w * 0.54f, h * 0.52f)
        }
        drawPath(fold2, tint, style = stroke)
    }
}

@Composable
fun InkNavStatsIcon(
    modifier: Modifier = Modifier,
    tint: Color = ClayTheme.colors.ink,
    size: Dp = 24.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = this.size.width
        val h = this.size.height

        // Left vertical axis with ruler notches
        drawLine(tint, Offset(w * 0.18f, h * 0.15f), Offset(w * 0.18f, h * 0.85f), strokeWidth = 1.5.dp.toPx(), cap = StrokeCap.Round)
        // Notches
        drawLine(tint, Offset(w * 0.12f, h * 0.32f), Offset(w * 0.18f, h * 0.32f), strokeWidth = 1.3.dp.toPx())
        drawLine(tint, Offset(w * 0.10f, h * 0.50f), Offset(w * 0.18f, h * 0.50f), strokeWidth = 1.5.dp.toPx())
        drawLine(tint, Offset(w * 0.12f, h * 0.68f), Offset(w * 0.18f, h * 0.68f), strokeWidth = 1.3.dp.toPx())

        // Bottom baseline
        drawLine(tint, Offset(w * 0.18f, h * 0.85f), Offset(w * 0.90f, h * 0.85f), strokeWidth = 1.5.dp.toPx(), cap = StrokeCap.Round)

        // Bar 1 (Short)
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.28f, h * 0.54f),
            size = Size(w * 0.14f, h * 0.31f),
            cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx()),
            style = stroke
        )

        // Bar 2 (Tall)
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.48f, h * 0.28f),
            size = Size(w * 0.14f, h * 0.57f),
            cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx()),
            style = stroke
        )

        // Bar 3 (Medium)
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.68f, h * 0.42f),
            size = Size(w * 0.14f, h * 0.43f),
            cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx()),
            style = stroke
        )
    }
}

@Composable
fun InkNavWatchIcon(
    modifier: Modifier = Modifier,
    tint: Color = ClayTheme.colors.ink,
    size: Dp = 24.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = this.size.width
        val h = this.size.height

        // TV Antenna
        drawLine(tint, Offset(w * 0.35f, h * 0.12f), Offset(w * 0.50f, h * 0.28f), strokeWidth = 1.3.dp.toPx(), cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.65f, h * 0.12f), Offset(w * 0.50f, h * 0.28f), strokeWidth = 1.3.dp.toPx(), cap = StrokeCap.Round)

        // TV Outer Box
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.12f, h * 0.28f),
            size = Size(w * 0.76f, h * 0.54f),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
            style = stroke
        )

        // TV Screen
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.20f, h * 0.35f),
            size = Size(w * 0.46f, h * 0.40f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            style = stroke
        )

        // TV Dials
        drawCircle(tint, radius = 1.8.dp.toPx(), center = Offset(w * 0.76f, h * 0.42f))
        drawCircle(tint, radius = 1.8.dp.toPx(), center = Offset(w * 0.76f, h * 0.58f))

        // Feet
        drawLine(tint, Offset(w * 0.25f, h * 0.82f), Offset(w * 0.20f, h * 0.90f), strokeWidth = 1.5.dp.toPx(), cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.75f, h * 0.82f), Offset(w * 0.80f, h * 0.90f), strokeWidth = 1.5.dp.toPx(), cap = StrokeCap.Round)
    }
}

@Composable
fun InkNavSettingsIcon(
    modifier: Modifier = Modifier,
    tint: Color = ClayTheme.colors.ink,
    size: Dp = 24.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = this.size.width
        val h = this.size.height

        // Laboratory Specimen Jar
        // Jar Rim / Stopper
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.32f, h * 0.14f),
            size = Size(w * 0.36f, h * 0.12f),
            cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx()),
            style = stroke
        )
        // Slotted Stopper mark
        drawLine(tint, Offset(w * 0.44f, h * 0.20f), Offset(w * 0.56f, h * 0.20f), strokeWidth = 1.2.dp.toPx())

        // Jar Body
        val jarBody = Path().apply {
            moveTo(w * 0.35f, h * 0.26f)
            lineTo(w * 0.22f, h * 0.36f)
            lineTo(w * 0.22f, h * 0.82f)
            cubicTo(w * 0.22f, h * 0.88f, w * 0.78f, h * 0.88f, w * 0.78f, h * 0.82f)
            lineTo(w * 0.78f, h * 0.36f)
            lineTo(w * 0.65f, h * 0.26f)
        }
        drawPath(jarBody, tint, style = stroke)

        // Specimen Label on Jar
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.32f, h * 0.46f),
            size = Size(w * 0.36f, h * 0.22f),
            cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx()),
            style = Stroke(width = 1.dp.toPx())
        )
        // Label lines
        drawLine(tint, Offset(w * 0.38f, h * 0.53f), Offset(w * 0.62f, h * 0.53f), strokeWidth = 1.dp.toPx())
        drawLine(tint, Offset(w * 0.38f, h * 0.60f), Offset(w * 0.56f, h * 0.60f), strokeWidth = 1.dp.toPx())
    }
}

/**
 * Watch Instead category icons drawn with vector paths.
 */
enum class CategoryIconType {
    DOCUMENT,
    ATOM,
    LIGHTBULB,
    DUMBBELL,
    CHEF_HAT,
    MIC,
    HEADPHONES,
    PINE_TREE
}

@Composable
fun CategoryInkIcon(
    type: CategoryIconType,
    modifier: Modifier = Modifier,
    tint: Color = ClayTheme.colors.ink,
    size: Dp = 24.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = this.size.width
        val h = this.size.height

        when (type) {
            CategoryIconType.DOCUMENT -> {
                // Scroll / Document outline
                val docPath = Path().apply {
                    moveTo(w * 0.25f, h * 0.15f)
                    lineTo(w * 0.62f, h * 0.15f)
                    lineTo(w * 0.80f, h * 0.33f)
                    lineTo(w * 0.80f, h * 0.85f)
                    lineTo(w * 0.25f, h * 0.85f)
                    close()
                }
                drawPath(docPath, tint, style = stroke)
                // Fold corner
                val fold = Path().apply {
                    moveTo(w * 0.62f, h * 0.15f)
                    lineTo(w * 0.62f, h * 0.33f)
                    lineTo(w * 0.80f, h * 0.33f)
                }
                drawPath(fold, tint, style = stroke)
                // Text lines
                drawLine(tint, Offset(w * 0.35f, h * 0.45f), Offset(w * 0.70f, h * 0.45f), strokeWidth = 1.2.dp.toPx(), cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.35f, h * 0.58f), Offset(w * 0.70f, h * 0.58f), strokeWidth = 1.2.dp.toPx(), cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.35f, h * 0.71f), Offset(w * 0.55f, h * 0.71f), strokeWidth = 1.2.dp.toPx(), cap = StrokeCap.Round)
            }
            CategoryIconType.ATOM -> {
                // Center nucleus
                drawCircle(tint, radius = 2.dp.toPx(), center = Offset(w * 0.5f, h * 0.5f))
                // Orbit 1 (-30 deg)
                val orbit1 = Path().apply {
                    moveTo(w * 0.15f, h * 0.5f)
                    cubicTo(w * 0.15f, h * 0.25f, w * 0.85f, h * 0.75f, w * 0.85f, h * 0.5f)
                    cubicTo(w * 0.85f, h * 0.25f, w * 0.15f, h * 0.75f, w * 0.15f, h * 0.5f)
                }
                drawPath(orbit1, tint, style = stroke)
                // Orbit 2 (30 deg)
                val orbit2 = Path().apply {
                    moveTo(w * 0.5f, h * 0.15f)
                    cubicTo(w * 0.25f, h * 0.15f, w * 0.75f, h * 0.85f, w * 0.5f, h * 0.85f)
                    cubicTo(w * 0.25f, h * 0.85f, w * 0.75f, h * 0.15f, w * 0.5f, h * 0.15f)
                }
                drawPath(orbit2, tint, style = stroke)
            }
            CategoryIconType.LIGHTBULB -> {
                val bulb = Path().apply {
                    moveTo(w * 0.38f, h * 0.68f)
                    cubicTo(w * 0.20f, h * 0.52f, w * 0.20f, h * 0.25f, w * 0.50f, h * 0.18f)
                    cubicTo(w * 0.80f, h * 0.25f, w * 0.80f, h * 0.52f, w * 0.62f, h * 0.68f)
                }
                drawPath(bulb, tint, style = stroke)
                // Base & filament
                drawLine(tint, Offset(w * 0.38f, h * 0.75f), Offset(w * 0.62f, h * 0.75f), strokeWidth = 1.3.dp.toPx())
                drawLine(tint, Offset(w * 0.42f, h * 0.83f), Offset(w * 0.58f, h * 0.83f), strokeWidth = 1.3.dp.toPx())
                drawLine(tint, Offset(w * 0.50f, h * 0.38f), Offset(w * 0.50f, h * 0.52f), strokeWidth = 1.2.dp.toPx(), cap = StrokeCap.Round)
            }
            CategoryIconType.DUMBBELL -> {
                // Bar
                drawLine(tint, Offset(w * 0.20f, h * 0.50f), Offset(w * 0.80f, h * 0.50f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                // Left plates
                drawRoundRect(tint, Offset(w * 0.22f, h * 0.30f), Size(w * 0.08f, h * 0.40f), CornerRadius(1.dp.toPx(), 1.dp.toPx()), style = stroke)
                drawRoundRect(tint, Offset(w * 0.14f, h * 0.36f), Size(w * 0.08f, h * 0.28f), CornerRadius(1.dp.toPx(), 1.dp.toPx()), style = stroke)
                // Right plates
                drawRoundRect(tint, Offset(w * 0.70f, h * 0.30f), Size(w * 0.08f, h * 0.40f), CornerRadius(1.dp.toPx(), 1.dp.toPx()), style = stroke)
                drawRoundRect(tint, Offset(w * 0.78f, h * 0.36f), Size(w * 0.08f, h * 0.28f), CornerRadius(1.dp.toPx(), 1.dp.toPx()), style = stroke)
            }
            CategoryIconType.CHEF_HAT -> {
                val hat = Path().apply {
                    moveTo(w * 0.25f, h * 0.72f)
                    cubicTo(w * 0.12f, h * 0.58f, w * 0.18f, h * 0.35f, w * 0.35f, h * 0.35f)
                    cubicTo(w * 0.38f, h * 0.20f, w * 0.62f, h * 0.20f, w * 0.65f, h * 0.35f)
                    cubicTo(w * 0.82f, h * 0.35f, w * 0.88f, h * 0.58f, w * 0.75f, h * 0.72f)
                    close()
                }
                drawPath(hat, tint, style = stroke)
                // Brim band
                drawRoundRect(tint, Offset(w * 0.25f, h * 0.74f), Size(w * 0.50f, h * 0.12f), CornerRadius(1.dp.toPx(), 1.dp.toPx()), style = stroke)
            }
            CategoryIconType.MIC -> {
                // Capsule
                drawRoundRect(tint, Offset(w * 0.36f, h * 0.18f), Size(w * 0.28f, h * 0.42f), CornerRadius(4.dp.toPx(), 4.dp.toPx()), style = stroke)
                // Cradle arc
                val cradle = Path().apply {
                    moveTo(w * 0.24f, h * 0.40f)
                    cubicTo(w * 0.24f, h * 0.72f, w * 0.76f, h * 0.72f, w * 0.76f, h * 0.40f)
                }
                drawPath(cradle, tint, style = stroke)
                // Stand
                drawLine(tint, Offset(w * 0.50f, h * 0.68f), Offset(w * 0.50f, h * 0.84f), strokeWidth = 1.5.dp.toPx())
                drawLine(tint, Offset(w * 0.35f, h * 0.84f), Offset(w * 0.65f, h * 0.84f), strokeWidth = 1.5.dp.toPx(), cap = StrokeCap.Round)
            }
            CategoryIconType.HEADPHONES -> {
                // Headband
                val band = Path().apply {
                    moveTo(w * 0.20f, h * 0.55f)
                    cubicTo(w * 0.20f, h * 0.16f, w * 0.80f, h * 0.16f, w * 0.80f, h * 0.55f)
                }
                drawPath(band, tint, style = stroke)
                // Left earcup
                drawRoundRect(tint, Offset(w * 0.14f, h * 0.52f), Size(w * 0.14f, h * 0.32f), CornerRadius(3.dp.toPx(), 3.dp.toPx()), style = stroke)
                // Right earcup
                drawRoundRect(tint, Offset(w * 0.72f, h * 0.52f), Size(w * 0.14f, h * 0.32f), CornerRadius(3.dp.toPx(), 3.dp.toPx()), style = stroke)
            }
            CategoryIconType.PINE_TREE -> {
                val tree = Path().apply {
                    // Top Tier
                    moveTo(w * 0.50f, h * 0.16f)
                    lineTo(w * 0.68f, h * 0.38f)
                    lineTo(w * 0.58f, h * 0.38f)
                    // Mid Tier
                    lineTo(w * 0.74f, h * 0.58f)
                    lineTo(w * 0.62f, h * 0.58f)
                    // Bottom Tier
                    lineTo(w * 0.80f, h * 0.76f)
                    lineTo(w * 0.20f, h * 0.76f)
                    lineTo(w * 0.38f, h * 0.58f)
                    lineTo(w * 0.26f, h * 0.58f)
                    lineTo(w * 0.42f, h * 0.38f)
                    lineTo(w * 0.32f, h * 0.38f)
                    close()
                }
                drawPath(tree, tint, style = stroke)
                // Trunk
                drawRect(tint, Offset(w * 0.44f, h * 0.76f), Size(w * 0.12f, h * 0.12f))
            }
        }
    }
}

@Composable
fun InkStarIcon(
    modifier: Modifier = Modifier,
    tint: Color = ClayTheme.colors.ink,
    size: Dp = 16.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = Stroke(width = 1.3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val outerR = w * 0.45f
        val innerR = w * 0.20f
        val starPath = Path()
        for (i in 0 until 10) {
            val r = if (i % 2 == 0) outerR else innerR
            val angle = i * (PI / 5.0) - (PI / 2.0)
            val x = (cx + r * cos(angle)).toFloat()
            val y = (cy + r * sin(angle)).toFloat()
            if (i == 0) starPath.moveTo(x, y) else starPath.lineTo(x, y)
        }
        starPath.close()
        drawPath(starPath, tint, style = stroke)
    }
}

@Composable
fun InkClipboardIcon(
    modifier: Modifier = Modifier,
    tint: Color = ClayTheme.colors.ink,
    size: Dp = 24.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = this.size.width
        val h = this.size.height

        // Board
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.18f, h * 0.18f),
            size = Size(w * 0.64f, h * 0.74f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            style = stroke
        )
        // Clip
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.35f, h * 0.08f),
            size = Size(w * 0.30f, h * 0.16f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            style = stroke
        )
        // Paper lines
        drawLine(tint, Offset(w * 0.30f, h * 0.40f), Offset(w * 0.70f, h * 0.40f), strokeWidth = 1.2.dp.toPx(), cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.30f, h * 0.54f), Offset(w * 0.70f, h * 0.54f), strokeWidth = 1.2.dp.toPx(), cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.30f, h * 0.68f), Offset(w * 0.58f, h * 0.68f), strokeWidth = 1.2.dp.toPx(), cap = StrokeCap.Round)
    }
}

@Composable
fun InkLockIcon(
    modifier: Modifier = Modifier,
    tint: Color = ClayTheme.colors.ink,
    size: Dp = 16.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = this.size.width
        val h = this.size.height

        // Shackle
        val shackle = Path().apply {
            moveTo(w * 0.30f, h * 0.45f)
            lineTo(w * 0.30f, h * 0.28f)
            cubicTo(w * 0.30f, h * 0.12f, w * 0.70f, h * 0.12f, w * 0.70f, h * 0.28f)
            lineTo(w * 0.70f, h * 0.45f)
        }
        drawPath(shackle, tint, style = stroke)

        // Body
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.20f, h * 0.42f),
            size = Size(w * 0.60f, h * 0.46f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            style = stroke
        )

        // Keyhole
        drawCircle(tint, radius = 1.6.dp.toPx(), center = Offset(w * 0.50f, h * 0.60f))
        drawLine(tint, Offset(w * 0.50f, h * 0.62f), Offset(w * 0.50f, h * 0.72f), strokeWidth = 1.5.dp.toPx(), cap = StrokeCap.Round)
    }
}

@Composable
fun InkCheckIcon(
    modifier: Modifier = Modifier,
    tint: Color = ClayTheme.colors.ink,
    size: Dp = 16.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = this.size.width
        val h = this.size.height

        val checkPath = Path().apply {
            moveTo(w * 0.18f, h * 0.52f)
            lineTo(w * 0.42f, h * 0.76f)
            lineTo(w * 0.82f, h * 0.24f)
        }
        drawPath(checkPath, tint, style = stroke)
    }
}

@Composable
fun AchievementInkIcon(
    iconKey: String,
    modifier: Modifier = Modifier,
    tint: Color = ClayTheme.colors.ink,
    size: Dp = 24.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val thinStroke = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = this.size.width
        val h = this.size.height

        when (iconKey) {
            "first_sample" -> {
                // Erlenmeyer Flask
                val flask = Path().apply {
                    moveTo(w * 0.40f, h * 0.18f)
                    lineTo(w * 0.60f, h * 0.18f)
                    moveTo(w * 0.44f, h * 0.18f)
                    lineTo(w * 0.44f, h * 0.42f)
                    lineTo(w * 0.20f, h * 0.82f)
                    cubicTo(w * 0.20f, h * 0.86f, w * 0.24f, h * 0.86f, w * 0.28f, h * 0.86f)
                    lineTo(w * 0.72f, h * 0.86f)
                    cubicTo(w * 0.76f, h * 0.86f, w * 0.80f, h * 0.86f, w * 0.80f, h * 0.82f)
                    lineTo(w * 0.56f, h * 0.42f)
                    lineTo(w * 0.56f, h * 0.18f)
                }
                drawPath(flask, tint, style = stroke)
                // Fluid line & bubble
                drawLine(tint, Offset(w * 0.32f, h * 0.66f), Offset(w * 0.68f, h * 0.66f), strokeWidth = 1.2.dp.toPx(), cap = StrokeCap.Round)
                drawCircle(tint, radius = 1.5.dp.toPx(), center = Offset(w * 0.48f, h * 0.74f))
            }
            "clean_slate" -> {
                // Clean tablet / slate with sparkle
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.20f, h * 0.20f),
                    size = Size(w * 0.60f, h * 0.64f),
                    cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                    style = stroke
                )
                // Sparkle cross
                val cx = w * 0.50f
                val cy = h * 0.52f
                val spR = w * 0.16f
                drawLine(tint, Offset(cx - spR, cy), Offset(cx + spR, cy), strokeWidth = 1.5.dp.toPx(), cap = StrokeCap.Round)
                drawLine(tint, Offset(cx, cy - spR), Offset(cx, cy + spR), strokeWidth = 1.5.dp.toPx(), cap = StrokeCap.Round)
                drawCircle(tint, radius = 1.5.dp.toPx(), center = Offset(cx, cy))
            }
            "under_under" -> {
                // Downward trendline under threshold line
                // Dotted ceiling limit line
                val ceilingY = h * 0.32f
                drawLine(
                    color = tint.copy(alpha = 0.5f),
                    start = Offset(w * 0.16f, ceilingY),
                    end = Offset(w * 0.84f, ceilingY),
                    strokeWidth = 1.2.dp.toPx(),
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f))
                )
                // Downward step line
                val stepPath = Path().apply {
                    moveTo(w * 0.20f, h * 0.46f)
                    lineTo(w * 0.44f, h * 0.46f)
                    lineTo(w * 0.44f, h * 0.68f)
                    lineTo(w * 0.76f, h * 0.68f)
                }
                drawPath(stepPath, tint, style = stroke)
                // Down arrow head
                val arrow = Path().apply {
                    moveTo(w * 0.68f, h * 0.60f)
                    lineTo(w * 0.78f, h * 0.68f)
                    lineTo(w * 0.68f, h * 0.76f)
                }
                drawPath(arrow, tint, style = stroke)
            }
            "golden_week" -> {
                // Trophy cup
                val cup = Path().apply {
                    moveTo(w * 0.30f, h * 0.24f)
                    lineTo(w * 0.70f, h * 0.24f)
                    lineTo(w * 0.66f, h * 0.52f)
                    cubicTo(w * 0.64f, h * 0.66f, w * 0.36f, h * 0.66f, w * 0.34f, h * 0.52f)
                    close()
                }
                drawPath(cup, tint, style = stroke)
                // Left & right handles
                val leftHandle = Path().apply {
                    moveTo(w * 0.30f, h * 0.28f)
                    cubicTo(w * 0.14f, h * 0.32f, w * 0.14f, h * 0.48f, w * 0.34f, h * 0.50f)
                }
                drawPath(leftHandle, tint, style = thinStroke)
                val rightHandle = Path().apply {
                    moveTo(w * 0.70f, h * 0.28f)
                    cubicTo(w * 0.86f, h * 0.32f, w * 0.86f, h * 0.48f, w * 0.66f, h * 0.50f)
                }
                drawPath(rightHandle, tint, style = thinStroke)
                // Stem and base
                drawLine(tint, Offset(w * 0.50f, h * 0.64f), Offset(w * 0.50f, h * 0.78f), strokeWidth = 1.8.dp.toPx(), cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.34f, h * 0.78f), Offset(w * 0.66f, h * 0.78f), strokeWidth = 1.8.dp.toPx(), cap = StrokeCap.Round)
            }
            "night_owl_cured" -> {
                // Crescent Moon + Star
                val moon = Path().apply {
                    moveTo(w * 0.55f, h * 0.18f)
                    cubicTo(w * 0.30f, h * 0.22f, w * 0.20f, h * 0.48f, w * 0.32f, h * 0.74f)
                    cubicTo(w * 0.42f, h * 0.86f, w * 0.62f, h * 0.88f, w * 0.72f, h * 0.78f)
                    cubicTo(w * 0.52f, h * 0.76f, w * 0.42f, h * 0.56f, w * 0.48f, h * 0.36f)
                    cubicTo(w * 0.50f, h * 0.28f, w * 0.54f, h * 0.22f, w * 0.55f, h * 0.18f)
                    close()
                }
                drawPath(moon, tint, style = stroke)
                // Tiny star
                val sx = w * 0.72f
                val sy = h * 0.32f
                drawLine(tint, Offset(sx - 3.dp.toPx(), sy), Offset(sx + 3.dp.toPx(), sy), strokeWidth = 1.2.dp.toPx(), cap = StrokeCap.Round)
                drawLine(tint, Offset(sx, sy - 3.dp.toPx()), Offset(sx, sy + 3.dp.toPx()), strokeWidth = 1.2.dp.toPx(), cap = StrokeCap.Round)
            }
            "documentary_swap" -> {
                // Film / antidote frame
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.18f, h * 0.22f),
                    size = Size(w * 0.64f, h * 0.56f),
                    cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                    style = stroke
                )
                // Film perforations left & right
                drawLine(tint, Offset(w * 0.28f, h * 0.22f), Offset(w * 0.28f, h * 0.78f), strokeWidth = 1.dp.toPx(), cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.72f, h * 0.22f), Offset(w * 0.72f, h * 0.78f), strokeWidth = 1.dp.toPx(), cap = StrokeCap.Round)
                // Play triangle in center
                val playTriangle = Path().apply {
                    moveTo(w * 0.44f, h * 0.40f)
                    lineTo(w * 0.58f, h * 0.50f)
                    lineTo(w * 0.44f, h * 0.60f)
                    close()
                }
                drawPath(playTriangle, tint, style = stroke)
            }
            "goal_setter" -> {
                // Target / Bullseye
                drawCircle(tint, radius = w * 0.38f, center = Offset(w * 0.50f, h * 0.50f), style = stroke)
                drawCircle(tint, radius = w * 0.22f, center = Offset(w * 0.50f, h * 0.50f), style = thinStroke)
                drawCircle(tint, radius = 2.dp.toPx(), center = Offset(w * 0.50f, h * 0.50f))
            }
            "lab_veteran" -> {
                // Microscope
                val scopePath = Path().apply {
                    // Eyepiece / tube
                    moveTo(w * 0.36f, h * 0.20f)
                    lineTo(w * 0.54f, h * 0.38f)
                    moveTo(w * 0.32f, h * 0.24f)
                    lineTo(w * 0.40f, h * 0.16f)
                    // Arm curved back
                    moveTo(w * 0.58f, h * 0.36f)
                    cubicTo(w * 0.78f, h * 0.42f, w * 0.78f, h * 0.68f, w * 0.60f, h * 0.76f)
                }
                drawPath(scopePath, tint, style = stroke)
                // Stage
                drawLine(tint, Offset(w * 0.32f, h * 0.56f), Offset(w * 0.56f, h * 0.56f), strokeWidth = 1.8.dp.toPx(), cap = StrokeCap.Round)
                // Base
                drawLine(tint, Offset(w * 0.26f, h * 0.82f), Offset(w * 0.74f, h * 0.82f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
            }
            "zen_mode" -> {
                // Balancing cairn stones (3 stones)
                // Top stone
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.40f, h * 0.24f),
                    size = Size(w * 0.20f, h * 0.14f),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                    style = stroke
                )
                // Middle stone
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.30f, h * 0.42f),
                    size = Size(w * 0.40f, h * 0.16f),
                    cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
                    style = stroke
                )
                // Bottom stone
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.20f, h * 0.62f),
                    size = Size(w * 0.60f, h * 0.18f),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                    style = stroke
                )
            }
            else -> {
                // Fallback: star
                val cx = w / 2f
                val cy = h / 2f
                val outerR = w * 0.40f
                val innerR = w * 0.18f
                val starPath = Path()
                for (i in 0 until 10) {
                    val r = if (i % 2 == 0) outerR else innerR
                    val angle = i * (PI / 5.0) - (PI / 2.0)
                    val x = (cx + r * cos(angle)).toFloat()
                    val y = (cy + r * sin(angle)).toFloat()
                    if (i == 0) starPath.moveTo(x, y) else starPath.lineTo(x, y)
                }
                starPath.close()
                drawPath(starPath, tint, style = stroke)
            }
        }
    }
}

@Composable
fun InkClockIcon(
    modifier: Modifier = Modifier,
    tint: Color = ClayTheme.colors.ink,
    size: Dp = 18.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val r = (w.coerceAtMost(h) / 2f) - 1.5.dp.toPx()

        drawCircle(color = tint, radius = r, center = Offset(cx, cy), style = stroke)
        // Clock hands
        drawLine(tint, Offset(cx, cy), Offset(cx, cy - r * 0.55f), strokeWidth = 1.4.dp.toPx(), cap = StrokeCap.Round)
        drawLine(tint, Offset(cx, cy), Offset(cx + r * 0.45f, cy), strokeWidth = 1.4.dp.toPx(), cap = StrokeCap.Round)
    }
}

@Composable
fun InkLightningIcon(
    modifier: Modifier = Modifier,
    tint: Color = ClayTheme.colors.ink,
    size: Dp = 18.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = this.size.width
        val h = this.size.height

        val bolt = Path().apply {
            moveTo(w * 0.55f, h * 0.12f)
            lineTo(w * 0.25f, h * 0.52f)
            lineTo(w * 0.52f, h * 0.52f)
            lineTo(w * 0.45f, h * 0.88f)
            lineTo(w * 0.75f, h * 0.44f)
            lineTo(w * 0.48f, h * 0.44f)
            close()
        }
        drawPath(bolt, tint, style = stroke)
    }
}

@Composable
fun InkTargetIcon(
    modifier: Modifier = Modifier,
    tint: Color = ClayTheme.colors.ink,
    size: Dp = 18.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f

        drawCircle(tint, radius = w * 0.40f, center = Offset(cx, cy), style = stroke)
        drawCircle(tint, radius = w * 0.22f, center = Offset(cx, cy), style = Stroke(width = 1.dp.toPx()))
        drawCircle(tint, radius = 1.8.dp.toPx(), center = Offset(cx, cy))
    }
}

@Composable
fun InkMoonIcon(
    modifier: Modifier = Modifier,
    tint: Color = ClayTheme.colors.ink,
    size: Dp = 18.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = this.size.width
        val h = this.size.height

        val moon = Path().apply {
            moveTo(w * 0.55f, h * 0.15f)
            cubicTo(w * 0.28f, h * 0.20f, w * 0.18f, h * 0.48f, w * 0.30f, h * 0.76f)
            cubicTo(w * 0.40f, h * 0.88f, w * 0.62f, h * 0.90f, w * 0.75f, h * 0.80f)
            cubicTo(w * 0.52f, h * 0.78f, w * 0.40f, h * 0.56f, w * 0.46f, h * 0.35f)
            cubicTo(w * 0.48f, h * 0.26f, w * 0.52f, h * 0.20f, w * 0.55f, h * 0.15f)
            close()
        }
        drawPath(moon, tint, style = stroke)
    }
}

@Composable
fun InkSunIcon(
    modifier: Modifier = Modifier,
    tint: Color = ClayTheme.colors.ink,
    size: Dp = 18.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val r = w * 0.24f

        drawCircle(tint, radius = r, center = Offset(cx, cy), style = stroke)

        // 8 rays
        for (i in 0 until 8) {
            val angle = i * (PI / 4.0)
            val startR = r + 2.5.dp.toPx()
            val endR = r + 5.5.dp.toPx()
            val x1 = (cx + startR * cos(angle)).toFloat()
            val y1 = (cy + startR * sin(angle)).toFloat()
            val x2 = (cx + endR * cos(angle)).toFloat()
            val y2 = (cy + endR * sin(angle)).toFloat()
            drawLine(tint, Offset(x1, y1), Offset(x2, y2), strokeWidth = 1.3.dp.toPx(), cap = StrokeCap.Round)
        }
    }
}

@Composable
fun InkGearIcon(
    modifier: Modifier = Modifier,
    tint: Color = ClayTheme.colors.ink,
    size: Dp = 18.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val r = w * 0.25f

        drawCircle(tint, radius = r, center = Offset(cx, cy), style = stroke)
        drawCircle(tint, radius = 2.dp.toPx(), center = Offset(cx, cy))

        // 6 cogs
        for (i in 0 until 6) {
            val angle = i * (PI / 3.0)
            val startR = r
            val endR = r + 3.5.dp.toPx()
            val x1 = (cx + startR * cos(angle)).toFloat()
            val y1 = (cy + startR * sin(angle)).toFloat()
            val x2 = (cx + endR * cos(angle)).toFloat()
            val y2 = (cy + endR * sin(angle)).toFloat()
            drawLine(tint, Offset(x1, y1), Offset(x2, y2), strokeWidth = 2.5.dp.toPx(), cap = StrokeCap.Round)
        }
    }
}

@Composable
fun InkArrowBackIcon(
    modifier: Modifier = Modifier,
    tint: Color = ClayTheme.colors.ink,
    size: Dp = 24.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = this.size.width
        val h = this.size.height

        drawLine(tint, Offset(w * 0.22f, h * 0.50f), Offset(w * 0.78f, h * 0.50f), strokeWidth = 1.8.dp.toPx(), cap = StrokeCap.Round)
        val arrow = Path().apply {
            moveTo(w * 0.44f, h * 0.28f)
            lineTo(w * 0.22f, h * 0.50f)
            lineTo(w * 0.44f, h * 0.72f)
        }
        drawPath(arrow, tint, style = stroke)
    }
}
