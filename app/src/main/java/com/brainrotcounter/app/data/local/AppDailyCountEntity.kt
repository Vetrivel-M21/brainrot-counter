package com.brainrotcounter.app.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity

/**
 * Stores per-app daily reel/short count and watch time for a single calendar day (yyyy-MM-dd).
 */
@Entity(
    tableName = "app_daily_counts",
    primaryKeys = ["date", "app_id"]
)
data class AppDailyCountEntity(
    @ColumnInfo(name = "date")
    val date: String,

    @ColumnInfo(name = "app_id")
    val appId: String,

    @ColumnInfo(name = "count")
    val count: Int = 0,

    @ColumnInfo(name = "peak_state")
    val peakState: String = "FRESH",

    @ColumnInfo(name = "time_in_reels_sec")
    val timeInReelsSec: Long = 0L
)

