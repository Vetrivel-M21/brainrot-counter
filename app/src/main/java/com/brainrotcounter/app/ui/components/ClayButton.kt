package com.brainrotcounter.app.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brainrotcounter.app.ui.theme.ClayButtonRadius
import com.brainrotcounter.app.ui.theme.ClayTheme
import com.brainrotcounter.app.ui.theme.FredokaFontFamily
import com.brainrotcounter.app.ui.theme.clay

enum class ClayButtonStyle {
    PRIMARY,    // Lab green clay with cream text
    SECONDARY,  // Cream clay with ink text
    DANGER,     // Stamp red clay with cream text
    CUSTOM
}

/**
 * Tactile Pillow Button:
 * - Resting depth 6dp
 * - On press: translates down 4dp, shadow shrinks (elevation 6dp -> 2dp), scale shrinks to 0.98
 * - Springs back with a gentle overshoot (150-220ms)
 * - M3 Theme & WCAG AA contrast compliant
 */
@Composable
fun ClayButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: ClayButtonStyle = ClayButtonStyle.PRIMARY,
    containerColor: Color = when (style) {
        ClayButtonStyle.PRIMARY -> ClayTheme.colors.primary
        ClayButtonStyle.SECONDARY -> ClayTheme.colors.cardPrimary
        ClayButtonStyle.DANGER -> ClayTheme.colors.danger
        ClayButtonStyle.CUSTOM -> ClayTheme.colors.cardPrimary
    },
    contentColor: Color = when (style) {
        ClayButtonStyle.PRIMARY -> ClayTheme.colors.onPrimary
        ClayButtonStyle.SECONDARY -> ClayTheme.colors.ink
        ClayButtonStyle.DANGER -> ClayTheme.colors.onDanger
        ClayButtonStyle.CUSTOM -> ClayTheme.colors.ink
    },
    cornerRadius: Dp = ClayButtonRadius,
    shape: Shape = RoundedCornerShape(cornerRadius),
    contentPadding: PaddingValues = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    content: @Composable RowScope.() -> Unit
) {
    val isPressed by interactionSource.collectIsPressedAsState()
    val springSpecDp = rememberClaySpring<Dp>(dampingRatio = 0.65f)
    val springSpecFloat = rememberClaySpring<Float>(dampingRatio = 0.65f)

    // Animated tactile press transforms:
    // Resting: elevation 6dp, translateY 0dp, scale 1.0f
    // Pressed: elevation 2dp, translateY 4dp, scale 0.98f
    val currentElevation by animateDpAsState(
        targetValue = if (!enabled) 0.dp else if (isPressed) 2.dp else 6.dp,
        animationSpec = springSpecDp,
        label = "clayElevation"
    )
    val offsetY by animateDpAsState(
        targetValue = if (enabled && isPressed) 4.dp else 0.dp,
        animationSpec = springSpecDp,
        label = "clayOffsetY"
    )
    val scale by animateFloatAsState(
        targetValue = if (enabled && isPressed) 0.98f else 1.0f,
        animationSpec = springSpecFloat,
        label = "clayScale"
    )

    val palette = ClayTheme.colors
    val actualContainerColor = if (enabled) containerColor else palette.cardSecondary.copy(alpha = 0.6f)
    val actualContentColor = if (enabled) contentColor else palette.inkMuted.copy(alpha = 0.6f)

    Box(
        modifier = modifier
            .offset(y = offsetY)
            .scale(scale)
            .clay(
                elevation = currentElevation,
                color = actualContainerColor,
                cornerRadius = cornerRadius,
                withBorder = style == ClayButtonStyle.SECONDARY,
                borderColor = palette.outline,
                shadowColor = palette.shadowColor,
                isDark = palette.isDark,
                hairlineColor = palette.hairline,
                clayEdgeColor = palette.clayEdge,
                cardSecondaryColor = palette.cardSecondary,
                glowColor = if (palette.isDark && style == ClayButtonStyle.PRIMARY && enabled) palette.primary else null
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null, // Custom physical animation replaces default ripple
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .padding(contentPadding),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProvideTextStyle(
                value = TextStyle(
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp,
                    color = actualContentColor
                )
            ) {
                content()
            }
        }
    }
}

/**
 * Secondary clay pillow button convenience overload.
 */
@Composable
fun ClaySecondaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
    content: @Composable RowScope.() -> Unit
) {
    ClayButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        style = ClayButtonStyle.SECONDARY,
        contentPadding = contentPadding,
        content = content
    )
}

/**
 * Danger clay pillow button convenience overload.
 */
@Composable
fun ClayDangerButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    ClayButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        style = ClayButtonStyle.DANGER,
        content = content
    )
}
