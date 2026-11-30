package com.brainrotcounter.app.ui.components

import com.brainrotcounter.app.ui.theme.ClayTheme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brainrotcounter.app.ui.theme.WorkSansFontFamily
import com.brainrotcounter.app.ui.theme.clay

/**
 * Tactile Clay Switch:
 * - Debossed clay track
 * - Pillow thumb that squishes (scaleX 1.12 then springs back) when toggled
 */
@Composable
fun ClaySwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val reduceMotion = rememberReduceMotion()
    val springDp = rememberClaySpring<Dp>(dampingRatio = 0.65f)
    val springFloat = rememberClaySpring<Float>(dampingRatio = 0.65f)
    val squishAnim = remember { Animatable(1.0f) }

    // Trigger slight horizontal squish (scaleX 1.12f -> 1.0f) on toggle
    LaunchedEffect(checked) {
        if (!reduceMotion) {
            squishAnim.snapTo(1.15f)
            squishAnim.animateTo(1.0f, springFloat)
        }
    }

    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 23.dp else 3.dp,
        animationSpec = springDp,
        label = "switchThumbOffset"
    )

    val trackColor = if (checked) ClayTheme.colors.primary.copy(alpha = 0.35f) else ClayTheme.colors.cardSecondary
    val thumbColor = if (checked) ClayTheme.colors.primary else ClayTheme.colors.cardPrimary
    val interactionSource = remember { MutableInteractionSource() }
    val triggerHaptic = rememberClayHaptic()
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.96f else 1.0f,
        animationSpec = springFloat,
        label = "switchPressScale"
    )

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                indication = null,
                interactionSource = interactionSource,
                onValueChange = {
                    triggerHaptic()
                    onCheckedChange(it)
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .scale(pressScale)
                .size(width = 54.dp, height = 32.dp)
                .clay(
                    elevation = 2.dp,
                    color = trackColor,
                    cornerRadius = 16.dp,
                    isDebossed = true,
                    shadowColor = ClayTheme.colors.shadowColor,
                    isDark = ClayTheme.colors.isDark,
                    hairlineColor = ClayTheme.colors.hairline,
                    clayEdgeColor = ClayTheme.colors.clayEdge,
                    cardSecondaryColor = ClayTheme.colors.cardSecondary
                ),
            contentAlignment = Alignment.CenterStart
        ) {
        // Pillow Thumb
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .scale(scaleX = squishAnim.value, scaleY = 1.0f)
                .size(26.dp)
                .clay(
                    elevation = 4.dp,
                    color = thumbColor,
                    cornerRadius = 13.dp,
                    shadowColor = ClayTheme.colors.shadowColor,
                    isDark = ClayTheme.colors.isDark,
                    hairlineColor = ClayTheme.colors.hairline,
                    clayEdgeColor = ClayTheme.colors.clayEdge,
                    cardSecondaryColor = ClayTheme.colors.cardSecondary
                )
        )
        }
    }
}

/**
 * Tactile Clay Slider:
 * - Debossed groove track
 * - Tactile clay knob that grows slightly while dragged (scale 1.15x)
 */
@Composable
fun ClaySlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    enabled: Boolean = true
) {
    var isDragging by remember { mutableStateOf(false) }
    var trackSize by remember { mutableStateOf(IntSize.Zero) }
    val springFloat = rememberClaySpring<Float>(dampingRatio = 0.65f)

    val knobScale by animateFloatAsState(
        targetValue = if (isDragging) 1.18f else 1.0f,
        animationSpec = springFloat,
        label = "sliderKnobScale"
    )

    val normalized = ((value - valueRange.start) / (valueRange.endInclusive - valueRange.start))
        .coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .semantics(mergeDescendants = true) {
                progressBarRangeInfo = ProgressBarRangeInfo(value, valueRange)
                if (enabled) {
                    setProgress { targetValue ->
                        val clamped = targetValue.coerceIn(valueRange.start, valueRange.endInclusive)
                        if (clamped != value) {
                            onValueChange(clamped)
                            true
                        } else {
                            false
                        }
                    }
                }
            }
            .onSizeChanged { trackSize = it }
            .pointerInput(enabled, valueRange) {
                if (!enabled) return@pointerInput
                detectTapGestures(
                    onPress = { offset ->
                        isDragging = true
                        val newFraction = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                        val newValue = valueRange.start + newFraction * (valueRange.endInclusive - valueRange.start)
                        onValueChange(newValue)
                        tryAwaitRelease()
                        isDragging = false
                    }
                )
            }
            .pointerInput(enabled, valueRange) {
                if (!enabled) return@pointerInput
                detectDragGestures(
                    onDragStart = { isDragging = true },
                    onDragEnd = { isDragging = false },
                    onDragCancel = { isDragging = false },
                    onDrag = { change, _ ->
                        change.consume()
                        val newFraction = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                        val newValue = valueRange.start + newFraction * (valueRange.endInclusive - valueRange.start)
                        onValueChange(newValue)
                    }
                )
            },
        contentAlignment = Alignment.CenterStart
    ) {
        val widthPx = trackSize.width.toFloat()

        // 1. Debossed Groove Track
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clay(
                    elevation = 2.dp,
                    color = ClayTheme.colors.cardSecondary,
                    cornerRadius = 6.dp,
                    isDebossed = true,
                    shadowColor = ClayTheme.colors.shadowColor
                )
        ) {
            // Filled section of groove
            if (widthPx > 0 && normalized > 0.01f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction = normalized)
                        .height(12.dp)
                        .clay(
                            elevation = 1.dp,
                            color = ClayTheme.colors.primary,
                            cornerRadius = 6.dp,
                            shadowColor = ClayTheme.colors.shadowColor
                        )
                )
            }
        }

        // 2. Growing Clay Knob (Thumb)
        if (widthPx > 0) {
            val knobRadiusPx = 14.dp.value * 2.5f
            val knobX = (normalized * (widthPx - knobRadiusPx * 2)).coerceAtLeast(0f)

            Box(
                modifier = Modifier
                    .offset(x = (knobX / (trackSize.width / (trackSize.width.toFloat().coerceAtLeast(1f)))).dp * 0.4f)
                    .scale(knobScale)
                    .size(28.dp)
                    .clay(
                        elevation = if (isDragging) 6.dp else 4.dp,
                        color = ClayTheme.colors.cardPrimary,
                        cornerRadius = 14.dp,
                        withBorder = true,
                        borderColor = ClayTheme.colors.outline,
                        shadowColor = ClayTheme.colors.shadowColor
                    )
            )
        }
    }
}

