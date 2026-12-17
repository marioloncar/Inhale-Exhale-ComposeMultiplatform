package com.autogenie.inhaleexhale.feature.exercise

import com.autogenie.inhaleexhale.domain.trainings.model.Training

data class ExerciseUiState(
    val training: Training,
    val color: String,
    val isInfiniteCycle: Boolean,
)

/** Haptic feedback requested by the session; performed by the screen. */
enum class HapticCue { Light, Strong }
