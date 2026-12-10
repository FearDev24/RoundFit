package com.roundfit.domain

import android.os.SystemClock
import com.roundfit.data.Exercise
import com.roundfit.data.Impact
import com.roundfit.data.ImpactPreference
import com.roundfit.data.Limitation
import com.roundfit.data.OnboardingProfile
import kotlin.math.absoluteValue

enum class TrainingGoal {
    BALANCE,
    RECONDITIONING,
    STRENGTH,
    CARDIO,
    MOBILITY,
    BOXING,
    ACTIVE_RECOVERY,
}

enum class Phase {
    PREPARATION,
    WARMUP,
    COUNTDOWN,
    WORK,
    REST,
    PAUSED,
    COOLDOWN,
    COMPLETE,
    ENDED,
}

data class ReadinessProfile(
    val readiness: Int = 3,
    val perceivedEffort: Int = 5,
    val recoveryHours: Int = 12,
    val limitations: Set<Limitation> = emptySet(),
    val sessionMinutes: Int = 15,
    val goal: TrainingGoal = TrainingGoal.BALANCE,
) {
    init {
        require(readiness in 1..5)
        require(perceivedEffort in 1..10)
        require(recoveryHours >= 0)
        require(sessionMinutes in WorkoutDurations.options)
    }
}

data class DurationBudget(
    val sessionMinutes: Int,
    val preparationSeconds: Int,
    val warmupSeconds: Int,
    val countdownSeconds: Int,
    val cooldownSeconds: Int,
) {
    val totalSeconds: Int get() = sessionMinutes * 60
    val fixedSeconds: Int get() = preparationSeconds + warmupSeconds + countdownSeconds + cooldownSeconds
}

object WorkoutDurations {
    val options = listOf(5, 10, 15, 20)

    fun forMinutes(minutes: Int): DurationBudget = when (minutes) {
        5 -> DurationBudget(5, preparationSeconds = 10, warmupSeconds = 20, countdownSeconds = 3, cooldownSeconds = 15)
        10 -> DurationBudget(10, preparationSeconds = 15, warmupSeconds = 30, countdownSeconds = 5, cooldownSeconds = 20)
        15 -> DurationBudget(15, preparationSeconds = 20, warmupSeconds = 45, countdownSeconds = 5, cooldownSeconds = 30)
        20 -> DurationBudget(20, preparationSeconds = 30, warmupSeconds = 60, countdownSeconds = 5, cooldownSeconds = 45)
        else -> error("Duração não suportada: $minutes minutos")
    }
}

data class WorkoutPlan(
    val exercises: List<Exercise>,
    val rounds: Int,
    val workSeconds: Int,
    val restSeconds: Int,
    val durationBudget: DurationBudget,
    val title: String,
    val rationale: String,
    val unavailableReason: String? = null,
) {
    val canStart: Boolean get() = exercises.isNotEmpty() && unavailableReason == null
    val movementSlots: Int get() = exercises.size * rounds
    val restSlots: Int get() = (movementSlots - 1).coerceAtLeast(0)
    val totalPlannedSeconds: Int
        get() = durationBudget.fixedSeconds + movementSlots * workSeconds + restSlots * restSeconds
}

data class WorkoutState(
    val phase: Phase,
    val currentExerciseIndex: Int,
    val round: Int,
    val remainingSeconds: Int,
    val totalElapsedSeconds: Int,
    val isRunning: Boolean,
    val totalBudgetSeconds: Int,
    val endReason: String? = null,
)

