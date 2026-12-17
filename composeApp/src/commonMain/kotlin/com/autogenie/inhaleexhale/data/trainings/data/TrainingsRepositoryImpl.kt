package com.autogenie.inhaleexhale.data.trainings.data

import com.autogenie.inhaleexhale.data.trainings.data.source.remote.TrainingsRemoteSource
import com.autogenie.inhaleexhale.data.trainings.data.source.remote.model.CategoryDto
import com.autogenie.inhaleexhale.data.trainings.data.source.remote.model.StepDto
import com.autogenie.inhaleexhale.data.trainings.data.source.remote.model.TrainingDto
import com.autogenie.inhaleexhale.data.trainings.domain.TrainingsRepository
import com.autogenie.inhaleexhale.data.trainings.domain.model.Category
import com.autogenie.inhaleexhale.data.trainings.domain.model.StepType
import com.autogenie.inhaleexhale.data.trainings.domain.model.Training
import com.autogenie.inhaleexhale.data.trainings.domain.model.TrainingStep
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class TrainingsRepositoryImpl(
    val trainingsRemoteSource: TrainingsRemoteSource
) : TrainingsRepository {

    private val generatedTrainings = MutableStateFlow<List<Training>>(emptyList())

    override fun trainings(): Flow<List<Training>> = combine(
        flow { emit(trainingsRemoteSource.fetchTrainings().map(TrainingDto::toDomain)) },
        generatedTrainings,
    ) { builtIn, generated -> generated + builtIn }

    override fun training(id: String): Flow<Training?> = trainings()
        .map { trainings -> trainings.find { it.id == id } }

    override fun addTraining(training: Training) {
        generatedTrainings.update { current -> listOf(training) + current.filterNot { it.id == training.id } }
    }

    override fun categories(): Flow<List<Category>> = trainings()
        .map { trainings ->
            trainings
                .map { training -> training.category }
                .distinct()
                .toList()
        }
}

private fun TrainingDto.toDomain(): Training = Training(
    id = id,
    name = name,
    summary = summary,
    category = category.toDomain(),
    description = description,
    cycles = cycles,
    steps = steps.map { it.toDomain() }
)

private fun StepDto.toDomain(): TrainingStep = TrainingStep(
    type = StepType.valueOf(type.uppercase()),
    duration = duration
)

private fun CategoryDto.toDomain(): Category = when (this) {
    CategoryDto.Sleep -> Category.Sleep
    CategoryDto.StressRelief -> Category.StressRelief
    CategoryDto.Focus -> Category.Focus
    CategoryDto.Energy -> Category.Energy
    CategoryDto.QuickBreak -> Category.QuickBreak
}
