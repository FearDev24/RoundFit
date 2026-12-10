package com.roundfit.data

data class OnboardingProfile(
    val displayName: String = "",
    val weeklySessions: Int = 3,
    val equipment: String = "Peso corporal",
    val completed: Boolean = false,
) {
    init { require(weeklySessions in 1..7) }
}
