package com.roundfit.data

import android.content.Context
import androidx.room.Room

class WorkoutHistoryStore private constructor(context: Context) {
    private val database = Room.databaseBuilder(context, RoundFitDatabase::class.java, "round_fit_history.db").build()
    val records: WorkoutHistoryDao get() = database.workoutHistoryDao()

    companion object {
        @Volatile private var instance: WorkoutHistoryStore? = null

        fun get(context: Context): WorkoutHistoryStore = instance ?: synchronized(this) {
            instance ?: WorkoutHistoryStore(context.applicationContext).also { instance = it }
        }
    }
}
