package com.roundfit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.runtime.rememberCoroutineScope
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
import com.roundfit.data.Limitation
import com.roundfit.data.OnboardingProfile
import com.roundfit.data.ProfileStore
import com.roundfit.data.WorkoutRecordEntity
import com.roundfit.data.WorkoutHistoryStore
import com.roundfit.domain.AdaptivePlanner
import com.roundfit.domain.Phase
import com.roundfit.domain.ReadinessProfile
import com.roundfit.domain.TrainingGoal
import com.roundfit.domain.WorkoutDurations
import com.roundfit.domain.WorkoutEngine
import com.roundfit.domain.WorkoutPlan
import com.roundfit.domain.WorkoutState
import com.roundfit.domain.WeeklyTrainingEngine
import com.roundfit.ui.RoundFitTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { RoundFitTheme { RoundFitApp() } }
    }
}

@Composable
private fun RoundFitApp() {
    val context = LocalContext.current
    val profileStore = remember { ProfileStore(context.applicationContext) }
    val historyStore = remember { WorkoutHistoryStore.get(context) }
    val scope = rememberCoroutineScope()
    var profile by remember { mutableStateOf(ReadinessProfile()) }
    var onboarding by remember { mutableStateOf(OnboardingProfile()) }
    var painReported by remember { mutableStateOf(false) }
    var extraRestUsed by remember { mutableStateOf(false) }
    var feedbackNotes by remember { mutableStateOf("") }
    var latestRecordId by remember { mutableStateOf<Long?>(null) }
    val plan = remember(profile) { AdaptivePlanner.build(ExerciseCatalog.all, profile) }
    val engine = remember(plan) { WorkoutEngine(plan) }
    var state by remember(engine) { mutableStateOf(engine.snapshot()) }
    val audio = remember { AdaptiveAudioManager(context) }
    var showCatalog by remember { mutableStateOf(false) }

    LaunchedEffect(profileStore) {
        profileStore.profileFlow.collect { loaded -> profile = loaded }
    }
    LaunchedEffect(profileStore) {
        profileStore.onboardingFlow.collect { loaded -> onboarding = loaded }
    }
    DisposableEffect(audio) { onDispose { audio.release() } }
    LaunchedEffect(engine) {
        while (true) {
            delay(1_000)
            state = engine.advanceMonotonic()
        }
    }
    LaunchedEffect(state.phase, state.remainingSeconds) {
        if (state.remainingSeconds in 1..3 && state.isRunning) audio.cue(state.remainingSeconds == 1)
        if (state.phase == Phase.COMPLETE) audio.cue(high = true)
    }
    LaunchedEffect(profile.readiness) { audio.setEnergy(profile.readiness / 5f) }
    LaunchedEffect(state.phase) {
        if (state.phase == Phase.COMPLETE) {
            audio.stop()
            latestRecordId = historyStore.records.insert(
                WorkoutRecordEntity(
                    startedAtEpochMs = System.currentTimeMillis(),
                    durationSeconds = state.totalElapsedSeconds,
                    sessionMinutes = profile.sessionMinutes,
                    goal = profile.goal.name,
                    perceivedEffort = profile.perceivedEffort,
                    completed = true,
                    painReported = painReported,
                    extraRestUsed = extraRestUsed,
                    notes = feedbackNotes,
                ),
            )
        }
    }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item { Header() }
            item {
                OnboardingCard(onboarding) { updated ->
                    onboarding = updated
                    scope.launch { profileStore.saveOnboarding(updated) }
                }
            }
            item {
                ProfileCard(profile, editable = !state.isRunning && state.phase != Phase.PAUSED) { updated ->
                    profile = updated
                    scope.launch { profileStore.save(updated) }
                }
            }
            item { WeeklyCard(WeeklyTrainingEngine.plan(profile, onboarding)) }
            item { PlanCard(plan) }
            item {
                TimerCard(
                    plan = plan,
                    state = state,
                    onPrimary = {
                        when {
                            state.phase == Phase.COMPLETE || state.phase == Phase.ENDED -> {
                                audio.stop()
                                state = engine.reset()
                            }
                            state.isRunning -> {
                                state = engine.pause()
                                audio.pause()
                            }
                            state.phase == Phase.PAUSED -> {
                                state = engine.resume()
                                if (state.isRunning) audio.start(profile.readiness / 5f)
                            }
                            else -> {
                                state = engine.start()
                                if (state.isRunning) audio.start(profile.readiness / 5f)
                            }
                        }
                    },
                    onReset = { audio.stop(); state = engine.reset() },
                    onSkip = { state = engine.skip() },
                )
            }
            item {
                FeedbackCard(
                    painReported = painReported,
                    extraRestUsed = extraRestUsed,
                    notes = feedbackNotes,
                    onPainChanged = { painReported = it },
                    onRestChanged = { extraRestUsed = it },
                    onNotesChanged = { feedbackNotes = it },
                    onSave = {
                        latestRecordId?.let { id ->
                            scope.launch { historyStore.records.updateFeedback(id, painReported, extraRestUsed, feedbackNotes) }
                        }
                    },
                    canSave = latestRecordId != null,
                )
            }
            item {
                OutlinedButton(onClick = { showCatalog = !showCatalog }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (showCatalog) "Ocultar catálogo" else "Explorar catálogo · ${ExerciseCatalog.all.size} exercícios")
                }
            }
            if (showCatalog) items(ExerciseCatalog.all) { exercise -> ExerciseRow(exercise) }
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
private fun OnboardingCard(profile: OnboardingProfile, onChange: (OnboardingProfile) -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Seu ponto de partida", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("Esses dados ficam somente no aparelho e podem ser ajustados depois.", style = MaterialTheme.typography.bodySmall)
            OutlinedTextField(
                value = profile.displayName,
                onValueChange = { onChange(profile.copy(displayName = it, completed = true)) },
                label = { Text("Como podemos chamar você?") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Text("Frequência semanal", style = MaterialTheme.typography.labelLarge)
            ChipRows((1..7).map { it to "$it ${if (it == 1) "dia" else "dias"}" }, profile.weeklySessions) {
                onChange(profile.copy(weeklySessions = it, completed = true))
            }
            Text("Equipamento principal: ${profile.equipment}", style = MaterialTheme.typography.bodySmall)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Peso corporal", "Faixa elástica", "Academia").forEach { equipment ->
                    FilterChip(selected = profile.equipment == equipment, onClick = { onChange(profile.copy(equipment = equipment, completed = true)) }, label = { Text(equipment, fontSize = 11.sp) })
                }
            }
        }
    }
}

