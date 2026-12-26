package com.autogenie.inhaleexhale.domain.trainings.model

data class Training(
    val id: String,
    val name: String,
    val category: Category,
    val summary : String,
    val description: String,
    val cycles: Int,
    val steps: List<TrainingStep>,
    /** True for exercises created by AI for the user's mood. */
    val isGenerated: Boolean = false,
    /** True for exercises the user built themselves. */
    val isCustom: Boolean = false,
) {
    val cycleSeconds: Int get() = steps.sumOf { it.duration }
    val totalSeconds: Int get() = cycleSeconds * cycles
}

data class TrainingStep(
    val type: StepType,
    val duration: Int
)

enum class StepType {
    INHALE,
    EXHALE,
    HOLD
}

enum class Category {
    Sleep,
    StressRelief,
    Focus,
    Energy,
    QuickBreak
}
