package com.autogenie.inhaleexhale.feature.exercise

import com.autogenie.inhaleexhale.domain.model.Training

data class ExerciseUiState(
    val training: Training,
    val color: String,
    val isInfiniteCycle: Boolean
)