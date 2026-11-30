package com.brainrotcounter.app.ui.components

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brainrotcounter.app.ui.theme.ClayCardPrimary
import com.brainrotcounter.app.ui.theme.ClayCardRadius
import com.brainrotcounter.app.ui.theme.ClayCardSecondary
import com.brainrotcounter.app.ui.theme.ClayTheme
import com.brainrotcounter.app.ui.theme.FredokaFontFamily
import com.brainrotcounter.app.ui.theme.HighlighterYellow
import com.brainrotcounter.app.ui.theme.InkOutline
import com.brainrotcounter.app.ui.theme.InkText
import com.brainrotcounter.app.ui.theme.InkTextMuted
import com.brainrotcounter.app.ui.theme.WorkSansFontFamily
import com.brainrotcounter.app.ui.theme.clay

enum class LabTabPosition {
    NONE,
    TOP_LEFT,
    TOP_RIGHT
}

/**
 * Visual translucent laboratory masking tape snippet.
 */
@Composable
fun LabMaskingTape(
    modifier: Modifier = Modifier,
    label: String? = null,
    rotation: Float = -2.5f
) {
    Box(
        modifier = modifier
            .rotate(rotation)
            .background(
                color = HighlighterYellow.copy(alpha = 0.65f),
                shape = RoundedCornerShape(2.dp)
            )
            .border(0.5.dp, InkOutline.copy(alpha = 0.3f), RoundedCornerShape(2.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        if (!label.isNullOrEmpty()) {
            Text(
                text = label.uppercase(),
                fontFamily = WorkSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = InkText.copy(alpha = 0.85f),
                letterSpacing = 1.sp
            )
        }
    }
}

/**
 * Standard Clay Card:
 * - Soft molded clay surface (24dp corner radius, elevation 6dp)
 * - Optional tape corner / label tab
 * - High tactile contrast and warm organic depth
 */
@Composable
fun ClayCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = ClayTheme.colors.cardPrimary,
    elevation: Dp = 6.dp,
    cornerRadius: Dp = ClayCardRadius,
    withBorder: Boolean = false,
    tabLabel: String? = null,
    tabPosition: LabTabPosition = LabTabPosition.NONE,
    contentPadding: Dp = 20.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(modifier = modifier.semantics(mergeDescendants = true) {}) {
        // Main Clay Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clay(
                    elevation = elevation,
                    color = backgroundColor,
                    cornerRadius = cornerRadius,
                    withBorder = withBorder,
                    shadowColor = ClayTheme.colors.shadowColor
                )
                .padding(contentPadding)
        ) {
            CompositionLocalProvider(
                LocalContentColor provides ClayTheme.colors.ink
            ) {
                content()
            }
        }

        // Lab Washi Tape / Tab if enabled
        if (tabPosition != LabTabPosition.NONE && tabLabel != null) {
            when (tabPosition) {
                LabTabPosition.TOP_LEFT -> {
                    LabMaskingTape(
                        label = tabLabel,
                        rotation = -3f,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .offset(x = 16.dp, y = (-6).dp)
                    )
                }
                LabTabPosition.TOP_RIGHT -> {
                    LabMaskingTape(
                        label = tabLabel,
                        rotation = 3.5f,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = (-16).dp, y = (-6).dp)
                    )
                }
                LabTabPosition.NONE -> {}
            }
        }
    }
}

/**
 * Clay Stat Card with a "pressed-in" (debossed) number area:
 * Uses the inverted inner-shadow recipe (isDebossed = true)
 * for a tactile, recessed digital/lab counter display.
 */
@Composable
fun ClayStatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    unit: String? = null,
    valueColor: Color = ClayTheme.colors.ink,
    backgroundColor: Color = ClayTheme.colors.cardPrimary,
    debossedColor: Color = ClayTheme.colors.cardSecondary,
    badgeText: String? = null
) {
    ClayCard(
        modifier = modifier,
        backgroundColor = backgroundColor,
        contentPadding = 16.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title.uppercase(),
                fontFamily = WorkSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 1.sp,
                color = ClayTheme.colors.inkMuted
            )
            if (badgeText != null) {
                Spacer(modifier = Modifier.weight(1f))
                LabMaskingTape(label = badgeText, rotation = 0f)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Debossed (Pressed-in) Number Well
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clay(
                    elevation = 2.dp,
                    color = debossedColor,
                    cornerRadius = 16.dp,
                    isDebossed = true,
                    shadowColor = ClayTheme.colors.shadowColor
                )
                .padding(horizontal = 16.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = value,
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 32.sp,
                    color = valueColor
                )
                if (!unit.isNullOrEmpty()) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = unit,
                        fontFamily = WorkSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        color = ClayTheme.colors.inkMuted,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
            }
        }

        if (!subtitle.isNullOrEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = subtitle,
                fontFamily = WorkSansFontFamily,
                fontSize = 12.sp,
                color = ClayTheme.colors.inkMuted
            )
        }
    }
}
