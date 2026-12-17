package com.autogenie.inhaleexhale.data.trainings.source.generator

import com.autogenie.inhaleexhale.domain.trainings.model.GeneratedExercise

/**
 * A data source that creates a training from a description of how the user feels.
 * Returns null when it can't (model unavailable, invalid output), so the next
 * generator in [FallbackExerciseGenerator] is tried.
 */
fun interface ExerciseGenerator {
    suspend fun generate(mood: String): GeneratedExercise?
}

const val GENERATED_TRAINING_ID_PREFIX = "ai_"
