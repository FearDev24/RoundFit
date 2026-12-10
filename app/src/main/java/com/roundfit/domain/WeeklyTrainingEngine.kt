package com.roundfit.domain

import com.roundfit.data.OnboardingProfile
import java.time.LocalDate

data class WeeklySession(
    val dayOfWeek: Int,
    val goal: TrainingGoal,
    val minutes: Int,
    val label: String,
    val isRestDay: Boolean = false,
)

data class WeeklyPlan(
    val weekNumber: Int,
    val sessions: List<WeeklySession>,
    val stage: TrainingStage,
    val todaySession: WeeklySession?,
)

object WeeklyTrainingEngine {
    fun plan(
        profile: ReadinessProfile,
        onboarding: OnboardingProfile,
        history: HistorySummary = HistorySummary(),
        todayDayOfWeek: Int = LocalDate.now().dayOfWeek.value,
    ): WeeklyPlan {
        val selectedDays = onboarding.selectedDays.sorted().distinct().take(onboarding.weeklySessions.coerceIn(1, 7))
        val weekNumber = if (onboarding.startDateEpochDay > 0) {
            ((LocalDate.now().toEpochDay() - onboarding.startDateEpochDay).coerceAtLeast(0) / 7 + 1).toInt().coerceIn(1, 12)
        } else {
            1
        }
        val stage = history.stageForWeek(weekNumber)
        val goals = goalsFor(profile.goal, selectedDays.size, stage)
        val sessions = selectedDays.mapIndexed { index, day ->
            val candidate = goals[index % goals.size]
            val previous = if (index > 0) goals[(index - 1) % goals.size] else null
            val goal = if (day - selectedDays.getOrNull(index - 1).orElse(day - 2) == 1 && previous?.isHighIntensity() == true) {
                TrainingGoal.MOBILITY
            } else {
                candidate
            }
            WeeklySession(day, goal, onboarding.availableMinutes, "Sessão ${index + 1}: ${goal.label()}")
        }
        return WeeklyPlan(weekNumber, sessions, stage, sessions.firstOrNull { it.dayOfWeek == todayDayOfWeek })
    }

    private fun goalsFor(primary: TrainingGoal, count: Int, stage: TrainingStage): List<TrainingGoal> {
        if (stage == TrainingStage.READAPTATION) return List(count.coerceAtLeast(1)) { if (it % 2 == 0) TrainingGoal.MOBILITY else TrainingGoal.ACTIVE_RECOVERY }
        val base = when (count) {
            1 -> listOf(TrainingGoal.MOBILITY)
            2 -> listOf(TrainingGoal.STRENGTH, TrainingGoal.MOBILITY)
            3 -> listOf(TrainingGoal.STRENGTH, TrainingGoal.CARDIO, TrainingGoal.MOBILITY)
            4 -> listOf(TrainingGoal.STRENGTH, TrainingGoal.CARDIO, TrainingGoal.MOBILITY, TrainingGoal.ACTIVE_RECOVERY)
            else -> listOf(TrainingGoal.STRENGTH, TrainingGoal.MOBILITY, TrainingGoal.CARDIO, TrainingGoal.ACTIVE_RECOVERY)
        }
        return base.mapIndexed { index, fallback -> if (index == 0 && primary != TrainingGoal.BALANCE) primary else fallback }
    }

    private fun HistorySummary.stageForWeek(weekNumber: Int): TrainingStage = when {
        hasSafetySignal -> TrainingStage.READAPTATION
        weekNumber <= 4 -> TrainingStage.READAPTATION
        weekNumber <= 8 -> TrainingStage.CONDITIONING
        weekNumber <= 12 -> TrainingStage.INTENSIFICATION
        else -> stage
    }

    private fun TrainingGoal.isHighIntensity(): Boolean = this == TrainingGoal.STRENGTH || this == TrainingGoal.CARDIO || this == TrainingGoal.BOXING

    private fun TrainingGoal.label(): String = when (this) {
        TrainingGoal.BALANCE -> "equilíbrio"
        TrainingGoal.RECONDITIONING -> "retorno"
        TrainingGoal.STRENGTH -> "força"
        TrainingGoal.CARDIO -> "cardio"
        TrainingGoal.MOBILITY -> "mobilidade"
        TrainingGoal.BOXING -> "boxe"
        TrainingGoal.ACTIVE_RECOVERY -> "recuperação"
    }

    private fun Int?.orElse(fallback: Int): Int = this ?: fallback
}
