package com.brainrotcounter.app.data.repository

import com.brainrotcounter.app.data.local.AchievementUnlockDao
import com.brainrotcounter.app.data.local.AchievementUnlockEntity
import com.brainrotcounter.app.data.local.ActiveDayDao
import com.brainrotcounter.app.data.local.ActiveDayEntity
import com.brainrotcounter.app.data.local.AnalyticsDao
import com.brainrotcounter.app.data.local.AppDailyCountDao
import com.brainrotcounter.app.data.local.AppDailyCountEntity
import com.brainrotcounter.app.data.local.DailyCountDao
import com.brainrotcounter.app.data.local.DailyCountEntity
import com.brainrotcounter.app.data.local.HourlyCountEntity
import com.brainrotcounter.app.data.local.SessionEntity
import com.brainrotcounter.app.data.preferences.SettingsStore
import com.brainrotcounter.app.domain.Achievement
import com.brainrotcounter.app.domain.AchievementProgress
import com.brainrotcounter.app.domain.BrainState
import com.brainrotcounter.app.domain.SpecimenRank
import com.brainrotcounter.app.domain.detection.ShortFormApp
import com.brainrotcounter.app.util.DateUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.util.Calendar

class DailyCountRepository(
    private val dao: DailyCountDao,
    private val appDailyCountDao: AppDailyCountDao? = null,
    private val analyticsDao: AnalyticsDao? = null,
    private val settingsStore: SettingsStore? = null,
    private val activeDayDao: ActiveDayDao? = null,
    private val achievementUnlockDao: AchievementUnlockDao? = null
) {

    fun getTodayCountFlow(): Flow<DailyCountEntity> {
        val today = DateUtils.getTodayDate()
        return dao.getDailyCount(today).map { it ?: DailyCountEntity(date = today, count = 0) }
    }

    suspend fun getTodayCountDirect(): DailyCountEntity {
        val today = DateUtils.getTodayDate()
        val existing = dao.getDailyCountDirect(today)
        if (existing != null) return existing

        val newEntity = DailyCountEntity(date = today, count = 0)
        dao.upsert(newEntity)
        return newEntity
    }

    fun getTodayAppCountsFlow(): Flow<Map<ShortFormApp, Int>> {
        val today = DateUtils.getTodayDate()
        return appDailyCountDao?.getAppCountsForDate(today)?.map { rows ->
            val byId = rows.associateBy { it.appId }
            ShortFormApp.entries.associateWith { app -> byId[app.id]?.count ?: 0 }
        } ?: flowOf(ShortFormApp.entries.associateWith { 0 })
    }

    suspend fun getTodayAppCountDirect(app: ShortFormApp): AppDailyCountEntity {
        val today = DateUtils.getTodayDate()
        val aDao = appDailyCountDao ?: return AppDailyCountEntity(date = today, appId = app.id, count = 0)
        val existing = aDao.getAppDailyCountDirect(today, app.id)
        if (existing != null) return existing

        val newEntity = AppDailyCountEntity(date = today, appId = app.id, count = 0)
        aDao.upsert(newEntity)
        return newEntity
    }

    suspend fun ensureTodayInitializedForAllApps() {
        getTodayCountDirect()
        for (app in ShortFormApp.entries) {
            getTodayAppCountDirect(app)
        }
    }

    suspend fun incrementTodayCount(
        method: String = "scroll",
        app: ShortFormApp = ShortFormApp.INSTAGRAM
    ): DailyCountEntity {
        val today = DateUtils.getTodayDate()
        recordActiveDay(today)
        val current = getTodayCountDirect()
        val nextCount = current.count + 1
        val nextState = BrainState.fromCount(nextCount).name

        val updated = current.copy(
            count = nextCount,
            peakState = nextState
        )
        dao.upsert(updated)

        // Increment per-app bucket
        appDailyCountDao?.let { aDao ->
            val currentApp = getTodayAppCountDirect(app)
            val nextAppCount = currentApp.count + 1
            val nextAppState = BrainState.fromCount(nextAppCount).name
            aDao.upsert(
                currentApp.copy(
                    count = nextAppCount,
                    peakState = nextAppState
                )
            )
        }

        // Increment hourly bucket
        try {
            val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            analyticsDao?.let { aDao ->
                val currentHourly = aDao.getHourlyCountDirect(today, hour)
                val nextHourlyCount = (currentHourly?.count ?: 0) + 1
                aDao.upsertHourlyCount(HourlyCountEntity(date = today, hour = hour, count = nextHourlyCount))
            }
        } catch (_: Exception) {}

        return updated
    }

    suspend fun recordSession(
        startEpochMs: Long,
        endEpochMs: Long,
        reelCount: Int,
        method: String,
        appId: String = ShortFormApp.INSTAGRAM.id
    ) {
        if (endEpochMs > startEpochMs && (reelCount > 0 || (endEpochMs - startEpochMs) >= 5000L)) {
            try {
                analyticsDao?.insertSession(
                    SessionEntity(
                        startEpochMs = startEpochMs,
                        endEpochMs = endEpochMs,
                        reelCount = reelCount,
                        method = method,
                        appId = appId
                    )
                )
            } catch (_: Exception) {}
        }
    }

    fun getHourlyCountsSince(startDate: String): Flow<List<HourlyCountEntity>> {
        return analyticsDao?.getHourlyCountsSince(startDate) ?: flowOf(emptyList())
    }

    suspend fun getAllSessions(): List<SessionEntity> {
        return analyticsDao?.getAllSessions() ?: emptyList()
    }

    suspend fun getAllHourlyCounts(): List<HourlyCountEntity> {
        return analyticsDao?.getAllHourlyCounts() ?: emptyList()
    }

    suspend fun addTimeInReels(seconds: Long) {
        val today = DateUtils.getTodayDate()
        recordActiveDay(today)
        getTodayCountDirect() // Ensures today's row exists
        dao.addTime(today, seconds)
    }

    fun getRecentHistory(days: Int): Flow<List<DailyCountEntity>> {
        return dao.getRecentCounts(days)
    }

    // --- Active Days Tracking ---

    suspend fun recordActiveDay(date: String = DateUtils.getTodayDate()) {
        activeDayDao?.recordActiveDay(ActiveDayEntity(date = date))
    }

    suspend fun getAllActiveDates(): List<String> {
        return activeDayDao?.getAllActiveDates() ?: emptyList()
    }

    fun getAllActiveDatesFlow(): Flow<List<String>> {
        return activeDayDao?.getAllActiveDatesFlow() ?: flowOf(emptyList())
    }

    suspend fun getCalendarStreak(dailyLimit: Int, today: LocalDate = LocalDate.now()): Int {
        val activeDates = activeDayDao?.getAllActiveDates()?.toSet() ?: emptySet()
        val history = dao.getRecentCountsDirect(365)
        val dailyCounts = history.associate { it.date to it.count }
        return SpecimenRank.computeCalendarStreak(
            activeDates = activeDates,
            dailyCounts = dailyCounts,
            dailyLimit = dailyLimit,
            today = today
        )
    }

    // --- Achievement Persistence & Evaluation ---

    fun getAchievementUnlocksFlow(): Flow<List<AchievementUnlockEntity>> {
        return achievementUnlockDao?.getAllUnlocksFlow() ?: flowOf(emptyList())
    }

    suspend fun getAchievementUnlocks(): List<AchievementUnlockEntity> {
        return achievementUnlockDao?.getAllUnlocks() ?: emptyList()
    }

    suspend fun markAchievementSeen(id: String) {
        achievementUnlockDao?.markSeen(id)
    }

    suspend fun evaluateAndPersistAchievements(
        customDailyLimit: Int? = null,
        today: LocalDate = LocalDate.now(),
        currentTimeMs: Long = System.currentTimeMillis()
    ): Map<Achievement, AchievementProgress> {
        val activeDates = activeDayDao?.getAllActiveDates()?.toSet() ?: emptySet()
        val history = dao.getRecentCountsDirect(365)
        val dailyCounts = history.associate { it.date to it.count }
        val hourlyCounts = analyticsDao?.getAllHourlyCounts() ?: emptyList()
        val existingUnlocks = achievementUnlockDao?.getAllUnlocks()?.associateBy { it.id } ?: emptyMap()

        val limit = customDailyLimit ?: (settingsStore?.dailyLimitFlow?.firstOrNull() ?: 100)
        val swaps = settingsStore?.documentarySwapsFlow?.firstOrNull() ?: 0
        val isHidden = settingsStore?.overlayHiddenFlow?.firstOrNull() ?: false
        val zenStart = settingsStore?.zenModeStartTimeFlow?.firstOrNull() ?: 0L
        val isGoalSet = (settingsStore?.dailyLimitFlow?.firstOrNull() ?: 0) > 0

        val progressMap = Achievement.evaluate(
            activeDates = activeDates,
            dailyCounts = dailyCounts,
            hourlyCounts = hourlyCounts,
            documentarySwaps = swaps,
            isOverlayHidden = isHidden,
            zenModeStartTime = zenStart,
            dailyLimit = limit,
            isGoalSet = isGoalSet,
            existingUnlocks = existingUnlocks,
            today = today,
            currentTimeMs = currentTimeMs
        )

        // Persist newly unlocked achievements. Once unlocked, never re-locks.
        for ((achievement, progress) in progressMap) {
            if (progress.unlocked && !existingUnlocks.containsKey(achievement.id)) {
                val entity = AchievementUnlockEntity(
                    id = achievement.id,
                    unlockedAt = progress.unlockedAt ?: currentTimeMs,
                    seen = false
                )
                achievementUnlockDao?.insertUnlock(entity)
            }
        }

        return progressMap
    }

    suspend fun clearAllData() {
        dao.clearAll()
        appDailyCountDao?.clearAll()
        analyticsDao?.clearSessions()
        analyticsDao?.clearHourlyCounts()
        activeDayDao?.clearAll()
        achievementUnlockDao?.clearAll()
        settingsStore?.clearAll()
    }
}
