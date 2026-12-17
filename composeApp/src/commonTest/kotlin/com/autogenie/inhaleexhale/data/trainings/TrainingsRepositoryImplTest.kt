package com.autogenie.inhaleexhale.data.trainings

import com.autogenie.inhaleexhale.data.trainings.mapper.toDomain
import com.autogenie.inhaleexhale.data.trainings.source.generator.ExerciseGenerator
import com.autogenie.inhaleexhale.data.trainings.source.local.GeneratedTrainingsLocalSource
import com.autogenie.inhaleexhale.data.trainings.source.local.TrainingsLocalSource
import com.autogenie.inhaleexhale.data.trainings.source.local.dto.CategoryDto
import com.autogenie.inhaleexhale.data.trainings.source.local.dto.StepDto
import com.autogenie.inhaleexhale.data.trainings.source.local.dto.TrainingDto
import com.autogenie.inhaleexhale.domain.trainings.model.GeneratedExercise
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TrainingsRepositoryImplTest {

    private val builtIn = dto("box")
    private val localSource = object : TrainingsLocalSource {
        override suspend fun fetchTrainings() = listOf(builtIn)
        override suspend fun fetchTraining(id: String) = builtIn.takeIf { it.id == id }
    }
    private val generatedSource = FakeGeneratedSource()

    private fun repository(generator: ExerciseGenerator) =
        TrainingsRepositoryImpl(localSource, generatedSource, generator)

    @Test
    fun savesAiGeneratedTrainingAndListsItFirst() = runTest {
        val generated = dto("ai_1").toDomain()
        val repository = repository { GeneratedExercise(generated, GeneratedExercise.Source.OnDeviceAi) }

        repository.generateTraining("calm")

        assertEquals(listOf("ai_1", "box"), repository.trainings().first().map { it.id })
        assertEquals(generated, repository.training("ai_1").first())
    }

    @Test
    fun doesNotSaveRuleBasedPick() = runTest {
        val repository = repository { GeneratedExercise(builtIn.toDomain(), GeneratedExercise.Source.RuleBased) }

        repository.generateTraining("calm")

        assertEquals(listOf("box"), repository.trainings().first().map { it.id })
    }

    @Test
    fun returnsNullWhenNothingGenerated() = runTest {
        assertNull(repository { null }.generateTraining("calm"))
        assertEquals(emptyList(), generatedSource.trainings.value)
    }

    private class FakeGeneratedSource : GeneratedTrainingsLocalSource {
        val trainings = MutableStateFlow<List<TrainingDto>>(emptyList())
        override fun observeTrainings(): Flow<List<TrainingDto>> = trainings
        override suspend fun save(training: TrainingDto) = trainings.update { listOf(training) + it }
    }

    private fun dto(id: String) = TrainingDto(
        id = id,
        name = id,
        category = CategoryDto.Focus,
        summary = "",
        description = "",
        cycles = 3,
        steps = listOf(StepDto("inhale", 4), StepDto("exhale", 4)),
    )
}
