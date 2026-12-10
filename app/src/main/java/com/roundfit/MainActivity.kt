package com.roundfit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roundfit.audio.AdaptiveAudioManager
import com.roundfit.data.Exercise
import com.roundfit.data.ExerciseCatalog
import com.roundfit.domain.AdaptivePlanner
import com.roundfit.domain.Limitation
import com.roundfit.domain.Phase
import com.roundfit.domain.ReadinessProfile
import com.roundfit.domain.WorkoutEngine
import com.roundfit.domain.WorkoutPlan
import com.roundfit.domain.WorkoutState
import com.roundfit.ui.RoundFitTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { RoundFitTheme { RoundFitApp() } }
    }
}

@Composable
private fun RoundFitApp() {
    val context = LocalContext.current
    var profile by remember { mutableStateOf(ReadinessProfile()) }
    val plan = remember(profile) { AdaptivePlanner.build(ExerciseCatalog.all, profile) }
    val engine = remember(plan) { WorkoutEngine(plan) }
    var state by remember(engine) { mutableStateOf(engine.snapshot()) }
    val audio = remember { AdaptiveAudioManager(context) }
    var showCatalog by remember { mutableStateOf(false) }

    DisposableEffect(audio) { onDispose { audio.release() } }
    LaunchedEffect(engine) {
        while (true) {
            delay(1_000)
            state = engine.tick()
        }
    }
    LaunchedEffect(state.phase, state.remainingSeconds) {
        if (state.remainingSeconds in 1..3 && state.isRunning) audio.cue(state.remainingSeconds == 1)
        if (state.phase == Phase.COMPLETE) audio.cue(high = true)
    }
    LaunchedEffect(profile.readiness) {
        audio.setEnergy(profile.readiness / 5f)
    }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item { Header() }
            item {
                ProfileCard(profile) { updated ->
                    profile = updated
                    state = WorkoutEngine(AdaptivePlanner.build(ExerciseCatalog.all, updated)).snapshot()
                }
            }
            item { PlanCard(plan) }
            item {
                TimerCard(
                    plan = plan,
                    state = state,
                    onPrimary = {
                        state = if (state.isRunning) engine.pause() else engine.resume().let { current ->
                            if (current.phase == Phase.READY) engine.start() else current
                        }
                        if (state.isRunning) audio.start(profile.readiness / 5f)
                    },
                    onReset = { state = engine.reset() },
                    onSkip = { state = engine.skip() },
                )
            }
            item {
                OutlinedButton(onClick = { showCatalog = !showCatalog }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (showCatalog) "Ocultar catálogo" else "Explorar catálogo · ${ExerciseCatalog.all.size} exercícios")
                }
            }
            if (showCatalog) {
                items(ExerciseCatalog.all) { exercise -> ExerciseRow(exercise) }
            }
            item {
                Text(
                    "Conteúdo informativo, não é orientação médica. Pare se houver dor aguda e ajuste o treino ao seu momento.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                    modifier = Modifier.padding(bottom = 20.dp),
                )
            }
        }
    }
}

@Composable
private fun Header() {
    Column(modifier = Modifier.padding(top = 24.dp)) {
        Text("ROUND FIT", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        Text("Treine no seu ritmo.", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Um plano curto, adaptável e completamente offline.", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f))
    }
}

@Composable
private fun ProfileCard(profile: ReadinessProfile, onChange: (ReadinessProfile) -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Como você chega hoje?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("Prontidão ${profile.readiness}/5", color = MaterialTheme.colorScheme.primary)
            Slider(value = profile.readiness.toFloat(), onValueChange = { onChange(profile.copy(readiness = it.toInt().coerceIn(1, 5))) }, valueRange = 1f..5f, steps = 3)
            Text("Esforço percebido anterior: ${profile.perceivedEffort}/10", color = MaterialTheme.colorScheme.secondary)
            Slider(value = profile.perceivedEffort.toFloat(), onValueChange = { onChange(profile.copy(perceivedEffort = it.toInt().coerceIn(1, 10))) }, valueRange = 1f..10f, steps = 8)
            Text("Recuperação desde o último treino: ${profile.recoveryHours}h", color = MaterialTheme.colorScheme.tertiary)
            Slider(value = profile.recoveryHours.toFloat(), onValueChange = { onChange(profile.copy(recoveryHours = it.toInt().coerceIn(0, 24))) }, valueRange = 0f..24f, steps = 23)
            Text("Limitações ou cuidado extra", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Limitation.entries.forEach { limitation ->
                    val selected = limitation in profile.limitations
                    FilterChip(
                        selected = selected,
                        onClick = { onChange(profile.copy(limitations = if (selected) profile.limitations - limitation else profile.limitations + limitation)) },
                        label = { Text(limitation.label(), fontSize = 11.sp) },
                    )
                }
            }
        }
    }
}

@Composable
private fun PlanCard(plan: WorkoutPlan) {
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1C2A1B))) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(plan.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                AssistChip(onClick = {}, label = { Text("OFFLINE") })
            }
            Text("${plan.rounds} rounds  •  ${plan.workSeconds}s trabalho  •  ${plan.restSeconds}s descanso", color = MaterialTheme.colorScheme.primary)
            Text(plan.rationale, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f))
        }
    }
}

@Composable
private fun TimerCard(plan: WorkoutPlan, state: WorkoutState, onPrimary: () -> Unit, onReset: () -> Unit, onSkip: () -> Unit) {
    val exercise = plan.exercises[state.currentExerciseIndex]
    val phaseLabel = when (state.phase) {
        Phase.READY -> "PRONTO?"
        Phase.WORK -> "TRABALHO"
        Phase.REST -> "RECUPERAÇÃO"
        Phase.COMPLETE -> "CONCLUÍDO"
    }
    val progress = if (state.phase == Phase.REST) 1f - state.remainingSeconds / plan.restSeconds.coerceAtLeast(1).toFloat() else 1f - state.remainingSeconds / plan.workSeconds.coerceAtLeast(1).toFloat()
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(phaseLabel, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                Text("Round ${state.round}/${plan.rounds}", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f))
            }
            Text(exercise.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text(if (state.phase == Phase.REST) "Respire, hidrate e prepare o próximo movimento." else exercise.instructions, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f))
            Text(formatSeconds(state.remainingSeconds), fontSize = 64.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
            LinearProgressIndicator(progress = { progress.coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onReset) { Icon(Icons.Default.Refresh, contentDescription = "Reiniciar") }
                Button(onClick = onPrimary) {
                    Icon(if (state.isRunning) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(Modifier.size(6.dp))
                    Text(if (state.phase == Phase.READY) "Começar" else if (state.isRunning) "Pausar" else "Retomar")
                }
                IconButton(onClick = onSkip) { Icon(Icons.Default.SkipNext, contentDescription = "Pular") }
            }
        }
    }
}

@Composable
private fun ExerciseRow(exercise: Exercise) {
    Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(14.dp)) {
        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(exercise.name, fontWeight = FontWeight.Bold)
                Text(exercise.instructions, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
            }
            Text(exercise.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(start = 8.dp))
        }
    }
}

private fun formatSeconds(seconds: Int): String = "%02d:%02d".format(seconds / 60, seconds % 60)

private fun Limitation.label(): String = when (this) {
    Limitation.KNEE -> "Joelho"
    Limitation.WRIST -> "Punho"
    Limitation.BACK -> "Coluna"
    Limitation.IMPACT -> "Impacto"
}

