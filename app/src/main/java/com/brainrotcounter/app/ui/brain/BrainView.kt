package com.brainrotcounter.app.ui.brain

import android.content.Context
import android.graphics.Canvas
import android.provider.Settings
import android.util.AttributeSet
import android.view.Choreographer
import android.view.View
import com.brainrotcounter.app.domain.BrainState

/**
 * Pure Android View implementation of the Brain character for the floating overlay.
 * Uses zero Compose runtime dependencies to maintain minimal memory footprint and zero frame drops.
 *
 * Performance & Battery Rules:
 * - Runs on Choreographer frame callback only when visible and attached.
 * - Pauses automatically when detached or invisible.
 * - Freezes animation if system reduce-animations setting is active.
 */
class BrainView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var brainState: BrainState = BrainState.FRESH
    private var detailLevel: BrainDetailLevel = BrainDetailLevel.LOW
    private var isNight: Boolean = false
    private var lastTapTimeMs: Long = 0L

    private var isAnimating: Boolean = false
    private val reduceAnimations: Boolean by lazy {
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

    private val frameCallback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            if (isAnimating) {
                invalidate()
                Choreographer.getInstance().postFrameCallback(this)
            }
        }
    }

    fun setBrainState(state: BrainState) {
        if (brainState != state) {
            brainState = state
            invalidate()
        }
    }

    fun setDetailLevel(level: BrainDetailLevel) {
        if (detailLevel != level) {
            detailLevel = level
            invalidate()
        }
    }

    fun setNightMode(night: Boolean) {
        if (isNight != night) {
            isNight = night
            invalidate()
        }
    }

    fun triggerTapReaction() {
        lastTapTimeMs = System.currentTimeMillis()
        invalidate()
    }

    private fun startAnimationIfNeeded() {
        if (!isAnimating && isAttachedToWindow && visibility == VISIBLE && windowVisibility == VISIBLE && !reduceAnimations) {
            isAnimating = true
            Choreographer.getInstance().postFrameCallback(frameCallback)
        }
    }

    private fun stopAnimation() {
        if (isAnimating) {
            isAnimating = false
            Choreographer.getInstance().removeFrameCallback(frameCallback)
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        startAnimationIfNeeded()
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        stopAnimation()
    }

    override fun onVisibilityChanged(changedView: View, visibility: Int) {
        super.onVisibilityChanged(changedView, visibility)
        if (visibility == VISIBLE) {
            startAnimationIfNeeded()
        } else {
            stopAnimation()
        }
    }

    override fun onWindowVisibilityChanged(visibility: Int) {
        super.onWindowVisibilityChanged(visibility)
        if (visibility == VISIBLE) {
            startAnimationIfNeeded()
        } else {
            stopAnimation()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val animState = BrainAnimationEngine.computeState(
            timeMs = System.currentTimeMillis(),
            brainState = brainState,
            reduceAnimations = reduceAnimations,
            lastTapTimeMs = lastTapTimeMs
        )

        BrainRenderer.drawBrain(
            canvas = canvas,
            width = width.toFloat(),
            height = height.toFloat(),
            state = brainState,
            anim = animState,
            detail = detailLevel,
            isNight = isNight
        )
    }
}
