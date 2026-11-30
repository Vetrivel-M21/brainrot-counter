package com.brainrotcounter.app.ui.components

import android.provider.Settings
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback

/**
 * System-wide animation reduction check.
 * Honors user accessibility settings for "Remove animations".
 */
@Composable
fun rememberReduceMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        try {
            val scale = Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
            scale == 0f
        } catch (_: Exception) {
            false
        }
    }
}

/**
 * Standard Clay Spring specification:
 * Damping ratio 0.65-0.70 for a soft, tactile cushion feel with gentle overshoot (150-220ms).
 * Replaced with snap() when reduce-motion is enabled.
 */
@Composable
fun <T> rememberClaySpring(
    dampingRatio: Float = 0.68f,
    stiffness: Float = Spring.StiffnessMediumLow
): FiniteAnimationSpec<T> {
    val reduceMotion = rememberReduceMotion()
    return remember(reduceMotion, dampingRatio, stiffness) {
        if (reduceMotion) {
            snap()
        } else {
            spring(
                dampingRatio = dampingRatio,
                stiffness = stiffness
            )
        }
    }
}

/**
 * Fast spring for snappier toggle and click responses (~180ms).
 */
@Composable
fun <T> rememberFastClaySpring(
    dampingRatio: Float = 0.72f,
    stiffness: Float = Spring.StiffnessMedium
): FiniteAnimationSpec<T> {
    val reduceMotion = rememberReduceMotion()
    return remember(reduceMotion, dampingRatio, stiffness) {
        if (reduceMotion) {
            snap()
        } else {
            spring(
                dampingRatio = dampingRatio,
                stiffness = stiffness
            )
        }
    }
}

/**
 * Checks whether system touch/haptic feedback is enabled.
 * Skips haptics when the user has disabled touch feedback in Android Settings.
 */
@Composable
fun rememberHapticFeedbackEnabled(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        try {
            @Suppress("DEPRECATION")
            Settings.System.getInt(
                context.contentResolver,
                Settings.System.HAPTIC_FEEDBACK_ENABLED,
                1
            ) != 0
        } catch (_: Exception) {
            true
        }
    }
}

/**
 * Returns a safe haptic trigger (light or medium) that respects system touch feedback settings.
 */
@Composable
fun rememberClayHaptic(medium: Boolean = false): () -> Unit {
    val haptic = LocalHapticFeedback.current
    val enabled = rememberHapticFeedbackEnabled()
    return remember(haptic, enabled, medium) {
        {
            if (enabled) {
                haptic.performHapticFeedback(
                    if (medium) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
                )
            }
        }
    }
}
