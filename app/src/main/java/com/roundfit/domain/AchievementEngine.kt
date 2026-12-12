package com.roundfit.domain

import com.roundfit.data.WorkoutRecordEntity

data class AchievementDefinition(
    val id: String,
    val title: String,
    val description: String,
    val symbol: String,
)

object AchievementEngine {
    val all = listOf(
        AchievementDefinition("first-session", "Primeiro passo", "Conclua seu primeiro treino.", "★"),
        AchievementDefinition("first-week", "Semana presente", "Conclua pelo menos três sessões em uma semana.", "●"),
        AchievementDefinition("ten-sessions", "Ritmo criado", "Conclua dez sessões.", "◆"),
        AchievementDefinition("thirty-sessions", "Constância", "Conclua trinta sessões.", "✦"),
        AchievementDefinition("steady-progress", "Evolução gradual", "Complete três sessões sem sinais negativos de segurança.", "↗"),
        AchievementDefinition("plan-respect", "Plano respeitado", "Conclua três sessões sem abandonar uma sessão iniciada.", "✓"),
        AchievementDefinition("return-after-pause", "De volta", "Retorne depois de uma sessão interrompida.", "↺"),
    )

    fun unlocked(records: List<WorkoutRecordEntity>): Set<String> {
        val completed = records.filter { it.completed }
        val result = linkedSetOf<String>()
        if (completed.isNotEmpty()) result += "first-session"
        if (completed.groupBy { java.time.Instant.ofEpochMilli(it.startedAtEpochMs).atZone(java.time.ZoneId.systemDefault()).toLocalDate().with(java.time.DayOfWeek.MONDAY) }.values.any { it.size >= 3 }) result += "first-week"
        if (completed.size >= 10) result += "ten-sessions"
        if (completed.size >= 30) result += "thirty-sessions"
        if (completed.take(3).size == 3 && completed.take(3).none { it.painReported || it.excessiveFatigue || it.feltUnwell }) result += "steady-progress"
        if (completed.size >= 3 && records.none { !it.completed }) result += "plan-respect"
        val lastInterrupted = records.indexOfFirst { !it.completed }
        if (lastInterrupted >= 0 && records.take(lastInterrupted).any { it.completed }) result += "return-after-pause"
        return result
    }
}
