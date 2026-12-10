package com.roundfit.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "workout_history")
data class WorkoutRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startedAtEpochMs: Long,
    val durationSeconds: Int,
    val sessionMinutes: Int,
    val goal: String,
    val perceivedEffort: Int,
    val completed: Boolean,
    val painReported: Boolean = false,
    val extraRestUsed: Boolean = false,
    val excessiveFatigue: Boolean = false,
    val feltUnwell: Boolean = false,
    val exerciseIds: String = "",
    val interruptedPhase: String = "",
    val notes: String = "",
)

@Dao
interface WorkoutHistoryDao {
    @Insert
    suspend fun insert(record: WorkoutRecordEntity): Long

    @Query("UPDATE workout_history SET painReported = :painReported, extraRestUsed = :extraRestUsed, excessiveFatigue = :excessiveFatigue, feltUnwell = :feltUnwell, notes = :notes WHERE id = :id")
    suspend fun updateFeedback(id: Long, painReported: Boolean, extraRestUsed: Boolean, excessiveFatigue: Boolean, feltUnwell: Boolean, notes: String)

    @Query("SELECT * FROM workout_history ORDER BY startedAtEpochMs DESC LIMIT 20")
    suspend fun recent(): List<WorkoutRecordEntity>

    @Query("SELECT * FROM workout_history ORDER BY startedAtEpochMs DESC LIMIT 20")
    fun recentFlow(): Flow<List<WorkoutRecordEntity>>
}

@Database(entities = [WorkoutRecordEntity::class], version = 2, exportSchema = false)
abstract class RoundFitDatabase : RoomDatabase() {
    abstract fun workoutHistoryDao(): WorkoutHistoryDao
}
