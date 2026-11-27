package com.brainrotcounter.app.ui.debug

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import com.brainrotcounter.app.domain.BrainState
import com.brainrotcounter.app.ui.brain.BrainCharacter
import com.brainrotcounter.app.ui.brain.BrainDetailLevel
import com.brainrotcounter.app.ui.components.ClayBottomNavBar
import com.brainrotcounter.app.ui.components.ClayButton
import com.brainrotcounter.app.ui.components.ClayButtonStyle
import com.brainrotcounter.app.ui.components.ClayCard
import com.brainrotcounter.app.ui.components.ClayCheckbox
import com.brainrotcounter.app.ui.components.ClayChip
import com.brainrotcounter.app.ui.components.ClayDial
import com.brainrotcounter.app.ui.components.ClayIntegrityBar
import com.brainrotcounter.app.ui.components.ClayProgressBar
import com.brainrotcounter.app.ui.components.ClayRadioButton
import com.brainrotcounter.app.ui.components.ClaySecondaryButton
import com.brainrotcounter.app.ui.components.ClaySlider
import com.brainrotcounter.app.ui.components.ClayStatCard
import com.brainrotcounter.app.ui.components.ClaySwitch
import com.brainrotcounter.app.ui.components.LabTabPosition
import com.brainrotcounter.app.ui.components.StampBadge
import com.brainrotcounter.app.ui.navigation.AppTab
import com.brainrotcounter.app.ui.theme.BackgroundNight
import com.brainrotcounter.app.ui.theme.BrainRotTheme
import com.brainrotcounter.app.ui.theme.ClayCardNightPrimary
import com.brainrotcounter.app.ui.theme.ClayCardPrimary
import com.brainrotcounter.app.ui.theme.ClayCardSecondary
import com.brainrotcounter.app.ui.theme.FredokaFontFamily
import com.brainrotcounter.app.ui.theme.InkLight
import com.brainrotcounter.app.ui.theme.InkMutedLight
import com.brainrotcounter.app.ui.theme.InkOutline
import com.brainrotcounter.app.ui.theme.InkText
import com.brainrotcounter.app.ui.theme.InkTextMuted
import com.brainrotcounter.app.ui.theme.LabGreen
import com.brainrotcounter.app.ui.theme.PaperBackground
import com.brainrotcounter.app.ui.theme.StampRed
import com.brainrotcounter.app.ui.theme.SurfaceLight
import com.brainrotcounter.app.ui.theme.SurfaceNight
import com.brainrotcounter.app.ui.theme.TextNight
import com.brainrotcounter.app.ui.theme.WorkSansFontFamily
import com.brainrotcounter.app.ui.theme.clay
import com.brainrotcounter.app.ui.theme.color

enum class DebugPreviewTab {
    COMPONENTS,
    MASCOT
}

enum class ViewportWidthOption(val title: String, val widthDp: Dp?) {
    FULL("Full", null),
    W412("412dp", 412.dp),
    W320("320dp", 320.dp)
}

