package com.autogenie.inhaleexhale.data.trainings.source.remote

import com.autogenie.inhaleexhale.data.trainings.source.remote.dto.CatalogDto

private val STEP_TYPES = setOf("inhale", "exhale", "hold")
private val STEP_SECONDS = 1..60
private val CYCLES = 1..100

/**
 * A downloaded catalog replaces the current one only if every exercise in it can be played:
 * a mistake in the JSON file must not leave users with broken or empty exercises.
 */
internal fun CatalogDto.isUsable(): Boolean =
    trainings.isNotEmpty() &&
        trainings.map { it.id }.distinct().size == trainings.size &&
        trainings.all { training ->
            val types = training.steps.map { it.type }
            training.id.isNotBlank() &&
                training.name.isNotBlank() &&
                training.cycles in CYCLES &&
                "inhale" in types && "exhale" in types &&
                training.steps.all { it.type in STEP_TYPES && it.duration in STEP_SECONDS }
        }
