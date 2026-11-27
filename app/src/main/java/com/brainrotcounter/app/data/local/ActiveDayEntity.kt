package com.brainrotcounter.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Tracks dates on which BrainRot Counter was active (opened or accessibility service connected).
 * Used for strict calendar-day streak computation: a day with no record in this table is a gap day
 * and breaks streaks.
 */
@Entity(tableName = "active_days")
data class ActiveDayEntity(
    @PrimaryKey
    val date: String // Format: YYYY-MM-DD
)
