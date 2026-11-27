package com.brainrotcounter.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AnalyticsDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: SessionEntity): Long

    @Query("SELECT * FROM sessions ORDER BY start_epoch_ms DESC LIMIT :limit")
    fun getRecentSessions(limit: Int): Flow<List<SessionEntity>>

    @Query("SELECT * FROM sessions WHERE start_epoch_ms >= :sinceEpochMs ORDER BY start_epoch_ms DESC")
    suspend fun getSessionsSince(sinceEpochMs: Long): List<SessionEntity>

    @Query("SELECT * FROM sessions ORDER BY start_epoch_ms DESC")
    suspend fun getAllSessions(): List<SessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHourlyCount(entity: HourlyCountEntity)

    @Query("SELECT * FROM hourly_counts WHERE date = :date AND hour = :hour LIMIT 1")
    suspend fun getHourlyCountDirect(date: String, hour: Int): HourlyCountEntity?

    @Query("SELECT * FROM hourly_counts WHERE date >= :startDate ORDER BY date ASC, hour ASC")
    fun getHourlyCountsSince(startDate: String): Flow<List<HourlyCountEntity>>

    @Query("SELECT * FROM hourly_counts ORDER BY date DESC, hour ASC")
    suspend fun getAllHourlyCounts(): List<HourlyCountEntity>

    @Query("DELETE FROM sessions")
    suspend fun clearSessions()

    @Query("DELETE FROM hourly_counts")
    suspend fun clearHourlyCounts()
}
