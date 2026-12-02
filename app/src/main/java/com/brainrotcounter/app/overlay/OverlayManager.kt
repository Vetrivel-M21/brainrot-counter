package com.brainrotcounter.app.overlay

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import com.brainrotcounter.app.data.preferences.SettingsStore
import com.brainrotcounter.app.domain.BrainState
import com.brainrotcounter.app.ui.theme.isNightThemeMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Manages the floating overlay lifecycle via WindowManager.
 * Strictly non-focusable, draggable, and respects user position/opacity/size settings.
 */
class OverlayManager(
    private val context: Context,
    private val settingsStore: SettingsStore
) {

    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    private var overlayView: OverlayView? = null
    private var layoutParams: WindowManager.LayoutParams? = null
    private var isOverlayAttached: Boolean = false
    private var settingsJob: Job? = null

    fun canDrawOverlays(): Boolean {
        return Settings.canDrawOverlays(context)
    }

    @SuppressLint("ClickableViewAccessibility")
    @Synchronized
    fun show(
        initialCount: Int,
        initialBrainState: BrainState,
        limit: Int = 100,
        appBadge: String? = null
    ) {
        if (!canDrawOverlays()) return

        scope.launch {
            val isHidden = settingsStore.overlayHiddenFlow.first()
            if (isHidden) return@launch

            val savedX = settingsStore.overlayPosXFlow.first()
            val savedY = settingsStore.overlayPosYFlow.first()
            val savedSize = settingsStore.overlaySizeDpFlow.first()
            val savedOpacity = settingsStore.overlayOpacityFlow.first()
            val savedNightMode = isNightThemeMode(settingsStore.themeModeFlow.first())
            val savedShowBadge = settingsStore.showOverlayAppBadgeFlow.first()

            synchronized(this@OverlayManager) {
                if (overlayView == null) {
                    overlayView = OverlayView(context).apply {
                        setBrainSize(savedSize)
                        setOverlayOpacity(savedOpacity)
                        setNightMode(savedNightMode)
                        setShowAppBadge(savedShowBadge)
                        updateCount(initialCount, initialBrainState, limit = limit, appBadge = appBadge)
                    }
                } else {
                    overlayView?.setNightMode(savedNightMode)
                    overlayView?.setShowAppBadge(savedShowBadge)
                    overlayView?.updateCount(initialCount, initialBrainState, limit = limit, appBadge = appBadge)
                    overlayView?.resumeAnimation()
                }

                if (!isOverlayAttached && overlayView != null) {
                    val density = context.resources.displayMetrics.density
                    val defaultY = (48 * density).toInt()

                    val windowType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                    } else {
                        @Suppress("DEPRECATION")
                        WindowManager.LayoutParams.TYPE_PHONE
                    }

                    layoutParams = WindowManager.LayoutParams(
                        WindowManager.LayoutParams.WRAP_CONTENT,
                        WindowManager.LayoutParams.WRAP_CONTENT,
                        windowType,
                        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                        PixelFormat.TRANSLUCENT
                    ).apply {
                        gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
                        x = if (savedX >= 0) savedX else 0
                        y = if (savedY >= 0) savedY else defaultY
                    }

                    setupDragListener(overlayView!!)

                    try {
                        windowManager.addView(overlayView, layoutParams)
                        isOverlayAttached = true
                        settingsJob?.cancel()
                        settingsJob = scope.launch {
                            launch {
                                settingsStore.themeModeFlow.collect { mode ->
                                    overlayView?.setNightMode(isNightThemeMode(mode))
                                }
                            }
                            launch {
                                settingsStore.showOverlayAppBadgeFlow.collect { show ->
                                    overlayView?.setShowAppBadge(show)
                                }
                            }
                        }
                    } catch (_: Exception) {
                        isOverlayAttached = false
                    }
                }
            }
        }
    }

    fun updateCount(
        count: Int,
        state: BrainState,
        isEstimated: Boolean = false,
        limit: Int? = null,
        appBadge: String? = null
    ) {
        if (limit != null && appBadge != null) {
            overlayView?.updateCount(count, state, isEstimated, limit, appBadge)
        } else if (limit != null) {
            overlayView?.updateCount(count, state, isEstimated, limit = limit)
        } else {
            overlayView?.updateCount(count, state, isEstimated)
        }
    }

    @Synchronized
    fun hide() {
        overlayView?.pauseAnimation()
        val viewToRemove = overlayView
        if (isOverlayAttached && viewToRemove != null) {
            try {
                windowManager.removeView(viewToRemove)
            } catch (_: Exception) {
                // Ignore if already removed by WindowManager or activity tear-down
            }
            isOverlayAttached = false
        }
        overlayView = null
    }

    fun destroy() {
        hide()
        settingsJob?.cancel()
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setupDragListener(view: View) {
        view.setOnTouchListener(object : View.OnTouchListener {
            private var initialX = 0
            private var initialY = 0
            private var initialTouchX = 0f
            private var initialTouchY = 0f
            private var isDragging = false

            override fun onTouch(v: View, event: MotionEvent): Boolean {
                val params = layoutParams ?: return false

                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        initialX = params.x
                        initialY = params.y
                        initialTouchX = event.rawX
                        initialTouchY = event.rawY
                        isDragging = false
                        return true
                    }

                    MotionEvent.ACTION_MOVE -> {
                        val dx = (event.rawX - initialTouchX).toInt()
                        val dy = (event.rawY - initialTouchY).toInt()

                        if (abs(dx) > 10 || abs(dy) > 10) {
                            isDragging = true
                        }

                        if (isDragging) {
                            params.x = initialX + dx
                            params.y = initialY + dy
                            try {
                                windowManager.updateViewLayout(overlayView, params)
                            } catch (_: Exception) {}
                        }
                        return true
                    }

                    MotionEvent.ACTION_UP -> {
                        if (isDragging) {
                            scope.launch {
                                settingsStore.setOverlayPosition(params.x, params.y)
                            }
                        }
                        return true
                    }
                }
                return false
            }
        })
    }
}

