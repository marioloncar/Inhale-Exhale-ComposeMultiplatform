package com.autogenie.inhaleexhale.data.trainings.source.generator

import com.autogenie.inhaleexhale.data.trainings.source.generator.ExerciseGenerator
import com.autogenie.inhaleexhale.data.trainings.source.generator.GENERATED_TRAINING_ID_PREFIX
import com.autogenie.inhaleexhale.domain.trainings.model.Category
import com.autogenie.inhaleexhale.domain.trainings.model.GeneratedExercise
import com.autogenie.inhaleexhale.domain.trainings.model.Training

/**
 * Last-resort generator that works on every device and offline: matches keywords in
 * the user's text to a category and returns a built-in exercise from it.
 */
class RuleBasedExerciseGenerator(
    private val builtInTrainings: suspend () -> List<Training>,
) : ExerciseGenerator {

    override suspend fun generate(mood: String): GeneratedExercise? {
        val category = categoryFor(mood)
        val match = builtInTrainings()
            .filterNot { it.id.startsWith(GENERATED_TRAINING_ID_PREFIX) }
            .firstOrNull { it.category == category }
            ?: return null

        return GeneratedExercise(training = match, source = GeneratedExercise.Source.RuleBased)
    }

    companion object {
        // Checked in order: the first category with a matching keyword wins.
        private val keywords: List<Pair<Category, List<String>>> = listOf(
            Category.Sleep to listOf("sleep", "insomnia", "bed", "night", "can't rest"),
            Category.StressRelief to listOf(
                "anx", "stress", "panic", "nervous", "worr", "overwhelm", "angry", "upset", "scared",
            ),
            Category.Focus to listOf("focus", "study", "exam", "concentrat", "distract", "work", "meeting"),
            Category.Energy to listOf("tired", "sluggish", "sleepy", "energy", "wake", "morning", "lazy", "exhaust"),
            Category.QuickBreak to listOf("break", "quick", "minute", "pause", "reset"),
        )

        fun categoryFor(mood: String): Category {
            val text = mood.lowercase()
            return keywords.firstOrNull { (_, words) -> words.any { it in text } }?.first
                ?: Category.StressRelief
        }
    }
}
