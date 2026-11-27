package com.brainrotcounter.app

import android.app.Application
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.brainrotcounter.app.di.AppContainer
import com.brainrotcounter.app.service.MidnightRolloverWorker
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BrainRotApplication : Application() {

    lateinit var appContainer: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        appContainer = AppContainer(this)
        scheduleMidnightRollover()
        CoroutineScope(Dispatchers.IO).launch {
            appContainer.settingsStore.migrateLegacyQuizData()
        }
    }

    private fun scheduleMidnightRollover() {
        val now = LocalDateTime.now()
        val nextMidnight = now.toLocalDate().plusDays(1).atStartOfDay()
        val initialDelayMinutes = Duration.between(now, nextMidnight).toMinutes().coerceAtLeast(1)

        val rolloverRequest = PeriodicWorkRequestBuilder<MidnightRolloverWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(initialDelayMinutes, TimeUnit.MINUTES)
            .setConstraints(Constraints.NONE)
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "MidnightRolloverWorker",
            ExistingPeriodicWorkPolicy.KEEP,
            rolloverRequest
        )
    }
}

