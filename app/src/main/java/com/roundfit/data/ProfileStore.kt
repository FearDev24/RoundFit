package com.roundfit.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.roundfit.domain.ReadinessProfile
import com.roundfit.domain.TrainingGoal
import com.roundfit.domain.WorkoutDurations
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.roundFitPreferences by preferencesDataStore(name = "round_fit_preferences")

class ProfileStore(private val context: Context) {
    data class ReminderSettings(val workoutEnabled: Boolean, val weightEnabled: Boolean, val preferredHour: Int)

    private object Keys {
        val readiness = intPreferencesKey("readiness")
        val perceivedEffort = intPreferencesKey("perceived_effort")
        val recoveryHours = intPreferencesKey("recovery_hours")
        val sessionMinutes = intPreferencesKey("session_minutes")
        val goal = stringPreferencesKey("goal")
        val limitations = stringPreferencesKey("limitations")
        val displayName = stringPreferencesKey("display_name")
        val age = intPreferencesKey("age")
        val weightKg = floatPreferencesKey("weight_kg")
        val heightCm = floatPreferencesKey("height_cm")
        val objective = stringPreferencesKey("objective")
        val sportsExperience = intPreferencesKey("sports_experience")
        val sedentaryMonths = intPreferencesKey("sedentary_months")
        val conditioning = intPreferencesKey("conditioning")
        val onboardingLimitations = stringPreferencesKey("onboarding_limitations")
        val healthConditions = stringPreferencesKey("health_conditions")
        val effortSymptoms = stringPreferencesKey("effort_symptoms")
        val impactPreference = stringPreferencesKey("impact_preference")
        val spaceAvailable = stringPreferencesKey("space_available")
        val availableMinutes = intPreferencesKey("available_minutes")
        val weeklySessions = intPreferencesKey("weekly_sessions")
        val selectedDays = stringPreferencesKey("selected_days")
        val preferredHour = intPreferencesKey("preferred_hour")
        val equipment = stringPreferencesKey("equipment")
        val startDateEpochDay = longPreferencesKey("start_date_epoch_day")
        val onboardingCompleted = booleanPreferencesKey("onboarding_completed")
        val remindersEnabled = booleanPreferencesKey("reminders_enabled")
        val weightRemindersEnabled = booleanPreferencesKey("weight_reminders_enabled")
    }

    val profileFlow: Flow<ReadinessProfile> = context.roundFitPreferences.data.map { preferences ->
        ReadinessProfile(
            readiness = (preferences[Keys.readiness] ?: 3).coerceIn(1, 5),
            perceivedEffort = (preferences[Keys.perceivedEffort] ?: 5).coerceIn(1, 10),
            recoveryHours = (preferences[Keys.recoveryHours] ?: 12).coerceAtLeast(0),
            limitations = parseEnumSet(preferences[Keys.limitations], Limitation.entries),
            sessionMinutes = (preferences[Keys.sessionMinutes] ?: 15).takeIf { it in WorkoutDurations.options } ?: 15,
            goal = parseEnum(preferences[Keys.goal], TrainingGoal.entries, TrainingGoal.BALANCE),
        )
    }

    val onboardingFlow: Flow<OnboardingProfile> = context.roundFitPreferences.data.map { preferences ->
        OnboardingProfile(
            displayName = preferences[Keys.displayName].orEmpty(),
            age = (preferences[Keys.age] ?: 0).coerceIn(0, 120),
            weightKg = (preferences[Keys.weightKg] ?: 0f).coerceIn(0f, 500f),
            heightCm = (preferences[Keys.heightCm] ?: 0f).coerceIn(0f, 260f),
            objective = parseEnum(preferences[Keys.objective], TrainingGoal.entries, TrainingGoal.BALANCE),
            sportsExperience = (preferences[Keys.sportsExperience] ?: 1).coerceIn(1, 5),
            sedentaryMonths = (preferences[Keys.sedentaryMonths] ?: 0).coerceAtLeast(0),
            conditioning = (preferences[Keys.conditioning] ?: 2).coerceIn(1, 5),
            limitations = parseEnumSet(preferences[Keys.onboardingLimitations], Limitation.entries),
            healthConditions = preferences[Keys.healthConditions].orEmpty(),
            effortSymptoms = preferences[Keys.effortSymptoms].orEmpty(),
            impactPreference = parseEnum(preferences[Keys.impactPreference], ImpactPreference.entries, ImpactPreference.NO_JUMPING),
            spaceAvailable = preferences[Keys.spaceAvailable] ?: "Pequeno espaço",
            availableMinutes = (preferences[Keys.availableMinutes] ?: 15).takeIf { it in WorkoutDurations.options } ?: 15,
            weeklySessions = (preferences[Keys.weeklySessions] ?: 3).coerceIn(1, 7),
            selectedDays = parseDays(preferences[Keys.selectedDays]),
            preferredHour = (preferences[Keys.preferredHour] ?: 18).coerceIn(0, 23),
            equipment = preferences[Keys.equipment] ?: "Peso corporal",
            startDateEpochDay = preferences[Keys.startDateEpochDay] ?: 0,
            completed = preferences[Keys.onboardingCompleted] ?: false,
        )
    }

