package com.brainrotcounter.app.ui.brain

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import com.brainrotcounter.app.domain.BrainState
import kotlin.math.cos
import kotlin.math.sin

/**
 * Shared Canvas Brain Renderer - Clay Lab Edition.
 * Renders the Brain mascot with soft molded clay volume, tactile gyri ridges,
 * glossy eyes with catchlights, and warm organic depth.
 *
 * Visual Rules:
 * - Soft clay volume gradient (base fill with top-left highlight and bottom-right shade)
 * - Rounded gyri folds rendered as raised clay ridges (highlight ridge + shade groove)
 * - No harsh outlines (thin darker-tone line at ~50% alpha)
 * - Eyes glossy with multi-point specular highlights
 * - Simplified overlay brain at 48dp (LOW detail): silhouette, eyes, mouth, highlight, no fine ridges
 * - Clay-shaded accessories (bandage, coffee stain, slime, sparkle)
 * - Calm idle vertical bob (2-3dp, < 2 Hz), frozen when reduce-animations is active
 */
object BrainRenderer {

    // --- Helper color tint calculation ---
    private fun tintHighlight(color: Int, factor: Float = 0.12f): Int {
        val r = (Color.red(color) + (255 - Color.red(color)) * factor).toInt().coerceIn(0, 255)
        val g = (Color.green(color) + (255 - Color.green(color)) * factor).toInt().coerceIn(0, 255)
        val b = (Color.blue(color) + (255 - Color.blue(color)) * factor).toInt().coerceIn(0, 255)
        return Color.argb(Color.alpha(color), r, g, b)
    }

    private fun tintShade(color: Int, factor: Float = 0.10f): Int {
        val r = (Color.red(color) * (1f - factor)).toInt().coerceIn(0, 255)
        val g = (Color.green(color) * (1f - factor)).toInt().coerceIn(0, 255)
        val b = (Color.blue(color) * (1f - factor)).toInt().coerceIn(0, 255)
        return Color.argb(Color.alpha(color), r, g, b)
    }

