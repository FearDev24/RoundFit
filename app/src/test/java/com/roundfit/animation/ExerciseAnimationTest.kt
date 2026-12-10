package com.roundfit.animation

import com.roundfit.data.ExerciseCatalog
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ExerciseAnimationTest {
    @Test
    fun everyCatalogExerciseHasAnExplicitAnimationDefinition() {
        val definitions = ExerciseAnimationCatalog.forCatalog(ExerciseCatalog.all)
        assertEquals(ExerciseCatalog.all.size, definitions.size)
        assertTrue(definitions.size >= 50)
        assertEquals(ExerciseCatalog.all.map { it.id }.toSet(), definitions.keys)
        assertTrue(definitions.values.all { it.instructions.isNotBlank() && it.commonErrors.isNotEmpty() && it.easierAlternative.isNotBlank() })
    }

    @Test
    fun catalogUsesMultipleViewsAndMovementFamilies() {
        val definitions = ExerciseAnimationCatalog.forCatalog(ExerciseCatalog.all).values
        assertTrue(definitions.any { it.view == AnimationView.FRONT })
        assertTrue(definitions.any { it.view == AnimationView.SIDE })
        assertTrue(definitions.map { it.kind }.toSet().size > 10)
    }

    @Test
    fun sampledPosesStayFiniteAndWithinCanvasCoordinates() {
        ExerciseAnimationCatalog.forCatalog(ExerciseCatalog.all).values.forEach { definition ->
            listOf(0f, .25f, .5f, .75f, 1f).forEach { progress ->
                val pose = PoseSampler.sample(definition, progress)
                val points = listOf(
                    pose.head, pose.neck, pose.shoulderLeft, pose.elbowLeft, pose.handLeft,
                    pose.shoulderRight, pose.elbowRight, pose.handRight, pose.hipLeft,
                    pose.kneeLeft, pose.footLeft, pose.hipRight, pose.kneeRight, pose.footRight,
                )
                assertTrue(points.all { it.x.isFinite() && it.y.isFinite() })
                assertTrue(points.all { it.x in -1f..1f && it.y in -0.2f..1.2f })
            }
        }
    }
}
