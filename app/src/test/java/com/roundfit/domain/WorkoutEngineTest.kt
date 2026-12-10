package com.roundfit.domain

import com.roundfit.data.Exercise
import com.roundfit.data.ExerciseCatalog
import com.roundfit.data.Impact
import com.roundfit.data.Limitation
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class WorkoutEngineTest {
    private val plan = WorkoutPlan(
        exercises = ExerciseCatalog.all.take(2),
        rounds = 2,
        workSeconds = 3,
        restSeconds = 2,
        durationBudget = DurationBudget(5, 0, 0, 0, 0),
        title = "Teste",
        rationale = "Plano determinístico",
    )

    @Test
    fun startsInPreparationAndMovesToWork() {
        val engine = WorkoutEngine(plan) { 0L }
        assertEquals(Phase.PREPARATION, engine.snapshot().phase)
        val state = engine.start()
        assertEquals(Phase.WORK, state.phase)
        assertTrue(state.isRunning)
    }

    @Test
    fun pauseFreezesTheClock() {
        val engine = WorkoutEngine(plan) { 0L }
        engine.start()
        engine.tick()
        val paused = engine.pause()
        val after = engine.tick(10)
        assertEquals(paused.remainingSeconds, after.remainingSeconds)
        assertFalse(after.isRunning)
        assertEquals(Phase.PAUSED, after.phase)
    }

    @Test
    fun advancesThroughRestAndNextExercise() {
        val engine = WorkoutEngine(plan) { 0L }
        engine.start()
        engine.tick(3)
        assertEquals(Phase.REST, engine.snapshot().phase)
        engine.tick(2)
        assertEquals(Phase.WORK, engine.snapshot().phase)
        assertEquals(1, engine.snapshot().currentExerciseIndex)
    }

    @Test
    fun exposesPreparationWarmupAndCountdownBeforeWork() {
        val staged = plan.copy(durationBudget = DurationBudget(5, preparationSeconds = 2, warmupSeconds = 2, countdownSeconds = 1, cooldownSeconds = 2))
        val engine = WorkoutEngine(staged) { 0L }
        assertEquals(Phase.PREPARATION, engine.start().phase)
        assertEquals(Phase.WARMUP, engine.tick(2).phase)
        assertEquals(Phase.COUNTDOWN, engine.tick(2).phase)
        assertEquals(Phase.WORK, engine.tick().phase)
    }

    @Test
    fun completesAfterAllExercisesAndRounds() {
        val engine = WorkoutEngine(plan) { 0L }
        engine.start()
        repeat(18) { engine.tick() }
        assertEquals(Phase.COMPLETE, engine.snapshot().phase)
        assertFalse(engine.snapshot().isRunning)
    }

    @Test
    fun everySupportedDurationFitsItsBudget() {
        WorkoutDurations.options.forEach { minutes ->
            val plan = AdaptivePlanner.build(ExerciseCatalog.all, ReadinessProfile(sessionMinutes = minutes))
            assertTrue(plan.canStart)
            assertTrue(plan.totalPlannedSeconds <= minutes * 60, "${minutes}min plan exceeded budget")
        }
    }

    @Test
    fun restrictionsNeverFallbackToIncompatibleExercise() {
        val lowImpactPlan = AdaptivePlanner.build(ExerciseCatalog.all, ReadinessProfile(limitations = setOf(Limitation.IMPACT)))
        assertTrue(lowImpactPlan.exercises.all { it.impact == Impact.LOW })

        val blocked = Exercise(
            id = "blocked",
            name = "Bloqueado",
            instructions = "Não deve ser escolhido",
            category = "Teste",
            difficulty = 1,
            impact = Impact.HIGH,
            muscles = listOf("teste"),
            restrictions = setOf(Limitation.KNEE),
        )
        val plan = AdaptivePlanner.build(listOf(blocked), ReadinessProfile(limitations = setOf(Limitation.KNEE)))
        assertFalse(plan.canStart)
        assertTrue(plan.exercises.isEmpty())
        assertTrue(plan.unavailableReason.orEmpty().contains("compatíveis"))
        assertEquals(Phase.ENDED, WorkoutEngine(plan) { 0L }.start().phase)
    }
}
