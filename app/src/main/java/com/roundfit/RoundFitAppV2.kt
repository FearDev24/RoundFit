package com.roundfit

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roundfit.animation.ExerciseAnimationCatalog
import com.roundfit.audio.AdaptiveAudioManager
import com.roundfit.data.AchievementEntity
import com.roundfit.data.Exercise
import com.roundfit.data.ExerciseCatalog
import com.roundfit.data.OnboardingProfile
import com.roundfit.data.ProfileStore
import com.roundfit.data.WeightEntryEntity
import com.roundfit.data.WorkoutHistoryStore
import com.roundfit.data.WorkoutRecordEntity
import com.roundfit.domain.AchievementEngine
import com.roundfit.domain.AdaptivePlanner
import com.roundfit.domain.AdaptiveTrainingEngine
import com.roundfit.domain.Phase
import com.roundfit.domain.ReadinessProfile
import com.roundfit.domain.TrainingGoal
import com.roundfit.domain.WorkoutEngine
import com.roundfit.domain.WorkoutPlan
import com.roundfit.domain.WorkoutState
import com.roundfit.domain.WeeklyPlan
import com.roundfit.domain.WeeklyTrainingEngine
import com.roundfit.reminders.ReminderScheduler
import com.roundfit.ui.ExerciseAnimationCard
import com.roundfit.ui.RoundFitTheme
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class AppTab(val label: String) {
    HOME("Início"), WORKOUTS("Treinos"), EVOLUTION("Evolução"), PROFILE("Perfil"),
}

