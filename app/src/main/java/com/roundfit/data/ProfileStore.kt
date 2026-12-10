package com.roundfit.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.roundfit.domain.ReadinessProfile
import com.roundfit.domain.TrainingGoal
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.roundFitPreferences by preferencesDataStore(name = "round_fit_preferences")

class ProfileStore(private val context: Context) {
    private object Keys {
        val readiness = intPreferencesKey("readiness")
        val perceivedEffort = intPreferencesKey("perceived_effort")
        val recoveryHours = intPreferencesKey("recovery_hours")
        val sessionMinutes = intPreferencesKey("session_minutes")
        val goal = stringPreferencesKey("goal")
        val limitations = stringPreferencesKey("limitations")
        val displayName = stringPreferencesKey("display_name")
        val weeklySessions = intPreferencesKey("weekly_sessions")
        val equipment = stringPreferencesKey("equipment")
        val onboardingCompleted = booleanPreferencesKey("onboarding_completed")
    }

    val profileFlow: Flow<ReadinessProfile> = context.roundFitPreferences.data.map { preferences ->
        ReadinessProfile(
            readiness = (preferences[Keys.readiness] ?: 3).coerceIn(1, 5),
            perceivedEffort = (preferences[Keys.perceivedEffort] ?: 5).coerceIn(1, 10),
            recoveryHours = (preferences[Keys.recoveryHours] ?: 12).coerceAtLeast(0),
            limitations = preferences[Keys.limitations].orEmpty().split(',').mapNotNull { value ->
                value.takeIf { it.isNotBlank() }?.let { runCatching { Limitation.valueOf(it) }.getOrNull() }
            }.toSet(),
            sessionMinutes = (preferences[Keys.sessionMinutes] ?: 15).takeIf { it in com.roundfit.domain.WorkoutDurations.options } ?: 15,
            goal = preferences[Keys.goal]?.let { runCatching { TrainingGoal.valueOf(it) }.getOrNull() } ?: TrainingGoal.BALANCE,
        )
    }

    val onboardingFlow: Flow<OnboardingProfile> = context.roundFitPreferences.data.map { preferences ->
        OnboardingProfile(
            displayName = preferences[Keys.displayName].orEmpty(),
            weeklySessions = (preferences[Keys.weeklySessions] ?: 3).coerceIn(1, 7),
            equipment = preferences[Keys.equipment] ?: "Peso corporal",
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
            preferences[Keys.weeklySessions] = profile.weeklySessions
            preferences[Keys.equipment] = profile.equipment
            preferences[Keys.onboardingCompleted] = profile.completed
        }
    }
}
