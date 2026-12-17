package com.autogenie.inhaleexhale.data.trainings.source.local

import com.autogenie.inhaleexhale.data.trainings.source.local.dto.TrainingDto

interface TrainingsLocalSource {

    suspend fun fetchTrainings(): List<TrainingDto>

    suspend fun fetchTraining(id: String): TrainingDto?
}
