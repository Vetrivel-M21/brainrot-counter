package com.brainrotcounter.app.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Stores aggregated reel count and watch time for a single calendar day (yyyy-MM-dd).
 */
@Entity(tableName = "daily_counts")
data class DailyCountEntity(
    @PrimaryKey
    @ColumnInfo(name = "date")
    val date: String,

    @ColumnInfo(name = "count")
    val count: Int = 0,

    @ColumnInfo(name = "peak_state")
    val peakState: String = "FRESH",

    @ColumnInfo(name = "time_in_reels_sec")
    val timeInReelsSec: Long = 0L
)

