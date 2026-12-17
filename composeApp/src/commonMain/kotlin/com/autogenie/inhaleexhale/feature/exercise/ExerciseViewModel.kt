package com.autogenie.inhaleexhale.feature.exercise

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.autogenie.inhaleexhale.core.platform.SpeechPlayer
import com.autogenie.inhaleexhale.domain.preferences.PreferencesRepository
import com.autogenie.inhaleexhale.domain.session.BreathingCues
import com.autogenie.inhaleexhale.domain.session.BreathingSession
import com.autogenie.inhaleexhale.domain.session.SessionState
import com.autogenie.inhaleexhale.domain.trainings.TrainingsRepository
import com.autogenie.inhaleexhale.domain.trainings.model.StepType
import com.autogenie.inhaleexhale.feature.home.model.withThemeColors
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch

class ExerciseViewModel(
    private val exerciseId: String,
    private val trainingsRepository: TrainingsRepository,
    private val preferencesRepository: PreferencesRepository,
    private val speechPlayer: SpeechPlayer,
) : ViewModel() {

    private val _uiState = MutableStateFlow<ExerciseUiState?>(null)
    val uiState: StateFlow<ExerciseUiState?> = _uiState.asStateFlow()

    private val _sessionState = MutableStateFlow<SessionState>(
        SessionState.Countdown(BreathingSession.COUNTDOWN_SECONDS)
    )
    val sessionState: StateFlow<SessionState> = _sessionState.asStateFlow()

    private val _hapticCues = MutableSharedFlow<HapticCue>(extraBufferCapacity = 8)
    val hapticCues: SharedFlow<HapticCue> = _hapticCues.asSharedFlow()

    private var sessionJob: Job? = null

    private val cues = object : BreathingCues {
        override fun countdownTick(secondsLeft: Int) {
            _hapticCues.tryEmit(HapticCue.Light)
            if (secondsLeft > 0) speechPlayer.speak(secondsLeft.toString())
        }

        override fun stepStarted(type: StepType) {
            _hapticCues.tryEmit(HapticCue.Strong)
            speechPlayer.speak(type.label())
        }

        override fun completed() {
            speechPlayer.speak("Exercise complete")
        }
    }

    init {
        viewModelScope.launch {
            // The full list is needed so the color matches the card on the Home screen.
            combine(
                trainingsRepository.trainings(),
                preferencesRepository.observeUserData(),
            ) { trainings, userData ->
                trainings
                    .withThemeColors(userData.theme.colors)
                    .find { it.training.id == exerciseId }
                    ?.let { ExerciseUiState(it.training, it.color, userData.useInfiniteCycles) }
            }
                .filterNotNull()
                .collect { state ->
                    val isFirstLoad = _uiState.value == null
                    _uiState.value = state
                    if (isFirstLoad) startSession()
                }
        }
    }

    fun onRestart() {
        startSession()
    }

    private fun startSession() {
        val state = _uiState.value ?: return
        sessionJob?.cancel()
        sessionJob = viewModelScope.launch {
            BreathingSession(state.training, state.isInfiniteCycle, cues)
                .states()
                .collect { _sessionState.value = it }
        }
    }

    override fun onCleared() {
        speechPlayer.stop()
    }
}

fun StepType.label(): String = when (this) {
    StepType.INHALE -> "Inhale"
    StepType.EXHALE -> "Exhale"
    StepType.HOLD -> "Hold"
}
