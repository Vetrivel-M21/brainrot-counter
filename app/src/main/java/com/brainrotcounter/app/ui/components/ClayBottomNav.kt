package com.brainrotcounter.app.ui.components

import com.brainrotcounter.app.ui.theme.ClayTheme

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brainrotcounter.app.ui.navigation.AppTab
import com.brainrotcounter.app.ui.theme.clay

/**
 * Tactile Clay Bottom Navigation Bar:
 * - Molded clay bar container (elevation 8dp, 24dp top rounded corners)
 * - Selected tab indicator: a raised clay pebble that slides smoothly between items (200ms spring)
 * - Custom vector laboratory icons from InkIcons.kt (no system emoji)
 */
@Composable
fun ClayBottomNavBar(
    selectedTab: AppTab,
    onTabSelected: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val springDp = rememberClaySpring<Dp>(dampingRatio = 0.70f)
    val tabs = AppTab.entries
    val palette = ClayTheme.colors

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clay(
                elevation = 8.dp,
                color = palette.cardPrimary,
                cornerRadius = 24.dp,
                shadowColor = palette.shadowColor,
                isDark = palette.isDark,
                hairlineColor = palette.hairline,
                clayEdgeColor = palette.clayEdge,
                cardSecondaryColor = palette.cardSecondary
            )
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val totalWidth = maxWidth
            val tabWidth = totalWidth / tabs.size
            val selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0)

            // 1. Sliding Raised Pebble Indicator
            val indicatorOffset by animateDpAsState(
                targetValue = tabWidth * selectedIndex,
                animationSpec = springDp,
                label = "navIndicatorOffset"
            )

            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(tabWidth)
                    .heightIn(min = 56.dp)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
                    .clay(
                        elevation = 4.dp,
                        color = palette.background,
                        cornerRadius = 20.dp,
                        shadowColor = palette.shadowColor,
                        isDark = palette.isDark,
                        hairlineColor = palette.hairline,
                        clayEdgeColor = palette.clayEdge,
                        cardSecondaryColor = palette.cardSecondary,
                        glowColor = if (palette.isDark) palette.primary else null
                    )
            )

            // 2. Tab Items Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    val isSelected = tab == selectedTab
                    val itemTint = if (isSelected) palette.primary else palette.inkMuted

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 56.dp)
                            .clickable(
                                role = Role.Tab,
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                            ) {
                                onTabSelected(tab)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            when (tab) {
                                AppTab.HOME -> InkNavHomeIcon(tint = itemTint, size = 22.dp)
                                AppTab.STATS -> InkNavStatsIcon(tint = itemTint, size = 22.dp)
                                AppTab.WATCH -> InkNavWatchIcon(tint = itemTint, size = 22.dp)
                                AppTab.SETTINGS -> InkNavSettingsIcon(tint = itemTint, size = 22.dp)
                            }

                            Spacer(modifier = Modifier.height(2.dp))

                            Text(
                                text = tab.label,
                                style = ClayTheme.typography.badgeLabel.copy(
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                                ),
                                color = itemTint
                            )
                        }
                    }
                }
            }
        }
    }
}
