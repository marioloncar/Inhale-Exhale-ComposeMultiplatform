package com.autogenie.inhaleexhale.data.trainings

import com.autogenie.inhaleexhale.data.trainings.mapper.toDomain
import com.autogenie.inhaleexhale.data.trainings.source.generator.ExerciseGenerator
import com.autogenie.inhaleexhale.data.trainings.source.local.CatalogCache
import com.autogenie.inhaleexhale.data.trainings.source.local.CustomTrainingsLocalSource
import com.autogenie.inhaleexhale.data.trainings.source.local.GeneratedTrainingsLocalSource
import com.autogenie.inhaleexhale.data.trainings.source.local.TrainingsLocalSource
import com.autogenie.inhaleexhale.data.trainings.source.local.dto.CategoryDto
import com.autogenie.inhaleexhale.data.trainings.source.local.dto.StepDto
import com.autogenie.inhaleexhale.data.trainings.source.local.dto.TrainingDto
import com.autogenie.inhaleexhale.data.trainings.source.remote.TrainingsRemoteSource
import com.autogenie.inhaleexhale.data.trainings.source.remote.dto.CatalogDto
import com.autogenie.inhaleexhale.domain.trainings.CustomExercise
import com.autogenie.inhaleexhale.domain.trainings.model.Category
import com.autogenie.inhaleexhale.domain.trainings.model.GeneratedExercise
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TrainingsRepositoryImplTest {

    private val builtIn = dto("box")
    private val localSource = object : TrainingsLocalSource {
        override suspend fun fetchTrainings() = listOf(builtIn)
        override suspend fun fetchTraining(id: String) = builtIn.takeIf { it.id == id }
    }
    private val generatedSource = FakeGeneratedSource()
    private val customSource = FakeCustomSource()
    private val catalogCache = FakeCatalogCache()

    /** What the backend returns; null simulates a network error. */
    private var remoteCatalog: CatalogDto? = null
    private val remoteSource = TrainingsRemoteSource { remoteCatalog ?: error("offline") }

    private fun repository(generator: ExerciseGenerator = ExerciseGenerator { null }) =
        TrainingsRepositoryImpl(localSource, generatedSource, generator, customSource, remoteSource, catalogCache)

    private suspend fun TrainingsRepositoryImpl.ids() = trainings().first().map { it.id }

    @Test
    fun usesBundledCatalogUntilFirstDownload() = runTest {
        assertEquals(listOf("box"), repository().ids())
    }

    @Test
    fun refreshReplacesBundledCatalogAndCachesIt() = runTest {
        remoteCatalog = CatalogDto(version = 2, trainings = listOf(dto("box"), dto("new")))
        val repository = repository()

        assertTrue(repository.refreshCatalog())

        assertEquals(listOf("box", "new"), repository.ids())
        assertEquals(2, catalogCache.catalog.value?.version)
    }

    @Test
    fun keepsCachedCatalogWhenOffline() = runTest {
        catalogCache.catalog.value = CatalogDto(version = 2, trainings = listOf(dto("cached")))
        val repository = repository()

        assertFalse(repository.refreshCatalog())

        assertEquals(listOf("cached"), repository.ids())
    }

    @Test
    fun rejectsCatalogWithUnplayableExercise() = runTest {
        val noExhale = dto("broken").copy(steps = listOf(StepDto("inhale", 4)))
        remoteCatalog = CatalogDto(version = 2, trainings = listOf(dto("box"), noExhale))
        val repository = repository()

        assertFalse(repository.refreshCatalog())

        assertEquals(listOf("box"), repository.ids())
        assertNull(catalogCache.catalog.value)
    }

    @Test
    fun rejectsEmptyCatalog() = runTest {
        remoteCatalog = CatalogDto(version = 2, trainings = emptyList())

        assertFalse(repository().refreshCatalog())
        assertNull(catalogCache.catalog.value)
    }

    @Test
    fun doesNotRollBackToOlderCatalogVersion() = runTest {
        catalogCache.catalog.value = CatalogDto(version = 3, trainings = listOf(dto("newer")))
        remoteCatalog = CatalogDto(version = 2, trainings = listOf(dto("older")))
        val repository = repository()

        assertFalse(repository.refreshCatalog())

        assertEquals(listOf("newer"), repository.ids())
    }

    private fun custom(name: String, id: String = "") =
        CustomExercise.build(id, name, Category.Focus, 4, 4, 4, 4, 5)

    @Test
    fun savesCustomTrainingFirstAndMarksItCustom() = runTest {
        val repository = repository { GeneratedExercise(dto("ai_1").toDomain(), GeneratedExercise.Source.OnDeviceAi) }
        repository.generateTraining("calm")

        val id = repository.saveCustomTraining(custom("Mine"))

        assertEquals(listOf(id, "ai_1", "box"), repository.trainings().first().map { it.id })
        val saved = repository.training(id).first()!!
        assertTrue(saved.isCustom)
        assertEquals("Mine", saved.name)
    }

    @Test
    fun editingKeepsIdAndPosition() = runTest {
        val repository = repository()
        val first = repository.saveCustomTraining(custom("First"))
        val second = repository.saveCustomTraining(custom("Second"))

        val edited = repository.saveCustomTraining(custom("First, edited", id = first))

        assertEquals(first, edited)
        assertEquals(
            listOf("Second", "First, edited", "box"),
            repository.trainings().first().map { it.name },
        )
        assertEquals(second, repository.trainings().first().first().id)
    }

    @Test
    fun deletesCustomTraining() = runTest {
        val repository = repository()
        val id = repository.saveCustomTraining(custom("Mine"))

        repository.deleteCustomTraining(id)

        assertEquals(listOf("box"), repository.trainings().first().map { it.id })
    }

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

    private class FakeCatalogCache : CatalogCache {
        val catalog = MutableStateFlow<CatalogDto?>(null)
        override fun observe(): Flow<CatalogDto?> = catalog
        override suspend fun save(catalog: CatalogDto) {
            this.catalog.value = catalog
        }
    }

    private class FakeCustomSource : CustomTrainingsLocalSource {
        val trainings = MutableStateFlow<List<TrainingDto>>(emptyList())
        private var nextId = 0
        override fun observeTrainings(): Flow<List<TrainingDto>> = trainings
        override suspend fun save(training: TrainingDto) = trainings.update { saved ->
            if (saved.any { it.id == training.id }) saved.map { if (it.id == training.id) training else it }
            else listOf(training) + saved
        }
        override suspend fun delete(id: String) = trainings.update { saved -> saved.filterNot { it.id == id } }
        override fun newId() = "custom_${nextId++}"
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
