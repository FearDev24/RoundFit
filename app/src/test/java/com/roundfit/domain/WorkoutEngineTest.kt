package com.roundfit.domain

import com.roundfit.data.ExerciseCatalog
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class WorkoutEngineTest {
    private val plan = AdaptivePlanner.build(ExerciseCatalog.all, ReadinessProfile(readiness = 1, perceivedEffort = 5, recoveryHours = 12)).copy(
        exercises = ExerciseCatalog.all.take(2),
        rounds = 2,
        workSeconds = 3,
        restSeconds = 2,
    )

    @Test
    fun startsInReadyAndMovesToWork() {
        val engine = WorkoutEngine(plan)
        assertEquals(Phase.READY, engine.snapshot().phase)
        val state = engine.start()
        assertEquals(Phase.WORK, state.phase)
        assertTrue(state.isRunning)
    }

    @Test
    fun pauseFreezesTheClock() {
        val engine = WorkoutEngine(plan)
        engine.start()
        engine.tick()
        val paused = engine.pause()
        val after = engine.tick(10)
        assertEquals(paused.remainingSeconds, after.remainingSeconds)
        assertFalse(after.isRunning)
    }

    @Test
    fun advancesThroughRestAndNextExercise() {
        val engine = WorkoutEngine(plan)
        engine.start()
        engine.tick(3)
        assertEquals(Phase.REST, engine.snapshot().phase)
        engine.tick(2)
        assertEquals(Phase.WORK, engine.snapshot().phase)
        assertEquals(1, engine.snapshot().currentExerciseIndex)
    }

    @Test
    fun completesAfterAllExercisesAndRounds() {
        val engine = WorkoutEngine(plan)
        engine.start()
        repeat(20) { engine.tick() }
        assertEquals(Phase.COMPLETE, engine.snapshot().phase)
        assertFalse(engine.snapshot().isRunning)
    }

    @Test
    fun limitationsRemoveHighImpactMovements() {
        val safe = AdaptivePlanner.build(ExerciseCatalog.all, ReadinessProfile(limitations = setOf(Limitation.IMPACT)))
        assertTrue(safe.exercises.all { it.impact.name == "LOW" })
    }
}

