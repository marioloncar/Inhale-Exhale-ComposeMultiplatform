package com.autogenie.inhaleexhale.domain.trainings

import com.autogenie.inhaleexhale.domain.trainings.model.Category
import com.autogenie.inhaleexhale.domain.trainings.model.StepType
import com.autogenie.inhaleexhale.domain.trainings.model.Training
import com.autogenie.inhaleexhale.domain.trainings.model.TrainingStep

/** Rules for exercises the user builds: one cycle is inhale, hold, exhale, hold. */
object CustomExercise {

    const val MAX_NAME_LENGTH = 30
    const val DEFAULT_NAME = "My exercise"

    /** Inhale and exhale need at least a second; holds can be skipped with 0. */
    val BREATH_SECONDS = 1..20
    val HOLD_SECONDS = 0..20
    val CYCLES = 1..50

    /** Builds the exercise, clamping values to the allowed ranges and leaving out 0 s holds. */
    fun build(
        id: String,
        name: String,
        category: Category,
        inhale: Int,
        holdAfterInhale: Int,
        exhale: Int,
        holdAfterExhale: Int,
        cycles: Int,
    ): Training {
        val steps = listOf(
            TrainingStep(StepType.INHALE, inhale.coerceIn(BREATH_SECONDS)),
            TrainingStep(StepType.HOLD, holdAfterInhale.coerceIn(HOLD_SECONDS)),
            TrainingStep(StepType.EXHALE, exhale.coerceIn(BREATH_SECONDS)),
            TrainingStep(StepType.HOLD, holdAfterExhale.coerceIn(HOLD_SECONDS)),
        ).filter { it.duration > 0 }
        val rhythm = steps.joinToString("-") { it.duration.toString() }

        return Training(
            id = id,
            name = name.trim().take(MAX_NAME_LENGTH).ifBlank { DEFAULT_NAME },
            category = category,
            summary = "Your own $rhythm rhythm",
            description = steps.joinToString(", ") { "${it.type.label} ${it.duration} s" } +
                ", repeated ${cycles.coerceIn(CYCLES)} times.",
            cycles = cycles.coerceIn(CYCLES),
            steps = steps,
            isCustom = true,
        )
    }

    private val StepType.label: String
        get() = when (this) {
            StepType.INHALE -> "Inhale"
            StepType.HOLD -> "hold"
            StepType.EXHALE -> "exhale"
        }
}