@Composable
fun RoundFitAppV2() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val profileStore = remember { ProfileStore(context.applicationContext) }
    val historyStore = remember { WorkoutHistoryStore.get(context) }
    val audio = remember { AdaptiveAudioManager(context) }
    var profile by remember { mutableStateOf(ReadinessProfile()) }
    var onboarding by remember { mutableStateOf(OnboardingProfile()) }
    var history by remember { mutableStateOf(emptyList<WorkoutRecordEntity>()) }
    val weights by historyStore.weights.allFlow().collectAsState(initial = emptyList())
    val savedAchievements by historyStore.achievements.allFlow().collectAsState(initial = emptyList())
    val historySummary = remember(history) { AdaptiveTrainingEngine.summarize(history) }
    val nextProfile = remember(profile, history) { AdaptiveTrainingEngine.profileForNextSession(profile, history) }
    val plan = remember(nextProfile, onboarding, historySummary) {
        AdaptivePlanner.build(com.roundfit.data.ExerciseCatalog.all, nextProfile, onboarding, historySummary.recentExerciseIds)
    }
    val weeklyPlan = remember(profile, onboarding, historySummary) { WeeklyTrainingEngine.plan(profile, onboarding, historySummary) }
    val engine = remember(plan) { WorkoutEngine(plan) }
    var state by remember(engine) { mutableStateOf(engine.snapshot()) }
    var tab by remember { mutableStateOf(AppTab.HOME) }
    var catalogQuery by remember { mutableStateOf("") }
    var monthOffset by remember { mutableLongStateOf(0L) }
    var animationSpeed by remember { mutableFloatStateOf(.8f) }
    var sessionStartedAt by remember { mutableStateOf<Long?>(null) }
    var latestRecordId by remember { mutableStateOf<Long?>(null) }
    var painReported by remember { mutableStateOf(false) }
    var extraRestUsed by remember { mutableStateOf(false) }
    var excessiveFatigue by remember { mutableStateOf(false) }
    var feltUnwell by remember { mutableStateOf(false) }
    var feedbackNotes by remember { mutableStateOf("") }
    var remindersEnabled by remember { mutableStateOf(false) }
    var weightRemindersEnabled by remember { mutableStateOf(false) }
    var musicEnabled by remember { mutableStateOf(true) }
    var voiceEnabled by remember { mutableStateOf(true) }
    var effectsEnabled by remember { mutableStateOf(true) }
    var musicVolume by remember { mutableFloatStateOf(.24f) }
    var voiceVolume by remember { mutableFloatStateOf(1f) }
    var effectsVolume by remember { mutableFloatStateOf(.72f) }
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    val currentExercise = plan.exercises.getOrNull(state.currentExerciseIndex)
    val currentAnimation = remember(currentExercise) { currentExercise?.let(ExerciseAnimationCatalog::forExercise) }
    val filteredCatalog = remember(catalogQuery) { filterCatalogExercises(catalogQuery) }

    fun clearFeedback() {
        painReported = false
        extraRestUsed = false
        excessiveFatigue = false
        feltUnwell = false
        feedbackNotes = ""
        latestRecordId = null
    }

    fun persistInterrupted() {
        val started = sessionStartedAt ?: return
        if (latestRecordId != null || state.totalElapsedSeconds <= 0 || state.phase == Phase.COMPLETE) return
        sessionStartedAt = null
        scope.launch {
            historyStore.records.insert(
                WorkoutRecordEntity(
                    startedAtEpochMs = started,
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
                ),
            )
        }
    }

    LaunchedEffect(profileStore) {
        profileStore.profileFlow.collect { profile = it }
    }
    LaunchedEffect(profileStore) {
        profileStore.onboardingFlow.collect { onboarding = it }
    }
    LaunchedEffect(historyStore) {
        historyStore.records.recentFlow().collect { history = it }
    }
    LaunchedEffect(profileStore) {
        val settings = profileStore.reminderSettings()
        remindersEnabled = settings.workoutEnabled
        weightRemindersEnabled = settings.weightEnabled
        ReminderScheduler.schedule(context, settings.workoutEnabled, settings.weightEnabled, settings.preferredHour)
    }
    LaunchedEffect(history) {
        val already = savedAchievements.map { it.id }.toSet()
        val newEntries = AchievementEngine.unlocked(history).filterNot { it in already }.map {
            AchievementEntity(it, System.currentTimeMillis())
        }
        if (newEntries.isNotEmpty()) historyStore.achievements.insertAll(newEntries)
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
    LaunchedEffect(state.phase, state.currentExerciseIndex, state.isRunning) {
        if (!state.isRunning && state.phase != Phase.COMPLETE) return@LaunchedEffect
        val exercise = plan.exercises.getOrNull(state.currentExerciseIndex)
        val next = plan.exercises.getOrNull(state.currentExerciseIndex + 1)
        val message = when (state.phase) {
            Phase.COUNTDOWN -> exercise?.let { "Prepare-se para ${it.name}" }
            Phase.WORK -> exercise?.let { "${it.name}. ${it.instructions}" }
            Phase.REST -> "Descanse. Próximo movimento: ${next?.name ?: "recuperação"}."
            Phase.COOLDOWN -> "Desacelere e respire."
            Phase.COMPLETE -> "Sessão concluída. Descanse e registre seu feedback."
            else -> null
        }
        message?.let { audio.speak(it) }
    }
    LaunchedEffect(state.phase) {
        if (state.phase == Phase.COMPLETE) {
            audio.stop()
            sessionStartedAt = null
            latestRecordId = historyStore.records.insert(
                WorkoutRecordEntity(
                    startedAtEpochMs = System.currentTimeMillis(), durationSeconds = state.totalElapsedSeconds,
                    sessionMinutes = profile.sessionMinutes, goal = profile.goal.name, perceivedEffort = profile.perceivedEffort,
                    completed = true, painReported = painReported, extraRestUsed = extraRestUsed,
                    excessiveFatigue = excessiveFatigue, feltUnwell = feltUnwell,
                    exerciseIds = plan.exercises.joinToString(",") { it.id }, notes = feedbackNotes,
                ),
            )
        }
    }

    fun updateReminders(workout: Boolean = remindersEnabled, weight: Boolean = weightRemindersEnabled) {
        remindersEnabled = workout
        weightRemindersEnabled = weight
        scope.launch {
            profileStore.saveReminderSettings(workout, weight)
            ReminderScheduler.schedule(context, workout, weight, onboarding.preferredHour)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                AppTab.entries.forEach { item ->
                    NavigationBarItem(
                        selected = tab == item,
                        onClick = { tab = item },
                        icon = { Icon(item.icon(), contentDescription = item.label) },
                        label = { Text(item.label) },
                    )
                }
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().widthIn(max = 780.dp).align(Alignment.TopCenter).padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                when (tab) {
                    AppTab.HOME -> {
                        item { HomeHeader(onSettings = { tab = AppTab.PROFILE }) }
                        item { TodayHero(onStart = { tab = AppTab.WORKOUTS }, onboarding = onboarding, weeklyPlan = weeklyPlan, profile = profile) }
                        item { WeekProgressCard(history, weeklyPlan) }
                        item { MiniCalendarCard(weeklyPlan, history, onOpen = { tab = AppTab.EVOLUTION }) }
                        item { CoachSafetyCard(historySummary) }
                    }
                    AppTab.WORKOUTS -> {
                        item { ScreenHeader("Treino", "Seu round começa com clareza.", Icons.Default.FitnessCenter) }
                        item { PlanCard(plan) }
                        item {
                            currentAnimation?.let { definition ->
                                ExerciseAnimationCard(definition, state.isRunning, !state.isRunning, animationSpeed) { animationSpeed = it }
                            }
                        }
                        item {
                            TimerCard(
                                plan = plan,
                                state = state,
                                onPrimary = {
                                    when {
                                        state.phase == Phase.COMPLETE || state.phase == Phase.ENDED -> { audio.stop(); persistInterrupted(); clearFeedback(); state = engine.reset() }
                                        state.isRunning -> { state = engine.pause(); audio.pause() }
                                        state.phase == Phase.PAUSED -> { state = engine.resume(); if (state.isRunning) audio.start(profile.readiness / 5f) }
                                        else -> { if (state.phase == Phase.PREPARATION && state.totalElapsedSeconds == 0) clearFeedback(); state = engine.start(); if (state.isRunning) { sessionStartedAt = System.currentTimeMillis(); audio.start(profile.readiness / 5f) } }
                                    }
                                },
                                onReset = { audio.stop(); persistInterrupted(); clearFeedback(); state = engine.reset() },
                                onSkip = { state = engine.skip() },
                            )
                        }
                        item {
                            FeedbackCard(
                                painReported, extraRestUsed, excessiveFatigue, feltUnwell, feedbackNotes,
                                { painReported = it }, { extraRestUsed = it }, { excessiveFatigue = it }, { feltUnwell = it }, { feedbackNotes = it },
                                { latestRecordId?.let { id -> scope.launch { historyStore.records.updateFeedback(id, painReported, extraRestUsed, excessiveFatigue, feltUnwell, feedbackNotes) } } },
                                latestRecordId != null,
                            )
                        }
                        item { CatalogPreview(catalogQuery, filteredCatalog) { catalogQuery = it } }
                    }
                    AppTab.EVOLUTION -> {
                        item { ScreenHeader("Evolução", "Veja consistência, não perfeição.", Icons.Default.ShowChart) }
                        item { CalendarCard(weeklyPlan, history, monthOffset, { monthOffset-- }, { monthOffset++ }) }
                        item { EvolutionStats(history, weeklyPlan) }
                        item { WeightLogCard(weights, { scope.launch { historyStore.weights.insert(WeightEntryEntity(recordedAtEpochDay = LocalDate.now().toEpochDay(), weightKg = it, note = "")) } }, { scope.launch { historyStore.weights.update(it) } }, { scope.launch { historyStore.weights.delete(it) } }) }
                        item { AchievementsCard(savedAchievements.map { it.id }.toSet()) }
                        item { HistoryCard(history) }
                    }
                    AppTab.PROFILE -> {
                        item { ScreenHeader("Perfil", "Ajuste o treino ao seu momento.", Icons.Default.Person) }
                        item {
                            OnboardingCard(onboarding, editable = !state.isRunning && state.phase != Phase.PAUSED) { updated ->
                                onboarding = updated
                                profile = profile.copy(goal = updated.objective, sessionMinutes = updated.availableMinutes, limitations = updated.limitations)
                                scope.launch { profileStore.saveOnboarding(updated); profileStore.save(profile) }
                            }
                        }
                        item { ProfileCard(profile, editable = !state.isRunning && state.phase != Phase.PAUSED) { updated -> profile = updated; scope.launch { profileStore.save(updated) } } }
                        item {
                            ReminderSettingsCard(
                                remindersEnabled, weightRemindersEnabled,
                                onWorkout = { enabled -> if (enabled && Build.VERSION.SDK_INT >= 33) notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS); updateReminders(workout = enabled) },
                                onWeight = { updateReminders(weight = it) },
                            )
                        }
                        item {
                            AudioSettingsCard(musicEnabled, voiceEnabled, effectsEnabled, musicVolume, voiceVolume, effectsVolume,
                                { musicEnabled = it; audio.setMusicEnabled(it) }, { voiceEnabled = it; audio.setVoiceEnabled(it) }, { effectsEnabled = it; audio.setEffectsEnabled(it) },
                                { musicVolume = it; audio.setMusicVolume(it) }, { voiceVolume = it; audio.setVoiceVolume(it) }, { effectsVolume = it; audio.setEffectsVolume(it) })
                        }
                    }
                }
                item { Text("Offline · dados e progresso ficam neste aparelho", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = .55f), modifier = Modifier.padding(bottom = 18.dp)) }
            }
        }
    }
}

