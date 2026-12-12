package com.roundfit.domain

import com.roundfit.data.WorkoutRecordEntity
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AchievementEngineTest {
    private fun record(day: Int, completed: Boolean = true) = WorkoutRecordEntity(
        startedAtEpochMs = java.time.LocalDate.of(2026, 1, 5).plusDays(day.toLong()).atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli(),
        durationSeconds = 600,
        sessionMinutes = 10,
        goal = TrainingGoal.BALANCE.name,
        perceivedEffort = 5,
        completed = completed,
    )

    @Test
    fun unlocksHabitMilestonesFromRealRecords() {
        val unlocked = AchievementEngine.unlocked(listOf(record(0), record(2), record(4)))
        assertTrue("first-session" in unlocked)
        assertTrue("first-week" in unlocked)
        assertTrue("steady-progress" in unlocked)
    }

    @Test
    fun doesNotUnlockLargeMilestonesOrPlanRespectPrematurely() {
        val unlocked = AchievementEngine.unlocked(listOf(record(0), record(2), record(4), record(5, completed = false)))
        assertFalse("ten-sessions" in unlocked)
        assertFalse("thirty-sessions" in unlocked)
        assertFalse("plan-respect" in unlocked)
    }
}
