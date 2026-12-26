package com.autogenie.inhaleexhale.data.trainings.source.remote.dto

import com.autogenie.inhaleexhale.data.trainings.source.local.dto.TrainingDto
import kotlinx.serialization.Serializable

/** The exercise catalog as served by the backend. [version] only goes up. */
@Serializable
data class CatalogDto(
    val version: Int,
    val trainings: List<TrainingDto>,
)
