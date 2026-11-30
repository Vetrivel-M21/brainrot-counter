package com.brainrotcounter.app.ui.components

import com.brainrotcounter.app.ui.theme.ClayTheme

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brainrotcounter.app.ui.theme.ClayCardPrimary
import com.brainrotcounter.app.ui.theme.ClayCardSecondary
import com.brainrotcounter.app.ui.theme.ClayShadowColor
import com.brainrotcounter.app.ui.theme.FredokaFontFamily
import com.brainrotcounter.app.ui.theme.InkOutline
import com.brainrotcounter.app.ui.theme.InkText
import com.brainrotcounter.app.ui.theme.InkTextMuted
import com.brainrotcounter.app.ui.theme.LabGreen
import com.brainrotcounter.app.ui.theme.PaperBackground
import com.brainrotcounter.app.ui.theme.WorkSansFontFamily
import com.brainrotcounter.app.ui.theme.clay
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Tactile Rotary Clay Dial:
 * - Debossed outer track with clinical ruler ticks
 * - Raised Pillow Center Marker (elevation 6dp)
 * - Rotary touch & drag gestures to dial in limits smoothly
 */
@Composable
fun ClayDial(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    range: ClosedFloatingPointRange<Float> = 20f..500f,
    size: Dp = 200.dp
) {
    val springFloat = rememberClaySpring<Float>(dampingRatio = 0.65f)
    val triggerSnapHaptic = rememberClayHaptic()
    var lastHapticValue by remember { mutableIntStateOf(value) }
    LaunchedEffect(value) {
        if (value != lastHapticValue) {
            lastHapticValue = value
            triggerSnapHaptic()
        }
    }
    val normalized = ((value - range.start) / (range.endInclusive - range.start)).coerceIn(0f, 1f)
    val animatedNormalized by animateFloatAsState(
        targetValue = normalized,
        animationSpec = springFloat,
        label = "dialSweep"
    )

    fun calculateValueFromOffset(offset: Offset, boxSize: Float) {
        val cx = boxSize / 2f
        val cy = boxSize / 2f
        val dx = offset.x - cx
        val dy = offset.y - cy

        // Calculate angle from 12 o'clock (-90 degrees) clockwise
        var angle = atan2(dy, dx) * (180f / PI.toFloat()) + 90f
        if (angle < 0f) angle += 360f

        // Map 0..360 to range
        val fraction = (angle / 360f).coerceIn(0f, 1f)
        val calculated = range.start + fraction * (range.endInclusive - range.start)
        // Step to nearest 10
        val stepped = ((calculated / 10f).roundToInt() * 10).coerceIn(range.start.toInt(), range.endInclusive.toInt())
        onValueChange(stepped)
    }

    Box(
        modifier = modifier
            .size(size)
            .semantics(mergeDescendants = true) {
                contentDescription = "Daily reel limit dial"
                stateDescription = "$value reels per day"
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = value.toFloat(),
                    range = range,
                    steps = (((range.endInclusive - range.start) / 10f).toInt() - 1).coerceAtLeast(0)
                )
                setProgress { targetValue ->
                    val stepped = ((targetValue / 10f).roundToInt() * 10)
                        .coerceIn(range.start.toInt(), range.endInclusive.toInt())
                    onValueChange(stepped)
                    true
                }
            }
            .pointerInput(range) {
                detectTapGestures { offset ->
                    calculateValueFromOffset(offset, this.size.width.toFloat())
                }
            }
            .pointerInput(range) {
                detectDragGestures { change, _ ->
                    change.consume()
                    calculateValueFromOffset(change.position, this.size.width.toFloat())
                }
            },
        contentAlignment = Alignment.Center
    ) {
        val palette = ClayTheme.colors

        // 1. Outer Circular Debossed Track & Ticks with Labels every 50
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f
            val trackStroke = 11.dp.toPx()
            val trackRadius = (w - trackStroke) / 2f - 18.dp.toPx()
            val arcRect = Size(trackRadius * 2f, trackRadius * 2f)
            val arcTopLeft = Offset(cx - trackRadius, cy - trackRadius)

            // Debossed groove
            drawArc(
                color = palette.cardSecondary,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcRect,
                style = Stroke(width = trackStroke, cap = StrokeCap.Round)
            )

            // Groove inset shadow
            drawArc(
                color = palette.shadowColor.copy(alpha = 0.20f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcRect,
                style = Stroke(width = trackStroke * 0.35f, cap = StrokeCap.Round)
            )

            // Active fill arc (Lab Green)
            drawArc(
                color = palette.green,
                startAngle = -90f,
                sweepAngle = animatedNormalized * 360f,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcRect,
                style = Stroke(width = trackStroke * 0.9f, cap = StrokeCap.Round)
            )

            // Minor ticks every 25 units
            var tickVal = 25
            while (tickVal <= range.endInclusive.toInt()) {
                val fraction = (tickVal - range.start) / (range.endInclusive - range.start)
                if (fraction in 0f..1f) {
                    val angleDeg = fraction * 360f - 90f
                    val angleRad = angleDeg * (PI.toFloat() / 180f)
                    val r1 = trackRadius + trackStroke * 0.55f
                    val r2 = r1 + 3.dp.toPx()
                    val p1 = Offset(cx + r1 * cos(angleRad), cy + r1 * sin(angleRad))
                    val p2 = Offset(cx + r2 * cos(angleRad), cy + r2 * sin(angleRad))
                    drawLine(
                        color = palette.outline.copy(alpha = 0.3f),
                        start = p1,
                        end = p2,
                        strokeWidth = 1.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
                tickVal += 25
            }

            // Major labels and ticks every 50 (50, 100, 150, 200, 250, 300, 350, 400, 450, 500)
            val labelValues = listOf(50, 100, 150, 200, 250, 300, 350, 400, 450, 500)
            drawIntoCanvas { canvas ->
                val textPaint = android.graphics.Paint().apply {
                    color = palette.inkMuted.toArgb()
                    textSize = 12.sp.toPx()
                    textAlign = android.graphics.Paint.Align.CENTER
                    isAntiAlias = true
                    typeface = android.graphics.Typeface.DEFAULT_BOLD
                }

                for (targetVal in labelValues) {
                    val fraction = ((targetVal - range.start) / (range.endInclusive - range.start)).coerceIn(0f, 1f)
                    val angleDeg = fraction * 360f - 90f
                    val angleRad = angleDeg * (PI.toFloat() / 180f)
                    val r1 = trackRadius + trackStroke * 0.55f
                    val r2 = r1 + 6.dp.toPx()

                    val p1 = Offset(cx + r1 * cos(angleRad), cy + r1 * sin(angleRad))
                    val p2 = Offset(cx + r2 * cos(angleRad), cy + r2 * sin(angleRad))

                    drawLine(
                        color = palette.ink.copy(alpha = 0.6f),
                        start = p1,
                        end = p2,
                        strokeWidth = 1.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )

                    val textRadius = r2 + 7.5.dp.toPx()
                    val textX = cx + textRadius * cos(angleRad)
                    val textY = cy + textRadius * sin(angleRad) + 3.dp.toPx()
                    canvas.nativeCanvas.drawText("$targetVal", textX, textY, textPaint)
                }
            }
        }

        // 2. Pillow Center Marker (Raised disk with depth 6dp)
        Box(
            modifier = Modifier
                .size(size * 0.54f)
                .clay(
                    elevation = 6.dp,
                    color = ClayTheme.colors.cardPrimary,
                    cornerRadius = (size * 0.54f / 2),
                    shadowColor = ClayTheme.colors.shadowColor
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "$value",
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    color = ClayTheme.colors.ink
                )
                Text(
                    text = "REELS / DAY",
                    fontFamily = WorkSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    letterSpacing = 1.sp,
                    color = ClayTheme.colors.inkMuted
                )
            }
        }
    }
}