    suspend fun save(profile: ReadinessProfile) {
        context.roundFitPreferences.edit { preferences ->
            preferences[Keys.readiness] = profile.readiness
            preferences[Keys.perceivedEffort] = profile.perceivedEffort
            preferences[Keys.recoveryHours] = profile.recoveryHours
            preferences[Keys.sessionMinutes] = profile.sessionMinutes
            preferences[Keys.goal] = profile.goal.name
            preferences[Keys.limitations] = profile.limitations.joinToString(",") { it.name }
        }
    }

    suspend fun saveOnboarding(profile: OnboardingProfile) {
        context.roundFitPreferences.edit { preferences ->
            preferences[Keys.displayName] = profile.displayName
            preferences[Keys.age] = profile.age
            preferences[Keys.weightKg] = profile.weightKg
            preferences[Keys.heightCm] = profile.heightCm
            preferences[Keys.objective] = profile.objective.name
            preferences[Keys.sportsExperience] = profile.sportsExperience
            preferences[Keys.sedentaryMonths] = profile.sedentaryMonths
            preferences[Keys.conditioning] = profile.conditioning
            preferences[Keys.onboardingLimitations] = profile.limitations.joinToString(",") { it.name }
            preferences[Keys.healthConditions] = profile.healthConditions
            preferences[Keys.effortSymptoms] = profile.effortSymptoms
            preferences[Keys.impactPreference] = profile.impactPreference.name
            preferences[Keys.spaceAvailable] = profile.spaceAvailable
            preferences[Keys.availableMinutes] = profile.availableMinutes
            preferences[Keys.weeklySessions] = profile.weeklySessions
            preferences[Keys.selectedDays] = profile.selectedDays.sorted().joinToString(",")
            preferences[Keys.preferredHour] = profile.preferredHour
            preferences[Keys.equipment] = profile.equipment
            preferences[Keys.startDateEpochDay] = profile.startDateEpochDay.takeIf { it > 0 } ?: LocalDate.now().toEpochDay()
            preferences[Keys.onboardingCompleted] = profile.completed
        }
    }

    suspend fun saveReminderSettings(workoutEnabled: Boolean, weightEnabled: Boolean) {
        context.roundFitPreferences.edit { preferences ->
            preferences[Keys.remindersEnabled] = workoutEnabled
            preferences[Keys.weightRemindersEnabled] = weightEnabled
        }
    }

    suspend fun reminderSettings(): ReminderSettings = context.roundFitPreferences.data.map { preferences ->
        ReminderSettings(
            workoutEnabled = preferences[Keys.remindersEnabled] ?: false,
            weightEnabled = preferences[Keys.weightRemindersEnabled] ?: false,
            preferredHour = (preferences[Keys.preferredHour] ?: 18).coerceIn(0, 23),
        )
    }.first()

    private fun <T : Enum<T>> parseEnum(value: String?, values: List<T>, fallback: T): T =
        value?.let { raw -> values.firstOrNull { it.name == raw } } ?: fallback

    private fun <T : Enum<T>> parseEnumSet(value: String?, values: List<T>): Set<T> =
        value.orEmpty().split(',').mapNotNull { raw -> values.firstOrNull { it.name == raw } }.toSet()

    private fun parseDays(value: String?): Set<Int> {
        val days = value.orEmpty().split(',').mapNotNull { it.toIntOrNull() }.filter { it in 1..7 }.toSet()
        return days.ifEmpty { setOf(1, 3, 5) }
    }
}
