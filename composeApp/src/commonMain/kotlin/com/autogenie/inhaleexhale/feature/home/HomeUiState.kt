package com.autogenie.inhaleexhale.feature.home

import com.autogenie.inhaleexhale.core.ui.model.TrainingWithColor
import com.autogenie.inhaleexhale.domain.trainings.model.Category

data class HomeUiState(
    val moodCategories: List<Category> = emptyList(),
    val trainings: List<TrainingWithColor> = emptyList(),
    val selectedCategory: Category? = null,
    val isGenerating: Boolean = false,
    val generationMessage: String? = null,
    /** One-shot event: id of a generated exercise the screen should open. */
    val generatedExerciseId: String? = null,
)
