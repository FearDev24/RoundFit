package com.roundfit.animation

import com.roundfit.data.Exercise
import kotlin.math.PI
import kotlin.math.sin

enum class MotionKind {
    JACK,
    MARCH,
    HEEL,
    SKATER,
    LATERAL,
    BEAR,
    CLIMBER,
    BURPEE_STEP,
    BURPEE,
    SQUAT,
    SQUAT_REACH,
    SPLIT_SQUAT,
    LUNGE_BACK,
    LUNGE_SIDE,
    LUNGE_CROSS,
    HINGE,
    BRIDGE,
    BRIDGE_SINGLE,
    CALF_RAISE,
    WALL_SIT,
    PUSH_UP,
    PUSH_UP_INCLINE,
    PUSH_UP_KNEES,
    PUSH_UP_DIAMOND,
    PUSH_UP_WIDE,
    PIKE,
    PLANK_TAP,
    PLANK,
    SIDE_PLANK,
    DEAD_BUG,
    BIRD_DOG,
    HOLLOW,
    CRUNCH,
    BICYCLE,
    TWIST,
    LEG_RAISE,
    SCISSOR,
    SUPERMAN,
    Y_RAISE,
    DIP,
    INCHWORM,
    DOWN_DOG,
    COBRA,
    PLANK_DOG,
    PLANK_WALK,
    CRAB,
    SIT_STAND,
    GOOD_MORNING,
    ISOMETRIC_LUNGE,
    FROGGER,
    TOE_TAP,
    SCAPULAR_PUSH_UP,
    BEAR_TAP,
    SQUAT_LUNGE,
}

enum class AnimationView { FRONT, SIDE }

data class AnimationDefinition(
    val exerciseId: String,
    val title: String,
    val kind: MotionKind,
    val view: AnimationView,
    val instructions: String,
    val commonErrors: List<String>,
    val easierAlternative: String,
    val cycleSeconds: Float = 2.2f,
)

data class JointPoint(val x: Float, val y: Float)

data class HumanPose(
    val head: JointPoint,
    val neck: JointPoint,
    val shoulderLeft: JointPoint,
    val elbowLeft: JointPoint,
    val handLeft: JointPoint,
    val shoulderRight: JointPoint,
    val elbowRight: JointPoint,
    val handRight: JointPoint,
    val hipLeft: JointPoint,
    val kneeLeft: JointPoint,
    val footLeft: JointPoint,
    val hipRight: JointPoint,
    val kneeRight: JointPoint,
    val footRight: JointPoint,
)

