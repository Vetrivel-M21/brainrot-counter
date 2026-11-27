package com.brainrotcounter.app.ui.brain

/**
 * Snapshot of animated properties at a specific moment in time.
 * All values are normalized and ready for pure Canvas drawing.
 */
data class BrainAnimationState(
    val timeMs: Long = 0L,
    val breathScale: Float = 1.0f,          // 1.00 to 1.025 gentle breathing
    val blinkProgress: Float = 0.0f,        // 0.0 (wide open) to 1.0 (shut)
    val lookX: Float = 0.0f,                // -1.0 (look left) to +1.0 (look right)
    val lookY: Float = 0.0f,                // -1.0 (look up) to +1.0 (look down)
    val headSwayAngle: Float = 0.0f,        // degrees (-1.5° to +1.5° for Tired)
    val yawnProgress: Float = 0.0f,         // 0.0 to 1.0 (mouth open & eyes squint for Tired)
    val sweatProgress: Float = 0.0f,        // 0.0 to 1.0 (tear/drop slide down for Foggy)
    val fogWispOffset: Float = 0.0f,        // 0.0 to 1.0 (drifting fog for Foggy)
    val spiralAngleRad: Float = 0.0f,       // radians (rotating spiral eyes for Foggy)
    val slimeDripProgress: Float = 0.0f,    // 0.0 to 1.0 (slime drip stretching & falling for Rotten)
    val flyOrbitAngleRad: Float = 0.0f,     // radians (fly orbiting brain for Rotten)
    val twitchOffsetX: Float = 0.0f,        // pixels (low-frequency micro-jitter for Zombie, < 2 Hz)
    val idleBobY: Float = 0.0f,             // -1.0 to 1.0 (calm idle bob of 2-3dp on hero brain, ~0.26 Hz)
    val sparkleAlpha: Float = 0.0f,         // 0.0 to 1.0 (4-point sparkle for Fresh)
    val tapReactionProgress: Float = 0.0f,  // 0.0 to 1.0 (reaction when brain is tapped on Home)
    val isStillPose: Boolean = false        // true if reduce-animations is active
) {
    companion object {
        val STILL = BrainAnimationState(isStillPose = true)
    }
}
