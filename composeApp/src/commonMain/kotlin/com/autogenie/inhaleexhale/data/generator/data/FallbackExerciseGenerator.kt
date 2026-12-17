package com.autogenie.inhaleexhale.data.generator.data

import com.autogenie.inhaleexhale.data.generator.domain.ExerciseGenerator
import com.autogenie.inhaleexhale.data.generator.domain.GeneratedExercise
import kotlin.coroutines.cancellation.CancellationException

/**
 * Tries each generator in order (e.g. on-device AI, then rule-based) and returns the
 * first result. A failing generator never breaks the feature; it just falls through.
 */
class FallbackExerciseGenerator(
    private val generators: List<ExerciseGenerator>,
) : ExerciseGenerator {

    override suspend fun generate(mood: String): GeneratedExercise? {
        for (generator in generators) {
            val result = try {
                generator.generate(mood)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                null
            }
            if (result != null) return result
        }
        return null
    }
}
