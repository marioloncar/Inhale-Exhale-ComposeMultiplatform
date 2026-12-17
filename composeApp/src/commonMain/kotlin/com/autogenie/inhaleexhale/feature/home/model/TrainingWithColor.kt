package com.autogenie.inhaleexhale.feature.home.model

import com.autogenie.inhaleexhale.domain.trainings.model.Training

/** A training paired with the theme color used to display it. */
data class TrainingWithColor(
    val training: Training,
    val color: String,
)

/**
 * Assigns theme colors by position so each training keeps the same color on every
 * screen. Call it on the full list before filtering.
 */
fun List<Training>.withThemeColors(colors: List<String>): List<TrainingWithColor> =
    mapIndexed { index, training ->
        TrainingWithColor(training = training, color = colors[index % colors.size])
    }