/**
 * Diagnostic visual verification screen:
 * Demonstrates:
 * 1. All Clay Lab components in every state (default, pressed simulation, disabled, selected).
 * 2. Light & Night theme rendering.
 * 3. 320dp (narrow phone) and 412dp (standard modern phone) container widths.
 * 4. 200% font scale accessibility simulation.
 * 5. Clay Brain Mascot at 48dp, 96dp, 220dp with tactile animations.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrainPreviewScreen(
    onNavigateBack: () -> Unit
) {
    var isNightTheme by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(DebugPreviewTab.COMPONENTS) }
    var selectedWidthOption by remember { mutableStateOf(ViewportWidthOption.FULL) }
    var is200FontScale by remember { mutableStateOf(false) }
    var selectedBrainFilter by remember { mutableStateOf<BrainState?>(null) }

    val bgColor = if (isNightTheme) BackgroundNight else PaperBackground
    val textColor = if (isNightTheme) TextNight else InkText
    val surfaceColor = if (isNightTheme) ClayCardNightPrimary else ClayCardPrimary

    BrainRotTheme(darkTheme = isNightTheme) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "CLAY LAB PREVIEW SUITE",
                                fontFamily = FredokaFontFamily,
                                style = MaterialTheme.typography.titleMedium,
                                color = textColor
                            )
                            Text(
                                text = "Tactile Clay Surfaces & Microinteractions",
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
                        // Night / Light Theme Toggle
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
                    // Control Header (Tab selector, Width selector, 200% font scale toggle)
                    ClayLabToolbar(
                        selectedTab = selectedTab,
                        onTabSelect = { selectedTab = it },
                        selectedWidth = selectedWidthOption,
                        onWidthSelect = { selectedWidthOption = it },
                        is200FontScale = is200FontScale,
                        onToggleFontScale = { is200FontScale = !is200FontScale },
                        isNightTheme = isNightTheme
                    )

                    // Content Container (respects width setting)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        val contentModifier = if (selectedWidthOption.widthDp != null) {
                            Modifier
                                .width(selectedWidthOption.widthDp!!)
                                .border(1.dp, InkOutline.copy(alpha = 0.25f))
                        } else {
                            Modifier.fillMaxWidth()
                        }

                        Box(modifier = contentModifier.fillMaxSize()) {
                            when (selectedTab) {
                                DebugPreviewTab.COMPONENTS -> {
                                    ClayComponentsShowcase(isNightTheme = isNightTheme)
                                }
                                DebugPreviewTab.MASCOT -> {
                                    BrainMascotShowcase(
                                        isNightTheme = isNightTheme,
                                        selectedFilter = selectedBrainFilter,
                                        onSelectFilter = { selectedBrainFilter = it },
                                        surfaceColor = surfaceColor,
                                        textColor = textColor
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ClayLabToolbar(
    selectedTab: DebugPreviewTab,
    onTabSelect: (DebugPreviewTab) -> Unit,
    selectedWidth: ViewportWidthOption,
    onWidthSelect: (ViewportWidthOption) -> Unit,
    is200FontScale: Boolean,
    onToggleFontScale: () -> Unit,
    isNightTheme: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (isNightTheme) BackgroundNight else PaperBackground)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // Row 1: Section Tabs (Components vs Mascot)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedTab == DebugPreviewTab.COMPONENTS,
                onClick = { onTabSelect(DebugPreviewTab.COMPONENTS) },
                label = { Text("COMPONENTS SHOWCASE", fontFamily = FredokaFontFamily, fontSize = 12.sp) }
            )
            FilterChip(
                selected = selectedTab == DebugPreviewTab.MASCOT,
                onClick = { onTabSelect(DebugPreviewTab.MASCOT) },
                label = { Text("CLAY MASCOT (5)", fontFamily = FredokaFontFamily, fontSize = 12.sp) }
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Row 2: Viewport Width & Font Scale Switches
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                ViewportWidthOption.entries.forEach { option ->
                    FilterChip(
                        selected = selectedWidth == option,
                        onClick = { onWidthSelect(option) },
                        label = { Text(option.title, fontSize = 12.sp) }
                    )
                }
            }

            FilterChip(
                selected = is200FontScale,
                onClick = onToggleFontScale,
                label = { Text(if (is200FontScale) "Aa 200%" else "Aa 100%", fontSize = 12.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = LabGreen,
                    selectedLabelColor = Color.White
                )
            )
        }
    }
}

/**
 * All Clay Lab components rendered in Default, Pressed, Disabled, and Selected states.
 */
