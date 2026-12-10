package com.roundfit.domain

import com.roundfit.data.Exercise
import com.roundfit.data.Impact

enum class Phase {
    READY,
    WORK,
    REST,
    COMPLETE,
}

enum class Limitation {
    KNEE,
    WRIST,
    BACK,
    IMPACT,
}

data class ReadinessProfile(
    val readiness: Int = 3,
    val perceivedEffort: Int = 5,
    val recoveryHours: Int = 12,
    val limitations: Set<Limitation> = emptySet(),
) {
    init {
        require(readiness in 1..5)
        require(perceivedEffort in 1..10)
        require(recoveryHours >= 0)
    }
}

data class WorkoutPlan(
    val exercises: List<Exercise>,
    val rounds: Int,
    val workSeconds: Int,
    val restSeconds: Int,
    val title: String,
    val rationale: String,
)

data class WorkoutState(
    val phase: Phase,
    val currentExerciseIndex: Int,
    val round: Int,
    val remainingSeconds: Int,
    val totalElapsedSeconds: Int,
    val isRunning: Boolean,
) {
    val displayRound: String get() = "$round"
}

object AdaptivePlanner {
    fun build(catalog: List<Exercise>, profile: ReadinessProfile): WorkoutPlan {
        val filtered = catalog.filter { exercise ->
            val kneeSafe = Limitation.KNEE !in profile.limitations || exercise.impact != Impact.HIGH
            val impactSafe = Limitation.IMPACT !in profile.limitations || exercise.impact == Impact.LOW
            val wristSafe = Limitation.WRIST !in profile.limitations ||
                exercise.muscles.none { it.contains("ombro", ignoreCase = true) || it.contains("tríceps", ignoreCase = true) }
            val backSafe = Limitation.BACK !in profile.limitations ||
                !exercise.id.contains("torcao") && !exercise.id.contains("superman") && !exercise.id.contains("elevacao-pernas")
            kneeSafe && impactSafe && wristSafe && backSafe
        }

        val work = when (profile.readiness) {
            1 -> 20
            2 -> 25
            3 -> 30
            4 -> 35
            else -> 40
        }.let { base ->
            when {
                profile.perceivedEffort >= 8 -> (base - 10).coerceAtLeast(15)
                profile.recoveryHours < 6 -> (base - 5).coerceAtLeast(15)
                else -> base
            }
        }
        val rest = when {
            profile.perceivedEffort >= 8 || profile.recoveryHours < 6 -> 30
            profile.readiness <= 2 -> 25
            else -> 20
        }
        val rounds = when {
            profile.readiness <= 1 || profile.recoveryHours < 4 -> 2
            profile.readiness <= 3 -> 3
            else -> 4
        }
        val selected = filtered
            .sortedWith(compareBy<Exercise> { it.difficulty }.thenBy { it.category })
            .distinctBy { it.id }
            .take(8)
            .ifEmpty { catalog.take(8) }

        val reason = buildString {
            append("$rounds rounds de ${work}s com ${rest}s de recuperação. ")
            append("Ajuste baseado em prontidão ${profile.readiness}/5, esforço ${profile.perceivedEffort}/10 e ${profile.recoveryHours}h de recuperação.")
            if (profile.limitations.isNotEmpty()) append(" Movimentos de maior risco foram filtrados pelas limitações informadas.")
        }
        return WorkoutPlan(selected, rounds, work, rest, "Sessão Round Fit", reason)
    }
}

class WorkoutEngine(private val plan: WorkoutPlan) {
    private var state = WorkoutState(Phase.READY, 0, 1, plan.workSeconds, 0, false)
    private var pendingExerciseIndex = 0
    private var pendingRound = 1

    fun snapshot(): WorkoutState = state

    fun start(): WorkoutState {
        if (state.phase == Phase.COMPLETE) reset()
        state = state.copy(phase = Phase.WORK, remainingSeconds = plan.workSeconds, isRunning = true)
        return state
    }

    fun pause(): WorkoutState {
        state = state.copy(isRunning = false)
        return state
    }

    fun resume(): WorkoutState {
        if (state.phase != Phase.COMPLETE) state = state.copy(isRunning = true)
        return state
    }

    fun reset(): WorkoutState {
        state = WorkoutState(Phase.READY, 0, 1, plan.workSeconds, 0, false)
        pendingExerciseIndex = 0
        pendingRound = 1
        return state
    }

    fun skip(): WorkoutState {
        when (state.phase) {
            Phase.READY -> start()
            Phase.WORK -> finishWork()
            Phase.REST -> finishRest()
            Phase.COMPLETE -> reset()
        }
        return state
    }

    fun tick(seconds: Int = 1): WorkoutState {
        require(seconds >= 0)
        repeat(seconds) {
            if (!state.isRunning || state.phase == Phase.COMPLETE) return@repeat
            if (state.remainingSeconds > 1) {
                state = state.copy(
                    remainingSeconds = state.remainingSeconds - 1,
                    totalElapsedSeconds = state.totalElapsedSeconds + 1,
                )
            } else {
                state = state.copy(totalElapsedSeconds = state.totalElapsedSeconds + 1)
                when (state.phase) {
                    Phase.WORK -> finishWork()
                    Phase.REST -> finishRest()
                    else -> Unit
                }
            }
        }
        return state
    }

    private fun finishWork() {
        val lastExercise = state.currentExerciseIndex == plan.exercises.lastIndex
        val lastRound = state.round == plan.rounds
        if (lastExercise && lastRound) {
            state = state.copy(phase = Phase.COMPLETE, remainingSeconds = 0, isRunning = false)
            return
        }
        pendingExerciseIndex = if (lastExercise) 0 else state.currentExerciseIndex + 1
        pendingRound = if (lastExercise) state.round + 1 else state.round
        state = state.copy(phase = Phase.REST, remainingSeconds = plan.restSeconds)
        if (plan.restSeconds == 0) finishRest()
    }

    private fun finishRest() {
        state = state.copy(
            phase = Phase.WORK,
            currentExerciseIndex = pendingExerciseIndex,
            round = pendingRound,
            remainingSeconds = plan.workSeconds,
        )
    }
}

