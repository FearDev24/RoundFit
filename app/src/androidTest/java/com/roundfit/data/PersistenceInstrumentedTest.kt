package com.roundfit.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PersistenceInstrumentedTest {
    private lateinit var database: RoundFitDatabase

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, RoundFitDatabase::class.java).build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun storesSessionAndFeedbackWithoutLeakingToFilesystem() = runBlocking {
        val id = database.workoutHistoryDao().insert(
            WorkoutRecordEntity(
                startedAtEpochMs = 1L,
                durationSeconds = 600,
                sessionMinutes = 10,
                goal = "MOBILITY",
                perceivedEffort = 5,
                completed = false,
                exerciseIds = "mobility-1,mobility-2",
                interruptedPhase = "PAUSED",
            ),
        )
        database.workoutHistoryDao().updateFeedback(
            id = id,
            painReported = false,
            extraRestUsed = true,
            excessiveFatigue = true,
            feltUnwell = false,
            notes = "feedback local",
        )

        val record = database.workoutHistoryDao().recent().single()
        assertEquals(id, record.id)
        assertTrue(!record.completed)
        assertTrue(record.extraRestUsed)
        assertTrue(record.excessiveFatigue)
        assertEquals("mobility-1,mobility-2", record.exerciseIds)
        assertEquals("PAUSED", record.interruptedPhase)

        val context = ApplicationProvider.getApplicationContext<Context>()
        assertTrue(File(context.filesDir, "round_fit_history.db").exists().not())
    }

    @Test
    fun storesWeightsAndAchievementsLocally() = runBlocking {
        val weightId = database.weightEntryDao().insert(WeightEntryEntity(recordedAtEpochDay = 20_000L, weightKg = 72.5f, note = "teste"))
        assertTrue(weightId > 0)
        database.achievementDao().insertAll(listOf(AchievementEntity("first-session", 1L), AchievementEntity("ten-sessions", 2L)))
        assertEquals(1, database.weightEntryDao().all().size)
        assertEquals(2, database.achievementDao().all().size)
    }
}