private fun AppTab.icon() = when (this) {
    AppTab.HOME -> Icons.Default.Home
    AppTab.WORKOUTS -> Icons.Default.FitnessCenter
    AppTab.EVOLUTION -> Icons.Default.ShowChart
    AppTab.PROFILE -> Icons.Default.Person
}

@Composable
private fun HomeHeader(onSettings: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(top = 22.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Column {
            Text("ROUND FIT", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Black)
            Text("Treine como quem volta amanhã.", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Seu treinador offline de boxe e condicionamento.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = .7f))
        }
        IconButton(onClick = onSettings) { Icon(Icons.Default.Settings, contentDescription = "Perfil e configurações") }
    }
}

@Composable
private fun ScreenHeader(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(Modifier.fillMaxWidth().padding(top = 22.dp), verticalAlignment = Alignment.CenterVertically) {
        Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.primary.copy(alpha = .16f), modifier = Modifier.size(48.dp)) { Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(12.dp)) }
        Spacer(Modifier.size(12.dp))
        Column { Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold); Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = .68f)) }
    }
}

@Composable
private fun TodayHero(onStart: () -> Unit, onboarding: OnboardingProfile, weeklyPlan: WeeklyPlan, profile: ReadinessProfile) {
    val today = weeklyPlan.todaySession
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1D2B1D)), shape = RoundedCornerShape(24.dp)) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(if (onboarding.displayName.isBlank()) "BEM-VINDO AO ROUND" else "OLÁ, ${onboarding.displayName.uppercase()}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Text(today?.let { "Seu treino de hoje" } ?: "Recuperação planejada", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(today?.let { "${it.label} · ${it.minutes} min · fase ${weeklyPlan.stage.labelV2()}" } ?: "O descanso também faz parte da evolução.", style = MaterialTheme.typography.bodyLarge)
            Text("Objetivo: ${profile.goal.labelV2()}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = .72f))
            Button(onClick = onStart, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.PlayArrow, null); Spacer(Modifier.size(8.dp)); Text(if (today == null) "Ver opções de treino" else "Começar treino") }
        }
    }
}

