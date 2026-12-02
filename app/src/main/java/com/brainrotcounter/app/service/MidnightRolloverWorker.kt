package com.brainrotcounter.app.service

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.brainrotcounter.app.BrainRotApplication

class MidnightRolloverWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val app = applicationContext as? BrainRotApplication
            val repo = app?.appContainer?.dailyCountRepository
            repo?.ensureTodayInitializedForAllApps()
            repo?.recordActiveDay()
            repo?.evaluateAndPersistAchievements()
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }
}

