package com.brainrotcounter.app.domain

/**
 * Calculates a continuous 100% -> 0% health score derived from daily reel count.
 * The curve is smoothly segmented across the 5 BrainState stages:
 * - Fresh (0-49):     100% -> 80%
 * - Tired (50-149):    80% -> 50%
 * - Foggy (150-299):   50% -> 25%
 * - Rotten (300-499):  25% -> 5%
 * - Zombie (500+):     5% -> 0% (capped at 0%)
 */
object HealthCalculator {

    fun calculateHealth(count: Int): Int {
        if (count <= 0) return 100
        if (count >= 500) return 0

        val healthFloat: Float = when {
            count < 50 -> {
                // 0 -> 100%, 49 -> ~80%
                100f - (count.toFloat() / 50f) * 20f
            }
            count < 150 -> {
                // 50 -> 80%, 149 -> ~50%
                80f - ((count - 50).toFloat() / 100f) * 30f
            }
            count < 300 -> {
                // 150 -> 50%, 299 -> ~25%
                50f - ((count - 150).toFloat() / 150f) * 25f
            }
            else -> {
                // 300 -> 25%, 499 -> ~5%
                25f - ((count - 300).toFloat() / 200f) * 20f
            }
        }

        return healthFloat.toInt().coerceIn(0, 100)
    }
}

