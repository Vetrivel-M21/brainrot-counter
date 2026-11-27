package com.brainrotcounter.app.ui.stats

import android.content.Context
import android.content.Intent
import com.brainrotcounter.app.data.local.DailyCountEntity
import com.brainrotcounter.app.data.local.HourlyCountEntity
import com.brainrotcounter.app.util.DateUtils
import java.time.LocalDate

/**
 * Exports daily counts and hourly logs to CSV format via Android Share Sheet.
 */
fun exportArchiveCsv(
    context: Context,
    history: List<DailyCountEntity>,
    hourlyCounts: List<HourlyCountEntity>
) {
    val sb = StringBuilder()
    sb.appendLine("=== BRAINROT COUNTER - SPECIMEN ARCHIVE ===")
    sb.appendLine("Generated: ${LocalDate.now()}")
    sb.appendLine("For fun and awareness. Not a medical tool.")
    sb.appendLine()
    sb.appendLine("--- DAILY REEL COUNTS ---")
    sb.appendLine("Date,ReelCount,PeakBrainState,TimeInReelsSeconds")
    for (item in history.sortedBy { it.date }) {
        sb.appendLine("${item.date},${item.count},${item.peakState},${item.timeInReelsSec}")
    }
    sb.appendLine()
    sb.appendLine("--- HOURLY DISTRIBUTION ---")
    sb.appendLine("Date,Hour,ReelCount")
    for (h in hourlyCounts.sortedWith(compareBy({ it.date }, { it.hour }))) {
        sb.appendLine("${h.date},${h.hour},${h.count}")
    }

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "BrainRot Counter Specimen Archive (${DateUtils.getTodayDate()})")
        putExtra(Intent.EXTRA_TEXT, sb.toString())
    }
    context.startActivity(Intent.createChooser(intent, "Export Specimen Archive"))
}