@Composable
private fun WeekProgressCard(records: List<WorkoutRecordEntity>, plan: WeeklyPlan) {
    val start = LocalDate.now().with(java.time.DayOfWeek.MONDAY)
    val completed = records.filter { it.completed }.count { InstantDate(it.startedAtEpochMs) >= start }
    Card { Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { Text("Progresso da semana", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold); Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("$completed de ${plan.sessions.size} sessões"); Text("Semana ${plan.weekNumber}/12", color = MaterialTheme.colorScheme.primary) }; LinearProgressIndicator({ (completed / plan.sessions.size.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f) }, Modifier.fillMaxWidth()); Text("Próximo objetivo: consistência sustentável", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = .68f)) } }
}

@Composable
private fun MiniCalendarCard(plan: WeeklyPlan, records: List<WorkoutRecordEntity>, onOpen: () -> Unit) {
    val days = plan.sessions.map { it.dayOfWeek }.toSet()
    Card { Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Esta semana", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold); IconButton(onClick = onOpen) { Icon(Icons.Default.CalendarMonth, "Abrir calendário") } }; Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { (1..7).forEach { day -> val date = LocalDate.now().with(java.time.DayOfWeek.MONDAY).plusDays((day - 1).toLong()); val done = records.any { it.completed && InstantDate(it.startedAtEpochMs) == date }; Surface(shape = RoundedCornerShape(12.dp), color = if (done) MaterialTheme.colorScheme.primary.copy(alpha = .26f) else if (day in days) MaterialTheme.colorScheme.secondary.copy(alpha = .16f) else MaterialTheme.colorScheme.surfaceVariant) { Text(dayName(day), modifier = Modifier.padding(horizontal = 9.dp, vertical = 8.dp), style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center) } } } } }
}

@Composable
private fun CoachSafetyCard(summary: com.roundfit.domain.HistorySummary) { AdaptiveTrainingEngine.safetyMessage(summary)?.let { SafetyCard(it) } }

@Composable
private fun CalendarCard(plan: WeeklyPlan, records: List<WorkoutRecordEntity>, monthOffset: Long, previous: () -> Unit, next: () -> Unit) {
    val month = YearMonth.now().plusMonths(monthOffset)
    val first = month.atDay(1)
    val cells = List(first.dayOfWeek.value - 1) { null } + (1..month.lengthOfMonth()).map { month.atDay(it) }
    val completed = records.filter { it.completed }.map { InstantDate(it.startedAtEpochMs) }.toSet()
    val interrupted = records.filter { !it.completed }.map { InstantDate(it.startedAtEpochMs) }.toSet()
    val plannedDays = plan.sessions.map { it.dayOfWeek }.toSet()
    Card { Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) { Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { IconButton(onClick = previous) { Text("‹", fontSize = 30.sp) }; Column(horizontalAlignment = Alignment.CenterHorizontally) { Text(month.month.getDisplayName(TextStyle.FULL, Locale("pt", "BR")).replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold); Text(month.year.toString(), style = MaterialTheme.typography.labelSmall) }; IconButton(onClick = next) { Text("›", fontSize = 30.sp) } }; Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) { listOf("S", "T", "Q", "Q", "S", "S", "D").forEach { Text(it, Modifier.weight(1f), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary) } }; cells.chunked(7).forEach { week -> Row(Modifier.fillMaxWidth()) { week.forEach { date -> val color = when { date == null -> Color.Transparent; date in completed -> MaterialTheme.colorScheme.primary.copy(alpha = .28f); date in interrupted -> MaterialTheme.colorScheme.error.copy(alpha = .24f); date.dayOfWeek.value in plannedDays -> MaterialTheme.colorScheme.secondary.copy(alpha = .18f); else -> MaterialTheme.colorScheme.surfaceVariant }; Surface(color = color, shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1f).padding(2.dp)) { Text(date?.dayOfMonth?.toString().orEmpty(), Modifier.padding(vertical = 8.dp).fillMaxWidth(), textAlign = TextAlign.Center, style = MaterialTheme.typography.bodySmall) } } } }; Text("Verde: concluído  ·  âmbar: previsto  ·  vermelho: interrompido", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = .65f)) } }
}

