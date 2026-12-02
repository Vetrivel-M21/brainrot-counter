package com.brainrotcounter.app.overlay

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import com.brainrotcounter.app.domain.BrainState
import com.brainrotcounter.app.ui.brain.BrainDetailLevel
import com.brainrotcounter.app.ui.brain.BrainView

/**
 * Hospital-tag pill view displaying the code-drawn BrainView and live count.
 * Pure Android View hierarchy (zero Compose) for minimal memory footprint in the overlay window.
 */
class OverlayView(context: Context) : FrameLayout(context) {

    private val containerLayout: LinearLayout
    private val brainView: BrainView
    private val appBadgeView: TextView
    private val countTextView: TextView
    private val estimatedBadgeView: TextView
    private val stampBadgeView: TextView

    private var currentState: BrainState = BrainState.FRESH
    private var currentCount: Int = 0
    private var currentLimit: Int = 100
    private var currentAppBadge: String? = null
    private var showAppBadge: Boolean = true
    private var isNightMode: Boolean = false
    private var lastWarnedLimit: Int = -1
    private var lastBlockedLimit: Int = -1
    private val pillBackground: GradientDrawable
    private val appBadgeBackground: GradientDrawable
    private val stampBackground: GradientDrawable

    init {
        val density = resources.displayMetrics.density
        val pillRadius = 24f * density
        val borderWidth = (1f * density).toInt().coerceAtLeast(1)

        pillBackground = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(
                Color.parseColor("#FFFFFF"),
                Color.parseColor("#FFFFFF"),
                Color.parseColor("#F1ECFF")
            )
        ).apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = pillRadius
            setStroke(borderWidth, Color.parseColor("#D9CFFA"))
        }

        containerLayout = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = pillBackground
            setPadding(
                (10 * density).toInt(),
                (4 * density).toInt(),
                (14 * density).toInt(),
                (4 * density).toInt()
            )
            alpha = 0.80f // 80% opacity per Clay Lab spec
        }

        // 1. Code-drawn Canvas Brain Character (Overlay at LOW detail, 48dp default)
        brainView = BrainView(context).apply {
            val size = (42 * density).toInt()
            layoutParams = LinearLayout.LayoutParams(size, size)
            setDetailLevel(BrainDetailLevel.LOW)
            setBrainState(BrainState.FRESH)
        }

        // 1b. Optional App Indicator Badge (IG / TT / YT)
        appBadgeBackground = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 6f * density
            setColor(Color.parseColor("#6C4DFF"))
        }
        appBadgeView = TextView(context).apply {
            text = "IG"
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
            setTypeface(Typeface.DEFAULT_BOLD, Typeface.BOLD)
            background = appBadgeBackground
            visibility = View.GONE
            setPadding((5 * density).toInt(), (1 * density).toInt(), (5 * density).toInt(), (1 * density).toInt())
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                marginStart = (6 * density).toInt()
            }
            layoutParams = params
        }

        // 2. Count Text (Hospital Specimen ticket styling)
        countTextView = TextView(context).apply {
            text = "0 / 100"
            setTextColor(Color.parseColor("#1F1747"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
            setTypeface(Typeface.DEFAULT_BOLD, Typeface.BOLD)
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                marginStart = (8 * density).toInt()
            }
            layoutParams = params
        }

        // 3. Estimated Badge (Shown when time fallback counting is active)
        estimatedBadgeView = TextView(context).apply {
            text = "EST."
            setTextColor(Color.parseColor("#5E5588"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 9f)
            setTypeface(Typeface.DEFAULT_BOLD, Typeface.BOLD)
            visibility = View.GONE
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                marginStart = (4 * density).toInt()
            }
            layoutParams = params
        }

        // 4. Status Stamp Badge (Hidden by default, pops on state downgrade or milestone)
        stampBackground = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 4f * density
            setColor(Color.parseColor("#F1ECFF"))
            setStroke((1 * density).toInt().coerceAtLeast(1), Color.parseColor("#C42B42"))
        }
        stampBadgeView = TextView(context).apply {
            visibility = View.GONE
            setTextColor(Color.parseColor("#C42B42"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
            setTypeface(Typeface.MONOSPACE, Typeface.BOLD)
            background = stampBackground
            setPadding((4 * density).toInt(), (1 * density).toInt(), (4 * density).toInt(), (1 * density).toInt())
            val badgeParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                marginStart = (6 * density).toInt()
            }
            layoutParams = badgeParams
        }

        containerLayout.addView(brainView)
        containerLayout.addView(appBadgeView)
        containerLayout.addView(countTextView)
        containerLayout.addView(estimatedBadgeView)
        containerLayout.addView(stampBadgeView)

        addView(containerLayout)
    }

    fun updateCount(
        count: Int,
        newState: BrainState,
        isEstimated: Boolean = false,
        limit: Int = currentLimit,
        appBadge: String? = currentAppBadge
    ) {
        val previousState = currentState
        currentCount = count
        currentState = newState
        currentLimit = limit
        currentAppBadge = appBadge

        countTextView.text = if (limit > 0) "$count / $limit" else count.toString()
        estimatedBadgeView.visibility = if (isEstimated) View.VISIBLE else View.GONE
        updateAppBadgeVisibility()
        updateCountTextColor()

        // Update brain animation if state changed
        if (previousState != newState) {
            updateBrainState(newState)
            triggerDowngradeShake(newState)
        } else {
            triggerCountTick()
        }

        // Soft warning (80%) and soft block (100%) stamps
        if (limit > 0) {
            val warningThreshold = (limit * 0.8f).toInt().coerceAtLeast(1)
            val prefix = if (!appBadge.isNullOrBlank()) "$appBadge " else ""
            if (count >= limit && lastBlockedLimit != limit) {
                lastBlockedLimit = limit
                flashStamp("${prefix}LIMIT REACHED")
            } else if (count in warningThreshold until limit && lastWarnedLimit != limit) {
                lastWarnedLimit = limit
                flashStamp("${prefix}NEAR LIMIT")
            }
        }

        // Milestone stamps (100, 300, 500)
        if (count == 100 || count == 300 || count == 500) {
            flashStamp("MILESTONE: $count")
        }
    }

    fun setShowAppBadge(show: Boolean) {
        showAppBadge = show
        updateAppBadgeVisibility()
    }

    private fun updateAppBadgeVisibility() {
        val badge = currentAppBadge
        if (showAppBadge && !badge.isNullOrBlank()) {
            appBadgeView.text = badge
            appBadgeView.visibility = View.VISIBLE
        } else {
            appBadgeView.visibility = View.GONE
        }
    }

    private fun updateCountTextColor() {
        val isOverOrAtLimit = currentLimit > 0 && currentCount >= currentLimit
        val colorHex = when {
            isOverOrAtLimit -> if (isNightMode) "#FF5C7A" else "#C42B42"
            isNightMode -> "#F4F0FF"
            else -> "#1F1747"
        }
        countTextView.setTextColor(Color.parseColor(colorHex))
    }

    private fun updateBrainState(state: BrainState) {
        brainView.setBrainState(state)
    }

    /**
     * Subtle 150ms count tick: scale 1.0 -> 1.15 -> 1.0
     */
    private fun triggerCountTick() {
        val scaleX = ObjectAnimator.ofFloat(countTextView, "scaleX", 1.0f, 1.15f, 1.0f)
        val scaleY = ObjectAnimator.ofFloat(countTextView, "scaleY", 1.0f, 1.15f, 1.0f)
        AnimatorSet().apply {
            playTogether(scaleX, scaleY)
            duration = 150L
            start()
        }
    }

    /**
     * Calm shake inside pill on downgrade: +/- 6 deg twice, slow and gentle
     */
    private fun triggerDowngradeShake(newState: BrainState) {
        val rotate = ObjectAnimator.ofFloat(
            containerLayout,
            "rotation",
            0f, -6f, 6f, -4f, 4f, 0f
        ).apply {
            duration = 450L
            interpolator = OvershootInterpolator()
        }
        rotate.start()

        flashStamp(newState.name)
    }

    private fun flashStamp(stampText: String) {
        stampBadgeView.text = stampText
        stampBadgeView.visibility = View.VISIBLE
        stampBadgeView.alpha = 1f

        stampBadgeView.postDelayed({
            stampBadgeView.animate()
                .alpha(0f)
                .setDuration(300L)
                .withEndAction { stampBadgeView.visibility = View.GONE }
                .start()
        }, 1800L)
    }

    fun setOverlayOpacity(opacity: Float) {
        containerLayout.alpha = opacity.coerceIn(0.2f, 1.0f)
    }

    fun setNightMode(night: Boolean) {
        if (isNightMode == night) return
        isNightMode = night
        brainView.setNightMode(night)

        val density = resources.displayMetrics.density
        val borderWidth = (1f * density).toInt().coerceAtLeast(1)
        if (night) {
            pillBackground.colors = intArrayOf(
                Color.parseColor("#1A1433"),
                Color.parseColor("#1A1433"),
                Color.parseColor("#241C45")
            )
            pillBackground.setStroke(borderWidth, Color.parseColor("#2E2557"))
            appBadgeBackground.setColor(Color.parseColor("#3DE0FF"))
            appBadgeView.setTextColor(Color.parseColor("#0E0A1F"))
            updateCountTextColor()
            estimatedBadgeView.setTextColor(Color.parseColor("#B3A9D6"))
            stampBadgeView.setTextColor(Color.parseColor("#FF5C7A"))
            stampBackground.setColor(Color.parseColor("#241C45"))
            stampBackground.setStroke(borderWidth, Color.parseColor("#FF5C7A"))
        } else {
            pillBackground.colors = intArrayOf(
                Color.parseColor("#FFFFFF"),
                Color.parseColor("#FFFFFF"),
                Color.parseColor("#F1ECFF")
            )
            pillBackground.setStroke(borderWidth, Color.parseColor("#D9CFFA"))
            appBadgeBackground.setColor(Color.parseColor("#6C4DFF"))
            appBadgeView.setTextColor(Color.WHITE)
            updateCountTextColor()
            estimatedBadgeView.setTextColor(Color.parseColor("#5E5588"))
            stampBadgeView.setTextColor(Color.parseColor("#C42B42"))
            stampBackground.setColor(Color.parseColor("#F1ECFF"))
            stampBackground.setStroke(borderWidth, Color.parseColor("#C42B42"))
        }
    }

    fun setBrainSize(sizeDp: Int) {
        val density = resources.displayMetrics.density
        val sizePx = (sizeDp * density).toInt()
        brainView.layoutParams.width = sizePx
        brainView.layoutParams.height = sizePx
        requestLayout()
    }

    fun triggerTapReaction() {
        brainView.triggerTapReaction()
    }

    fun pauseAnimation() {
        // BrainView pauses automatically on detached/hidden
    }

    fun resumeAnimation() {
        // BrainView resumes automatically on attached/visible
    }
}

