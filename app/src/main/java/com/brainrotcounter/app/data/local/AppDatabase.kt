package com.brainrotcounter.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        DailyCountEntity::class,
        AppDailyCountEntity::class,
        SessionEntity::class,
        HourlyCountEntity::class,
        ActiveDayEntity::class,
        AchievementUnlockEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun dailyCountDao(): DailyCountDao
    abstract fun appDailyCountDao(): AppDailyCountDao
    abstract fun analyticsDao(): AnalyticsDao
    abstract fun activeDayDao(): ActiveDayDao
    abstract fun achievementUnlockDao(): AchievementUnlockDao

    companion object {
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS app_daily_counts (
                        date TEXT NOT NULL,
                        app_id TEXT NOT NULL,
                        count INTEGER NOT NULL DEFAULT 0,
                        peak_state TEXT NOT NULL DEFAULT 'FRESH',
                        time_in_reels_sec INTEGER NOT NULL DEFAULT 0,
                        PRIMARY KEY(date, app_id)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "ALTER TABLE sessions ADD COLUMN app_id TEXT NOT NULL DEFAULT 'instagram'"
                )
            }
        }

        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "brainrot_counter.db"
                )
                    .addMigrations(MIGRATION_3_4)
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { instance = it }
            }
        }
    }
}