@Composable
private fun EvolutionStats(records: List<WorkoutRecordEntity>, plan: WeeklyPlan) {
    val completed = records.count { it.completed }
    val minutes = records.filter { it.completed }.sumOf { it.durationSeconds } / 60
    val average = records.map { it.perceivedEffort }.average().takeUnless { it.isNaN() } ?: 0.0
    Card { Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) { Text("Seus sinais de evolução", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold); Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Stat("Sessões", completed.toString()); Stat("Minutos", minutes.toString()); Stat("Esforço médio", "%.1f".format(average)) }; Text("Fase atual: ${plan.stage.labelV2()}", color = MaterialTheme.colorScheme.primary); Text("A evolução é observada por frequência, resposta e recuperação — não por um único número.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = .68f)) } }
}

@Composable private fun Stat(label: String, value: String) { Column { Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary); Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = .65f)) } }

@Composable
private fun WeightLogCard(entries: List<WeightEntryEntity>, onInsert: (Float) -> Unit, onUpdate: (WeightEntryEntity) -> Unit, onDelete: (WeightEntryEntity) -> Unit) {
    var input by remember { mutableStateOf("") }
    var selectedId by remember { mutableLongStateOf(0L) }
    val selected = entries.firstOrNull { it.id == selectedId }
    Card { Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.Scale, null, tint = MaterialTheme.colorScheme.primary); Spacer(Modifier.size(8.dp)); Text("Registro de peso", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }; Text("Use este dado como contexto, nunca como único indicador de evolução.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = .68f)); Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) { OutlinedTextField(input, { input = it.replace(',', '.') }, label = { Text("Peso em kg") }, singleLine = true, modifier = Modifier.weight(1f)); Button(enabled = input.toFloatOrNull()?.let { it in 1f..500f } == true, onClick = { val value = input.toFloatOrNull() ?: return@Button; if (selected != null) onUpdate(selected.copy(weightKg = value)) else onInsert(value); input = ""; selectedId = 0L }) { Text(if (selected != null) "Atualizar" else "Registrar") } }; if (entries.isNotEmpty()) { WeightGraph(entries); entries.take(6).forEach { entry -> Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) { Text("${LocalDate.ofEpochDay(entry.recordedAtEpochDay).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))} · ${"%.1f".format(entry.weightKg)} kg", Modifier.weight(1f)); IconButton(onClick = { selectedId = entry.id; input = entry.weightKg.toString() }) { Icon(Icons.Default.Edit, "Editar peso") }; IconButton(onClick = { onDelete(entry); if (selectedId == entry.id) { selectedId = 0L; input = "" } }) { Icon(Icons.Default.Delete, "Excluir peso") } } } } else Text("Nenhum registro ainda. O estado vazio é normal no início.", style = MaterialTheme.typography.bodySmall) } }
}

