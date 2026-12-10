package com.roundfit.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.withFrameNanos
import com.roundfit.animation.AnimationDefinition
import com.roundfit.animation.AnimationView
import com.roundfit.animation.ExerciseAnimationCatalog
import com.roundfit.animation.HumanPose
import com.roundfit.animation.JointPoint
import com.roundfit.animation.PoseSampler

@Composable
fun ExerciseAnimationCard(
    definition: AnimationDefinition,
    isRunning: Boolean,
    isPreview: Boolean,
    speed: Float,
    onSpeedChange: (Float) -> Unit,
) {
    var phase by remember(definition.exerciseId) { mutableFloatStateOf(0f) }
    LaunchedEffect(definition.exerciseId, isRunning, isPreview, speed) {
        if (!isRunning && !isPreview) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { now ->
                if (lastNanos != 0L) {
                    val deltaSeconds = (now - lastNanos) / 1_000_000_000f
                    phase = (phase + deltaSeconds / definition.cycleSeconds * speed).mod(1f)
                }
                lastNanos = now
            }
        }
    }
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(if (isRunning) "Movimento em execução" else "Demonstração do movimento", style = MaterialTheme.typography.titleMedium)
                Text(if (definition.view == AnimationView.SIDE) "vista lateral" else "vista frontal", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
            Text(definition.title, style = MaterialTheme.typography.headlineSmall)
            AnimatedHumanCanvas(definition, phase)
            Text(definition.instructions, style = MaterialTheme.typography.bodySmall)
            Text("Erros comuns: ${definition.commonErrors.joinToString(" · ")}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
            Text("Alternativa mais fácil: ${definition.easierAlternative}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
            Text("Velocidade: ${"%.1f".format(speed)}×", style = MaterialTheme.typography.labelSmall)
            Slider(value = speed, onValueChange = onSpeedChange, valueRange = .5f..1.5f, enabled = !isRunning)
        }
    }
}

@Composable
private fun AnimatedHumanCanvas(definition: AnimationDefinition, phase: Float) {
    Canvas(modifier = Modifier.fillMaxWidth().height(220.dp)) {
        val pose = PoseSampler.sample(definition, phase)
        val scale = minOf(size.width * .72f, size.height * .82f)
        val origin = Offset(size.width / 2f, size.height * .08f)
        fun map(point: JointPoint): Offset = Offset(origin.x + point.x * scale, origin.y + point.y * scale)
        drawStick(pose, ::map)
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawStick(pose: HumanPose, map: (JointPoint) -> Offset) {
    val ink = Color(0xFFB6F36A)
    val joint = Color(0xFFFFB86B)
    fun line(from: JointPoint, to: JointPoint) = drawLine(ink, map(from), map(to), strokeWidth = 8f, cap = StrokeCap.Round)
    line(pose.neck, pose.shoulderLeft); line(pose.shoulderLeft, pose.elbowLeft); line(pose.elbowLeft, pose.handLeft)
    line(pose.neck, pose.shoulderRight); line(pose.shoulderRight, pose.elbowRight); line(pose.elbowRight, pose.handRight)
    line(pose.neck, pose.hipLeft); line(pose.neck, pose.hipRight); line(pose.hipLeft, pose.hipRight)
    line(pose.hipLeft, pose.kneeLeft); line(pose.kneeLeft, pose.footLeft)
    line(pose.hipRight, pose.kneeRight); line(pose.kneeRight, pose.footRight)
    listOf(pose.neck, pose.shoulderLeft, pose.elbowLeft, pose.handLeft, pose.shoulderRight, pose.elbowRight, pose.handRight, pose.hipLeft, pose.kneeLeft, pose.footLeft, pose.hipRight, pose.kneeRight, pose.footRight).forEach { drawCircle(joint, 6f, map(it)) }
    drawCircle(joint, 18f, map(pose.head))
}

fun animationDefinitionFor(exerciseId: String, catalog: List<com.roundfit.data.Exercise>): AnimationDefinition? =
    catalog.firstOrNull { it.id == exerciseId }?.let(ExerciseAnimationCatalog::forExercise)
