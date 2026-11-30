package com.brainrotcounter.app.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.brainrotcounter.app.domain.DetectionMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "brainrot_settings")

class SettingsStore(private val context: Context) {

    private val keyDetectionMode = stringPreferencesKey("detection_mode")
    private val keyOverlaySizeDp = intPreferencesKey("overlay_size_dp")
    private val keyOverlayOpacity = floatPreferencesKey("overlay_opacity")
    private val keyOverlayPosX = intPreferencesKey("overlay_pos_x")
    private val keyOverlayPosY = intPreferencesKey("overlay_pos_y")
    private val keyOverlayHidden = booleanPreferencesKey("overlay_hidden")
    private val keyOnboardingDone = booleanPreferencesKey("onboarding_done")
    private val keyThemeMode = stringPreferencesKey("theme_mode") // LIGHT, NIGHT (legacy SYSTEM -> LIGHT)
    private val keyDailyLimit = intPreferencesKey("daily_limit")
    private val keyLearnedIds = stringSetPreferencesKey("learned_view_ids")
    private val keySelfLearningEnabled = booleanPreferencesKey("self_learning_enabled")
    private val keyTrackingPaused = booleanPreferencesKey("tracking_paused")
    private val keyDocumentarySwaps = intPreferencesKey("documentary_swaps_count")
    private val keyZenModeStartTime = longPreferencesKey("zen_mode_start_time")
    private val keyReducedMotion = booleanPreferencesKey("reduced_motion")

    val detectionModeFlow: Flow<DetectionMode> = context.dataStore.data.map { prefs ->
        val modeStr = prefs[keyDetectionMode] ?: DetectionMode.AUTO.name
        try {
            DetectionMode.valueOf(modeStr)
        } catch (_: Exception) {
            DetectionMode.AUTO
        }
    }

    val overlaySizeDpFlow: Flow<Int> = context.dataStore.data.map { it[keyOverlaySizeDp] ?: 48 }
    val overlayOpacityFlow: Flow<Float> = context.dataStore.data.map { it[keyOverlayOpacity] ?: 0.8f }
    val overlayPosXFlow: Flow<Int> = context.dataStore.data.map { it[keyOverlayPosX] ?: -1 }
    val overlayPosYFlow: Flow<Int> = context.dataStore.data.map { it[keyOverlayPosY] ?: -1 }
    val overlayHiddenFlow: Flow<Boolean> = context.dataStore.data.map { it[keyOverlayHidden] ?: false }
    val onboardingDoneFlow: Flow<Boolean> = context.dataStore.data.map { it[keyOnboardingDone] ?: false }
    val themeModeFlow: Flow<String> = context.dataStore.data.map { prefs ->
        when (prefs[keyThemeMode]) {
            "NIGHT" -> "NIGHT"
            else -> "LIGHT"
        }
    }
    val dailyLimitFlow: Flow<Int> = context.dataStore.data.map { (it[keyDailyLimit] ?: 100).coerceIn(20, 500) }
    val learnedIdsFlow: Flow<Set<String>> = context.dataStore.data.map { it[keyLearnedIds] ?: emptySet() }
    val selfLearningEnabledFlow: Flow<Boolean> = context.dataStore.data.map { it[keySelfLearningEnabled] ?: false }
    val trackingPausedFlow: Flow<Boolean> = context.dataStore.data.map { it[keyTrackingPaused] ?: false }
    val documentarySwapsFlow: Flow<Int> = context.dataStore.data.map { it[keyDocumentarySwaps] ?: 0 }
    val zenModeStartTimeFlow: Flow<Long> = context.dataStore.data.map { it[keyZenModeStartTime] ?: 0L }
    val reducedMotionFlow: Flow<Boolean> = context.dataStore.data.map { it[keyReducedMotion] ?: false }

    suspend fun setReducedMotion(enabled: Boolean) {
        context.dataStore.edit { it[keyReducedMotion] = enabled }
    }

