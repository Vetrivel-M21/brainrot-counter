package com.brainrotcounter.app.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity

/**
 * Hourly aggregation bucket for when reels were observed.
 * Powers the 24h x 7d scroll heatmap without needing network or external SDKs.
 */
@Entity(
    tableName = "hourly_counts",
    primaryKeys = ["date", "hour"]
)
data class HourlyCountEntity(
    @ColumnInfo(name = "date")
    val date: String, // "yyyy-MM-dd"

    @ColumnInfo(name = "hour")
    val hour: Int, // 0..23

    @ColumnInfo(name = "count")
    val count: Int = 0
)
