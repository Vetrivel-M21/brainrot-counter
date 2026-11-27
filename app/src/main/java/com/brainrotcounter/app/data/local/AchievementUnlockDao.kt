package com.brainrotcounter.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AchievementUnlockDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUnlock(unlock: AchievementUnlockEntity)

    @Query("SELECT * FROM achievement_unlocks")
    suspend fun getAllUnlocks(): List<AchievementUnlockEntity>

    @Query("SELECT * FROM achievement_unlocks")
    fun getAllUnlocksFlow(): Flow<List<AchievementUnlockEntity>>

    @Query("SELECT * FROM achievement_unlocks WHERE id = :id LIMIT 1")
    suspend fun getUnlock(id: String): AchievementUnlockEntity?

    @Query("UPDATE achievement_unlocks SET seen = 1 WHERE id = :id")
    suspend fun markSeen(id: String)

    @Query("DELETE FROM achievement_unlocks")
    suspend fun clearAll()
}
