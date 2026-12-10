package com.roundfit.domain

import com.roundfit.data.OnboardingProfile
import kotlin.test.Test
import kotlin.test.assertEquals

class WeeklyTrainingEngineTest {
    @Test
    fun createsRequestedNumberOfSessionsWithTheSelectedDuration() {
        val plan = WeeklyTrainingEngine.plan(
            profile = ReadinessProfile(sessionMinutes = 10, goal = TrainingGoal.RECONDITIONING),
            onboarding = OnboardingProfile(weeklySessions = 4, availableMinutes = 10, selectedDays = setOf(1, 2, 4, 6)),
        )
        assertEquals(4, plan.sessions.size)
        assertEquals(10, plan.sessions.first().minutes)
        assertEquals(TrainingGoal.MOBILITY, plan.sessions.first().goal)
    }

    @Test
    fun usesSelectedDaysAndExposesTheScheduledSessionForToday() {
        val onboarding = OnboardingProfile(weeklySessions = 3, selectedDays = setOf(2, 4, 6))
        val plan = WeeklyTrainingEngine.plan(ReadinessProfile(), onboarding, todayDayOfWeek = 4)
        assertEquals(listOf(2, 4, 6), plan.sessions.map { it.dayOfWeek })
        assertEquals(4, plan.todaySession?.dayOfWeek)
    }
}
