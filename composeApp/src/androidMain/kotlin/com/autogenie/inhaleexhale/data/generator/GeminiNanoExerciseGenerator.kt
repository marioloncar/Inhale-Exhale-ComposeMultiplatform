package com.autogenie.inhaleexhale.data.generator

import com.autogenie.inhaleexhale.data.generator.data.ExercisePrompt
import com.autogenie.inhaleexhale.data.generator.data.GeneratedTrainingParser
import com.autogenie.inhaleexhale.data.generator.domain.ExerciseGenerator
import com.autogenie.inhaleexhale.data.generator.domain.GeneratedExercise
import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.prompt.Generation
import com.google.mlkit.genai.prompt.TextPart
import com.google.mlkit.genai.prompt.generateContentRequest

/**
 * Runs Gemini Nano on the device through the ML Kit GenAI Prompt API.
 * Free, private and offline, but only available on supported devices. Returns null
 * otherwise, so [com.autogenie.inhaleexhale.data.generator.data.FallbackExerciseGenerator]
 * moves on to the next generator.
 */
class GeminiNanoExerciseGenerator : ExerciseGenerator {

    private val model by lazy { Generation.getClient() }

    override suspend fun generate(mood: String): GeneratedExercise? {
        if (model.checkStatus() != FeatureStatus.AVAILABLE) return null

        val response = model.generateContent(
            generateContentRequest(TextPart(ExercisePrompt.build(mood))) {
                temperature = 0.4f
                maxOutputTokens = 400
            }
        )
        val text = response.candidates.firstOrNull()?.text ?: return null
        val training = GeneratedTrainingParser.parse(text) ?: return null

        return GeneratedExercise(training = training, source = GeneratedExercise.Source.OnDeviceAi)
    }
}
