package com.roundfit.domain

import com.roundfit.data.OnboardingProfile

data class WeeklySession(
    val dayOfWeek: Int,
    val goal: TrainingGoal,
    val minutes: Int,
    val label: String,
)

object WeeklyTrainingEngine {
    fun plan(profile: ReadinessProfile, onboarding: OnboardingProfile): List<WeeklySession> {
        val count = onboarding.weeklySessions.coerceIn(1, 7)
        val goals = when (profile.goal) {
            TrainingGoal.ACTIVE_RECOVERY -> listOf(TrainingGoal.ACTIVE_RECOVERY, TrainingGoal.MOBILITY, TrainingGoal.ACTIVE_RECOVERY)
            TrainingGoal.RECONDITIONING -> listOf(TrainingGoal.RECONDITIONING, TrainingGoal.MOBILITY, TrainingGoal.RECONDITIONING)
            else -> listOf(profile.goal, TrainingGoal.MOBILITY, TrainingGoal.CARDIO, TrainingGoal.STRENGTH)
        }
        return (0 until count).map { index ->
            val goal = goals[index % goals.size]
            WeeklySession(
                dayOfWeek = index + 1,
                goal = goal,
                minutes = profile.sessionMinutes,
                label = "Sessão ${index + 1}: ${goal.label()}",
            )
        }
    }

    private fun TrainingGoal.label(): String = when (this) {
        TrainingGoal.BALANCE -> "equilíbrio"
        TrainingGoal.RECONDITIONING -> "retorno"
        TrainingGoal.STRENGTH -> "força"
        TrainingGoal.CARDIO -> "cardio"
        TrainingGoal.MOBILITY -> "mobilidade"
        TrainingGoal.BOXING -> "boxe"
        TrainingGoal.ACTIVE_RECOVERY -> "recuperação"
    }
}
