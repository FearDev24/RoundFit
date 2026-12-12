package com.roundfit.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.Delete
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Update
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

@Entity(tableName = "weight_entries")
data class WeightEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val recordedAtEpochDay: Long,
    val weightKg: Float,
    val note: String = "",
)

@Dao
interface WeightEntryDao {
    @Insert
    suspend fun insert(entry: WeightEntryEntity): Long

    @Update
    suspend fun update(entry: WeightEntryEntity)

    @Delete
    suspend fun delete(entry: WeightEntryEntity)

    @Query("SELECT * FROM weight_entries ORDER BY recordedAtEpochDay DESC, id DESC")
    fun allFlow(): Flow<List<WeightEntryEntity>>

    @Query("SELECT * FROM weight_entries ORDER BY recordedAtEpochDay DESC, id DESC")
    suspend fun all(): List<WeightEntryEntity>
}

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val id: String,
    val unlockedAtEpochMs: Long,
)

@Dao
interface AchievementDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(entries: List<AchievementEntity>)

    @Query("SELECT * FROM achievements ORDER BY unlockedAtEpochMs ASC")
    fun allFlow(): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM achievements ORDER BY unlockedAtEpochMs ASC")
    suspend fun all(): List<AchievementEntity>
}

@Database(entities = [WorkoutRecordEntity::class, WeightEntryEntity::class, AchievementEntity::class], version = 3, exportSchema = false)
abstract class RoundFitDatabase : RoomDatabase() {
    abstract fun workoutHistoryDao(): WorkoutHistoryDao
    abstract fun weightEntryDao(): WeightEntryDao
    abstract fun achievementDao(): AchievementDao
}
