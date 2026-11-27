package com.brainrotcounter.app.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Persistent achievement unlocks.
 * Once unlocked, an achievement is saved here and NEVER re-locks.
 */
@Entity(tableName = "achievement_unlocks")
data class AchievementUnlockEntity(
    @PrimaryKey
    val id: String, // Achievement id (e.g., "first_sample", "clean_slate", "goal_setter")
    @ColumnInfo(name = "unlocked_at")
    val unlockedAt: Long,
    val seen: Boolean = false
)