@Composable
private fun WeeklyCard(sessions: List<com.roundfit.domain.WeeklySession>) {
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF202A3A))) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Semana adaptável", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            sessions.forEach { session ->
                Text("${session.dayOfWeek}º dia  •  ${session.label}  •  ${session.minutes} min", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun FeedbackCard(
    painReported: Boolean,
    extraRestUsed: Boolean,
    notes: String,
    onPainChanged: (Boolean) -> Unit,
    onRestChanged: (Boolean) -> Unit,
    onNotesChanged: (String) -> Unit,
    onSave: () -> Unit,
    canSave: Boolean,
) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Feedback da sessão", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = painReported, onCheckedChange = onPainChanged)
                Text("Senti dor ou desconforto")
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = extraRestUsed, onCheckedChange = onRestChanged)
                Text("Precisei de descanso extra")
            }
            OutlinedTextField(
                value = notes,
                onValueChange = onNotesChanged,
                label = { Text("Observações opcionais") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth(),
            )
            Button(onClick = onSave, enabled = canSave, modifier = Modifier.fillMaxWidth()) { Text("Salvar feedback") }
        }
    }
}

@Composable
private fun ProfileCard(profile: ReadinessProfile, editable: Boolean, onChange: (ReadinessProfile) -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Como você chega hoje?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (!editable) Text("Finalize ou pause o treino para alterar o perfil da próxima sessão.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
            Text("Prontidão ${profile.readiness}/5", color = MaterialTheme.colorScheme.primary)
            Slider(value = profile.readiness.toFloat(), onValueChange = { onChange(profile.copy(readiness = it.toInt().coerceIn(1, 5))) }, valueRange = 1f..5f, steps = 3, enabled = editable)
            Text("Esforço percebido anterior: ${profile.perceivedEffort}/10", color = MaterialTheme.colorScheme.secondary)
            Slider(value = profile.perceivedEffort.toFloat(), onValueChange = { onChange(profile.copy(perceivedEffort = it.toInt().coerceIn(1, 10))) }, valueRange = 1f..10f, steps = 8, enabled = editable)
            Text("Recuperação desde o último treino: ${profile.recoveryHours}h", color = MaterialTheme.colorScheme.tertiary)
            Slider(value = profile.recoveryHours.toFloat(), onValueChange = { onChange(profile.copy(recoveryHours = it.toInt().coerceIn(0, 24))) }, valueRange = 0f..24f, steps = 23, enabled = editable)
            Text("Duração da sessão", style = MaterialTheme.typography.labelLarge)
            ChipRows(WorkoutDurations.options.map { it to "$it min" }, profile.sessionMinutes, enabled = editable) { onChange(profile.copy(sessionMinutes = it)) }
            Text("Objetivo desta sessão", style = MaterialTheme.typography.labelLarge)
            ChipRows(TrainingGoal.entries.map { it to it.label() }, profile.goal, enabled = editable) { onChange(profile.copy(goal = it)) }
            Text("Limitações ou cuidado extra", style = MaterialTheme.typography.labelLarge)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Limitation.entries.toList().chunked(3).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        row.forEach { limitation ->
                            val selected = limitation in profile.limitations
                            FilterChip(
                                selected = selected,
                                enabled = editable,
                                onClick = { onChange(profile.copy(limitations = if (selected) profile.limitations - limitation else profile.limitations + limitation)) },
                                label = { Text(limitation.label(), fontSize = 11.sp) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun <T> ChipRows(options: List<Pair<T, String>>, selected: T, enabled: Boolean = true, onSelect: (T) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        options.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEach { (value, label) ->
                    FilterChip(selected = value == selected, enabled = enabled, onClick = { onSelect(value) }, label = { Text(label, fontSize = 11.sp) })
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
            Text("até ${plan.durationBudget.sessionMinutes} min  •  ${plan.rounds} rounds  •  ${plan.workSeconds}s trabalho  •  ${plan.restSeconds}s descanso", color = MaterialTheme.colorScheme.primary)
            Text(plan.rationale, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f))
        }
    }
}

@Composable
private fun TimerCard(plan: WorkoutPlan, state: WorkoutState, onPrimary: () -> Unit, onReset: () -> Unit, onSkip: () -> Unit) {
    val exercise = plan.exercises.getOrNull(state.currentExerciseIndex)
    val phaseLabel = if (plan.unavailableReason != null) "INDISPONÍVEL" else when (state.phase) {
        Phase.PREPARATION -> "PREPARAÇÃO"
        Phase.WARMUP -> "AQUECIMENTO"
        Phase.COUNTDOWN -> "CONTAGEM"
        Phase.WORK -> "TRABALHO"
        Phase.REST -> "RECUPERAÇÃO"
        Phase.PAUSED -> "PAUSADO"
        Phase.COOLDOWN -> "DESAQUECIMENTO"
        Phase.COMPLETE -> "CONCLUÍDO"
        Phase.ENDED -> "ENCERRADO"
    }
    val phaseTotal = when (state.phase) {
        Phase.PREPARATION -> plan.durationBudget.preparationSeconds
        Phase.WARMUP -> plan.durationBudget.warmupSeconds
        Phase.COUNTDOWN -> plan.durationBudget.countdownSeconds
        Phase.WORK -> plan.workSeconds
        Phase.REST -> plan.restSeconds
        Phase.COOLDOWN -> plan.durationBudget.cooldownSeconds
        else -> 1
    }.coerceAtLeast(1)
    val progress = 1f - state.remainingSeconds / phaseTotal.toFloat()
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(phaseLabel, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                if (plan.rounds > 0) Text("Round ${state.round}/${plan.rounds}", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f))
            }
            Text(exercise?.name ?: "Treino indisponível", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text(
                when {
                    plan.unavailableReason != null -> plan.unavailableReason
                    state.phase == Phase.REST -> "Respire, hidrate e prepare o próximo movimento."
                    else -> exercise?.instructions.orEmpty()
                },
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
            )
            Text(formatSeconds(state.remainingSeconds), fontSize = 64.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
            LinearProgressIndicator(progress = { progress.coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onReset) { Icon(Icons.Default.Refresh, contentDescription = "Reiniciar") }
                Button(onClick = onPrimary, enabled = plan.canStart || state.phase == Phase.ENDED || state.phase == Phase.COMPLETE) {
                    Icon(if (state.isRunning) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(Modifier.size(6.dp))
                    Text(
                        when {
                            state.phase == Phase.COMPLETE || state.phase == Phase.ENDED -> "Reiniciar"
                            state.phase == Phase.PAUSED -> "Retomar"
                            state.phase == Phase.PREPARATION -> "Começar"
                            state.isRunning -> "Pausar"
                            else -> "Retomar"
                        },
                    )
                }
                IconButton(onClick = onSkip, enabled = plan.canStart) { Icon(Icons.Default.SkipNext, contentDescription = "Pular") }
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
    Limitation.SHOULDER -> "Ombro"
    Limitation.ANKLE -> "Tornozelo"
    Limitation.IMPACT -> "Impacto"
}

private fun TrainingGoal.label(): String = when (this) {
    TrainingGoal.BALANCE -> "Equilíbrio"
    TrainingGoal.RECONDITIONING -> "Retorno"
    TrainingGoal.STRENGTH -> "Força"
    TrainingGoal.CARDIO -> "Cardio"
    TrainingGoal.MOBILITY -> "Mobilidade"
    TrainingGoal.BOXING -> "Boxe"
    TrainingGoal.ACTIVE_RECOVERY -> "Recuperação"
}