object ExerciseAnimationCatalog {
    private val kinds = mapOf(
        "polichinelo" to MotionKind.JACK,
        "polichinelo-sem-salto" to MotionKind.JACK,
        "joelho-alto" to MotionKind.MARCH,
        "marcha-joelho" to MotionKind.MARCH,
        "calcanhar-gluteo" to MotionKind.HEEL,
        "patinador" to MotionKind.SKATER,
        "deslocamento-lateral" to MotionKind.LATERAL,
        "caminhada-urso" to MotionKind.BEAR,
        "escalador" to MotionKind.CLIMBER,
        "escalador-lento" to MotionKind.CLIMBER,
        "prancha-polichinelo" to MotionKind.JACK,
        "burpee-passo" to MotionKind.BURPEE_STEP,
        "burpee" to MotionKind.BURPEE,
        "agachamento" to MotionKind.SQUAT,
        "agachamento-pausa" to MotionKind.SQUAT,
        "agachamento-alcance" to MotionKind.SQUAT_REACH,
        "agachamento-unilateral" to MotionKind.SPLIT_SQUAT,
        "afundo-reverso" to MotionKind.LUNGE_BACK,
        "afundo-alternado" to MotionKind.LUNGE_BACK,
        "afundo-lateral" to MotionKind.LUNGE_SIDE,
        "afundo-curtsey" to MotionKind.LUNGE_CROSS,
        "hinge-unilateral" to MotionKind.HINGE,
        "ponte-gluteo" to MotionKind.BRIDGE,
        "ponte-unilateral" to MotionKind.BRIDGE_SINGLE,
        "elevacao-quadril" to MotionKind.BRIDGE,
        "panturrilha" to MotionKind.CALF_RAISE,
        "cadeira-parede" to MotionKind.WALL_SIT,
        "flexao" to MotionKind.PUSH_UP,
        "flexao-inclinada" to MotionKind.PUSH_UP_INCLINE,
        "flexao-joelhos" to MotionKind.PUSH_UP_KNEES,
        "flexao-diamante" to MotionKind.PUSH_UP_DIAMOND,
        "flexao-aberta" to MotionKind.PUSH_UP_WIDE,
        "flexao-pike" to MotionKind.PIKE,
        "toque-ombro" to MotionKind.PLANK_TAP,
        "prancha-antebraco" to MotionKind.PLANK,
        "prancha-lateral-direita" to MotionKind.SIDE_PLANK,
        "prancha-lateral-esquerda" to MotionKind.SIDE_PLANK,
        "dead-bug" to MotionKind.DEAD_BUG,
        "bird-dog" to MotionKind.BIRD_DOG,
        "hollow" to MotionKind.HOLLOW,
        "abdominal-reverso" to MotionKind.CRUNCH,
        "abdominal-curto" to MotionKind.CRUNCH,
        "bicicleta" to MotionKind.BICYCLE,
        "torcao-sentado" to MotionKind.TWIST,
        "elevacao-pernas" to MotionKind.LEG_RAISE,
        "tesoura" to MotionKind.SCISSOR,
        "superman" to MotionKind.SUPERMAN,
        "elevacao-y" to MotionKind.Y_RAISE,
        "mergulho-cadeira" to MotionKind.DIP,
        "inchworm" to MotionKind.INCHWORM,
        "cao-olhando-baixo" to MotionKind.DOWN_DOG,
        "cobra" to MotionKind.COBRA,
        "prancha-cao" to MotionKind.PLANK_DOG,
        "caminhada-prancha" to MotionKind.PLANK_WALK,
        "alcance-caranguejo" to MotionKind.CRAB,
        "sentar-levantar" to MotionKind.SIT_STAND,
        "bom-dia" to MotionKind.GOOD_MORNING,
        "afundo-isometrico" to MotionKind.ISOMETRIC_LUNGE,
        "frogger" to MotionKind.FROGGER,
        "seal-jack" to MotionKind.JACK,
        "toque-ponta" to MotionKind.TOE_TAP,
        "flexao-escapular" to MotionKind.SCAPULAR_PUSH_UP,
        "bear-tap" to MotionKind.BEAR_TAP,
        "agachamento-estocada" to MotionKind.SQUAT_LUNGE,
    )

    private val sideViewKinds = setOf(
        MotionKind.HINGE, MotionKind.BRIDGE, MotionKind.BRIDGE_SINGLE, MotionKind.PUSH_UP,
        MotionKind.PUSH_UP_INCLINE, MotionKind.PUSH_UP_KNEES, MotionKind.PIKE, MotionKind.PLANK,
        MotionKind.DEAD_BUG, MotionKind.HOLLOW, MotionKind.CRUNCH, MotionKind.LEG_RAISE,
        MotionKind.SCISSOR, MotionKind.SUPERMAN, MotionKind.Y_RAISE, MotionKind.DOWN_DOG,
        MotionKind.COBRA, MotionKind.PLANK_DOG, MotionKind.FROGGER,
    )

