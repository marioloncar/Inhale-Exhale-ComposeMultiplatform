package com.autogenie.inhaleexhale.feature.builder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.autogenie.inhaleexhale.core.ui.model.withThemeColors
import com.autogenie.inhaleexhale.domain.preferences.PreferencesRepository
import com.autogenie.inhaleexhale.domain.trainings.CustomExercise
import com.autogenie.inhaleexhale.domain.trainings.TrainingsRepository
import com.autogenie.inhaleexhale.domain.trainings.model.Category
import com.autogenie.inhaleexhale.domain.trainings.model.StepType
import com.autogenie.inhaleexhale.domain.trainings.model.Training
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class BuilderViewModel(
    private val exerciseId: String,
    private val trainingsRepository: TrainingsRepository,
    private val preferencesRepository: PreferencesRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(BuilderUiState())
    val uiState: StateFlow<BuilderUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val trainings = trainingsRepository.trainings().first()
            val colors = preferencesRepository.observeUserData().first().theme.colors
            val existing = trainings.find { it.id == exerciseId && it.isCustom }

            // A new exercise goes to the top of Home, so it gets the first theme color.
            val color = trainings.withThemeColors(colors)
                .firstOrNull { it.training.id == existing?.id }?.color
                ?: colors.first()

            _uiState.update { state ->
                (existing?.let(state::loadedFrom) ?: state).copy(color = color, isLoaded = true)
            }
        }
    }

    fun onNameChanged(name: String) {
        _uiState.update { it.copy(name = name.take(CustomExercise.MAX_NAME_LENGTH)) }
    }

    fun onCategorySelected(category: Category) {
        _uiState.update { it.copy(category = category) }
    }

    fun onSecondsChanged(phase: BuilderPhase, seconds: Int) {
        _uiState.update { it.copy(seconds = it.seconds + (phase to seconds.coerceIn(phase.range))) }
    }

    fun onCyclesChanged(cycles: Int) {
        _uiState.update { it.copy(cycles = cycles.coerceIn(CustomExercise.CYCLES)) }
    }

    fun onPresetSelected(preset: BuilderPreset) {
        _uiState.update {
            it.copy(seconds = BuilderPhase.entries.zip(preset.seconds).toMap())
        }
    }

    fun onSave() {
        viewModelScope.launch {
            val id = trainingsRepository.saveCustomTraining(_uiState.value.training)
            _uiState.update { it.copy(savedExerciseId = id) }
        }
    }

    fun onDelete() {
        val id = _uiState.value.id.ifEmpty { return }
        viewModelScope.launch {
            trainingsRepository.deleteCustomTraining(id)
            _uiState.update { it.copy(isDeleted = true) }
        }
    }
}

/** Common rhythms to start from (inhale, hold, exhale, hold). */
enum class BuilderPreset(val label: String, val seconds: List<Int>) {
    Box("Box 4-4-4-4", listOf(4, 4, 4, 4)),
    Relax("Relax 4-7-8", listOf(4, 7, 8, 0)),
    Coherent("Coherent 5-5", listOf(5, 0, 5, 0)),
    Energize("Energize 2-2", listOf(2, 0, 2, 0)),
}

private fun BuilderUiState.loadedFrom(training: Training): BuilderUiState {
    // Saved steps skip 0 s holds, so map them back onto the four phases.
    val steps = training.steps
    val inhaleIndex = steps.indexOfFirst { it.type == StepType.INHALE }
    val exhaleIndex = steps.indexOfFirst { it.type == StepType.EXHALE }
    fun holdAfter(index: Int) = steps.getOrNull(index + 1)?.takeIf { it.type == StepType.HOLD }?.duration ?: 0

    return copy(
        id = training.id,
        name = training.name,
        category = training.category,
        cycles = training.cycles,
        seconds = mapOf(
            BuilderPhase.Inhale to (steps.getOrNull(inhaleIndex)?.duration ?: 4),
            BuilderPhase.HoldIn to holdAfter(inhaleIndex),
            BuilderPhase.Exhale to (steps.getOrNull(exhaleIndex)?.duration ?: 4),
            BuilderPhase.HoldOut to holdAfter(exhaleIndex),
        ),
    )
}