/**
 * Tactile Clay Checkbox:
 * - Small clay pebble box
 * - Animated ink checkmark path when checked
 */
@Composable
fun ClayCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val springFloat = rememberClaySpring<Float>(dampingRatio = 0.65f)
    val checkProgress by animateFloatAsState(
        targetValue = if (checked) 1.0f else 0.0f,
        animationSpec = springFloat,
        label = "checkboxProgress"
    )
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.92f else 1.0f,
        animationSpec = springFloat,
        label = "checkboxPressScale"
    )

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Checkbox,
                indication = null,
                interactionSource = interactionSource,
                onValueChange = onCheckedChange
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .scale(pressScale)
                .size(24.dp)
                .clay(
                    elevation = if (checked) 2.dp else 3.dp,
                    color = if (checked) ClayTheme.colors.primary else ClayTheme.colors.cardSecondary,
                    cornerRadius = 8.dp,
                    shadowColor = ClayTheme.colors.shadowColor
                ),
            contentAlignment = Alignment.Center
        ) {
        if (checkProgress > 0.05f) {
            val checkColor = ClayTheme.colors.onPrimary
            Canvas(modifier = Modifier.size(16.dp)) {
                val w = size.width
                val h = size.height

                val checkPath = Path().apply {
                    moveTo(w * 0.2f, h * 0.52f)
                    lineTo(w * 0.42f, h * 0.76f)
                    lineTo(w * 0.82f, h * 0.24f)
                }

                val pathMeasure = PathMeasure().apply {
                    setPath(checkPath, false)
                }
                val partialPath = Path()
                pathMeasure.getSegment(0f, pathMeasure.length * checkProgress, partialPath, true)

                drawPath(
                    path = partialPath,
                    color = checkColor,
                    style = Stroke(
                        width = 2.5.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }
        }
        }
    }
}

/**
 * Tactile Clay Radio Button:
 * - Soft clay circular pebble
 * - Clay inner dot expands with spring on selection
 */
@Composable
fun ClayRadioButton(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val springFloat = rememberClaySpring<Float>(dampingRatio = 0.65f)
    val dotScale by animateFloatAsState(
        targetValue = if (selected) 1.0f else 0.0f,
        animationSpec = springFloat,
        label = "radioDotScale"
    )
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.92f else 1.0f,
        animationSpec = springFloat,
        label = "radioPressScale"
    )

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .selectable(
                selected = selected,
                enabled = enabled,
                role = Role.RadioButton,
                indication = null,
                interactionSource = interactionSource,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .scale(pressScale)
                .size(24.dp)
                .clay(
                    elevation = 3.dp,
                    color = ClayTheme.colors.cardSecondary,
                    cornerRadius = 12.dp,
                    shadowColor = ClayTheme.colors.shadowColor
                ),
            contentAlignment = Alignment.Center
        ) {
            if (dotScale > 0.05f) {
                Box(
                    modifier = Modifier
                        .scale(dotScale)
                        .size(12.dp)
                        .clay(
                            elevation = 2.dp,
                            color = ClayTheme.colors.primary,
                            cornerRadius = 6.dp,
                            shadowColor = ClayTheme.colors.shadowColor
                        )
                )
            }
        }
    }
}