@Composable
private fun WeightGraph(entries: List<WeightEntryEntity>) { val points = entries.sortedBy { it.recordedAtEpochDay }.takeLast(8); val lineColor = MaterialTheme.colorScheme.primary; Canvas(Modifier.fillMaxWidth().height(130.dp).background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(14.dp))) { if (points.size >= 2) { val min = points.minOf { it.weightKg }; val max = points.maxOf { it.weightKg }.coerceAtLeast(min + .1f); points.zipWithNext().forEachIndexed { index, pair -> val x1 = size.width * index / (points.size - 1); val x2 = size.width * (index + 1) / (points.size - 1); val y1 = size.height * (1f - (pair.first.weightKg - min) / (max - min)); val y2 = size.height * (1f - (pair.second.weightKg - min) / (max - min)); drawLine(lineColor, Offset(x1, y1), Offset(x2, y2), 5f, StrokeCap.Round) } } } }

@Composable
private fun AchievementsCard(unlocked: Set<String>) { Card { Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.EmojiEvents, null, tint = MaterialTheme.colorScheme.secondary); Spacer(Modifier.size(8.dp)); Text("Conquistas", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }; AchievementEngine.all.forEach { item -> val active = item.id in unlocked; Surface(color = if (active) MaterialTheme.colorScheme.secondary.copy(alpha = .15f) else MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(14.dp)) { Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) { Text(item.symbol, fontSize = 24.sp, color = if (active) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface.copy(alpha = .35f)); Spacer(Modifier.size(10.dp)); Column { Text(item.title, fontWeight = FontWeight.Bold); Text(if (active) item.description else "Ainda não desbloqueada · ${item.description}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = .68f)) } } } } } } }

@Composable
private fun ReminderSettingsCard(workout: Boolean, weight: Boolean, onWorkout: (Boolean) -> Unit, onWeight: (Boolean) -> Unit) { Card { Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) { Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.Notifications, null, tint = MaterialTheme.colorScheme.primary); Spacer(Modifier.size(8.dp)); Text("Lembretes locais", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }; SettingSwitch("Treino previsto", "Uma notificação no horário escolhido.", workout, onWorkout); SettingSwitch("Lembrete de peso", "Uma vez por semana, opcional.", weight, onWeight); Text("Os lembretes usam AlarmManager e não enviam dados para a rede.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = .6f)) } } }

@Composable
private fun AudioSettingsCard(music: Boolean, voice: Boolean, effects: Boolean, musicVolume: Float, voiceVolume: Float, effectsVolume: Float, onMusic: (Boolean) -> Unit, onVoice: (Boolean) -> Unit, onEffects: (Boolean) -> Unit, onMusicVolume: (Float) -> Unit, onVoiceVolume: (Float) -> Unit, onEffectsVolume: (Float) -> Unit) { Card { Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) { Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.VolumeUp, null, tint = MaterialTheme.colorScheme.primary); Spacer(Modifier.size(8.dp)); Text("Áudio do treinador", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }; SettingSwitch("Música esportiva", "Loop original com energia adaptativa.", music, onMusic); Slider(value = musicVolume, onValueChange = onMusicVolume, enabled = music); SettingSwitch("Voz PT-BR", "TTS instalado; instruções visuais continuam disponíveis.", voice, onVoice); Slider(value = voiceVolume, onValueChange = onVoiceVolume, enabled = voice); SettingSwitch("Sinos e contagem", "Efeitos independentes durante as fases.", effects, onEffects); Slider(value = effectsVolume, onValueChange = onEffectsVolume, enabled = effects) } } }

@Composable private fun SettingSwitch(title: String, subtitle: String, checked: Boolean, onChecked: (Boolean) -> Unit) { Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text(title, fontWeight = FontWeight.Bold); Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = .65f)) }; Switch(checked, onCheckedChange = onChecked) } }

@Composable
private fun CatalogPreview(query: String, exercises: List<Exercise>, onQueryChange: (String) -> Unit) {
    Card {
        Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("Catálogo local", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("Encontre exercícios por nome ou categoria. Tudo funciona offline.", style = MaterialTheme.typography.bodySmall)
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                label = { Text("Buscar exercício") },
                placeholder = { Text("Ex.: agachamento ou cardio") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                if (query.isBlank()) "${exercises.size} exercícios disponíveis"
                else "${exercises.size} resultado(s) para \"${query.trim()}\"",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            if (exercises.isEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Nenhum exercício encontrado", fontWeight = FontWeight.Bold)
                        Text("Tente outro nome ou categoria.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            } else {
                exercises.forEach { exercise -> CatalogExerciseRow(exercise) }
            }
        }
    }
}

@Composable
private fun CatalogExerciseRow(exercise: Exercise) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(exercise.name, fontWeight = FontWeight.Bold)
                Text(exercise.instructions, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = .72f))
            }
            Text(exercise.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        }
    }
}

