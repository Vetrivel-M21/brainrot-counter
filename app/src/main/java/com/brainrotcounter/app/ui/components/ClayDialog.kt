package com.brainrotcounter.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.brainrotcounter.app.ui.theme.ClayCardRadius
import com.brainrotcounter.app.ui.theme.ClayTheme
import com.brainrotcounter.app.ui.theme.FredokaFontFamily
import com.brainrotcounter.app.ui.theme.WorkSansFontFamily
import com.brainrotcounter.app.ui.theme.clay

/**
 * Tactile Clay Dialog:
 * - Soft clay panel (elevation 10dp, cornerRadius 24dp)
 * - Fredoka title, Work Sans body
 * - Clay pillow buttons for actions
 */
@Composable
fun ClayDialog(
    onDismissRequest: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    backgroundColor: Color = ClayTheme.colors.cardPrimary,
    confirmButton: @Composable () -> Unit,
    dismissButton: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Dialog(onDismissRequest = onDismissRequest) {
        val palette = ClayTheme.colors
        Box(
            modifier = modifier
                .fillMaxWidth()
                .clay(
                    elevation = 10.dp,
                    color = backgroundColor,
                    cornerRadius = ClayCardRadius,
                    shadowColor = palette.shadowColor,
                    isDark = palette.isDark,
                    hairlineColor = palette.hairline,
                    clayEdgeColor = palette.clayEdge,
                    cardSecondaryColor = palette.cardSecondary
                )
                .padding(24.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = title,
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 20.sp,
                    color = ClayTheme.colors.ink
                )

                Spacer(modifier = Modifier.height(14.dp))

                CompositionLocalProvider(
                    LocalContentColor provides ClayTheme.colors.ink
                ) {
                    content()
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (dismissButton != null) {
                        dismissButton()
                        Spacer(modifier = Modifier.weight(1f))
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                    confirmButton()
                }
            }
        }
    }
}

/**
 * Tactile Clay Bottom Sheet Panel:
 * Soft clay container with a top drag-handle pebble.
 */
@Composable
fun ClayBottomSheetPanel(
    modifier: Modifier = Modifier,
    backgroundColor: Color = ClayTheme.colors.cardPrimary,
    cornerRadius: Dp = 28.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clay(
                elevation = 12.dp,
                color = backgroundColor,
                cornerRadius = cornerRadius,
                shadowColor = ClayTheme.colors.shadowColor
            )
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Drag handle pebble
        Box(
            modifier = Modifier
                .size(width = 44.dp, height = 6.dp)
                .clay(
                    elevation = 2.dp,
                    color = ClayTheme.colors.cardSecondary,
                    cornerRadius = 3.dp,
                    shadowColor = ClayTheme.colors.shadowColor
                )
        )

        Spacer(modifier = Modifier.height(16.dp))

        CompositionLocalProvider(
            LocalContentColor provides ClayTheme.colors.ink
        ) {
            content()
        }
    }
}
