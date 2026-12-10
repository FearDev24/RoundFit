package com.roundfit.data

enum class Impact {
    LOW,
    MEDIUM,
    HIGH,
}

/**
 * Conservative metadata used to exclude movements when a user reports a limitation.
 * An empty set means that no specific contraindication is encoded; it does not mean
 * that the movement is medically safe for every person.
 */
enum class Limitation {
    KNEE,
    WRIST,
    BACK,
    SHOULDER,
    ANKLE,
    IMPACT,
}

data class Exercise(
    val id: String,
    val name: String,
    val instructions: String,
    val category: String,
    val difficulty: Int,
    val impact: Impact,
    val muscles: List<String>,
    val restrictions: Set<Limitation>,
)