internal fun filterCatalogExercises(query: String): List<Exercise> {
    val normalizedQuery = query.trim().lowercase(Locale.ROOT)
    if (normalizedQuery.isEmpty()) return ExerciseCatalog.all
    return ExerciseCatalog.all.filter { exercise ->
        exercise.name.lowercase(Locale.ROOT).contains(normalizedQuery) ||
            exercise.category.lowercase(Locale.ROOT).contains(normalizedQuery)
    }
}

private fun InstantDate(epochMs: Long): LocalDate = java.time.Instant.ofEpochMilli(epochMs).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
private fun dayName(day: Int): String = listOf("S", "T", "Q", "Q", "S", "S", "D")[day - 1]
private fun TrainingGoal.labelV2(): String = when (this) { TrainingGoal.BALANCE -> "equilíbrio"; TrainingGoal.RECONDITIONING -> "retorno"; TrainingGoal.STRENGTH -> "força"; TrainingGoal.CARDIO -> "cardio"; TrainingGoal.MOBILITY -> "mobilidade"; TrainingGoal.BOXING -> "boxe"; TrainingGoal.ACTIVE_RECOVERY -> "recuperação" }
private fun com.roundfit.domain.TrainingStage.labelV2(): String = when (this) { com.roundfit.domain.TrainingStage.READAPTATION -> "readaptação"; com.roundfit.domain.TrainingStage.CONDITIONING -> "condicionamento"; com.roundfit.domain.TrainingStage.INTENSIFICATION -> "intensificação"; com.roundfit.domain.TrainingStage.CONTINUOUS_EVOLUTION -> "evolução contínua" }
