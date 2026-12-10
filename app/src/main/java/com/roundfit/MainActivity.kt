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
import androidx.compose.runtime.mutableFloatStateOf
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
import com.roundfit.animation.ExerciseAnimationCatalog
import com.roundfit.data.Exercise
import com.roundfit.data.ExerciseCatalog
import com.roundfit.data.ImpactPreference
import com.roundfit.data.Limitation
import com.roundfit.data.OnboardingProfile
import com.roundfit.data.ProfileStore
import com.roundfit.data.TriageStatus
import com.roundfit.data.WorkoutRecordEntity
import com.roundfit.data.WorkoutHistoryStore
import com.roundfit.domain.AdaptiveTrainingEngine
import com.roundfit.domain.AdaptivePlanner
import com.roundfit.domain.Phase
import com.roundfit.domain.ReadinessProfile
import com.roundfit.domain.TrainingGoal
import com.roundfit.domain.WorkoutDurations
import com.roundfit.domain.WorkoutEngine
import com.roundfit.domain.WorkoutPlan
import com.roundfit.domain.WorkoutState
import com.roundfit.domain.WeeklyPlan
import com.roundfit.domain.WeeklyTrainingEngine
import com.roundfit.ui.RoundFitTheme
import com.roundfit.ui.ExerciseAnimationCard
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
    var excessiveFatigue by remember { mutableStateOf(false) }
    var feltUnwell by remember { mutableStateOf(false) }
    var feedbackNotes by remember { mutableStateOf("") }
    var latestRecordId by remember { mutableStateOf<Long?>(null) }
    var history by remember { mutableStateOf(emptyList<WorkoutRecordEntity>()) }
    var showHistory by remember { mutableStateOf(false) }
    var sessionStartedAt by remember { mutableStateOf<Long?>(null) }
    val historySummary = remember(history) { AdaptiveTrainingEngine.summarize(history) }
    val nextProfile = remember(profile, history) { AdaptiveTrainingEngine.profileForNextSession(profile, history) }
    val plan = remember(profile, onboarding, historySummary) {
        AdaptivePlanner.build(ExerciseCatalog.all, nextProfile, onboarding, historySummary.recentExerciseIds)
    }
    val engine = remember(plan) { WorkoutEngine(plan) }
    var state by remember(engine) { mutableStateOf(engine.snapshot()) }
    val audio = remember { AdaptiveAudioManager(context) }
    var showCatalog by remember { mutableStateOf(false) }
    var animationSpeed by remember { mutableFloatStateOf(0.8f) }
    val currentExercise = plan.exercises.getOrNull(state.currentExerciseIndex)
    val currentAnimation = remember(currentExercise) {
        currentExercise?.let(ExerciseAnimationCatalog::forExercise)
    }

    fun clearSessionFeedback() {
        painReported = false
        extraRestUsed = false
        excessiveFatigue = false
        feltUnwell = false
        feedbackNotes = ""
        latestRecordId = null
    }

    fun persistInterruptedIfNeeded() {
        val startedAt = sessionStartedAt ?: return
        if (latestRecordId != null || state.totalElapsedSeconds <= 0 || state.phase == Phase.COMPLETE) return
        sessionStartedAt = null
        val interrupted = WorkoutRecordEntity(
            startedAtEpochMs = startedAt,
            durationSeconds = state.totalElapsedSeconds,
            sessionMinutes = profile.sessionMinutes,
            goal = profile.goal.name,
            perceivedEffort = profile.perceivedEffort,
            completed = false,
            painReported = painReported,
            extraRestUsed = extraRestUsed,
            excessiveFatigue = excessiveFatigue,
            feltUnwell = feltUnwell,
            exerciseIds = plan.exercises.joinToString(",") { it.id },
            interruptedPhase = state.phase.name,
            notes = feedbackNotes,
        )
        scope.launch {
            historyStore.records.insert(interrupted)
        }
    }

    LaunchedEffect(profileStore) {
        profileStore.profileFlow.collect { loaded -> profile = loaded }
    }
    LaunchedEffect(profileStore) {
        profileStore.onboardingFlow.collect { loaded -> onboarding = loaded }
    }
    LaunchedEffect(historyStore) {
        historyStore.records.recentFlow().collect { loaded -> history = loaded }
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
            sessionStartedAt = null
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
                    excessiveFatigue = excessiveFatigue,
                    feltUnwell = feltUnwell,
                    exerciseIds = plan.exercises.joinToString(",") { it.id },
                    notes = feedbackNotes,
                ),
            )
        }
    }
    LaunchedEffect(state.phase, state.currentExerciseIndex, state.isRunning) {
        if (!state.isRunning && state.phase != Phase.COMPLETE) return@LaunchedEffect
        val exercise = plan.exercises.getOrNull(state.currentExerciseIndex)
        val nextExercise = plan.exercises.getOrNull(state.currentExerciseIndex + 1)
        val message = when (state.phase) {
            Phase.COUNTDOWN -> exercise?.let { "Prepare-se para ${it.name}" }
            Phase.WORK -> exercise?.let { "${it.name}. ${it.instructions}" }
            Phase.REST -> "Descanse. Próximo movimento: ${nextExercise?.name ?: "recuperação"}."
            Phase.COOLDOWN -> "Desacelere e respire."
            Phase.COMPLETE -> "Sessão concluída. Descanse e registre seu feedback."
            else -> null
        }
        message?.let { audio.speak(it) }
    }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item { Header() }
            item {
                OnboardingCard(onboarding, editable = !state.isRunning && state.phase != Phase.PAUSED) { updated ->
                    onboarding = updated
                    profile = profile.copy(goal = updated.objective, sessionMinutes = updated.availableMinutes, limitations = updated.limitations)
                    scope.launch { profileStore.saveOnboarding(updated) }
                    scope.launch { profileStore.save(profile) }
                }
            }
            item {
                ProfileCard(profile, editable = !state.isRunning && state.phase != Phase.PAUSED) { updated ->
                    profile = updated
                    scope.launch { profileStore.save(updated) }
                }
            }
            item { WeeklyCard(WeeklyTrainingEngine.plan(profile, onboarding, historySummary)) }
            item {
                AdaptiveTrainingEngine.safetyMessage(historySummary)?.let { message ->
                    SafetyCard(message)
                }
            }
            item { PlanCard(plan) }
            item {
                currentAnimation?.let { definition ->
                    ExerciseAnimationCard(
                        definition = definition,
                        isRunning = state.isRunning,
                        isPreview = !state.isRunning,
                        speed = animationSpeed,
                        onSpeedChange = { animationSpeed = it },
                    )
                }
            }
            item {
                TimerCard(
                    plan = plan,
                    state = state,
                    onPrimary = {
                        when {
                            state.phase == Phase.COMPLETE || state.phase == Phase.ENDED -> {
                                audio.stop()
                                persistInterruptedIfNeeded()
                                clearSessionFeedback()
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
                                if (state.phase == Phase.PREPARATION && state.totalElapsedSeconds == 0) clearSessionFeedback()
                                state = engine.start()
                                if (state.isRunning) sessionStartedAt = System.currentTimeMillis()
                                if (state.isRunning) audio.start(profile.readiness / 5f)
                            }
                        }
                    },
                    onReset = { audio.stop(); persistInterruptedIfNeeded(); clearSessionFeedback(); state = engine.reset() },
                    onSkip = { state = engine.skip() },
                )
            }
            item {
                FeedbackCard(
                    painReported = painReported,
                    extraRestUsed = extraRestUsed,
                    excessiveFatigue = excessiveFatigue,
                    feltUnwell = feltUnwell,
                    notes = feedbackNotes,
                    onPainChanged = { painReported = it },
                    onRestChanged = { extraRestUsed = it },
                    onFatigueChanged = { excessiveFatigue = it },
                    onUnwellChanged = { feltUnwell = it },
                    onNotesChanged = { feedbackNotes = it },
                    onSave = {
                        latestRecordId?.let { id ->
                            scope.launch { historyStore.records.updateFeedback(id, painReported, extraRestUsed, excessiveFatigue, feltUnwell, feedbackNotes) }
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
            item {
                OutlinedButton(onClick = { showHistory = !showHistory }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (showHistory) "Ocultar histórico" else "Ver histórico")
                }
            }
            if (showHistory) item { HistoryCard(history) }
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
private fun OnboardingCard(profile: OnboardingProfile, editable: Boolean, onChange: (OnboardingProfile) -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Avaliação inicial", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("Dados ficam somente neste aparelho. O Round Fit não diagnostica nem usa IMC para definir intensidade.", style = MaterialTheme.typography.bodySmall)
            OutlinedTextField(
                value = profile.displayName,
                onValueChange = { onChange(profile.copy(displayName = it, completed = true)) },
                label = { Text("Como podemos chamar você?") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                enabled = editable,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = profile.age.takeIf { it > 0 }?.toString().orEmpty(),
                    onValueChange = { onChange(profile.copy(age = it.toIntOrNull()?.coerceIn(0, 120) ?: 0, completed = true)) },
                    label = { Text("Idade") },
                    singleLine = true,
                    enabled = editable,
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = profile.weightKg.takeIf { it > 0 }?.toString().orEmpty(),
                    onValueChange = { onChange(profile.copy(weightKg = it.replace(',', '.').toFloatOrNull()?.coerceIn(0f, 500f) ?: 0f, completed = true)) },
                    label = { Text("Peso kg") },
                    singleLine = true,
                    enabled = editable,
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = profile.heightCm.takeIf { it > 0 }?.toString().orEmpty(),
                    onValueChange = { onChange(profile.copy(heightCm = it.replace(',', '.').toFloatOrNull()?.coerceIn(0f, 260f) ?: 0f, completed = true)) },
                    label = { Text("Altura cm") },
                    singleLine = true,
                    enabled = editable,
                    modifier = Modifier.weight(1f),
                )
            }
            Text("Objetivos", style = MaterialTheme.typography.labelLarge)
            ChipRows(TrainingGoal.entries.map { it to it.label() }, profile.objective, enabled = editable) {
                onChange(profile.copy(objective = it, completed = true))
            }
            Text("Experiência esportiva: ${profile.sportsExperience}/5", style = MaterialTheme.typography.labelLarge)
            Slider(value = profile.sportsExperience.toFloat(), onValueChange = { onChange(profile.copy(sportsExperience = it.toInt().coerceIn(1, 5), completed = true)) }, valueRange = 1f..5f, steps = 3, enabled = editable)
            Text("Condicionamento atual: ${profile.conditioning}/5", style = MaterialTheme.typography.labelLarge)
            Slider(value = profile.conditioning.toFloat(), onValueChange = { onChange(profile.copy(conditioning = it.toInt().coerceIn(1, 5), completed = true)) }, valueRange = 1f..5f, steps = 3, enabled = editable)
            Text("Meses de sedentarismo: ${profile.sedentaryMonths}", style = MaterialTheme.typography.bodySmall)
            Slider(value = profile.sedentaryMonths.toFloat(), onValueChange = { onChange(profile.copy(sedentaryMonths = it.toInt().coerceAtLeast(0), completed = true)) }, valueRange = 0f..60f, steps = 59, enabled = editable)
            Text("Limitações físicas", style = MaterialTheme.typography.labelLarge)
            MultiChipRows(Limitation.entries.map { it to it.label() }, profile.limitations, enabled = editable) { limitation ->
                onChange(profile.copy(limitations = if (limitation in profile.limitations) profile.limitations - limitation else profile.limitations + limitation, completed = true))
            }
            OutlinedTextField(
                value = profile.healthConditions,
                onValueChange = { onChange(profile.copy(healthConditions = it, completed = true)) },
                label = { Text("Condições de saúde relevantes (opcional)") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth(),
                enabled = editable,
            )
            OutlinedTextField(
                value = profile.effortSymptoms,
                onValueChange = { onChange(profile.copy(effortSymptoms = it, completed = true)) },
                label = { Text("Sintomas durante esforço (opcional)") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth(),
                enabled = editable,
            )
            if (profile.triageStatus != TriageStatus.READY) {
                Text(profile.triageMessage, color = if (profile.triageStatus == TriageStatus.STOP_AND_SEEK_CARE) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary)
            }
            Text("Preferência de impacto", style = MaterialTheme.typography.labelLarge)
            ChipRows(ImpactPreference.entries.map { it to it.label() }, profile.impactPreference, enabled = editable) {
                onChange(profile.copy(impactPreference = it, completed = true))
            }
            Text("Espaço: ${profile.spaceAvailable}", style = MaterialTheme.typography.bodySmall)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Pequeno espaço", "Sala ampla", "Área externa").forEach { space ->
                    FilterChip(selected = profile.spaceAvailable == space, enabled = editable, onClick = { onChange(profile.copy(spaceAvailable = space, completed = true)) }, label = { Text(space, fontSize = 11.sp) })
                }
            }
            Text("Tempo disponível: ${profile.availableMinutes} min", style = MaterialTheme.typography.labelLarge)
            ChipRows(WorkoutDurations.options.map { it to "$it min" }, profile.availableMinutes, enabled = editable) {
                onChange(profile.copy(availableMinutes = it, completed = true))
            }
            Text("Dias escolhidos", style = MaterialTheme.typography.labelLarge)
            MultiChipRows((1..7).map { it to dayLabel(it) }, profile.selectedDays, enabled = editable) { day ->
                val next = if (day in profile.selectedDays) profile.selectedDays - day else profile.selectedDays + day
                onChange(profile.copy(selectedDays = next.ifEmpty { profile.selectedDays }, weeklySessions = next.size.coerceIn(1, 7), completed = true))
            }
            Text("Horário preferencial: ${profile.preferredHour.toString().padStart(2, '0')}:00", style = MaterialTheme.typography.labelLarge)
            Slider(value = profile.preferredHour.toFloat(), onValueChange = { onChange(profile.copy(preferredHour = it.toInt().coerceIn(0, 23), completed = true)) }, valueRange = 0f..23f, steps = 22, enabled = editable)
            Text("Equipamento principal: ${profile.equipment}", style = MaterialTheme.typography.bodySmall)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Peso corporal", "Faixa elástica", "Academia").forEach { equipment ->
                    FilterChip(selected = profile.equipment == equipment, enabled = editable, onClick = { onChange(profile.copy(equipment = equipment, completed = true)) }, label = { Text(equipment, fontSize = 11.sp) })
                }
            }
            if (!editable) Text("Finalize ou pause a sessão para editar a avaliação.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
        }
    }
}

