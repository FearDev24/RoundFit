package com.roundfit.data

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

class WorkoutHistoryStore private constructor(context: Context) {
    private val database = Room.databaseBuilder(context, RoundFitDatabase::class.java, "round_fit_history.db")
        .addMigrations(MIGRATION_1_2)
        .build()
    val records: WorkoutHistoryDao get() = database.workoutHistoryDao()

    companion object {
        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE workout_history ADD COLUMN excessiveFatigue INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE workout_history ADD COLUMN feltUnwell INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE workout_history ADD COLUMN exerciseIds TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE workout_history ADD COLUMN interruptedPhase TEXT NOT NULL DEFAULT ''")
            }
        }

        @Volatile private var instance: WorkoutHistoryStore? = null

        fun get(context: Context): WorkoutHistoryStore = instance ?: synchronized(this) {
            instance ?: WorkoutHistoryStore(context.applicationContext).also { instance = it }
        }
    }
}
