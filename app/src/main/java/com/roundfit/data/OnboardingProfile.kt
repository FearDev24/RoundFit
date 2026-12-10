package com.roundfit.data

import com.roundfit.domain.TrainingGoal
import com.roundfit.domain.WorkoutDurations

enum class ImpactPreference {
    ANY,
    LOW_ONLY,
    NO_JUMPING,
}

enum class TriageStatus {
    READY,
    CAUTION,
    STOP_AND_SEEK_CARE,
}

/**
 * Local-only onboarding data. Health fields are intentionally never indexed by the project RAG.
 * This is a conservative screening aid, not a diagnosis or medical clearance.
 */
data class OnboardingProfile(
    val displayName: String = "",
    val age: Int = 0,
    val weightKg: Float = 0f,
    val heightCm: Float = 0f,
    val objective: TrainingGoal = TrainingGoal.BALANCE,
    val sportsExperience: Int = 1,
    val sedentaryMonths: Int = 0,
    val conditioning: Int = 2,
    val limitations: Set<Limitation> = emptySet(),
    val healthConditions: String = "",
    val effortSymptoms: String = "",
    val impactPreference: ImpactPreference = ImpactPreference.NO_JUMPING,
    val spaceAvailable: String = "Pequeno espaço",
    val availableMinutes: Int = 15,
    val weeklySessions: Int = 3,
    val selectedDays: Set<Int> = setOf(1, 3, 5),
    val preferredHour: Int = 18,
    val equipment: String = "Peso corporal",
    val startDateEpochDay: Long = 0,
    val completed: Boolean = false,
) {
    init {
        require(age in 0..120)
        require(weightKg in 0f..500f)
        require(heightCm in 0f..260f)
        require(sportsExperience in 1..5)
        require(sedentaryMonths >= 0)
        require(conditioning in 1..5)
        require(availableMinutes in WorkoutDurations.options)
        require(weeklySessions in 1..7)
        require(selectedDays.all { it in 1..7 })
        require(preferredHour in 0..23)
    }

    val triageStatus: TriageStatus
        get() {
            val symptoms = effortSymptoms.lowercase()
            val redFlags = listOf(
                "dor no peito", "pressão no peito", "pressao no peito", "desmaio",
                "confusão", "confusao", "falta de ar intensa", "falta de ar incomum",
                "falta de ar", "tontura", "vertigem", "palpitação", "palpitacao",
            )
            return when {
                redFlags.any { it in symptoms } -> TriageStatus.STOP_AND_SEEK_CARE
                healthConditions.isNotBlank() || effortSymptoms.isNotBlank() || conditioning <= 1 -> TriageStatus.CAUTION
                else -> TriageStatus.READY
            }
        }

    val triageMessage: String
        get() = when (triageStatus) {
            TriageStatus.READY -> "Comece leve e aumente aos poucos conforme sua resposta."
            TriageStatus.CAUTION -> "Use baixa intensidade, observe sua resposta e converse com um profissional se tiver dúvidas."
            TriageStatus.STOP_AND_SEEK_CARE -> "Interrompa o esforço e procure atendimento profissional. O Round Fit não fará progressão neste estado."
        }
}