object AdaptivePlanner {
    fun build(
        catalog: List<Exercise>,
        profile: ReadinessProfile,
        onboarding: OnboardingProfile? = null,
        recentExerciseIds: Set<String> = emptySet(),
    ): WorkoutPlan {
        val budget = WorkoutDurations.forMinutes(profile.sessionMinutes)
        val onboardingLimitations = onboarding?.limitations.orEmpty()
        if (onboarding?.triageStatus == com.roundfit.data.TriageStatus.STOP_AND_SEEK_CARE) {
            return unavailablePlan(budget, onboarding.triageMessage)
        }
        val compatible = catalog.filter { exercise ->
            exercise.restrictions.intersect(profile.limitations + onboardingLimitations).isEmpty() &&
                when (onboarding?.impactPreference) {
                    ImpactPreference.LOW_ONLY, ImpactPreference.NO_JUMPING -> exercise.impact == Impact.LOW
                    else -> true
                }
        }
        if (compatible.isEmpty()) {
            return unavailablePlan(
                budget,
                "Não há exercícios compatíveis com as limitações informadas. Não iniciaremos um treino inadequado; procure avaliação profissional para escolher alternativas seguras.",
            )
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

        val ordered = orderForGoal(compatible, profile, recentExerciseIds)
        val selectedCount = (minOf(8, ordered.size) downTo 1).firstOrNull { count ->
            val slots = count * rounds
            val total = budget.fixedSeconds + slots * work + (slots - 1).coerceAtLeast(0) * rest
            total <= budget.totalSeconds
        } ?: 0
        if (selectedCount == 0) {
            return unavailablePlan(
                budget,
                "A combinação atual de duração, descanso e preparação não comporta um exercício seguro. Aumente o tempo disponível ou reduza a exigência do perfil.",
            )
        }

        val selected = ordered.take(selectedCount)
        val reason = buildString {
            append("${budget.sessionMinutes} min planejados: ${rounds} rounds, ${work}s de trabalho e ${rest}s de recuperação. ")
            append("Prontidão ${profile.readiness}/5, esforço ${profile.perceivedEffort}/10, recuperação ${profile.recoveryHours}h.")
            if (profile.limitations.isNotEmpty() || onboarding?.limitations?.isNotEmpty() == true) append(" Movimentos com metadados conflitantes foram excluídos.")
            if (selectedCount < minOf(8, ordered.size)) append(" O número de exercícios foi reduzido para preservar preparação, descanso e desaceleração.")
        }
        return WorkoutPlan(selected, rounds, work, rest, budget, "Sessão Round Fit", reason)
    }

    private fun orderForGoal(catalog: List<Exercise>, profile: ReadinessProfile, recentExerciseIds: Set<String>): List<Exercise> {
        val preferred = when (profile.goal) {
            TrainingGoal.STRENGTH -> listOf("Força", "Pernas", "Core", "Mobilidade", "Cardio")
            TrainingGoal.CARDIO -> listOf("Cardio", "Pernas", "Core", "Força", "Mobilidade")
            TrainingGoal.MOBILITY, TrainingGoal.ACTIVE_RECOVERY -> listOf("Mobilidade", "Core", "Pernas", "Cardio", "Força")
            TrainingGoal.RECONDITIONING -> listOf("Pernas", "Core", "Mobilidade", "Cardio", "Força")
            TrainingGoal.BOXING -> listOf("Cardio", "Core", "Pernas", "Força", "Mobilidade")
            TrainingGoal.BALANCE -> listOf("Pernas", "Força", "Core", "Cardio", "Mobilidade")
        }
        val seed = profile.sessionMinutes * 31 + profile.readiness * 17 + profile.recoveryHours
        val categories = preferred + catalog.map { it.category }.distinct().filterNot { it in preferred }
        return categories.flatMap { category ->
            catalog.filter { it.category == category }.sortedWith(
                compareBy<Exercise> { it.id in recentExerciseIds }
                    .thenBy { (it.id.hashCode() xor seed).absoluteValue },
            )
        }.distinctBy { it.id }
    }

    private fun unavailablePlan(budget: DurationBudget, reason: String) = WorkoutPlan(
        exercises = emptyList(),
        rounds = 0,
        workSeconds = 0,
        restSeconds = 0,
        durationBudget = budget,
        title = "Treino não disponível",
        rationale = reason,
        unavailableReason = reason,
    )
}

class WorkoutEngine(private val plan: WorkoutPlan, private val monotonicClockMs: () -> Long = { SystemClock.elapsedRealtime() }) {
    private var pausedFrom = Phase.PREPARATION
    private var pendingExerciseIndex = 0
    private var pendingRound = 1
    private var lastMonotonicMs: Long? = null
    private var state = initialState()

    fun snapshot(): WorkoutState = state

    fun start(): WorkoutState {
        if (!plan.canStart) {
            state = state.copy(phase = Phase.ENDED, remainingSeconds = 0, isRunning = false, endReason = plan.unavailableReason)
            return state
        }
        if (state.phase == Phase.COMPLETE || state.phase == Phase.ENDED) reset()
        state = state.copy(isRunning = true, endReason = null)
        lastMonotonicMs = monotonicClockMs()
        normalizeZeroLengthPhase()
        return state
    }

    fun pause(): WorkoutState {
        if (!state.isRunning || state.phase == Phase.COMPLETE || state.phase == Phase.ENDED) return state
        pausedFrom = state.phase
        state = state.copy(phase = Phase.PAUSED, isRunning = false)
        lastMonotonicMs = null
        return state
    }

    fun resume(): WorkoutState {
        if (state.phase == Phase.PAUSED) {
            state = state.copy(phase = pausedFrom, isRunning = true)
            lastMonotonicMs = monotonicClockMs()
        }
        return state
    }