@Composable
private fun ClayComponentsShowcase(isNightTheme: Boolean) {
    val scrollState = rememberScrollState()

    // Interactive component test states
    var switchState by remember { mutableStateOf(true) }
    var checkboxState by remember { mutableStateOf(true) }
    var radioSelected by remember { mutableIntStateOf(1) }
    var sliderValue by remember { mutableFloatStateOf(0.45f) }
    var dialValue by remember { mutableIntStateOf(45) }
    var chipIndex by remember { mutableIntStateOf(0) }
    var navTab by remember { mutableStateOf(AppTab.HOME) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Section 1: Buttons
        SectionHeader("1. BUTTONS (PILLOW CLAY - RESTING 6DP, ON-PRESS 2DP)")
        ClayCard(modifier = Modifier.fillMaxWidth()) {
            Text("Primary (Lab Green Clay)", fontFamily = WorkSansFontFamily, fontSize = 13.sp, color = InkTextMuted)
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                ClayButton(onClick = {}, style = ClayButtonStyle.PRIMARY, modifier = Modifier.weight(1f)) {
                    Text("ACTIVE (REST)", fontFamily = FredokaFontFamily, fontSize = 12.sp)
                }
                ClayButton(onClick = {}, enabled = false, style = ClayButtonStyle.PRIMARY, modifier = Modifier.weight(1f)) {
                    Text("DISABLED", fontFamily = FredokaFontFamily, fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text("Secondary (Cream Clay)", fontFamily = WorkSansFontFamily, fontSize = 13.sp, color = InkTextMuted)
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                ClaySecondaryButton(onClick = {}, modifier = Modifier.weight(1f)) {
                    Text("ACTIVE (REST)", fontFamily = FredokaFontFamily, fontSize = 12.sp)
                }
                ClaySecondaryButton(onClick = {}, enabled = false, modifier = Modifier.weight(1f)) {
                    Text("DISABLED", fontFamily = FredokaFontFamily, fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text("Danger (Stamp Red Clay)", fontFamily = WorkSansFontFamily, fontSize = 13.sp, color = InkTextMuted)
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                ClayButton(onClick = {}, style = ClayButtonStyle.DANGER, modifier = Modifier.weight(1f)) {
                    Text("RESET DATA", fontFamily = FredokaFontFamily, fontSize = 12.sp)
                }
                ClayButton(onClick = {}, enabled = false, style = ClayButtonStyle.DANGER, modifier = Modifier.weight(1f)) {
                    Text("DISABLED", fontFamily = FredokaFontFamily, fontSize = 12.sp)
                }
            }
        }

        // Section 2: Cards & Debossed Stat Cards
        SectionHeader("2. CARDS & DEBOSSED STAT WELLS")
        ClayCard(
            modifier = Modifier.fillMaxWidth(),
            tabLabel = "SPECIMEN DOSSIER",
            tabPosition = LabTabPosition.TOP_LEFT
        ) {
            Text(
                text = "Primary Clay Card with Laboratory Washi Tape Tab",
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = InkText
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Molded 24dp radius with +12% lightness highlight and -10% shade gradient.",
                fontFamily = WorkSansFontFamily,
                fontSize = 14.sp,
                color = InkTextMuted
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ClayStatCard(
                title = "TODAY'S REELS",
                value = "42",
                unit = "SCROLLED",
                modifier = Modifier.weight(1f)
            )
            ClayStatCard(
                title = "DAILY TARGET",
                value = "60",
                unit = "CEILING",
                modifier = Modifier.weight(1f)
            )
        }

        // Section 3: Switches, Checkboxes, Radios
        SectionHeader("3. CONTROLS (SWITCHES, CHECKBOXES, RADIOS)")
        ClayCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Clay Switch (Squish on Toggle)", fontFamily = WorkSansFontFamily, fontSize = 14.sp, color = InkText)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ClaySwitch(checked = switchState, onCheckedChange = { switchState = it })
                    ClaySwitch(checked = false, onCheckedChange = {}, enabled = false)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Clay Checkbox (Animated Ink Path)", fontFamily = WorkSansFontFamily, fontSize = 14.sp, color = InkText)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ClayCheckbox(checked = checkboxState, onCheckedChange = { checkboxState = it })
                    ClayCheckbox(checked = false, onCheckedChange = {}, enabled = false)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Clay Radio Buttons", fontFamily = WorkSansFontFamily, fontSize = 14.sp, color = InkText)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ClayRadioButton(selected = radioSelected == 1, onClick = { radioSelected = 1 })
                    ClayRadioButton(selected = radioSelected == 2, onClick = { radioSelected = 2 })
                    ClayRadioButton(selected = false, onClick = {}, enabled = false)
                }
            }
        }

        // Section 4: Sliders & Rotary Dial
        SectionHeader("4. SLIDERS & ROTARY CLAY DIAL")
        ClayCard(modifier = Modifier.fillMaxWidth()) {
            Text("Tactile Slider (Debossed Groove + Growing Knob): ${(sliderValue * 100).toInt()}%", fontFamily = WorkSansFontFamily, fontSize = 14.sp, color = InkText)
            Spacer(modifier = Modifier.height(8.dp))
            ClaySlider(value = sliderValue, onValueChange = { sliderValue = it }, modifier = Modifier.fillMaxWidth())

            Spacer(modifier = Modifier.height(12.dp))
            Text("Disabled Slider:", fontFamily = WorkSansFontFamily, fontSize = 13.sp, color = InkTextMuted)
            Spacer(modifier = Modifier.height(6.dp))
            ClaySlider(value = 0.35f, onValueChange = {}, enabled = false, modifier = Modifier.fillMaxWidth())

            Spacer(modifier = Modifier.height(16.dp))
            Text("Rotary Clay Dial (Interactive Drag/Tap):", fontFamily = WorkSansFontFamily, fontSize = 14.sp, color = InkText)
            Spacer(modifier = Modifier.height(10.dp))
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                ClayDial(
                    value = dialValue,
                    onValueChange = { dialValue = it },
                    range = 15f..120f,
                    size = 180.dp
                )
            }
        }

        // Section 5: Progress Bars & Integrity Tubes
        SectionHeader("5. PROGRESS BARS & INTEGRITY TUBES")
        ClayCard(modifier = Modifier.fillMaxWidth()) {
            Text("Standard Clay Progress (25% & 75%)", fontFamily = WorkSansFontFamily, fontSize = 13.sp, color = InkTextMuted)
            Spacer(modifier = Modifier.height(6.dp))
            ClayProgressBar(progress = 0.25f, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            ClayProgressBar(progress = 0.75f, modifier = Modifier.fillMaxWidth())

            Spacer(modifier = Modifier.height(14.dp))
            Text("Brain Integrity Tubes (Health Gradient)", fontFamily = WorkSansFontFamily, fontSize = 13.sp, color = InkTextMuted)
            Spacer(modifier = Modifier.height(6.dp))
            ClayIntegrityBar(healthPercent = 95, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(6.dp))
            ClayIntegrityBar(healthPercent = 50, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(6.dp))
            ClayIntegrityBar(healthPercent = 15, modifier = Modifier.fillMaxWidth())
        }

        // Section 6: Chips & Bottom Nav Bar
        SectionHeader("6. CHIPS & MOLDED BOTTOM NAVIGATION")
        ClayCard(modifier = Modifier.fillMaxWidth()) {
            Text("Clay Pebble Chips (Spring Click)", fontFamily = WorkSansFontFamily, fontSize = 13.sp, color = InkTextMuted)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ClayChip(label = "TODAY", selected = chipIndex == 0, onClick = { chipIndex = 0 })
                ClayChip(label = "7 DAYS", selected = chipIndex == 1, onClick = { chipIndex = 1 })
                ClayChip(label = "30 DAYS", selected = chipIndex == 2, onClick = { chipIndex = 2 })
                ClayChip(label = "DISABLED", selected = false, enabled = false, onClick = {})
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Bottom Nav Bar Preview (Raised Pebble Slider):", fontFamily = WorkSansFontFamily, fontSize = 13.sp, color = InkTextMuted)
            Spacer(modifier = Modifier.height(8.dp))
            ClayBottomNavBar(
                selectedTab = navTab,
                onTabSelected = { navTab = it },
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

/**
 * Mascot Showcase across 48dp, 96dp, and 220dp for all 5 Brain States.
 */
@Composable
private fun BrainMascotShowcase(
    isNightTheme: Boolean,
    selectedFilter: BrainState?,
    onSelectFilter: (BrainState?) -> Unit,
    surfaceColor: Color,
    textColor: Color
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // State Filter Chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = selectedFilter == null,
                onClick = { onSelectFilter(null) },
                label = { Text("ALL (5)", fontSize = 12.sp) }
            )
            BrainState.entries.forEach { state ->
                FilterChip(
                    selected = selectedFilter == state,
                    onClick = { onSelectFilter(if (selectedFilter == state) null else state) },
                    label = { Text(state.title, fontSize = 12.sp) }
                )
            }
        }

        val statesToDisplay = if (selectedFilter != null) listOf(selectedFilter) else BrainState.entries

        statesToDisplay.forEach { state ->
            ClayCard(
                modifier = Modifier.fillMaxWidth(),
                tabLabel = state.title.uppercase(),
                tabPosition = LabTabPosition.TOP_RIGHT
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "STAGE: ${state.title.uppercase()} (${state.minCount}–${if (state.maxCount == Int.MAX_VALUE) "∞" else state.maxCount})",
                        fontFamily = FredokaFontFamily,
                        fontSize = 16.sp,
                        color = textColor
                    )
                    StampBadge(text = state.specimenDiagnosis, color = state.color)
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = state.message,
                    fontFamily = WorkSansFontFamily,
                    fontSize = 13.sp,
                    color = InkTextMuted
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Row of 48dp & 96dp representations
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.Bottom
                ) {
                    // 1. 48dp (Overlay Pill)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("48dp (OVERLAY PILL)", fontFamily = WorkSansFontFamily, fontSize = 12.sp, color = InkTextMuted)
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .clay(elevation = 3.dp, color = surfaceColor, cornerRadius = 20.dp, withBorder = true)
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                BrainCharacter(
                                    brainState = state,
                                    detailLevel = BrainDetailLevel.LOW,
                                    isNightTheme = isNightTheme,
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("42", fontFamily = FredokaFontFamily, fontSize = 14.sp, color = textColor)
                            }
                        }
                    }

                    // 2. 96dp (Card Level)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("96dp (MEDIUM CARD)", fontFamily = WorkSansFontFamily, fontSize = 12.sp, color = InkTextMuted)
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .size(96.dp)
                                .clay(elevation = 4.dp, color = surfaceColor, cornerRadius = 48.dp, withBorder = true),
                            contentAlignment = Alignment.Center
                        ) {
                            BrainCharacter(
                                brainState = state,
                                detailLevel = BrainDetailLevel.MEDIUM,
                                isNightTheme = isNightTheme,
                                modifier = Modifier.size(80.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 3. 220dp (Hero Home Screen Level)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("220dp (HERO HOME SCREEN - HIGH DETAIL)", fontFamily = WorkSansFontFamily, fontSize = 12.sp, color = InkTextMuted)
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .size(220.dp)
                            .clay(elevation = 6.dp, color = surfaceColor, cornerRadius = 110.dp, withBorder = true),
                        contentAlignment = Alignment.Center
                    ) {
                        BrainCharacter(
                            brainState = state,
                            detailLevel = BrainDetailLevel.HIGH,
                            isNightTheme = isNightTheme,
                            modifier = Modifier.size(195.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tap brain to test tactile squash-and-wiggle reaction",
                        fontFamily = WorkSansFontFamily,
                        fontSize = 12.sp,
                        color = InkTextMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        fontFamily = FredokaFontFamily,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.8.sp,
        color = InkTextMuted
    )
}