    suspend fun incrementDocumentarySwaps() {
        context.dataStore.edit {
            val cur = it[keyDocumentarySwaps] ?: 0
            it[keyDocumentarySwaps] = cur + 1
        }
    }

    suspend fun setDetectionMode(mode: DetectionMode) {
        context.dataStore.edit { it[keyDetectionMode] = mode.name }
    }

    suspend fun setOverlaySizeDp(sizeDp: Int) {
        context.dataStore.edit { it[keyOverlaySizeDp] = sizeDp.coerceIn(40, 96) }
    }

    suspend fun setOverlayOpacity(opacity: Float) {
        context.dataStore.edit { it[keyOverlayOpacity] = opacity.coerceIn(0.2f, 1.0f) }
    }

    suspend fun setOverlayPosition(x: Int, y: Int) {
        context.dataStore.edit {
            it[keyOverlayPosX] = x
            it[keyOverlayPosY] = y
        }
    }

    suspend fun resetOverlayPosition() {
        context.dataStore.edit {
            it.remove(keyOverlayPosX)
            it.remove(keyOverlayPosY)
        }
    }

    suspend fun setOverlayHidden(hidden: Boolean) {
        context.dataStore.edit {
            it[keyOverlayHidden] = hidden
            if (hidden) {
                if ((it[keyZenModeStartTime] ?: 0L) == 0L) {
                    it[keyZenModeStartTime] = System.currentTimeMillis()
                }
            } else {
                it[keyZenModeStartTime] = 0L
            }
        }
    }

    suspend fun setOnboardingDone(done: Boolean) {
        context.dataStore.edit { it[keyOnboardingDone] = done }
    }

    suspend fun setThemeMode(mode: String) {
        context.dataStore.edit { it[keyThemeMode] = mode }
    }

    suspend fun setDailyLimit(limit: Int) {
        context.dataStore.edit { it[keyDailyLimit] = limit.coerceIn(20, 500) }
    }

    suspend fun setLearnedIds(ids: Set<String>) {
        context.dataStore.edit { it[keyLearnedIds] = ids.take(10).toSet() }
    }

    suspend fun clearLearnedIds() {
        context.dataStore.edit { it[keyLearnedIds] = emptySet() }
    }

    suspend fun setSelfLearningEnabled(enabled: Boolean) {
        context.dataStore.edit { it[keySelfLearningEnabled] = enabled }
    }

    suspend fun setTrackingPaused(paused: Boolean) {
        context.dataStore.edit { it[keyTrackingPaused] = paused }
    }

    suspend fun migrateLegacyQuizData() {
        context.dataStore.edit { prefs ->
            val legacyQuizAvgTime = stringPreferencesKey("quiz_avg_time")
            val legacyQuizPeakTimes = stringSetPreferencesKey("quiz_peak_times")
            val legacyQuizReasons = stringSetPreferencesKey("quiz_reasons")
            val legacyQuizFeeling = stringPreferencesKey("quiz_feeling")
            val legacyQuizAlternativeActivities = stringSetPreferencesKey("quiz_alternative_activities")
            val legacyQuizCompleted = booleanPreferencesKey("quiz_completed")
            val legacyOnboardingCompleted = booleanPreferencesKey("onboarding_completed")

            if (prefs.contains(legacyOnboardingCompleted) && !prefs.contains(keyOnboardingDone)) {
                prefs[keyOnboardingDone] = prefs[legacyOnboardingCompleted] ?: false
            }

            prefs.remove(legacyQuizAvgTime)
            prefs.remove(legacyQuizPeakTimes)
            prefs.remove(legacyQuizReasons)
            prefs.remove(legacyQuizFeeling)
            prefs.remove(legacyQuizAlternativeActivities)
            prefs.remove(legacyQuizCompleted)
            prefs.remove(legacyOnboardingCompleted)
        }
    }

    suspend fun clearAll() {
        context.dataStore.edit { it.clear() }
    }
}

