package com.brainrotcounter.app.ui.brain

import com.brainrotcounter.app.domain.BrainState
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Pure deterministic calculation engine for brain animations.
 * Given elapsed time and the current [BrainState], produces a [BrainAnimationState].
 * - Battery-safe: No timers or threads. Computes purely on demand.
 * - Calm & Comfort: All frequencies strictly below 2 Hz.
 * - System Respect: Freezes to STILL pose when reduceAnimations is enabled.
 */
object BrainAnimationEngine {

    private const val TWO_PI = (2.0 * PI).toFloat()

    fun computeState(
        timeMs: Long,
        brainState: BrainState,
        reduceAnimations: Boolean = false,
        lastTapTimeMs: Long = 0L
    ): BrainAnimationState {
        if (reduceAnimations) {
            return BrainAnimationState.STILL
        }

        // 1. Gentle breathing loop (period = 3600 ms, frequency ~0.28 Hz)
        val breathPhase = (timeMs % 3600) / 3600f
        val breathScale = 1.0f + 0.022f * (0.5f + 0.5f * sin(breathPhase * TWO_PI))

        // 2. Slow natural blinking (blink every 3800 ms, duration ~220 ms)
        val blinkCycleMs = 3800L
        val blinkDurationMs = 220L
        val timeInBlinkCycle = timeMs % blinkCycleMs
        val blinkProgress = if (timeInBlinkCycle < blinkDurationMs) {
            val p = timeInBlinkCycle / (blinkDurationMs.toFloat())
            if (p < 0.5f) p * 2f else (1.0f - p) * 2f
        } else {
            0.0f
        }

        // 3. Calm eye wandering (looking around smoothly, period 5200 ms & 6800 ms)
        val lookX = 0.6f * sin((timeMs % 5200) / 5200f * TWO_PI)
        val lookY = 0.35f * cos((timeMs % 6800) / 6800f * TWO_PI)

        // 4. Interactive Tap Reaction (wobble + cheerful blink for 450 ms after tap)
        val tapElapsed = timeMs - lastTapTimeMs
        val tapReactionProgress = if (lastTapTimeMs > 0 && tapElapsed in 0..450) {
            1.0f - (tapElapsed / 450f)
        } else {
            0.0f
        }

        // 5. Calm Idle Bob: 2-3dp vertical breathing translation (~0.26 Hz, period 3800ms)
        val bobPhase = (timeMs % 3800) / 3800f
        val idleBobY = sin(bobPhase * TWO_PI)

        // 6. State-specific signature parameters
        var headSwayAngle = 0.0f
        var yawnProgress = 0.0f
        var sweatProgress = 0.0f
        var fogWispOffset = 0.0f
        var spiralAngleRad = 0.0f
        var slimeDripProgress = 0.0f
        var flyOrbitAngleRad = 0.0f
        var twitchOffsetX = 0.0f
        var sparkleAlpha = 0.0f

        when (brainState) {
            BrainState.FRESH -> {
                // Subtle 4-point star sparkle pulse (every 2800 ms)
                val sparkleCycle = (timeMs % 2800) / 2800f
                sparkleAlpha = if (sparkleCycle < 0.4f) {
                    sin(sparkleCycle / 0.4f * PI.toFloat())
                } else {
                    0.0f
                }
            }

            BrainState.TIRED -> {
                // Slow head sway: -1.4° to +1.4° (period = 4200 ms, ~0.24 Hz)
                headSwayAngle = 1.4f * sin((timeMs % 4200) / 4200f * TWO_PI)

                // Occasional yawn every 8000 ms, lasts 1600 ms
                val yawnCycle = timeMs % 8000L
                val yawnDuration = 1600L
                yawnProgress = if (yawnCycle < yawnDuration) {
                    val p = yawnCycle / yawnDuration.toFloat()
                    if (p < 0.5f) p * 2f else (1.0f - p) * 2f
                } else {
                    0.0f
                }
            }

            BrainState.FOGGY -> {
                // Swirling spiral eyes (slow rotate ~0.15 Hz)
                spiralAngleRad = ((timeMs % 6600) / 6600f) * TWO_PI

                // Sweat drop sliding down side temple every 3500 ms
                sweatProgress = (timeMs % 3500) / 3500f

                // Drifting fog wisps
                fogWispOffset = (timeMs % 5000) / 5000f
            }

            BrainState.ROTTEN -> {
                // Slime stretching and dripping down every 2600 ms
                slimeDripProgress = (timeMs % 2600) / 2600f

                // Orbiting fly (elliptical orbit, period 2400 ms ~0.41 Hz)
                flyOrbitAngleRad = ((timeMs % 2400) / 2400f) * TWO_PI
            }

            BrainState.ZOMBIE -> {
                // Micro-twitch jitter: sudden 80 ms tremor every 2400 ms (frequency < 2 Hz)
                val twitchCycle = timeMs % 2400L
                val twitchDuration = 90L
                twitchOffsetX = if (twitchCycle < twitchDuration) {
                    val p = twitchCycle / twitchDuration.toFloat()
                    3.0f * sin(p * 3f * TWO_PI)
                } else {
                    0.0f
                }
            }
        }

        // Apply tap reaction influence
        if (tapReactionProgress > 0f) {
            headSwayAngle += 3.5f * sin(tapReactionProgress * 4f * PI.toFloat())
        }

        return BrainAnimationState(
            timeMs = timeMs,
            breathScale = breathScale,
            blinkProgress = blinkProgress,
            lookX = lookX,
            lookY = lookY,
            headSwayAngle = headSwayAngle,
            yawnProgress = yawnProgress,
            sweatProgress = sweatProgress,
            fogWispOffset = fogWispOffset,
            spiralAngleRad = spiralAngleRad,
            slimeDripProgress = slimeDripProgress,
            flyOrbitAngleRad = flyOrbitAngleRad,
            twitchOffsetX = twitchOffsetX,
            idleBobY = idleBobY,
            sparkleAlpha = sparkleAlpha,
            tapReactionProgress = tapReactionProgress,
            isStillPose = false
        )
    }
}
