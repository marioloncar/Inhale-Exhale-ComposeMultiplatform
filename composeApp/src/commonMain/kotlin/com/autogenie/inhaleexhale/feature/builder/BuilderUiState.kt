package com.autogenie.inhaleexhale.feature.builder

import com.autogenie.inhaleexhale.domain.trainings.CustomExercise
import com.autogenie.inhaleexhale.domain.trainings.model.Category
import com.autogenie.inhaleexhale.domain.trainings.model.Training

/** The four phases of one cycle, in order. */
enum class BuilderPhase(val label: String, val range: IntRange) {
    Inhale("Inhale", CustomExercise.BREATH_SECONDS),
    HoldIn("Hold", CustomExercise.HOLD_SECONDS),
    Exhale("Exhale", CustomExercise.BREATH_SECONDS),
    HoldOut("Hold", CustomExercise.HOLD_SECONDS),
}

data class BuilderUiState(
    val id: String = "",
    val name: String = "",
    val category: Category = Category.Focus,
    val seconds: Map<BuilderPhase, Int> = mapOf(
        BuilderPhase.Inhale to 4,
        BuilderPhase.HoldIn to 4,
        BuilderPhase.Exhale to 4,
        BuilderPhase.HoldOut to 4,
    ),
    val cycles: Int = 6,
    /** Theme color the exercise will have on Home. */
    val color: String = "#FF3DB86F",
    /** True once an existing exercise has loaded, or immediately for a new one. */
    val isLoaded: Boolean = false,
    /** One-shot events for the screen. */
    val savedExerciseId: String? = null,
    val isDeleted: Boolean = false,
) {
    val isEditing: Boolean get() = id.isNotEmpty()

    /** The exercise as it will be saved, used for the live preview. */
    val training: Training
        get() = CustomExercise.build(
            id = id,
            name = name,
            category = category,
            inhale = seconds.getValue(BuilderPhase.Inhale),
            holdAfterInhale = seconds.getValue(BuilderPhase.HoldIn),
            exhale = seconds.getValue(BuilderPhase.Exhale),
            holdAfterExhale = seconds.getValue(BuilderPhase.HoldOut),
            cycles = cycles,
        )
}