@Composable
private fun WeeklyCard(plan: WeeklyPlan) {
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF202A3A))) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Semana ${plan.weekNumber}/12 · ${plan.stage.label()}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            plan.sessions.forEach { session ->
                Text("${session.dayOfWeek}º dia  •  ${session.label}  •  ${session.minutes} min", style = MaterialTheme.typography.bodySmall)
            }
            Text(plan.todaySession?.let { "Hoje: ${it.label}." } ?: "Hoje é dia de recuperação planejada.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun SafetyCard(message: String) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
        Text(message, modifier = Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onErrorContainer)
    }
}

@Composable
private fun FeedbackCard(
    painReported: Boolean,
    extraRestUsed: Boolean,
    excessiveFatigue: Boolean,
    feltUnwell: Boolean,
    notes: String,
    onPainChanged: (Boolean) -> Unit,
    onRestChanged: (Boolean) -> Unit,
    onFatigueChanged: (Boolean) -> Unit,
    onUnwellChanged: (Boolean) -> Unit,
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = excessiveFatigue, onCheckedChange = onFatigueChanged)
                Text("Terminei com cansaço excessivo")
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = feltUnwell, onCheckedChange = onUnwellChanged)
                Text("Tive mal-estar")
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
private fun HistoryCard(records: List<WorkoutRecordEntity>) {
    val dateFormat = remember { java.text.SimpleDateFormat("dd/MM HH:mm", java.util.Locale.getDefault()) }
    val completed = records.count { it.completed }
    val averageEffort = records.map { it.perceivedEffort }.average().takeUnless { it.isNaN() } ?: 0.0
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Histórico", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("$completed concluídas · esforço médio ${"%.1f".format(averageEffort)}/10", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            if (records.isEmpty()) {
                Text("Nenhuma sessão persistida ainda.", style = MaterialTheme.typography.bodySmall)
            } else {
                records.take(10).forEach { record ->
                    val flags = listOfNotNull(
                        if (record.painReported) "dor" else null,
                        if (record.excessiveFatigue) "cansaço" else null,
                        if (record.feltUnwell) "mal-estar" else null,
                        if (record.extraRestUsed) "descanso extra" else null,
                    ).joinToString(", ")
                    Text(
                        "${dateFormat.format(java.util.Date(record.startedAtEpochMs))} · ${record.goal} · ${record.durationSeconds / 60} min · ${if (record.completed) "concluída" else "interrompida"} · esforço ${record.perceivedEffort}/10${if (flags.isNotBlank()) " · $flags" else ""}",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    if (record.notes.isNotBlank()) Text(record.notes, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                }
            }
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
private fun <T> MultiChipRows(options: List<Pair<T, String>>, selected: Set<T>, enabled: Boolean = true, onSelect: (T) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        options.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEach { (value, label) ->
                    FilterChip(selected = value in selected, enabled = enabled, onClick = { onSelect(value) }, label = { Text(label, fontSize = 11.sp) })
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

private fun ImpactPreference.label(): String = when (this) {
    ImpactPreference.ANY -> "Qualquer"
    ImpactPreference.LOW_ONLY -> "Baixo impacto"
    ImpactPreference.NO_JUMPING -> "Sem saltos"
}

private fun com.roundfit.domain.TrainingStage.label(): String = when (this) {
    com.roundfit.domain.TrainingStage.READAPTATION -> "readaptação"
    com.roundfit.domain.TrainingStage.CONDITIONING -> "condicionamento"
    com.roundfit.domain.TrainingStage.INTENSIFICATION -> "intensificação"
    com.roundfit.domain.TrainingStage.CONTINUOUS_EVOLUTION -> "evolução contínua"
}

private fun dayLabel(day: Int): String = when (day) {
    1 -> "Seg"
    2 -> "Ter"
    3 -> "Qua"
    4 -> "Qui"
    5 -> "Sex"
    6 -> "Sáb"
    else -> "Dom"
}
