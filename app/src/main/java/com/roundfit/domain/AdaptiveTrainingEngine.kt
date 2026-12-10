package com.roundfit.domain

import com.roundfit.data.WorkoutRecordEntity

enum class TrainingStage {
    READAPTATION,
    CONDITIONING,
    INTENSIFICATION,
    CONTINUOUS_EVOLUTION,
}

data class HistorySummary(
    val completedSessions: Int = 0,
    val interruptedSessions: Int = 0,
    val averageEffort: Double = 0.0,
    val painSessions: Int = 0,
    val fatigueSessions: Int = 0,
    val unwellSessions: Int = 0,
    val extraRestSessions: Int = 0,
    val recentExerciseIds: Set<String> = emptySet(),
) {
    val stage: TrainingStage
        get() = when {
            completedSessions >= 16 -> TrainingStage.CONTINUOUS_EVOLUTION
            completedSessions >= 8 -> TrainingStage.INTENSIFICATION
            completedSessions >= 3 -> TrainingStage.CONDITIONING
            else -> TrainingStage.READAPTATION
        }

    val hasSafetySignal: Boolean get() = painSessions > 0 || unwellSessions > 0
    val progressionAllowed: Boolean
        get() = completedSessions >= 3 && interruptedSessions == 0 && !hasSafetySignal && fatigueSessions == 0 && averageEffort <= 7.0
}

object AdaptiveTrainingEngine {
    fun summarize(records: List<WorkoutRecordEntity>): HistorySummary {
        val recent = records.take(20)
        val efforts = recent.map { it.perceivedEffort }
        return HistorySummary(
            completedSessions = recent.count { it.completed },
            interruptedSessions = recent.count { !it.completed },
            averageEffort = efforts.average().takeUnless { it.isNaN() } ?: 0.0,
            painSessions = recent.count { it.painReported },
            fatigueSessions = recent.count { it.excessiveFatigue },
            unwellSessions = recent.count { it.feltUnwell },
            extraRestSessions = recent.count { it.extraRestUsed },
            recentExerciseIds = recent.flatMap { it.exerciseIds.split(',') }.filter { it.isNotBlank() }.toSet(),
        )
    }

    fun profileForNextSession(profile: ReadinessProfile, records: List<WorkoutRecordEntity>): ReadinessProfile {
        val summary = summarize(records)
        return when {
            summary.unwellSessions > 0 -> profile.copy(
                readiness = 1,
                perceivedEffort = minOf(profile.perceivedEffort, 4),
                sessionMinutes = 5,
                goal = TrainingGoal.ACTIVE_RECOVERY,
            )
            summary.painSessions > 0 || summary.fatigueSessions > 0 || summary.extraRestSessions >= 2 -> profile.copy(
                readiness = maxOf(1, profile.readiness - 1),
                perceivedEffort = minOf(profile.perceivedEffort, 6),
                goal = TrainingGoal.ACTIVE_RECOVERY,
            )
            summary.progressionAllowed -> profile.copy(readiness = minOf(5, profile.readiness + 1))
            else -> profile
        }
    }

    fun safetyMessage(summary: HistorySummary): String? = when {
        summary.unwellSessions > 0 -> "Há registro de mal-estar recente. Não aumente a intensidade; interrompa se os sintomas voltarem e procure orientação profissional."
        summary.painSessions > 0 -> "Há registro de dor recente. Use recuperação/mobilidade e não progrida até entender a causa."
        summary.fatigueSessions > 0 -> "Há registro de cansaço excessivo. Reduza a exigência e amplie a recuperação."
        else -> null
    }
}