    fun forExercise(exercise: Exercise): AnimationDefinition {
        val kind = kinds[exercise.id] ?: when (exercise.category) {
            "Pernas" -> MotionKind.SQUAT
            "Core" -> MotionKind.PLANK
            "Mobilidade" -> MotionKind.DOWN_DOG
            else -> MotionKind.MARCH
        }
        val errors = when (kind) {
            MotionKind.SQUAT, MotionKind.SQUAT_REACH, MotionKind.SPLIT_SQUAT, MotionKind.SIT_STAND -> listOf("Joelhos colapsando para dentro", "Peso caindo nas pontas dos pés")
            MotionKind.PUSH_UP, MotionKind.PUSH_UP_INCLINE, MotionKind.PUSH_UP_KNEES, MotionKind.PUSH_UP_DIAMOND, MotionKind.PUSH_UP_WIDE, MotionKind.PIKE -> listOf("Quadril cedendo", "Ombros subindo em direção às orelhas")
            MotionKind.PLANK, MotionKind.PLANK_TAP, MotionKind.SIDE_PLANK -> listOf("Prender a respiração", "Rodar o quadril para compensar")
            MotionKind.LUNGE_BACK, MotionKind.LUNGE_SIDE, MotionKind.LUNGE_CROSS, MotionKind.ISOMETRIC_LUNGE -> listOf("Passo estreito demais", "Perder o alinhamento do joelho da frente")
            MotionKind.HINGE, MotionKind.GOOD_MORNING -> listOf("Arredondar a lombar", "Descer além do controle")
            else -> listOf("Acelerar sem controle", "Perder a respiração contínua")
        }
        val easier = when (kind) {
            MotionKind.PUSH_UP, MotionKind.PUSH_UP_DIAMOND, MotionKind.PUSH_UP_WIDE -> "Flexão inclinada"
            MotionKind.LUNGE_BACK, MotionKind.LUNGE_SIDE, MotionKind.LUNGE_CROSS -> "Sentar e levantar"
            MotionKind.PLANK, MotionKind.PLANK_TAP, MotionKind.SIDE_PLANK -> "Prancha com joelhos apoiados"
            MotionKind.BURPEE, MotionKind.BURPEE_STEP, MotionKind.FROGGER -> "Burpee com passo atrás"
            MotionKind.SQUAT, MotionKind.SQUAT_REACH -> "Sentar e levantar"
            else -> "Reduza a amplitude e o ritmo"
        }
        return AnimationDefinition(
            exerciseId = exercise.id,
            title = exercise.name,
            kind = kind,
            view = if (kind in sideViewKinds) AnimationView.SIDE else AnimationView.FRONT,
            instructions = exercise.instructions,
            commonErrors = errors,
            easierAlternative = easier,
            cycleSeconds = when (kind) {
                MotionKind.ISOMETRIC_LUNGE, MotionKind.WALL_SIT, MotionKind.PLANK, MotionKind.SIDE_PLANK -> 3.0f
                else -> 2.2f
            },
        )
    }

    fun forCatalog(catalog: List<Exercise>): Map<String, AnimationDefinition> = catalog.associate { it.id to forExercise(it) }
}

