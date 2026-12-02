package com.brainrotcounter.app.di

import android.content.Context
import com.brainrotcounter.app.data.local.AppDatabase
import com.brainrotcounter.app.data.preferences.SettingsStore
import com.brainrotcounter.app.data.repository.DailyCountRepository
import com.brainrotcounter.app.domain.ReelCounter
import com.brainrotcounter.app.domain.detection.LearnedIdValidator

class AppContainer(private val context: Context) {

    val database: AppDatabase by lazy {
        AppDatabase.getInstance(context)
    }

    val settingsStore: SettingsStore by lazy {
        SettingsStore(context)
    }

    val dailyCountRepository: DailyCountRepository by lazy {
        DailyCountRepository(
            dao = database.dailyCountDao(),
            appDailyCountDao = database.appDailyCountDao(),
            analyticsDao = database.analyticsDao(),
            settingsStore = settingsStore,
            activeDayDao = database.activeDayDao(),
            achievementUnlockDao = database.achievementUnlockDao()
        )
    }

    val reelCounter: ReelCounter by lazy {
        ReelCounter(repository = dailyCountRepository)
    }

    val learnedIdValidator: LearnedIdValidator by lazy {
        LearnedIdValidator(settingsStore = settingsStore)
    }

    val overlayManager: com.brainrotcounter.app.overlay.OverlayManager by lazy {
        com.brainrotcounter.app.overlay.OverlayManager(
            context = context,
            settingsStore = settingsStore
        )
    }
}

