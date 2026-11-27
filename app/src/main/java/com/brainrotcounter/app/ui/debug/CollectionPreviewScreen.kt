package com.brainrotcounter.app.ui.debug

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brainrotcounter.app.domain.Achievement
import com.brainrotcounter.app.domain.AchievementProgress
import com.brainrotcounter.app.ui.collection.AchievementCollectionTile
import com.brainrotcounter.app.ui.components.ClayChip
import com.brainrotcounter.app.ui.components.InkArrowBackIcon
import com.brainrotcounter.app.ui.theme.BrainRotCounterTheme
import com.brainrotcounter.app.ui.theme.InkLight
import com.brainrotcounter.app.ui.theme.InkMutedLight
import com.brainrotcounter.app.ui.theme.PaperBackground

enum class PreviewTileState {
    LOCKED,
    IN_PROGRESS,
    UNLOCKED
}

/**
 * Debug Preview Screen for Collection Tiles:
 * Displays all 9 tiles across Locked / In-Progress / Unlocked states,
 * Light and Night themes, 320dp and 412dp viewport widths, and 100% vs 200% font scale.
 */
@Composable
fun CollectionPreviewScreen(
    onNavigateBack: () -> Unit
) {
    var isDarkTheme by remember { mutableStateOf(false) }
    var selectedWidthDp by remember { mutableStateOf(412) }
    var fontScale by remember { mutableStateOf(1.0f) }
    var tileState by remember { mutableStateOf(PreviewTileState.IN_PROGRESS) }

    val currentDensity = LocalDensity.current
    val customDensity = remember(currentDensity, fontScale) {
        Density(density = currentDensity.density, fontScale = fontScale)
    }

    BrainRotCounterTheme(darkTheme = isDarkTheme) {
        CompositionLocalProvider(LocalDensity provides customDensity) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PaperBackground)
                    .padding(16.dp)
            ) {
                // Top bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable { onNavigateBack() },
                        contentAlignment = Alignment.Center
                    ) {
                        InkArrowBackIcon(tint = InkLight, size = 24.dp)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Collection Tile Debug Preview",
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                        color = InkLight
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Control Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ClayChip(
                        label = if (isDarkTheme) "Night Theme" else "Light Theme",
                        selected = isDarkTheme,
                        onClick = { isDarkTheme = !isDarkTheme }
                    )
                    ClayChip(
                        label = "${selectedWidthDp}dp",
                        selected = true,
                        onClick = { selectedWidthDp = if (selectedWidthDp == 412) 320 else 412 }
                    )
                    ClayChip(
                        label = "${(fontScale * 100).toInt()}% Font",
                        selected = fontScale > 1.0f,
                        onClick = { fontScale = if (fontScale == 1.0f) 2.0f else 1.0f }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ClayChip(
                        label = "Locked (0/N)",
                        selected = tileState == PreviewTileState.LOCKED,
                        onClick = { tileState = PreviewTileState.LOCKED }
                    )
                    ClayChip(
                        label = "In-Progress",
                        selected = tileState == PreviewTileState.IN_PROGRESS,
                        onClick = { tileState = PreviewTileState.IN_PROGRESS }
                    )
                    ClayChip(
                        label = "Unlocked",
                        selected = tileState == PreviewTileState.UNLOCKED,
                        onClick = { tileState = PreviewTileState.UNLOCKED }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Scrollable viewport constrained to selected width
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .width(selectedWidthDp.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        val allAchievements = Achievement.entries
                        for (i in allAchievements.indices step 2) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                val a1 = allAchievements[i]
                                val p1 = when (tileState) {
                                    PreviewTileState.LOCKED -> AchievementProgress(false, 0, a1.target)
                                    PreviewTileState.IN_PROGRESS -> AchievementProgress(false, (a1.target / 2).coerceAtLeast(1), a1.target)
                                    PreviewTileState.UNLOCKED -> AchievementProgress(true, a1.target, a1.target, unlockedAt = System.currentTimeMillis() - 86400000L, isSeen = true)
                                }
                                AchievementCollectionTile(
                                    achievement = a1,
                                    progress = p1,
                                    modifier = Modifier.weight(1f),
                                    onClick = {}
                                )

                                if (i + 1 < allAchievements.size) {
                                    val a2 = allAchievements[i + 1]
                                    val p2 = when (tileState) {
                                        PreviewTileState.LOCKED -> AchievementProgress(false, 0, a2.target)
                                        PreviewTileState.IN_PROGRESS -> AchievementProgress(false, (a2.target / 2).coerceAtLeast(1), a2.target)
                                        PreviewTileState.UNLOCKED -> AchievementProgress(true, a2.target, a2.target, unlockedAt = System.currentTimeMillis() - 172800000L, isSeen = true)
                                    }
                                    AchievementCollectionTile(
                                        achievement = a2,
                                        progress = p2,
                                        modifier = Modifier.weight(1f),
                                        onClick = {}
                                    )
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }
        }
    }
}