object PoseSampler {
    fun sample(definition: AnimationDefinition, progress: Float): HumanPose {
        val t = progress.coerceIn(0f, 1f)
        val pose = when (definition.kind) {
            MotionKind.JACK -> jack(t)
            MotionKind.MARCH -> march(t)
            MotionKind.HEEL -> heel(t)
            MotionKind.SKATER -> skater(t)
            MotionKind.LATERAL -> lateral(t)
            MotionKind.BEAR, MotionKind.BEAR_TAP -> bear(t)
            MotionKind.CLIMBER -> climber(t)
            MotionKind.BURPEE_STEP, MotionKind.BURPEE -> burpee(t)
            MotionKind.SQUAT, MotionKind.SQUAT_REACH -> squat(t, definition.kind == MotionKind.SQUAT_REACH)
            MotionKind.SPLIT_SQUAT -> splitSquat(t)
            MotionKind.LUNGE_BACK, MotionKind.LUNGE_SIDE, MotionKind.LUNGE_CROSS, MotionKind.ISOMETRIC_LUNGE -> lunge(t)
            MotionKind.HINGE, MotionKind.GOOD_MORNING -> hinge(t)
            MotionKind.BRIDGE, MotionKind.BRIDGE_SINGLE -> bridge(t)
            MotionKind.CALF_RAISE -> calf(t)
            MotionKind.WALL_SIT -> squat(.5f, false)
            MotionKind.PUSH_UP, MotionKind.PUSH_UP_INCLINE, MotionKind.PUSH_UP_KNEES, MotionKind.PUSH_UP_DIAMOND, MotionKind.PUSH_UP_WIDE -> pushUp(t)
            MotionKind.PIKE -> pike(t)
            MotionKind.PLANK_TAP, MotionKind.PLANK, MotionKind.SCAPULAR_PUSH_UP -> plank(t)
            MotionKind.SIDE_PLANK -> sidePlank(t)
            MotionKind.DEAD_BUG -> deadBug(t)
            MotionKind.BIRD_DOG -> birdDog(t)
            MotionKind.HOLLOW -> hollow(t)
            MotionKind.CRUNCH -> crunch(t)
            MotionKind.BICYCLE -> bicycle(t)
            MotionKind.TWIST -> twist(t)
            MotionKind.LEG_RAISE, MotionKind.SCISSOR -> legRaise(t)
            MotionKind.SUPERMAN, MotionKind.Y_RAISE -> superman(t)
            MotionKind.DIP -> dip(t)
            MotionKind.INCHWORM -> inchworm(t)
            MotionKind.DOWN_DOG -> downDog(t)
            MotionKind.COBRA -> cobra(t)
            MotionKind.PLANK_DOG -> plankDog(t)
            MotionKind.PLANK_WALK -> plankWalk(t)
            MotionKind.CRAB -> crab(t)
            MotionKind.SIT_STAND -> sitStand(t)
            MotionKind.FROGGER -> frogger(t)
            MotionKind.TOE_TAP -> toeTap(t)
            MotionKind.SQUAT_LUNGE -> squatLunge(t)
        }
        return if (definition.view == AnimationView.SIDE) pose.copy(
            shoulderLeft = pose.shoulderLeft.copy(x = pose.shoulderLeft.x * .55f),
            elbowLeft = pose.elbowLeft.copy(x = pose.elbowLeft.x * .55f),
            handLeft = pose.handLeft.copy(x = pose.handLeft.x * .55f),
            shoulderRight = pose.shoulderRight.copy(x = pose.shoulderRight.x * .55f),
            elbowRight = pose.elbowRight.copy(x = pose.elbowRight.x * .55f),
            handRight = pose.handRight.copy(x = pose.handRight.x * .55f),
        ) else pose
    }

    private fun upright(t: Float = 0f): HumanPose {
        val sway = sin(t * 2f * PI.toFloat()) * .025f
        return HumanPose(
            head = p(0f + sway, .10f), neck = p(sway, .22f),
            shoulderLeft = p(-.12f + sway, .28f), elbowLeft = p(-.18f + sway, .40f), handLeft = p(-.24f + sway, .50f),
            shoulderRight = p(.12f + sway, .28f), elbowRight = p(.18f + sway, .40f), handRight = p(.24f + sway, .50f),
            hipLeft = p(-.08f + sway, .53f), kneeLeft = p(-.11f + sway, .72f), footLeft = p(-.12f + sway, .92f),
            hipRight = p(.08f + sway, .53f), kneeRight = p(.11f + sway, .72f), footRight = p(.12f + sway, .92f),
        )
    }

