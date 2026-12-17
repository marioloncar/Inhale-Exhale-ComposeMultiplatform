package com.autogenie.inhaleexhale.data.generator.domain

import com.autogenie.inhaleexhale.data.trainings.domain.model.Training

/**
 * Turns a free-text description of how the user feels into a breathing exercise.
 * Implementations return null when they can't produce a result (model unavailable,
 * invalid output), so callers can fall back to the next generator.
 */
fun interface ExerciseGenerator {
    suspend fun generate(mood: String): GeneratedExercise?
}

data class GeneratedExercise(
    val training: Training,
    val source: Source,
) {
    enum class Source {
        /** A new exercise created by an on-device model. */
        OnDeviceAi,

        /** An existing built-in exercise picked by keyword matching. */
        RuleBased,
    }
}

const val GENERATED_TRAINING_ID_PREFIX = "ai_"

const val MAX_MOOD_LENGTH = 200
