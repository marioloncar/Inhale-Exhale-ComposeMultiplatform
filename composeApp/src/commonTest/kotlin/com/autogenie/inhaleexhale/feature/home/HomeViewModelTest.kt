package com.autogenie.inhaleexhale.feature.home

import com.autogenie.inhaleexhale.domain.preferences.PreferencesRepository
import com.autogenie.inhaleexhale.domain.preferences.model.UserData
import com.autogenie.inhaleexhale.domain.trainings.TrainingsRepository
import com.autogenie.inhaleexhale.domain.trainings.model.Category
import com.autogenie.inhaleexhale.domain.trainings.model.GeneratedExercise
import com.autogenie.inhaleexhale.domain.trainings.model.Training
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val isOnline = MutableStateFlow(true)
    private val trainings = FakeTrainingsRepository()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel() = HomeViewModel(trainings, FakePreferencesRepository(), networkMonitor = { isOnline })

    @Test
    fun refreshesCatalogOnStartWhenOnline() = runTest {
        viewModel()
        assertEquals(1, trainings.refreshCount)
    }

    @Test
    fun doesNotRefreshWhileOfflineAndRefreshesWhenBackOnline() = runTest {
        isOnline.value = false
        viewModel()
        assertEquals(0, trainings.refreshCount)

        isOnline.value = true
        assertEquals(1, trainings.refreshCount)

        isOnline.value = false
        isOnline.value = true
        assertEquals(2, trainings.refreshCount)
    }

    private class FakeTrainingsRepository : TrainingsRepository {
        var refreshCount = 0
        override fun trainings(): Flow<List<Training>> = emptyFlow()
        override fun training(id: String): Flow<Training?> = emptyFlow()
        override fun categories(): Flow<List<Category>> = emptyFlow()
        override suspend fun generateTraining(mood: String): GeneratedExercise? = null
        override suspend fun saveCustomTraining(training: Training) = training.id
        override suspend fun deleteCustomTraining(id: String) = Unit
        override suspend fun refreshCatalog(): Boolean {
            refreshCount++
            return true
        }
    }

    private class FakePreferencesRepository : PreferencesRepository {
        override fun observeUserData(): Flow<UserData> = emptyFlow()
        override fun observeAvailableThemes(): Flow<Map<String, List<String>>> = emptyFlow()
        override suspend fun setTheme(id: String) = Unit
        override suspend fun setInfiniteCycle(infinite: Boolean) = Unit
    }
}