    private fun jack(t: Float): HumanPose { val u = upright(t); val open = sin(t * 2f * PI.toFloat()).coerceAtLeast(0f); return u.copy(handLeft = p(-.28f - .10f * open, .18f - .15f * open), elbowLeft = p(-.20f - .09f * open, .28f - .08f * open), handRight = p(.28f + .10f * open, .18f - .15f * open), elbowRight = p(.20f + .09f * open, .28f - .08f * open), footLeft = p(-.18f - .08f * open, .92f), footRight = p(.18f + .08f * open, .92f)) }
    private fun march(t: Float): HumanPose { val u = upright(t); val lift = sin(t * 2f * PI.toFloat()); return if (lift >= 0) u.copy(kneeLeft = p(-.13f, .56f), footLeft = p(-.15f, .49f)) else u.copy(kneeRight = p(.13f, .56f), footRight = p(.15f, .49f)) }
    private fun heel(t: Float): HumanPose { val u = upright(t); val lift = sin(t * 2f * PI.toFloat()); return if (lift >= 0) u.copy(kneeLeft = p(-.12f, .66f), footLeft = p(-.08f, .54f)) else u.copy(kneeRight = p(.12f, .66f), footRight = p(.08f, .54f)) }
    private fun skater(t: Float): HumanPose { val u = upright(t); val side = sin(t * 2f * PI.toFloat()); return u.copy(shoulderLeft = p(-.12f + side * .08f, .30f), shoulderRight = p(.12f + side * .08f, .30f), hipLeft = p(-.10f + side * .12f, .55f), hipRight = p(.10f + side * .12f, .55f), kneeLeft = p(-.14f + side * .18f, .73f), kneeRight = p(.14f + side * .18f, .73f), footLeft = p(-.25f + side * .24f, .91f), footRight = p(.25f + side * .24f, .91f)) }
    private fun lateral(t: Float): HumanPose = upright(t).let { u -> val side = sin(t * 2f * PI.toFloat()) * .16f; u.copy(head = p(side, .10f), neck = p(side, .22f), shoulderLeft = p(-.12f + side, .28f), shoulderRight = p(.12f + side, .28f), hipLeft = p(-.08f + side, .53f), hipRight = p(.08f + side, .53f), kneeLeft = p(-.11f + side, .72f), kneeRight = p(.11f + side, .72f), footLeft = p(-.15f + side, .92f), footRight = p(.15f + side, .92f)) }
    private fun bear(t: Float): HumanPose { val side = sin(t * 2f * PI.toFloat()) * .04f; return HumanPose(p(side - .28f, .43f), p(side - .20f, .48f), p(side - .14f, .50f), p(side - .28f, .56f), p(side - .36f, .62f), p(side - .14f, .50f), p(side - .02f, .56f), p(side + .04f, .62f), p(side + .14f, .55f), p(side + .20f, .67f), p(side + .28f, .72f), p(side + .24f, .55f), p(side + .32f, .67f), p(side + .40f, .72f)) }
    private fun climber(t: Float): HumanPose { val u = plank(t); val side = sin(t * 2f * PI.toFloat()); return if (side >= 0) u.copy(kneeLeft = p(-.02f, .46f), footLeft = p(.08f, .49f)) else u.copy(kneeRight = p(.02f, .46f), footRight = p(.08f, .49f)) }
    private fun burpee(t: Float): HumanPose = when { t < .25f -> squat(t * 4f, false); t < .55f -> pushUp((t - .25f) / .30f); else -> upright((t - .55f) / .45f) }
    private fun squat(t: Float, reach: Boolean): HumanPose { val u = upright(t); val d = sin(t * PI.toFloat()).coerceAtLeast(0f); return u.copy(head = p(0f, .10f + .08f * d), neck = p(0f, .22f + .10f * d), hipLeft = p(-.10f, .53f + .16f * d), hipRight = p(.10f, .53f + .16f * d), kneeLeft = p(-.16f, .72f + .10f * d), kneeRight = p(.16f, .72f + .10f * d), handLeft = if (reach) p(-.16f, .17f - .18f * d) else p(-.24f, .50f), handRight = if (reach) p(.16f, .17f - .18f * d) else p(.24f, .50f)) }
    private fun splitSquat(t: Float): HumanPose = squat(t, false).copy(footLeft = p(-.25f, .92f), footRight = p(.16f, .92f))
    private fun lunge(t: Float): HumanPose = squat(t, false).copy(hipLeft = p(-.13f, .55f), hipRight = p(.05f, .55f), kneeLeft = p(-.20f, .74f), kneeRight = p(.20f, .67f), footLeft = p(-.23f, .92f), footRight = p(.27f, .86f))
    private fun hinge(t: Float): HumanPose = HumanPose(p(-.12f, .36f), p(-.05f, .42f), p(-.12f, .45f), p(-.22f, .54f), p(-.30f, .64f), p(.00f, .45f), p(.08f, .54f), p(.16f, .64f), p(.10f, .56f), p(.08f, .74f), p(.06f, .92f), p(.26f, .56f), p(.32f, .74f), p(.36f, .92f)).let { base -> val d = sin(t * PI.toFloat()).coerceAtLeast(0f); base.copy(head = p(-.12f + d * .10f, .36f + d * .10f), neck = p(-.05f + d * .08f, .42f + d * .08f)) }
    private fun bridge(t: Float): HumanPose = floor(t).copy(hipLeft = p(.10f, .44f + sin(t * PI.toFloat()).coerceAtLeast(0f) * -.14f), hipRight = p(.22f, .44f + sin(t * PI.toFloat()).coerceAtLeast(0f) * -.14f))
    private fun calf(t: Float): HumanPose = upright(t).let { u -> val rise = sin(t * PI.toFloat()).coerceAtLeast(0f) * .04f; u.copy(footLeft = p(-.12f, .92f - rise), footRight = p(.12f, .92f - rise)) }
    private fun pushUp(t: Float): HumanPose = plank(t).let { p -> val bend = sin(t * PI.toFloat()).coerceAtLeast(0f) * .06f; p.copy(head = p.head.copy(y = p.head.y + bend), neck = p.neck.copy(y = p.neck.y + bend), elbowLeft = p.elbowLeft.copy(y = p.elbowLeft.y + bend), elbowRight = p.elbowRight.copy(y = p.elbowRight.y + bend)) }
    private fun pike(t: Float): HumanPose = downDog(t)
    private fun plank(t: Float): HumanPose = HumanPose(p(-.34f, .42f), p(-.24f, .48f), p(-.20f, .48f), p(-.28f, .60f), p(-.36f, .70f), p(-.20f, .48f), p(-.28f, .60f), p(-.36f, .70f), p(.12f, .52f), p(.30f, .60f), p(.48f, .58f), p(.22f, .52f), p(.38f, .60f), p(.56f, .58f))
    private fun sidePlank(t: Float): HumanPose = plank(t).copy(shoulderRight = p(-.18f, .42f), elbowRight = p(-.30f, .56f), handRight = p(-.34f, .68f), hipRight = p(.20f, .42f), kneeRight = p(.40f, .52f), footRight = p(.54f, .52f))
    private fun deadBug(t: Float): HumanPose = floor(t).let { f -> val side = sin(t * 2f * PI.toFloat()); f.copy(handLeft = p(-.12f + side * .16f, .20f), footRight = p(.48f - side * .16f, .56f)) }
    private fun birdDog(t: Float): HumanPose = bear(t).copy(handLeft = p(-.48f, .34f), footRight = p(.52f, .48f))
    private fun hollow(t: Float): HumanPose = floor(t).copy(head = p(-.25f, .36f), neck = p(-.18f, .42f), shoulderLeft = p(-.10f, .45f), shoulderRight = p(-.10f, .45f), hipLeft = p(.18f, .50f), hipRight = p(.18f, .50f), kneeLeft = p(.34f, .42f), kneeRight = p(.34f, .42f), footLeft = p(.52f, .36f), footRight = p(.52f, .36f))
    private fun crunch(t: Float): HumanPose = floor(t).copy(head = p(-.28f, .38f - sin(t * PI.toFloat()).coerceAtLeast(0f) * .08f), neck = p(-.20f, .44f - sin(t * PI.toFloat()).coerceAtLeast(0f) * .06f))
    private fun bicycle(t: Float): HumanPose = crunch(t).let { f -> val side = sin(t * 2f * PI.toFloat()); f.copy(kneeLeft = p(.04f + side * .14f, .38f), kneeRight = p(.34f - side * .14f, .60f), handLeft = p(-.06f, .40f), handRight = p(-.32f, .40f)) }
    private fun twist(t: Float): HumanPose = upright(t).copy(handLeft = p(-.20f + sin(t * 2f * PI.toFloat()) * .14f, .48f), handRight = p(.20f + sin(t * 2f * PI.toFloat()) * .14f, .48f))
    private fun legRaise(t: Float): HumanPose = floor(t).copy(footLeft = p(.48f, .35f + sin(t * PI.toFloat()).coerceAtLeast(0f) * .25f), footRight = p(.48f, .35f + sin(t * PI.toFloat()).coerceAtLeast(0f) * .25f))
    private fun superman(t: Float): HumanPose = floor(t).copy(handLeft = p(-.42f, .28f - sin(t * PI.toFloat()).coerceAtLeast(0f) * .08f), handRight = p(-.42f, .34f - sin(t * PI.toFloat()).coerceAtLeast(0f) * .08f), footLeft = p(.54f, .34f - sin(t * PI.toFloat()).coerceAtLeast(0f) * .08f), footRight = p(.54f, .40f - sin(t * PI.toFloat()).coerceAtLeast(0f) * .08f))
    private fun dip(t: Float): HumanPose = upright(t).copy(shoulderLeft = p(-.12f, .34f + sin(t * PI.toFloat()).coerceAtLeast(0f) * .06f), shoulderRight = p(.12f, .34f + sin(t * PI.toFloat()).coerceAtLeast(0f) * .06f))
    private fun inchworm(t: Float): HumanPose = if (t < .5f) hinge(t * 2f) else plank((t - .5f) * 2f)
    private fun downDog(t: Float): HumanPose = HumanPose(p(-.32f, .38f), p(-.22f, .43f), p(-.18f, .46f), p(-.30f, .56f), p(-.40f, .64f), p(-.18f, .46f), p(-.30f, .56f), p(-.40f, .64f), p(.14f, .32f), p(.30f, .54f), p(.46f, .80f), p(.24f, .32f), p(.40f, .54f), p(.56f, .80f))
    private fun cobra(t: Float): HumanPose = floor(t).copy(head = p(-.30f, .28f), neck = p(-.22f, .36f), shoulderLeft = p(-.16f, .42f), shoulderRight = p(-.16f, .42f), elbowLeft = p(-.14f, .55f), elbowRight = p(-.14f, .55f))
    private fun plankDog(t: Float): HumanPose = if (t < .5f) plank(t * 2f) else downDog((t - .5f) * 2f)
    private fun plankWalk(t: Float): HumanPose = plank(t).copy(handLeft = p(-.38f + sin(t * 2f * PI.toFloat()) * .08f, .70f), handRight = p(-.36f - sin(t * 2f * PI.toFloat()) * .08f, .70f))
    private fun crab(t: Float): HumanPose = HumanPose(p(-.32f, .46f), p(-.24f, .52f), p(-.16f, .54f), p(-.28f, .65f), p(-.38f, .72f), p(-.16f, .54f), p(-.06f, .64f), p(.04f, .72f), p(.12f, .54f), p(.30f, .60f), p(.42f, .70f), p(.24f, .54f), p(.38f, .60f), p(.52f, .70f))
    private fun sitStand(t: Float): HumanPose = squat(t, false)
    private fun frogger(t: Float): HumanPose = if (t < .5f) plank(t * 2f) else squat((t - .5f) * 2f, false)
    private fun toeTap(t: Float): HumanPose = upright(t).copy(footLeft = p(-.12f + sin(t * 2f * PI.toFloat()) * .20f, .92f), footRight = p(.12f - sin(t * 2f * PI.toFloat()) * .20f, .92f))
    private fun squatLunge(t: Float): HumanPose = if (t < .5f) squat(t * 2f, false) else lunge((t - .5f) * 2f)

    private fun floor(t: Float): HumanPose = HumanPose(p(-.38f, .55f), p(-.28f, .58f), p(-.20f, .60f), p(-.12f, .68f), p(-.04f, .74f), p(-.20f, .60f), p(-.12f, .68f), p(-.04f, .74f), p(.10f, .54f), p(.22f, .48f), p(.42f, .48f), p(.18f, .54f), p(.30f, .48f), p(.50f, .48f))
    private fun p(x: Float, y: Float) = JointPoint(x, y)
}
