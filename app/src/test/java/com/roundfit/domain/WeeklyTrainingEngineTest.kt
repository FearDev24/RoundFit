package com.roundfit.domain

import com.roundfit.data.OnboardingProfile
import kotlin.test.Test
import kotlin.test.assertEquals

class WeeklyTrainingEngineTest {
    @Test
    fun createsRequestedNumberOfSessionsWithTheSelectedDuration() {
        val sessions = WeeklyTrainingEngine.plan(
            profile = ReadinessProfile(sessionMinutes = 10, goal = TrainingGoal.RECONDITIONING),
            onboarding = OnboardingProfile(weeklySessions = 4),
        )
        assertEquals(4, sessions.size)
        assertEquals(10, sessions.first().minutes)
        assertEquals(TrainingGoal.RECONDITIONING, sessions.first().goal)
    }
}
