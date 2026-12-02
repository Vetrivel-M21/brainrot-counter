package com.brainrotcounter.app.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Records individual Reels sessions (start time, end time, total reels observed, method).
 * Tracks counts and timestamps only; never personal data or screen content.
 */
@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,

    @ColumnInfo(name = "start_epoch_ms")
    val startEpochMs: Long,

    @ColumnInfo(name = "end_epoch_ms")
    val endEpochMs: Long,

    @ColumnInfo(name = "reel_count")
    val reelCount: Int,

    @ColumnInfo(name = "method")
    val method: String, // "scroll", "settled", "time-estimate"

    @ColumnInfo(name = "app_id", defaultValue = "instagram")
    val appId: String = "instagram"
)
