package com.brainrotcounter.app.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter

object DateUtils {

    val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    fun getTodayDate(): String {
        return LocalDate.now().format(dateFormatter)
    }

    fun formatDate(localDate: LocalDate): String {
        return localDate.format(dateFormatter)
    }

    fun getDateDaysAgo(days: Long): String {
        return LocalDate.now().minusDays(days).format(dateFormatter)
    }
}

