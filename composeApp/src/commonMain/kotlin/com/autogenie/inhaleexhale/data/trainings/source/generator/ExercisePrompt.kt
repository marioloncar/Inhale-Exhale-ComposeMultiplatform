package com.autogenie.inhaleexhale.data.trainings.source.generator

import com.autogenie.inhaleexhale.domain.trainings.model.MAX_MOOD_LENGTH

/**
 * Prompt shared by every LLM-backed generator. Kept short because on-device models
 * have small context windows. The output is never trusted: [GeneratedTrainingParser]
 * validates and clamps it.
 */
object ExercisePrompt {

    fun build(mood: String): String {
        val sanitizedMood = mood
            .replace("\"", "'")
            .replace("\n", " ")
            .trim()
            .take(MAX_MOOD_LENGTH)

        return """
            You create safe breathing exercises. Reply with ONLY a JSON object and no other text.
            Format:
            {"name":"Short title","category":"Sleep|Stress Relief|Focus|Energy|Quick Break","summary":"At most 8 words","description":"Two sentences explaining why it helps.","cycles":4,"steps":[{"type":"inhale","duration":4},{"type":"exhale","duration":6}]}
            Rules: step type is inhale, exhale or hold. Durations are whole seconds from 1 to 10. Holds are at most 7 seconds. Use 2 to 5 steps. Longer exhales calm the body, shorter exhales energize it.
            How the user feels: "$sanitizedMood"
        """.trimIndent()
    }
}
