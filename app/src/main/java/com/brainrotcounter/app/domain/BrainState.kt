package com.brainrotcounter.app.domain

/**
 * Represents the 5 progressive stages of brain fatigue based on reel count.
 * Thresholds:
 * - Fresh: 0-49
 * - Tired: 50-149
 * - Foggy: 150-299
 * - Rotten: 300-499
 * - Zombie: 500+
 */
enum class BrainState(
    val minCount: Int,
    val maxCount: Int,
    val title: String,
    val specimenDiagnosis: String,
    val message: String,
    val emoji: String,
    val tintHex: Long
) {
    FRESH(
        minCount = 0,
        maxCount = 49,
        title = "Fresh",
        specimenDiagnosis = "SPECIMEN: OPTIMAL",
        message = "Clean textbook specimen. Sharp, attentive, and fully functional.",
        emoji = "🧠",
        tintHex = 0xFFF4A3B8 // Pastel Clay Fresh
    ),
    TIRED(
        minCount = 50,
        maxCount = 149,
        title = "Tired",
        specimenDiagnosis = "SPECIMEN: FATIGUED",
        message = "Attention span wavering. Slow breathing and heavy eyelids detected.",
        emoji = "🥱",
        tintHex = 0xFFE0B25A // Pastel Clay Tired
    ),
    FOGGY(
        minCount = 150,
        maxCount = 299,
        title = "Foggy",
        specimenDiagnosis = "SPECIMEN: DENSE FOG",
        message = "Cognitive haze settling in. Reaction time delayed. Hydration advised.",
        emoji = "🌫️",
        tintHex = 0xFFA9B0B8 // Pastel Clay Foggy
    ),
    ROTTEN(
        minCount = 300,
        maxCount = 499,
        title = "Rotten",
        specimenDiagnosis = "SPECIMEN: SLIME CRUST",
        message = "Severe dopamine exhaustion. Slime layer forming on the frontal lobe.",
        emoji = "🧟",
        tintHex = 0xFF8DB24A // Pastel Clay Rotten
    ),
    ZOMBIE(
        minCount = 500,
        maxCount = Int.MAX_VALUE,
        title = "Zombie",
        specimenDiagnosis = "SPECIMEN: CRITICAL ROT",
        message = "Clinical doom-scroll paralysis. Step away and look at a distant tree.",
        emoji = "💀",
        tintHex = 0xFFB8473E // Pastel Clay Zombie
    );

    companion object {
        fun fromCount(count: Int): BrainState {
            val safeCount = count.coerceAtLeast(0)
            return entries.firstOrNull { safeCount in it.minCount..it.maxCount } ?: ZOMBIE
        }

        /**
         * Computes brain state relative to the user's daily limit (and absolute count),
         * so per-app or custom limits reflect fatigue accurately when inside an app.
         */
        fun fromUsage(count: Int, limit: Int): BrainState {
            val safeCount = count.coerceAtLeast(0)
            if (limit <= 0) return fromCount(safeCount)
            val ratio = safeCount.toFloat() / limit.toFloat()
            return when {
                ratio >= 1.5f || safeCount >= 500 -> ZOMBIE
                ratio >= 1.0f || safeCount >= 300 -> ROTTEN
                ratio >= 0.8f || safeCount >= 150 -> FOGGY
                ratio >= 0.5f || safeCount >= 50 -> TIRED
                else -> FRESH
            }
        }

        fun nextMilestone(count: Int): Int {
            return when {
                count < 50 -> 50
                count < 100 -> 100
                count < 150 -> 150
                count < 300 -> 300
                count < 500 -> 500
                else -> count + 100
            }
        }
    }
}

