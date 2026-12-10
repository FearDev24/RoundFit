package com.roundfit.domain

import com.roundfit.data.WorkoutRecordEntity
import kotlin.test.Test
import kotlin.test.assertEquals

class AdaptiveTrainingEngineTest {
    private fun record(completed: Boolean = true, effort: Int = 6, pain: Boolean = false, unwell: Boolean = false) = WorkoutRecordEntity(
        startedAtEpochMs = 1L,
        durationSeconds = 600,
        sessionMinutes = 10,
        goal = TrainingGoal.BALANCE.name,
        perceivedEffort = effort,
        completed = completed,
        painReported = pain,
        feltUnwell = unwell,
    )

    @Test
    fun oneSuccessfulSessionDoesNotIncreaseIntensity() {
        val profile = ReadinessProfile(readiness = 3)
        assertEquals(3, AdaptiveTrainingEngine.profileForNextSession(profile, listOf(record())).readiness)
    }

    @Test
    fun threeUneventfulSessionsAllowOneConservativeStep() {
        val profile = ReadinessProfile(readiness = 3)
        assertEquals(4, AdaptiveTrainingEngine.profileForNextSession(profile, List(3) { record() }).readiness)
    }

    @Test
    fun negativeFeedbackStopsProgressionAndUsesRecovery() {
        val profile = ReadinessProfile(readiness = 5, sessionMinutes = 20)
        val next = AdaptiveTrainingEngine.profileForNextSession(profile, listOf(record(unwell = true)))
        assertEquals(1, next.readiness)
        assertEquals(5, next.sessionMinutes)
        assertEquals(TrainingGoal.ACTIVE_RECOVERY, next.goal)
    }
}
