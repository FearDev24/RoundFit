package com.roundfit.data

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

class WorkoutHistoryStore private constructor(context: Context) {
    private val database = Room.databaseBuilder(context, RoundFitDatabase::class.java, "round_fit_history.db")
        .addMigrations(MIGRATION_1_2)
        .addMigrations(MIGRATION_2_3)
        .build()
    val records: WorkoutHistoryDao get() = database.workoutHistoryDao()
    val weights: WeightEntryDao get() = database.weightEntryDao()
    val achievements: AchievementDao get() = database.achievementDao()

    companion object {
        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE workout_history ADD COLUMN excessiveFatigue INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE workout_history ADD COLUMN feltUnwell INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE workout_history ADD COLUMN exerciseIds TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE workout_history ADD COLUMN interruptedPhase TEXT NOT NULL DEFAULT ''")
            }
        }

        val MIGRATION_2_3: Migration = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS weight_entries (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, recordedAtEpochDay INTEGER NOT NULL, weightKg REAL NOT NULL, note TEXT NOT NULL DEFAULT '')")
                db.execSQL("CREATE TABLE IF NOT EXISTS achievements (id TEXT NOT NULL PRIMARY KEY, unlockedAtEpochMs INTEGER NOT NULL)")
            }
        }

        @Volatile private var instance: WorkoutHistoryStore? = null

        fun get(context: Context): WorkoutHistoryStore = instance ?: synchronized(this) {
            instance ?: WorkoutHistoryStore(context.applicationContext).also { instance = it }
        }
    }
}
