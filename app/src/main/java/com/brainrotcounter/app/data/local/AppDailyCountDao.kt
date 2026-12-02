package com.brainrotcounter.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDailyCountDao {

    @Query("SELECT * FROM app_daily_counts WHERE date = :date AND app_id = :appId LIMIT 1")
    fun getAppDailyCount(date: String, appId: String): Flow<AppDailyCountEntity?>

    @Query("SELECT * FROM app_daily_counts WHERE date = :date AND app_id = :appId LIMIT 1")
    suspend fun getAppDailyCountDirect(date: String, appId: String): AppDailyCountEntity?

    @Query("SELECT * FROM app_daily_counts WHERE date = :date")
    fun getAppCountsForDate(date: String): Flow<List<AppDailyCountEntity>>

    @Query("SELECT * FROM app_daily_counts WHERE date = :date")
    suspend fun getAppCountsForDateDirect(date: String): List<AppDailyCountEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: AppDailyCountEntity)

    @Query("UPDATE app_daily_counts SET time_in_reels_sec = time_in_reels_sec + :seconds WHERE date = :date AND app_id = :appId")
    suspend fun addTime(date: String, appId: String, seconds: Long)

    @Query("DELETE FROM app_daily_counts")
    suspend fun clearAll()
}

