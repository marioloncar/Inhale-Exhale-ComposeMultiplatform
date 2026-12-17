package com.autogenie.inhaleexhale.data.trainings

import com.autogenie.inhaleexhale.data.trainings.mapper.toDomain
import com.autogenie.inhaleexhale.data.trainings.mapper.toDto
import com.autogenie.inhaleexhale.data.trainings.source.generator.ExerciseGenerator
import com.autogenie.inhaleexhale.data.trainings.source.local.GeneratedTrainingsLocalSource
import com.autogenie.inhaleexhale.data.trainings.source.local.TrainingsLocalSource
import com.autogenie.inhaleexhale.data.trainings.source.local.dto.TrainingDto
import com.autogenie.inhaleexhale.domain.trainings.TrainingsRepository
import com.autogenie.inhaleexhale.domain.trainings.model.Category
import com.autogenie.inhaleexhale.domain.trainings.model.GeneratedExercise
import com.autogenie.inhaleexhale.domain.trainings.model.Training
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

class TrainingsRepositoryImpl(
    private val localSource: TrainingsLocalSource,
    private val generatedSource: GeneratedTrainingsLocalSource,
    private val generator: ExerciseGenerator,
) : TrainingsRepository {

    override fun trainings(): Flow<List<Training>> = combine(
        flow { emit(localSource.fetchTrainings().map(TrainingDto::toDomain)) },
        generatedSource.observeTrainings().map { it.map(TrainingDto::toDomain) },
    ) { builtIn, generated -> generated + builtIn }

    override fun training(id: String): Flow<Training?> = trainings()
        .map { trainings -> trainings.find { it.id == id } }

    override fun categories(): Flow<List<Category>> = trainings()
        .map { trainings -> trainings.map { it.category }.distinct() }

    override suspend fun generateTraining(mood: String): GeneratedExercise? {
        val result = generator.generate(mood) ?: return null
        // Rule-based results are existing built-in trainings, so only new ones are saved.
        if (result.source == GeneratedExercise.Source.OnDeviceAi) {
            generatedSource.save(result.training.toDto())
        }
        return result
    }
}
