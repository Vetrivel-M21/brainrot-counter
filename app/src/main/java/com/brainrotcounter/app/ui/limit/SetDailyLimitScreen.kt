package com.brainrotcounter.app.ui.limit

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brainrotcounter.app.data.preferences.SettingsStore
import com.brainrotcounter.app.domain.BrainState
import com.brainrotcounter.app.ui.brain.BrainCharacter
import com.brainrotcounter.app.ui.brain.BrainDetailLevel
import com.brainrotcounter.app.ui.components.ClayButton
import com.brainrotcounter.app.ui.components.ClayButtonStyle
import com.brainrotcounter.app.ui.components.ClayChip
import com.brainrotcounter.app.ui.components.ClayDial
import com.brainrotcounter.app.ui.theme.ClayTheme
import com.brainrotcounter.app.ui.theme.FredokaFontFamily
import com.brainrotcounter.app.ui.theme.InkText
import com.brainrotcounter.app.ui.theme.InkTextMuted
import com.brainrotcounter.app.ui.theme.PaperBackground
import com.brainrotcounter.app.ui.theme.WorkSansFontFamily
import kotlinx.coroutines.launch

/**
 * Limit Screen: "Set your daily limit"
 * ONE decision, strictly non-scrollable at normal font size (360x640dp).
 * - Top: BrainRenderer (~150-180dp) reacting to limit with 300ms crossfade and blink.
 * - Center: large Fredoka with rolling-digit animation.
 * - Below: ClayDial (snapping to 10, range 20-500, labels every 50, TalkBack accessible).
 * - Preset chips (50, 100, 150, 200) animating the dial. NO big answer cards, NO "recommended" label.
 * - Helper line: "About {limit x 20 s} of scrolling (estimate)".
 * - Primary button "SET LIMIT"; "Skip for now" keeps 100.
 */
@Composable
fun SetDailyLimitScreen(
    settingsStore: SettingsStore,
    initialLimit: Int = 100,
    onComplete: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var chosenLimit by remember { mutableIntStateOf(initialLimit.coerceIn(20, 500)) }

    SetDailyLimitContent(
        limit = chosenLimit,
        onLimitChange = { chosenLimit = it },
        onConfirm = { limitToSave ->
            scope.launch {
                settingsStore.setDailyLimit(limitToSave)
                onComplete()
            }
        },
        onSkip = {
            scope.launch {
                settingsStore.setDailyLimit(100)
                onComplete()
            }
        }
    )
}

@Composable
fun SetDailyLimitContent(
    limit: Int,
    onLimitChange: (Int) -> Unit,
    onConfirm: (Int) -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val brainState = remember(limit) { BrainState.fromCount(limit) }
    val triggerStateHaptic = com.brainrotcounter.app.ui.components.rememberClayHaptic()
    var previousBrainState by remember { mutableStateOf(brainState) }
    LaunchedEffect(brainState) {
        if (brainState != previousBrainState) {
            previousBrainState = brainState
            triggerStateHaptic()
        }
    }

    val totalSeconds = limit * 20
    val minutes = totalSeconds / 60
    val helperText = if (minutes < 60) {
        "About $minutes min of scrolling (estimate)"
    } else {
        val hours = minutes / 60
        val remMins = minutes % 60
        if (remMins == 0) "About $hours h of scrolling (estimate)"
        else "About $hours h $remMins min of scrolling (estimate)"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ClayTheme.colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // 1. Top Section: Header & Live Reacting Brain with 300ms Crossfade
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "CALIBRATE DAILY CEILING",
                style = ClayTheme.typography.dossierTag,
                color = ClayTheme.colors.inkMuted
            )
            Text(
                text = "Set your daily limit",
                style = ClayTheme.typography.screenTitle,
                color = ClayTheme.colors.ink,
                modifier = Modifier.semantics { heading() }
            )
            Spacer(modifier = Modifier.height(4.dp))

            // Brain Mascot ~150dp responsive with 300ms Crossfade
            AnimatedContent(
                targetState = brainState,
                transitionSpec = {
                    fadeIn(animationSpec = tween(300)).togetherWith(fadeOut(animationSpec = tween(300)))
                },
                label = "BrainStateCrossfade"
            ) { targetState ->
                BrainCharacter(
                    brainState = targetState,
                    detailLevel = BrainDetailLevel.HIGH,
                    contentDescription = "Brain preview",
                    stateDescription = "Brain: ${targetState.title.lowercase()}, at $limit reels",
                    modifier = Modifier.size(140.dp)
                )
            }

            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Your brain at $limit reels: ${brainState.title}",
                style = ClayTheme.typography.titleSmall,
                color = ClayTheme.colors.ink,
                textAlign = TextAlign.Center
            )
        }

        // 2. Center Section: Rolling Digits + Clay Dial + Preset Pebble Chips
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Rolling digit number
            RollingDigitsDisplay(
                number = limit,
                modifier = Modifier.padding(bottom = 2.dp)
            )

            // Clay Dial (snapping to 10, range 20-500, labels every 50)
            ClayDial(
                value = limit,
                onValueChange = onLimitChange,
                range = 20f..500f,
                size = 180.dp
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Preset pebble chips: 50, 100, 150, 200
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
            ) {
                listOf(50, 100, 150, 200).forEach { preset ->
                    ClayChip(
                        label = "$preset",
                        selected = limit == preset,
                        onClick = { onLimitChange(preset) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Helper Line: About {limit x 20 s} of scrolling (estimate)
            Text(
                text = helperText,
                style = ClayTheme.typography.labelSmall,
                color = ClayTheme.colors.inkMuted,
                textAlign = TextAlign.Center
            )
        }

        // 3. Bottom Actions: SET LIMIT and Skip for now
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            ClayButton(
                onClick = { onConfirm(limit) },
                style = ClayButtonStyle.PRIMARY,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "SET LIMIT",
                    style = ClayTheme.typography.titleMedium
                )
            }

            TextButton(
                onClick = onSkip,
                modifier = Modifier.heightIn(min = 34.dp)
            ) {
                Text(
                    text = "Skip for now",
                    style = ClayTheme.typography.cardSubtitle,
                    color = ClayTheme.colors.inkMuted
                )
            }
        }
    }
}

/**
 * Tactile rolling-digit odometer animation in large Fredoka typography.
 */
@Composable
fun RollingDigitsDisplay(
    number: Int,
    modifier: Modifier = Modifier
) {
    val numberStr = number.toString()
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        numberStr.forEachIndexed { index, char ->
            AnimatedContent(
                targetState = char,
                transitionSpec = {
                    if (targetState > initialState) {
                        (slideInVertically(animationSpec = tween(220)) { height -> height } + fadeIn()).togetherWith(
                            slideOutVertically(animationSpec = tween(220)) { height -> -height } + fadeOut()
                        )
                    } else {
                        (slideInVertically(animationSpec = tween(220)) { height -> -height } + fadeIn()).togetherWith(
                            slideOutVertically(animationSpec = tween(220)) { height -> height } + fadeOut()
                        )
                    }
                },
                label = "Digit_${index}_$char"
            ) { digitChar ->
                Text(
                    text = digitChar.toString(),
                    style = ClayTheme.typography.displayMedium,
                    color = ClayTheme.colors.ink
                )
            }
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = "reels / day",
            style = ClayTheme.typography.dossierTag,
            color = ClayTheme.colors.inkMuted
        )
    }
}