    // --- Pre-allocated Paints (Zero allocations during onDraw) ---
    private val softShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.argb(40, 91, 70, 54) // Warm brown shadow #5B4636 at ~16%
    }

    private val contactShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.argb(35, 91, 70, 54) // Contact shadow at ~14%
    }

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val highlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val shadePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val thinContourPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val gyriRidgeHighlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val gyriRidgeShadePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val gyriCreasePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val scleraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.parseColor("#FDFBF7") // Warm porcelain sclera
    }

    private val pupilPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = 0xFF1F1747.toInt() // Ink pupil
    }

    private val eyeHighlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.WHITE
    }

    private val accessoryFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val accessoryStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    // --- Pre-allocated Paths & Rects ---
    private val brainOutlinePath = Path()
    private val cerebellumPath = Path()
    private val stemPath = Path()
    private val highlightPath = Path()
    private val shadePath = Path()
    private val fissurePath = Path()
    private val featurePath = Path()
    private val scratchRect = RectF()

    private var activeRottenColor: Int = 0xFF6F9E1F.toInt()

    private fun brainColorFor(state: BrainState, isNight: Boolean): Int {
        return if (isNight) {
            when (state) {
                BrainState.FRESH -> 0xFFFF6FA5.toInt()
                BrainState.TIRED -> 0xFFFFC93D.toInt()
                BrainState.FOGGY -> 0xFF7F9BFF.toInt()
                BrainState.ROTTEN -> 0xFF9FB52B.toInt()
                BrainState.ZOMBIE -> 0xFFE0485E.toInt()
            }
        } else {
            when (state) {
                BrainState.FRESH -> 0xFFFF8FB1.toInt()
                BrainState.TIRED -> 0xFFFFC857.toInt()
                BrainState.FOGGY -> 0xFF93AEE8.toInt()
                BrainState.ROTTEN -> 0xFF6F9E1F.toInt()
                BrainState.ZOMBIE -> 0xFFB5303A.toInt()
            }
        }
    }

    /**
     * Primary entry point for drawing the clay brain mascot.
     */
    fun drawBrain(
        canvas: Canvas,
        width: Float,
        height: Float,
        state: BrainState,
        anim: BrainAnimationState,
        detail: BrainDetailLevel,
        isNight: Boolean = false
    ) {
        if (width <= 0f || height <= 0f) return

        activeRottenColor = if (isNight) 0xFF9FB52B.toInt() else 0xFF6F9E1F.toInt()
        val baseColor = brainColorFor(state, isNight)
        val highlightColor = tintHighlight(baseColor, 0.14f)
        val shadeColor = tintShade(baseColor, 0.12f)
        val inkDarkColor = if (isNight) 0xFFF4F0FF.toInt() else 0xFF1F1747.toInt()

        // High-definition ink contour (~220 alpha) so the brain is clear on white & dark surfaces
        thinContourPaint.color = Color.argb(220, Color.red(inkDarkColor), Color.green(inkDarkColor), Color.blue(inkDarkColor))
        val strokeWidth = (1.4f * (width / 120f).coerceIn(0.8f, 2.0f)).coerceAtLeast(1.0f)
        thinContourPaint.strokeWidth = strokeWidth

        // Raised clay gyri paints (Highlight ridge + shade groove)
        gyriRidgeHighlightPaint.color = Color.argb(190, Color.red(highlightColor), Color.green(highlightColor), Color.blue(highlightColor))
        gyriRidgeHighlightPaint.strokeWidth = strokeWidth * 1.5f

        gyriRidgeShadePaint.color = Color.argb(140, Color.red(shadeColor), Color.green(shadeColor), Color.blue(shadeColor))
        gyriRidgeShadePaint.strokeWidth = strokeWidth * 1.5f

        gyriCreasePaint.color = Color.argb(90, Color.red(inkDarkColor), Color.green(inkDarkColor), Color.blue(inkDarkColor))
        gyriCreasePaint.strokeWidth = strokeWidth * 0.9f

        accessoryStrokePaint.strokeWidth = strokeWidth

        val cx = width / 2f
        val cy = height / 2f
        val baseSize = width.coerceAtMost(height) * 0.84f

        canvas.save()

        // 1. Transform: Breathing, Sway, Twitch, and Idle Bob
        val breath = if (anim.isStillPose) 1.0f else anim.breathScale
        val sway = if (anim.isStillPose) 0.0f else anim.headSwayAngle
        val twitchX = if (anim.isStillPose) 0.0f else anim.twitchOffsetX
        // Idle bob of 2-3dp on hero brain (< 2 Hz, frozen when reduce-animations is active)
        val bobY = if (anim.isStillPose || detail == BrainDetailLevel.LOW) {
            0.0f
        } else {
            anim.idleBobY * (2.5f * (width / 120f).coerceIn(1.0f, 2.5f))
        }

        canvas.translate(cx + twitchX, cy + bobY)
        canvas.rotate(sway)
        canvas.scale(breath, breath)

        val r = baseSize / 2f

        // 2. Build Brain Geometry
        buildBrainPaths(r, detail)

        // 3. Molded Clay Surface Gradient Fill (Top-Left Highlight -> Base -> Bottom-Right Shade)
        val clayShader = LinearGradient(
            -r, -r, r, r,
            intArrayOf(highlightColor, baseColor, shadeColor),
            floatArrayOf(0.0f, 0.45f, 1.0f),
            Shader.TileMode.CLAMP
        )
        fillPaint.shader = clayShader

        // 4. Soft Layered Clay Outer Shadows
        // Outer soft shadow (offset 0, 5dp)
        canvas.save()
        canvas.translate(0f, 4.5f * (width / 100f).coerceIn(1.0f, 4.0f))
        canvas.drawPath(stemPath, softShadowPaint)
        canvas.drawPath(cerebellumPath, softShadowPaint)
        canvas.drawPath(brainOutlinePath, softShadowPaint)
        canvas.restore()

        // Contact shadow (offset 0, 1.8dp)
        canvas.save()
        canvas.translate(0f, 1.8f * (width / 100f).coerceIn(0.8f, 2.0f))
        canvas.drawPath(stemPath, contactShadowPaint)
        canvas.drawPath(cerebellumPath, contactShadowPaint)
        canvas.drawPath(brainOutlinePath, contactShadowPaint)
        canvas.restore()

        // 5. Draw Stem & Cerebellum Lobes
        canvas.drawPath(stemPath, fillPaint)
        canvas.drawPath(stemPath, thinContourPaint)
        canvas.drawPath(cerebellumPath, fillPaint)
        canvas.drawPath(cerebellumPath, thinContourPaint)

        // 6. Draw Main Hemispheres Silhouette
        canvas.drawPath(brainOutlinePath, fillPaint)

        // 7. Soft Inner Highlight on Upper-Left
        highlightPaint.color = Color.argb(130, Color.red(highlightColor), Color.green(highlightColor), Color.blue(highlightColor))
        canvas.drawPath(highlightPath, highlightPaint)

        // 8. Soft Inner Shade on Bottom-Right
        shadePaint.color = Color.argb(100, Color.red(shadeColor), Color.green(shadeColor), Color.blue(shadeColor))
        canvas.drawPath(shadePath, shadePaint)

        // 9. Longitudinal Center Fissure
        canvas.drawPath(fissurePath, thinContourPaint)

        // 10. Rounded Gyri Folds as Raised Clay Ridges (omitted at LOW detail for overlay)
        if (detail != BrainDetailLevel.LOW) {
            drawClayGyriRidges(canvas, r, detail)
        }

        // 11. Thin Contour Edge Outline (soft 50% alpha)
        canvas.drawPath(brainOutlinePath, thinContourPaint)

        // 12. Face (Glossy Eyes, Eyebrows, Mouth)
        drawFace(canvas, r, state, anim, detail, inkDarkColor)

        // 13. State Signature Accents (Clay-shaded Props)
        drawSignatureAccents(canvas, r, state, anim, detail, inkDarkColor)

        canvas.restore()
    }

    private fun buildBrainPaths(r: Float, detail: BrainDetailLevel) {
        // --- Stem Path ---
        stemPath.reset()
        stemPath.moveTo(-r * 0.14f, r * 0.60f)
        stemPath.lineTo(-r * 0.12f, r * 0.88f)
        scratchRect.set(-r * 0.12f, r * 0.82f, r * 0.12f, r * 0.94f)
        stemPath.arcTo(scratchRect, 180f, -180f, false)
        stemPath.lineTo(r * 0.14f, r * 0.60f)
        stemPath.close()

        // --- Cerebellum Path (Two rounded lower lobes) ---
        cerebellumPath.reset()
        scratchRect.set(-r * 0.58f, r * 0.45f, -r * 0.05f, r * 0.82f)
        cerebellumPath.addOval(scratchRect, Path.Direction.CW)
        scratchRect.set(r * 0.05f, r * 0.45f, r * 0.58f, r * 0.82f)
        cerebellumPath.addOval(scratchRect, Path.Direction.CW)

        // --- Main Hemispheres Silhouette (Cloud-like bumpy lobes) ---
        brainOutlinePath.reset()
        brainOutlinePath.moveTo(0f, -r * 0.72f)

        // Right Hemisphere Lobes
        brainOutlinePath.cubicTo(r * 0.28f, -r * 0.98f, r * 0.72f, -r * 0.92f, r * 0.84f, -r * 0.60f)
        brainOutlinePath.cubicTo(r * 1.05f, -r * 0.40f, r * 1.05f, -r * 0.05f, r * 0.92f, r * 0.22f)
        brainOutlinePath.cubicTo(r * 0.98f, r * 0.45f, r * 0.78f, r * 0.70f, r * 0.45f, r * 0.68f)
        brainOutlinePath.cubicTo(r * 0.25f, r * 0.67f, r * 0.10f, r * 0.60f, 0f, r * 0.58f)

        // Left Hemisphere Lobes
        brainOutlinePath.cubicTo(-r * 0.10f, r * 0.60f, -r * 0.25f, r * 0.67f, -r * 0.45f, r * 0.68f)
        brainOutlinePath.cubicTo(-r * 0.78f, r * 0.70f, -r * 0.98f, r * 0.45f, -r * 0.92f, r * 0.22f)
        brainOutlinePath.cubicTo(-r * 1.05f, -r * 0.05f, -r * 1.05f, -r * 0.40f, -r * 0.84f, -r * 0.60f)
        brainOutlinePath.cubicTo(-r * 0.72f, -r * 0.92f, -r * 0.28f, -r * 0.98f, 0f, -r * 0.72f)
        brainOutlinePath.close()

        // --- Upper-Left Inner Highlight Path ---
        highlightPath.reset()
        highlightPath.moveTo(-r * 0.08f, -r * 0.66f)
        highlightPath.cubicTo(-r * 0.32f, -r * 0.86f, -r * 0.66f, -r * 0.80f, -r * 0.74f, -r * 0.52f)
        highlightPath.cubicTo(-r * 0.84f, -r * 0.35f, -r * 0.82f, -r * 0.10f, -r * 0.70f, 0.05f)
        highlightPath.cubicTo(-r * 0.58f, -r * 0.22f, -r * 0.32f, -r * 0.45f, -r * 0.08f, -r * 0.52f)
        highlightPath.close()

        // --- Bottom-Right Inner Shade Path ---
        shadePath.reset()
        shadePath.moveTo(r * 0.40f, r * 0.66f)
        shadePath.cubicTo(r * 0.72f, r * 0.68f, r * 0.92f, r * 0.42f, r * 0.88f, r * 0.20f)
        shadePath.cubicTo(r * 0.76f, r * 0.36f, r * 0.58f, r * 0.54f, r * 0.35f, r * 0.58f)
        shadePath.close()

        // --- Center Longitudinal Fissure Path ---
        fissurePath.reset()
        fissurePath.moveTo(0f, -r * 0.72f)
        fissurePath.cubicTo(-r * 0.04f, -r * 0.40f, r * 0.04f, -r * 0.10f, 0f, r * 0.20f)
        fissurePath.cubicTo(-r * 0.03f, r * 0.35f, r * 0.02f, r * 0.48f, 0f, r * 0.58f)
    }

    /**
     * Draws rounded gyri as raised 3D clay ridges.
     * Combines a lower-right shade groove with an upper-left highlight ridge.
     */
    private fun drawClayGyriRidges(canvas: Canvas, r: Float, detail: BrainDetailLevel) {
        featurePath.reset()

        // Left Hemisphere Gyri
        featurePath.moveTo(-r * 0.30f, -r * 0.68f)
        featurePath.cubicTo(-r * 0.48f, -r * 0.65f, -r * 0.65f, -r * 0.52f, -r * 0.60f, -r * 0.35f)

        featurePath.moveTo(-r * 0.15f, -r * 0.35f)
        featurePath.cubicTo(-r * 0.35f, -r * 0.30f, -r * 0.55f, -r * 0.20f, -r * 0.72f, -r * 0.10f)

        featurePath.moveTo(-r * 0.20f, -r * 0.05f)
        featurePath.cubicTo(-r * 0.40f, 0f, -r * 0.60f, r * 0.15f, -r * 0.68f, r * 0.32f)

        // Right Hemisphere Gyri
        featurePath.moveTo(r * 0.30f, -r * 0.68f)
        featurePath.cubicTo(r * 0.48f, -r * 0.65f, r * 0.65f, -r * 0.52f, r * 0.60f, -r * 0.35f)

        featurePath.moveTo(r * 0.15f, -r * 0.35f)
        featurePath.cubicTo(r * 0.35f, -r * 0.30f, r * 0.55f, -r * 0.20f, r * 0.72f, -r * 0.10f)

        featurePath.moveTo(r * 0.20f, -r * 0.05f)
        featurePath.cubicTo(r * 0.40f, 0f, r * 0.60f, r * 0.15f, r * 0.68f, r * 0.32f)

        if (detail == BrainDetailLevel.HIGH) {
            featurePath.moveTo(-r * 0.45f, -r * 0.55f)
            featurePath.lineTo(-r * 0.38f, -r * 0.45f)
            featurePath.moveTo(r * 0.45f, -r * 0.55f)
            featurePath.lineTo(r * 0.38f, -r * 0.45f)
            featurePath.moveTo(-r * 0.55f, r * 0.10f)
            featurePath.lineTo(-r * 0.48f, r * 0.22f)
            featurePath.moveTo(r * 0.55f, r * 0.10f)
            featurePath.lineTo(r * 0.48f, r * 0.22f)
        }

        // 1. Bottom-right shade groove
        canvas.save()
        canvas.translate(1.0f, 1.0f)
        canvas.drawPath(featurePath, gyriRidgeShadePaint)
        canvas.restore()

        // 2. Top-left highlight ridge
        canvas.save()
        canvas.translate(-0.8f, -0.8f)
        canvas.drawPath(featurePath, gyriRidgeHighlightPaint)
        canvas.restore()

        // 3. Thin center crease line
        canvas.drawPath(featurePath, gyriCreasePaint)
    }

    private fun drawFace(
        canvas: Canvas,
        r: Float,
        state: BrainState,
        anim: BrainAnimationState,
        detail: BrainDetailLevel,
        inkColor: Int
    ) {
        val eyeSpacing = r * 0.44f
        val eyeY = -r * 0.04f
        val eyeRadius = r * 0.25f

        val leftEyeX = -eyeSpacing
        val rightEyeX = eyeSpacing

        val maxPupilShift = eyeRadius * 0.38f
        val pupilX = anim.lookX * maxPupilShift
        val pupilY = anim.lookY * (maxPupilShift * 0.6f)

        // Eyebrows
        drawEyebrows(canvas, leftEyeX, rightEyeX, eyeY - eyeRadius * 1.05f, eyeRadius, state)

        // Left Eye (Glossy porcelain)
        drawSingleGlossyEye(
            canvas = canvas,
            centerX = leftEyeX,
            centerY = eyeY,
            radius = eyeRadius,
            pupilShiftX = pupilX,
            pupilShiftY = pupilY,
            state = state,
            anim = anim,
            isLeft = true
        )

        // Right Eye (Bulging in Rotten state)
        val rightRadius = if (state == BrainState.ROTTEN) eyeRadius * 1.18f else eyeRadius
        drawSingleGlossyEye(
            canvas = canvas,
            centerX = rightEyeX,
            centerY = eyeY,
            radius = rightRadius,
            pupilShiftX = pupilX,
            pupilShiftY = pupilY,
            state = state,
            anim = anim,
            isLeft = false
        )

        // Mouth
        drawMouth(canvas, r, state, anim, detail)
    }

    private fun drawEyebrows(
        canvas: Canvas,
        leftX: Float,
        rightX: Float,
        y: Float,
        eyeRadius: Float,
        state: BrainState
    ) {
        featurePath.reset()
        val bw = eyeRadius * 0.85f

        when (state) {
            BrainState.FRESH -> {
                featurePath.moveTo(leftX - bw * 0.6f, y + bw * 0.1f)
                featurePath.quadTo(leftX, y - bw * 0.35f, leftX + bw * 0.6f, y)
                featurePath.moveTo(rightX - bw * 0.6f, y)
                featurePath.quadTo(rightX, y - bw * 0.35f, rightX + bw * 0.6f, y + bw * 0.1f)
            }
            BrainState.TIRED -> {
                featurePath.moveTo(leftX - bw * 0.6f, y - bw * 0.2f)
                featurePath.lineTo(leftX + bw * 0.6f, y + bw * 0.25f)
                featurePath.moveTo(rightX - bw * 0.6f, y + bw * 0.25f)
                featurePath.lineTo(rightX + bw * 0.6f, y - bw * 0.2f)
            }
            BrainState.FOGGY -> {
                featurePath.moveTo(leftX - bw * 0.6f, y)
                featurePath.quadTo(leftX, y - bw * 0.3f, leftX + bw * 0.6f, y - bw * 0.1f)
                featurePath.moveTo(rightX - bw * 0.6f, y + bw * 0.1f)
                featurePath.quadTo(rightX, y - bw * 0.1f, rightX + bw * 0.6f, y + bw * 0.2f)
            }
            BrainState.ROTTEN -> {
                featurePath.moveTo(leftX - bw * 0.6f, y + bw * 0.15f)
                featurePath.lineTo(leftX + bw * 0.6f, y - bw * 0.1f)
                featurePath.moveTo(rightX - bw * 0.6f, y - bw * 0.45f)
                featurePath.lineTo(rightX + bw * 0.7f, y + bw * 0.2f)
            }
            BrainState.ZOMBIE -> {
                featurePath.moveTo(leftX - bw * 0.5f, y)
                featurePath.lineTo(leftX + bw * 0.5f, y + bw * 0.1f)
            }
        }
        canvas.drawPath(featurePath, thinContourPaint)
    }

    /**
     * Draws an eye with glossy clay finish and multi-point specular highlights.
     */
    private fun drawSingleGlossyEye(
        canvas: Canvas,
        centerX: Float,
        centerY: Float,
        radius: Float,
        pupilShiftX: Float,
        pupilShiftY: Float,
        state: BrainState,
        anim: BrainAnimationState,
        isLeft: Boolean
    ) {
        // 1. Sclera with soft contour
        scratchRect.set(centerX - radius, centerY - radius, centerX + radius, centerY + radius)
        canvas.drawOval(scratchRect, scleraPaint)
        canvas.drawOval(scratchRect, thinContourPaint)

        // 2. Yawn in Tired state
        if (state == BrainState.TIRED && anim.yawnProgress > 0.3f) {
            featurePath.reset()
            val span = radius * 0.75f
            if (isLeft) {
                featurePath.moveTo(centerX - span, centerY - span * 0.5f)
                featurePath.lineTo(centerX + span * 0.3f, centerY)
                featurePath.lineTo(centerX - span, centerY + span * 0.5f)
            } else {
                featurePath.moveTo(centerX + span, centerY - span * 0.5f)
                featurePath.lineTo(centerX - span * 0.3f, centerY)
                featurePath.lineTo(centerX + span, centerY + span * 0.5f)
            }
            canvas.drawPath(featurePath, thinContourPaint)
            return
        }

        // 3. Zombie: Bold X eyes
        if (state == BrainState.ZOMBIE) {
            featurePath.reset()
            val arm = radius * 0.58f
            featurePath.moveTo(centerX - arm, centerY - arm)
            featurePath.lineTo(centerX + arm, centerY + arm)
            featurePath.moveTo(centerX + arm, centerY - arm)
            featurePath.lineTo(centerX - arm, centerY + arm)
            canvas.drawPath(featurePath, thinContourPaint)
            return
        }

        // 4. Foggy: Swirling spiral pupil
        if (state == BrainState.FOGGY) {
            drawSpiralPupil(canvas, centerX, centerY, radius * 0.65f, anim.spiralAngleRad)
            return
        }

        // 5. Standard Pupils (Fresh, Tired, Rotten)
        val pupilRadius = if (state == BrainState.ROTTEN && !isLeft) {
            radius * 0.55f
        } else {
            radius * 0.44f
        }

        val px = (centerX + pupilShiftX).coerceIn(centerX - radius * 0.5f, centerX + radius * 0.5f)
        val py = (centerY + pupilShiftY).coerceIn(centerY - radius * 0.5f, centerY + radius * 0.5f)

        canvas.drawCircle(px, py, pupilRadius, pupilPaint)

        // Glossy Catchlights: Primary specular spot + secondary glint
        val mainCatchlight = (pupilRadius * 0.36f).coerceAtLeast(1.5f)
        canvas.drawCircle(px - pupilRadius * 0.35f, py - pupilRadius * 0.35f, mainCatchlight, eyeHighlightPaint)

        val secondaryGlint = mainCatchlight * 0.45f
        canvas.drawCircle(px + pupilRadius * 0.26f, py + pupilRadius * 0.24f, secondaryGlint, eyeHighlightPaint)

        // 6. Eyelids for Blinking & Tired Droop
        var eyelidDrop = anim.blinkProgress
        if (state == BrainState.TIRED) {
            eyelidDrop = (0.50f + eyelidDrop * 0.50f).coerceAtMost(1.0f)
        }

        if (eyelidDrop > 0.05f) {
            canvas.save()
            canvas.clipRect(scratchRect)
            val lidBottom = centerY - radius + (radius * 2f * eyelidDrop)
            scratchRect.set(centerX - radius * 1.1f, centerY - radius * 1.1f, centerX + radius * 1.1f, lidBottom)
            canvas.drawRect(scratchRect, fillPaint)
            canvas.drawLine(centerX - radius, lidBottom, centerX + radius, lidBottom, thinContourPaint)
            canvas.restore()
        }
    }

    private fun drawSpiralPupil(canvas: Canvas, cx: Float, cy: Float, maxR: Float, rotationRad: Float) {
        featurePath.reset()
        val turns = 2.5f
        val steps = 36
        for (i in 0..steps) {
            val progress = i / steps.toFloat()
            val theta = progress * turns * (2 * Math.PI).toFloat() + rotationRad
            val currentR = progress * maxR
            val x = cx + currentR * cos(theta)
            val y = cy + currentR * sin(theta)
            if (i == 0) featurePath.moveTo(x, y) else featurePath.lineTo(x, y)
        }
        canvas.drawPath(featurePath, thinContourPaint)
    }

    private fun drawMouth(
        canvas: Canvas,
        r: Float,
        state: BrainState,
        anim: BrainAnimationState,
        detail: BrainDetailLevel
    ) {
        val mouthY = r * 0.32f
        val mouthWidth = r * 0.36f

        featurePath.reset()

        when (state) {
            BrainState.FRESH -> {
                featurePath.moveTo(-mouthWidth * 0.5f, mouthY)
                featurePath.quadTo(0f, mouthY + mouthWidth * 0.38f, mouthWidth * 0.5f, mouthY)
                canvas.drawPath(featurePath, thinContourPaint)
            }

            BrainState.TIRED -> {
                if (anim.yawnProgress > 0.2f) {
                    val openH = (mouthWidth * 0.65f * anim.yawnProgress).coerceAtLeast(mouthWidth * 0.2f)
                    scratchRect.set(-mouthWidth * 0.4f, mouthY - openH * 0.4f, mouthWidth * 0.4f, mouthY + openH * 0.6f)
                    canvas.drawOval(scratchRect, pupilPaint)
                    canvas.drawOval(scratchRect, thinContourPaint)
                } else {
                    featurePath.moveTo(-mouthWidth * 0.45f, mouthY + mouthWidth * 0.05f)
                    featurePath.lineTo(mouthWidth * 0.45f, mouthY + mouthWidth * 0.05f)
                    canvas.drawPath(featurePath, thinContourPaint)
                }
            }

            BrainState.FOGGY -> {
                featurePath.moveTo(-mouthWidth * 0.5f, mouthY)
                featurePath.cubicTo(-mouthWidth * 0.2f, mouthY - 4f, 0f, mouthY + 6f, mouthWidth * 0.5f, mouthY)
                canvas.drawPath(featurePath, thinContourPaint)
            }

            BrainState.ROTTEN -> {
                featurePath.moveTo(-mouthWidth * 0.48f, mouthY + 5f)
                featurePath.lineTo(-mouthWidth * 0.1f, mouthY - 3f)
                featurePath.lineTo(mouthWidth * 0.2f, mouthY + 7f)
                featurePath.lineTo(mouthWidth * 0.48f, mouthY)
                canvas.drawPath(featurePath, thinContourPaint)
            }

            BrainState.ZOMBIE -> {
                scratchRect.set(-mouthWidth * 0.4f, mouthY - 2f, mouthWidth * 0.4f, mouthY + mouthWidth * 0.45f)
                canvas.drawOval(scratchRect, pupilPaint)
                canvas.drawOval(scratchRect, thinContourPaint)

                // Drooping Clay Tongue (with soft highlight)
                featurePath.moveTo(0f, mouthY + mouthWidth * 0.2f)
                featurePath.cubicTo(r * 0.12f, mouthY + mouthWidth * 0.6f, r * 0.22f, mouthY + mouthWidth * 0.75f, r * 0.14f, mouthY + mouthWidth * 0.90f)
                featurePath.cubicTo(r * 0.06f, mouthY + mouthWidth * 0.98f, -r * 0.04f, mouthY + mouthWidth * 0.75f, 0f, mouthY + mouthWidth * 0.2f)
                accessoryFillPaint.color = Color.parseColor("#E06D7F") // Pastel clay tongue pink
                canvas.drawPath(featurePath, accessoryFillPaint)
                canvas.drawPath(featurePath, thinContourPaint)
            }
        }
    }

    private fun drawSignatureAccents(
        canvas: Canvas,
        r: Float,
        state: BrainState,
        anim: BrainAnimationState,
        detail: BrainDetailLevel,
        inkColor: Int
    ) {
        when (state) {
            BrainState.FRESH -> {
                if (anim.sparkleAlpha > 0.05f) {
                    drawSparkle(canvas, -r * 0.75f, -r * 0.65f, r * 0.18f, anim.sparkleAlpha)
                }
            }

            BrainState.TIRED -> {
                drawClayBandage(canvas, -r * 0.62f, -r * 0.45f, r * 0.32f)
            }

            BrainState.FOGGY -> {
                val dropY = -r * 0.20f + (anim.sweatProgress * r * 0.45f)
                drawClaySweatDrop(canvas, r * 0.82f, dropY, r * 0.08f)

                if (detail != BrainDetailLevel.LOW) {
                    drawCoffeeStain(canvas, r * 0.58f, -r * 0.55f, r * 0.22f)
                }

                if (detail == BrainDetailLevel.HIGH) {
                    drawFogWisps(canvas, r, anim.fogWispOffset)
                }
            }

            BrainState.ROTTEN -> {
                val dripLength = r * 0.22f * anim.slimeDripProgress
                drawClaySlimeDrip(canvas, r * 0.35f, r * 0.65f, dripLength, r * 0.07f)

                drawCracksAndStitches(canvas, r * 0.55f, -r * 0.40f, r * 0.28f)

                if (detail != BrainDetailLevel.LOW) {
                    drawOrbitingFly(canvas, r, anim.flyOrbitAngleRad)
                }
            }

            BrainState.ZOMBIE -> {
                drawStitchedSeam(canvas, r)
            }
        }
    }

    private fun drawSparkle(canvas: Canvas, cx: Float, cy: Float, size: Float, alpha: Float) {
        featurePath.reset()
        featurePath.moveTo(cx, cy - size)
        featurePath.quadTo(cx, cy, cx + size, cy)
        featurePath.quadTo(cx, cy, cx, cy + size)
        featurePath.quadTo(cx, cy, cx - size, cy)
        featurePath.quadTo(cx, cy, cx, cy - size)

        accessoryFillPaint.color = Color.argb((alpha * 240).toInt(), 242, 212, 92) // Highlighter yellow clay
        canvas.drawPath(featurePath, accessoryFillPaint)
    }

    private fun drawClayBandage(canvas: Canvas, cx: Float, cy: Float, length: Float) {
        val width = length * 0.42f
        canvas.save()
        canvas.translate(cx, cy)
        canvas.rotate(24f)

        scratchRect.set(-length / 2f, -width / 2f, length / 2f, width / 2f)
        accessoryFillPaint.color = Color.parseColor("#EADFC9") // Soft cream clay
        canvas.drawRoundRect(scratchRect, 4f, 4f, accessoryFillPaint)
        canvas.drawRoundRect(scratchRect, 4f, 4f, thinContourPaint)

        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(120, 42, 38, 32) }
        canvas.drawCircle(-length * 0.12f, 0f, 1.5f, dotPaint)
        canvas.drawCircle(length * 0.12f, 0f, 1.5f, dotPaint)

        canvas.restore()
    }

    private fun drawClaySweatDrop(canvas: Canvas, cx: Float, cy: Float, size: Float) {
        featurePath.reset()
        featurePath.moveTo(cx, cy - size * 1.4f)
        featurePath.cubicTo(cx + size, cy - size * 0.4f, cx + size, cy + size, cx, cy + size)
        featurePath.cubicTo(cx - size, cy + size, cx - size, cy - size * 0.4f, cx, cy - size * 1.4f)
        featurePath.close()

        accessoryFillPaint.color = Color.parseColor("#A9B0B8") // Foggy droplet clay
        canvas.drawPath(featurePath, accessoryFillPaint)
        canvas.drawPath(featurePath, thinContourPaint)

        // Drop specular highlight
        canvas.drawCircle(cx - size * 0.25f, cy + size * 0.25f, size * 0.28f, eyeHighlightPaint)
    }

    private fun drawCoffeeStain(canvas: Canvas, cx: Float, cy: Float, radius: Float) {
        accessoryStrokePaint.color = Color.argb(70, 91, 70, 54) // Sepia clay stain
        accessoryStrokePaint.strokeWidth = 2.0f
        canvas.drawCircle(cx, cy, radius, accessoryStrokePaint)
    }

    private fun drawFogWisps(canvas: Canvas, r: Float, offset: Float) {
        accessoryStrokePaint.color = Color.argb(60, 169, 176, 184)
        accessoryStrokePaint.strokeWidth = 3.0f

        val shiftX = (offset * r * 1.2f) - (r * 0.6f)

        featurePath.reset()
        featurePath.moveTo(-r * 0.8f + shiftX, -r * 0.7f)
        featurePath.quadTo(-r * 0.4f + shiftX, -r * 0.62f, 0f + shiftX, -r * 0.72f)
        featurePath.quadTo(r * 0.4f + shiftX, -r * 0.80f, r * 0.8f + shiftX, -r * 0.68f)

        canvas.drawPath(featurePath, accessoryStrokePaint)
    }

    private fun drawClaySlimeDrip(canvas: Canvas, cx: Float, cy: Float, length: Float, radius: Float) {
        featurePath.reset()
        featurePath.moveTo(cx - radius, cy)
        featurePath.lineTo(cx - radius * 0.7f, cy + length)
        scratchRect.set(cx - radius, cy + length - radius, cx + radius, cy + length + radius)
        featurePath.arcTo(scratchRect, 180f, -180f, false)
        featurePath.lineTo(cx + radius, cy)
        featurePath.close()

        accessoryFillPaint.color = activeRottenColor
        canvas.drawPath(featurePath, accessoryFillPaint)
        canvas.drawPath(featurePath, thinContourPaint)

        // Slime gloss catchlight
        canvas.drawCircle(cx - radius * 0.2f, cy + length - radius * 0.2f, radius * 0.35f, eyeHighlightPaint)
    }

    private fun drawCracksAndStitches(canvas: Canvas, cx: Float, cy: Float, span: Float) {
        featurePath.reset()
        featurePath.moveTo(cx - span * 0.5f, cy - span * 0.5f)
        featurePath.lineTo(cx - span * 0.1f, cy - span * 0.2f)
        featurePath.lineTo(cx - span * 0.3f, cy + span * 0.1f)
        featurePath.lineTo(cx + span * 0.4f, cy + span * 0.4f)
        canvas.drawPath(featurePath, thinContourPaint)

        canvas.drawLine(cx - span * 0.35f, cy - span * 0.45f, cx - span * 0.20f, cy - span * 0.30f, thinContourPaint)
        canvas.drawLine(cx - span * 0.15f, cy - span * 0.05f, cx + span * 0.02f, cy + span * 0.10f, thinContourPaint)
        canvas.drawLine(cx + span * 0.10f, cy + span * 0.15f, cx + span * 0.25f, cy + span * 0.32f, thinContourPaint)
    }

    private fun drawOrbitingFly(canvas: Canvas, r: Float, angleRad: Float) {
        val orbitA = r * 1.15f
        val orbitB = r * 0.75f
        val flyX = orbitA * cos(angleRad)
        val flyY = orbitB * sin(angleRad)

        scratchRect.set(flyX - 3.5f, flyY - 2.5f, flyX + 3.5f, flyY + 2.5f)
        canvas.drawOval(scratchRect, pupilPaint)

        val wingY = flyY - 4.5f
        scratchRect.set(flyX - 4f, wingY, flyX - 0.5f, wingY + 3.5f)
        canvas.drawOval(scratchRect, scleraPaint)
        canvas.drawOval(scratchRect, thinContourPaint)
        scratchRect.set(flyX + 0.5f, wingY, flyX + 4f, wingY + 3.5f)
        canvas.drawOval(scratchRect, scleraPaint)
        canvas.drawOval(scratchRect, thinContourPaint)
    }

    private fun drawStitchedSeam(canvas: Canvas, r: Float) {
        featurePath.reset()
        featurePath.moveTo(-r * 0.65f, -r * 0.55f)
        featurePath.lineTo(-r * 0.45f, -r * 0.35f)
        featurePath.lineTo(-r * 0.52f, -r * 0.15f)
        featurePath.lineTo(-r * 0.38f, 0.05f)
        canvas.drawPath(featurePath, thinContourPaint)

        canvas.drawLine(-r * 0.62f, -r * 0.48f, -r * 0.48f, -r * 0.42f, thinContourPaint)
        canvas.drawLine(-r * 0.56f, -r * 0.28f, -r * 0.42f, -r * 0.22f, thinContourPaint)
        canvas.drawLine(-r * 0.52f, -r * 0.08f, -r * 0.38f, -r * 0.02f, thinContourPaint)
    }
}
