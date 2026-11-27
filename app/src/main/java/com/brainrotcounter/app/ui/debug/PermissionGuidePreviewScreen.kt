package com.brainrotcounter.app.ui.debug

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brainrotcounter.app.ui.components.ClayCard
import com.brainrotcounter.app.ui.components.PermissionGuide
import com.brainrotcounter.app.ui.components.PermissionGuideType
import com.brainrotcounter.app.ui.theme.BackgroundNight
import com.brainrotcounter.app.ui.theme.BrainRotTheme
import com.brainrotcounter.app.ui.theme.FredokaFontFamily
import com.brainrotcounter.app.ui.theme.InkOutline
import com.brainrotcounter.app.ui.theme.InkText
import com.brainrotcounter.app.ui.theme.InkTextMuted
import com.brainrotcounter.app.ui.theme.LabGreen
import com.brainrotcounter.app.ui.theme.PaperBackground
import com.brainrotcounter.app.ui.theme.StampRed
import com.brainrotcounter.app.ui.theme.TextNight
import com.brainrotcounter.app.ui.theme.WorkSansFontFamily

enum class GuideViewportWidth(val title: String, val widthDp: Dp?) {
    FULL("Full", null),
    W412("412dp", 412.dp),
    W320("320dp", 320.dp)
}

/**
 * Debug-only verification screen for PermissionGuide:
 * - Types: ACCESSIBILITY, OVERLAY, BATTERY, RESTRICTED_SETTINGS
 * - Light and Night themes
 * - 320dp, 412dp, and Full viewport widths
 * - 200% font scale accessibility simulation
 * - Reduce-animations toggle
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PermissionGuidePreviewScreen(
    onNavigateBack: () -> Unit
) {
    var selectedType by remember { mutableStateOf(PermissionGuideType.ACCESSIBILITY) }
    var isNightTheme by remember { mutableStateOf(false) }
    var selectedWidth by remember { mutableStateOf(GuideViewportWidth.FULL) }
    var is200FontScale by remember { mutableStateOf(false) }
    var isReduceMotion by remember { mutableStateOf(false) }

    val bgColor = if (isNightTheme) BackgroundNight else PaperBackground
    val textColor = if (isNightTheme) TextNight else InkText

    BrainRotTheme(darkTheme = isNightTheme) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "PERMISSION GUIDE SUITE",
                                fontFamily = FredokaFontFamily,
                                style = MaterialTheme.typography.titleMedium,
                                color = textColor
                            )
                            Text(
                                text = "Interactive Animated Mock Phone",
                                fontFamily = WorkSansFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isNightTheme) TextNight.copy(alpha = 0.6f) else InkTextMuted
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = textColor
                            )
                        }
                    },
                    actions = {
                        FilterChip(
                            selected = isNightTheme,
                            onClick = { isNightTheme = !isNightTheme },
                            label = { Text(if (isNightTheme) "Night" else "Light", fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = StampRed,
                                selectedLabelColor = Color.White
                            )
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = bgColor)
                )
            },
            containerColor = bgColor
        ) { innerPadding ->
            val baseDensity = LocalDensity.current
            val adjustedDensity = remember(baseDensity, is200FontScale) {
                Density(
                    density = baseDensity.density,
                    fontScale = if (is200FontScale) 2.0f else 1.0f
                )
            }

            CompositionLocalProvider(LocalDensity provides adjustedDensity) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    // Control Header
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(bgColor)
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        // Row 1: Type Selection
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PermissionGuideType.entries.forEach { type ->
                                FilterChip(
                                    selected = selectedType == type,
                                    onClick = { selectedType = type },
                                    label = { Text(type.name, fontSize = 12.sp) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // Row 2: Width, Font Scale, Reduce-Motion
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                GuideViewportWidth.entries.forEach { opt ->
                                    FilterChip(
                                        selected = selectedWidth == opt,
                                        onClick = { selectedWidth = opt },
                                        label = { Text(opt.title, fontSize = 12.sp) }
                                    )
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                FilterChip(
                                    selected = isReduceMotion,
                                    onClick = { isReduceMotion = !isReduceMotion },
                                    label = { Text("Reduce Motion", fontSize = 12.sp) }
                                )
                                FilterChip(
                                    selected = is200FontScale,
                                    onClick = { is200FontScale = !is200FontScale },
                                    label = { Text(if (is200FontScale) "Aa 200%" else "Aa 100%", fontSize = 12.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = LabGreen,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }

                    // Content Container with Width constraint
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        val contentModifier = if (selectedWidth.widthDp != null) {
                            Modifier
                                .width(selectedWidth.widthDp!!)
                                .border(1.dp, InkOutline.copy(alpha = 0.25f))
                        } else {
                            Modifier.fillMaxWidth()
                        }

                        Column(
                            modifier = contentModifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp)
                        ) {
                            ClayCard(modifier = Modifier.fillMaxWidth()) {
                                PermissionGuide(
                                    type = selectedType,
                                    reduceMotion = isReduceMotion
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
