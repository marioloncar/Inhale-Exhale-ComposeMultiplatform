package com.autogenie.inhaleexhale.data.trainings.source

import com.autogenie.inhaleexhale.data.trainings.source.model.TrainingDto

interface TrainingsLocalSource {

    suspend fun fetchTrainings(): List<TrainingDto>

    suspend fun fetchTraining(id: String): TrainingDto?
}