    fun reset(): WorkoutState {
        state = initialState()
        pausedFrom = Phase.PREPARATION
        pendingExerciseIndex = 0
        pendingRound = 1
        lastMonotonicMs = null
        return state
    }

    fun endEarly(reason: String = "Treino encerrado pelo usuário."): WorkoutState {
        state = state.copy(phase = Phase.ENDED, remainingSeconds = 0, isRunning = false, endReason = reason)
        lastMonotonicMs = null
        return state
    }

    fun skip(): WorkoutState {
        if (state.phase == Phase.PAUSED) resume()
        if (!state.isRunning) return if (state.phase == Phase.PREPARATION) start() else state
        when (state.phase) {
            Phase.PREPARATION, Phase.WARMUP, Phase.COUNTDOWN -> transitionAfter(state.phase)
            Phase.WORK -> finishWork()
            Phase.REST -> finishRest()
            Phase.COOLDOWN -> finishCooldown()
            else -> Unit
        }
        normalizeZeroLengthPhase()
        return state
    }

    /** Deterministic clock used by tests and offline simulations. */
    fun tick(seconds: Int = 1): WorkoutState {
        require(seconds >= 0)
        repeat(seconds) {
            if (!state.isRunning || state.phase == Phase.COMPLETE || state.phase == Phase.ENDED) return@repeat
            if (state.remainingSeconds > 1) {
                state = state.copy(remainingSeconds = state.remainingSeconds - 1, totalElapsedSeconds = state.totalElapsedSeconds + 1)
            } else {
                state = state.copy(remainingSeconds = 0, totalElapsedSeconds = state.totalElapsedSeconds + 1)
                transitionAfter(state.phase)
                normalizeZeroLengthPhase()
            }
        }
        return state
    }

    /** Monotonic clock bridge for Android lifecycle/background gaps. */
    fun advanceMonotonic(nowMs: Long = monotonicClockMs()): WorkoutState {
        if (!state.isRunning) {
            lastMonotonicMs = null
            return state
        }
        val previous = lastMonotonicMs ?: nowMs.also { lastMonotonicMs = it }
        val elapsedSeconds = ((nowMs - previous).coerceAtLeast(0L) / 1_000L).toInt()
        if (elapsedSeconds > 0) {
            tick(elapsedSeconds)
            lastMonotonicMs = previous + elapsedSeconds * 1_000L
        }
        return state
    }

    private fun initialState() = WorkoutState(
        phase = Phase.PREPARATION,
        currentExerciseIndex = 0,
        round = 1,
        remainingSeconds = if (plan.canStart) plan.durationBudget.preparationSeconds else 0,
        totalElapsedSeconds = 0,
        isRunning = false,
        totalBudgetSeconds = plan.durationBudget.totalSeconds,
    )

    private fun transitionAfter(phase: Phase) {
        when (phase) {
            Phase.PREPARATION -> enter(Phase.WARMUP, plan.durationBudget.warmupSeconds)
            Phase.WARMUP -> enter(Phase.COUNTDOWN, plan.durationBudget.countdownSeconds)
            Phase.COUNTDOWN -> enter(Phase.WORK, plan.workSeconds)
            Phase.WORK -> finishWork()
            Phase.REST -> finishRest()
            Phase.COOLDOWN -> finishCooldown()
            else -> Unit
        }
    }

    private fun finishWork() {
        val lastExercise = state.currentExerciseIndex == plan.exercises.lastIndex
        val lastRound = state.round == plan.rounds
        if (lastExercise && lastRound) {
            enter(Phase.COOLDOWN, plan.durationBudget.cooldownSeconds)
            return
        }
        pendingExerciseIndex = if (lastExercise) 0 else state.currentExerciseIndex + 1
        pendingRound = if (lastExercise) state.round + 1 else state.round
        enter(Phase.REST, plan.restSeconds)
    }

    private fun finishRest() {
        state = state.copy(currentExerciseIndex = pendingExerciseIndex, round = pendingRound)
        enter(Phase.WORK, plan.workSeconds)
    }

    private fun finishCooldown() {
        state = state.copy(phase = Phase.COMPLETE, remainingSeconds = 0, isRunning = false)
        lastMonotonicMs = null
    }

    private fun enter(phase: Phase, seconds: Int) {
        state = state.copy(phase = phase, remainingSeconds = seconds)
    }

    private fun normalizeZeroLengthPhase() {
        var guard = 0
        while (state.isRunning && state.remainingSeconds <= 0 && guard++ < 8) {
            val previous = state.phase
            if (previous == Phase.COMPLETE || previous == Phase.ENDED) return
            transitionAfter(previous)
        }
    }
}

