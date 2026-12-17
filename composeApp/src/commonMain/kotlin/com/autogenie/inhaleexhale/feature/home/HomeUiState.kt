package com.autogenie.inhaleexhale.feature.home

import com.autogenie.inhaleexhale.domain.model.Category
import com.autogenie.inhaleexhale.domain.model.Training

data class HomeUiState(
    val moodCategories: List<Category> = emptyList(),
    val trainings: List<TrainingWithColor> = emptyList(),
    val selectedCategory: Category? = null,
    val isGenerating: Boolean = false,
    val generationMessage: String? = null,
    /** One-shot event: id of a generated exercise the screen should open. */
    val generatedExerciseId: String? = null,
)

/** A training paired with the theme color used to display it. */
data class TrainingWithColor(
    val training: Training,
    val color: String,
)
