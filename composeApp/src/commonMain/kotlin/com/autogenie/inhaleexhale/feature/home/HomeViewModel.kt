package com.autogenie.inhaleexhale.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.autogenie.inhaleexhale.core.network.NetworkMonitor
import com.autogenie.inhaleexhale.core.ui.model.withThemeColors
import com.autogenie.inhaleexhale.domain.preferences.PreferencesRepository
import com.autogenie.inhaleexhale.domain.trainings.TrainingsRepository
import com.autogenie.inhaleexhale.domain.trainings.model.Category
import com.autogenie.inhaleexhale.domain.trainings.model.GeneratedExercise
import com.autogenie.inhaleexhale.domain.trainings.model.MAX_MOOD_LENGTH
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
    private val trainingsRepository: TrainingsRepository,
    private val preferencesRepository: PreferencesRepository,
    private val networkMonitor: NetworkMonitor,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        // Show the cached or bundled exercises right away; update them from the backend when online,
        // and again each time the connection comes back.
        viewModelScope.launch {
            networkMonitor.isOnline()
                .filter { isOnline -> isOnline }
                .collect { trainingsRepository.refreshCatalog() }
        }

        viewModelScope.launch {
            combine(
                trainingsRepository.trainings(),
                preferencesRepository.observeUserData().map { it.theme.colors },
                _uiState.map { it.selectedCategory }.distinctUntilChanged(),
            ) { trainings, colors, selectedCategory ->
                trainings
                    .withThemeColors(colors)
                    .filter { selectedCategory == null || it.training.category == selectedCategory }
            }.collect { trainingsWithColor ->
                _uiState.update { it.copy(trainings = trainingsWithColor) }
            }
        }

        viewModelScope.launch {
            trainingsRepository.categories().collect { categories ->
                _uiState.update { it.copy(moodCategories = categories) }
            }
        }
    }

    fun onCategoryClicked(category: Category) {
        val newCategory = if (_uiState.value.selectedCategory == category) null else category
        _uiState.update { it.copy(selectedCategory = newCategory) }
    }

    fun onGenerateExercise(mood: String) {
        val trimmedMood = mood.trim().take(MAX_MOOD_LENGTH)
        if (trimmedMood.isBlank() || _uiState.value.isGenerating) return

        _uiState.update { it.copy(isGenerating = true, generationMessage = null) }

        viewModelScope.launch {
            val result = trainingsRepository.generateTraining(trimmedMood)

            _uiState.update {
                it.copy(
                    isGenerating = false,
                    generationMessage = result.toMessage(),
                    generatedExerciseId = result?.training?.id,
                )
            }
        }
    }

    fun onGeneratedExerciseOpened() {
        _uiState.update { it.copy(generatedExerciseId = null) }
    }

    private fun GeneratedExercise?.toMessage(): String? = when (this?.source) {
        null -> "Couldn't create an exercise. Try describing how you feel differently."
        GeneratedExercise.Source.OnDeviceAi -> null
        GeneratedExercise.Source.RuleBased ->
            "On-device AI isn't available here, so we picked \"${training.name}\" for you."
    }
}
