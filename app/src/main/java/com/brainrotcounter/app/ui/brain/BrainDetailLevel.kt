package com.brainrotcounter.app.ui.brain

/**
 * Level of anatomical and decorative detail to render.
 * - LOW: ~48dp (Floating Overlay). Emphasizes silhouette, high-contrast large eyes, mouth,
 *        and signature state feature. Omits fine gyri folds to prevent visual noise at small scale.
 * - MEDIUM: ~96dp (Preview / Diagnostic). Standard folds, facial features, and signature accents.
 * - HIGH: ~220dp (Home Screen). Full gyri folds, cerebellum lobes, brainstem, highlights,
 *         specular catchlights, and micro-particles (sparkle, fog wisps, stitches, fly).
 */
enum class BrainDetailLevel {
    LOW,
    MEDIUM,
    HIGH
}
