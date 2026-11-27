package com.brainrotcounter.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ActiveDayDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun recordActiveDay(activeDay: ActiveDayEntity)

    @Query("SELECT date FROM active_days ORDER BY date DESC")
    suspend fun getAllActiveDates(): List<String>

    @Query("SELECT date FROM active_days ORDER BY date DESC")
    fun getAllActiveDatesFlow(): Flow<List<String>>

    @Query("SELECT COUNT(*) FROM active_days")
    suspend fun getActiveDaysCount(): Int

    @Query("SELECT EXISTS(SELECT 1 FROM active_days WHERE date = :date)")
    suspend fun isActiveDay(date: String): Boolean

    @Query("DELETE FROM active_days")
    suspend fun clearAll()
}
