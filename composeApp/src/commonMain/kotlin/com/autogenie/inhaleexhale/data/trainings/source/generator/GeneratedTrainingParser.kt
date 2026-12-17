package com.autogenie.inhaleexhale.data.trainings.source.generator

import com.autogenie.inhaleexhale.data.trainings.source.generator.GENERATED_TRAINING_ID_PREFIX
import com.autogenie.inhaleexhale.data.trainings.source.local.dto.StepDto
import com.autogenie.inhaleexhale.domain.trainings.model.Category
import com.autogenie.inhaleexhale.domain.trainings.model.StepType
import com.autogenie.inhaleexhale.domain.trainings.model.Training
import com.autogenie.inhaleexhale.domain.trainings.model.TrainingStep
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.random.Random

/**
 * Parses raw LLM output into a [Training] and enforces safety limits.
 * Models can return malformed JSON, extra text, or unsafe values (e.g. 30 second holds),
 * so everything is validated and clamped here instead of trusting the model.
 */
object GeneratedTrainingParser {

    const val MIN_STEP_SECONDS = 1
    const val MAX_STEP_SECONDS = 10
    const val MAX_HOLD_SECONDS = 7
    const val MAX_STEPS = 6
    const val MAX_CYCLES = 20
    const val MAX_SESSION_SECONDS = 600

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    fun parse(raw: String, id: String = newId()): Training? {
        val jsonObject = extractJsonObject(raw) ?: return null
        val dto = runCatching { json.decodeFromString<AiTrainingDto>(jsonObject) }.getOrNull()
            ?: return null

        val steps = dto.steps
            .take(MAX_STEPS)
            .mapNotNull { it.toSafeStep() }

        if (steps.none { it.type == StepType.INHALE } || steps.none { it.type == StepType.EXHALE }) {
            return null
        }

        val cycleSeconds = steps.sumOf { it.duration }
        val cycles = dto.cycles
            .coerceIn(1, MAX_CYCLES)
            .coerceAtMost(MAX_SESSION_SECONDS / cycleSeconds)
            .coerceAtLeast(1)

        return Training(
            id = id,
            name = dto.name.clean(maxLength = 40).ifBlank { "Custom Breath" },
            category = parseCategory(dto.category),
            summary = dto.summary.clean(maxLength = 80).ifBlank { "Created for how you feel right now." },
            description = dto.description.clean(maxLength = 400),
            cycles = cycles,
            steps = steps,
            isGenerated = true,
        )
    }

    fun newId(): String = GENERATED_TRAINING_ID_PREFIX + Random.nextInt(0, Int.MAX_VALUE).toString(36)

    private fun extractJsonObject(raw: String): String? {
        val start = raw.indexOf('{')
        val end = raw.lastIndexOf('}')
        return if (start in 0 until end) raw.substring(start, end + 1) else null
    }

    private fun StepDto.toSafeStep(): TrainingStep? {
        val stepType = StepType.entries.find { it.name.equals(type.trim(), ignoreCase = true) }
            ?: return null
        val maxSeconds = if (stepType == StepType.HOLD) MAX_HOLD_SECONDS else MAX_STEP_SECONDS
        return TrainingStep(type = stepType, duration = duration.coerceIn(MIN_STEP_SECONDS, maxSeconds))
    }

    private fun parseCategory(value: String): Category {
        val normalized = value.replace(" ", "").trim()
        return Category.entries.find { it.name.equals(normalized, ignoreCase = true) }
            ?: Category.StressRelief
    }

    private fun String.clean(maxLength: Int): String = trim().replace(Regex("\\s+"), " ").take(maxLength)
}

@Serializable
private data class AiTrainingDto(
    val name: String = "",
    val category: String = "",
    val summary: String = "",
    val description: String = "",
    val cycles: Int = 4,
    val steps: List<StepDto> = emptyList(),
)
