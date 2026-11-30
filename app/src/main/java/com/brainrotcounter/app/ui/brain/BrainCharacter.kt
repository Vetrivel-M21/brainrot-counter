package com.brainrotcounter.app.ui.brain

import android.provider.Settings
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.brainrotcounter.app.domain.BrainState

/**
 * Jetpack Compose wrapper for [BrainRenderer].
 * - Uses withFrameNanos for smooth 60fps frame synchronization.
 * - Pauses automatically when removed from composition.
 * - Respects system reduce-animations setting.
 * - Interactive tap reaction support.
 */
@Composable
fun BrainCharacter(
    brainState: BrainState,
    modifier: Modifier = Modifier,
    detailLevel: BrainDetailLevel = BrainDetailLevel.HIGH,
    isNightTheme: Boolean = isSystemInDarkTheme(),
    contentDescription: String? = null,
    stateDescription: String? = null,
    onTap: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val reduceAnimations = remember(context) {
        try {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1.0f
            ) == 0.0f
        } catch (_: Exception) {
            false
        }
    }

    var lastTapTimeMs by remember { mutableLongStateOf(0L) }
    var currentAnimationTimeMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    // Synchronized frame loop
    LaunchedEffect(reduceAnimations) {
        if (!reduceAnimations) {
            while (true) {
                withFrameNanos {
                    currentAnimationTimeMs = System.currentTimeMillis()
                }
            }
        }
    }

    val animState = remember(currentAnimationTimeMs, brainState, reduceAnimations, lastTapTimeMs) {
        BrainAnimationEngine.computeState(
            timeMs = currentAnimationTimeMs,
            brainState = brainState,
            reduceAnimations = reduceAnimations,
            lastTapTimeMs = lastTapTimeMs
        )
    }

    Box(
        modifier = modifier
            .then(
                if (contentDescription != null || stateDescription != null) {
                    Modifier.semantics {
                        if (contentDescription != null) {
                            this.contentDescription = contentDescription
                        }
                        if (stateDescription != null) {
                            this.stateDescription = stateDescription
                        }
                    }
                } else {
                    Modifier
                }
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                lastTapTimeMs = System.currentTimeMillis()
                onTap?.invoke()
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawIntoCanvas { canvas ->
                BrainRenderer.drawBrain(
                    canvas = canvas.nativeCanvas,
                    width = size.width,
                    height = size.height,
                    state = brainState,
                    anim = animState,
                    detail = detailLevel,
                    isNight = isNightTheme
                )
            }
        }
    }
}
