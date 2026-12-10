package com.roundfit.data

enum class Impact {
    LOW,
    MEDIUM,
    HIGH,
}

data class Exercise(
    val id: String,
    val name: String,
    val instructions: String,
    val category: String,
    val difficulty: Int,
    val impact: Impact,
    val muscles: List<String>,
)

