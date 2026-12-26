package com.autogenie.inhaleexhale.data.trainings.source.local

import com.autogenie.inhaleexhale.data.trainings.source.local.dto.TrainingDto

/** The catalog bundled with the app: used until the first successful download, and offline. */
interface TrainingsLocalSource {

    suspend fun fetchTrainings(): List<TrainingDto>

    suspend fun fetchTraining(id: String): TrainingDto?
}
