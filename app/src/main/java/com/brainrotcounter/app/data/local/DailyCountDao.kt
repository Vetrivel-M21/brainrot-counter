package com.brainrotcounter.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyCountDao {

    @Query("SELECT * FROM daily_counts WHERE date = :date")
    fun getDailyCount(date: String): Flow<DailyCountEntity?>

    @Query("SELECT * FROM daily_counts WHERE date = :date LIMIT 1")
    suspend fun getDailyCountDirect(date: String): DailyCountEntity?

    @Query("SELECT * FROM daily_counts ORDER BY date DESC LIMIT :limit")
    fun getRecentCounts(limit: Int): Flow<List<DailyCountEntity>>

    @Query("SELECT * FROM daily_counts ORDER BY date DESC LIMIT :limit")
    suspend fun getRecentCountsDirect(limit: Int): List<DailyCountEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: DailyCountEntity)

    @Query("UPDATE daily_counts SET count = count + 1, peak_state = :peakState WHERE date = :date")
    suspend fun incrementCount(date: String, peakState: String): Int

    @Query("UPDATE daily_counts SET time_in_reels_sec = time_in_reels_sec + :seconds WHERE date = :date")
    suspend fun addTime(date: String, seconds: Long)

    @Query("DELETE FROM daily_counts")
    suspend fun clearAll()
}

