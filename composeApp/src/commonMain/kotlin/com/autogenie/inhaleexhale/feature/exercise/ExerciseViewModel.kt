package com.autogenie.inhaleexhale.feature.exercise

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.autogenie.inhaleexhale.core.coroutines.ApplicationScope
import com.autogenie.inhaleexhale.core.platform.SpeechPlayer
import com.autogenie.inhaleexhale.core.ui.model.withThemeColors
import com.autogenie.inhaleexhale.domain.checkin.CheckIn
import com.autogenie.inhaleexhale.domain.checkin.CheckInFeeling
import com.autogenie.inhaleexhale.domain.history.SessionHistoryRepository
import com.autogenie.inhaleexhale.domain.preferences.PreferencesRepository
import com.autogenie.inhaleexhale.domain.session.BreathingCues
import com.autogenie.inhaleexhale.domain.session.BreathingSession
import com.autogenie.inhaleexhale.domain.session.SessionState
import com.autogenie.inhaleexhale.domain.trainings.TrainingsRepository
import com.autogenie.inhaleexhale.domain.trainings.model.GeneratedExercise
import com.autogenie.inhaleexhale.domain.trainings.model.StepType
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
    private val sessionHistoryRepository: SessionHistoryRepository,
    private val applicationScope: ApplicationScope,
) : ViewModel() {

    private val _uiState = MutableStateFlow<ExerciseUiState?>(null)
    val uiState: StateFlow<ExerciseUiState?> = _uiState.asStateFlow()

    private val _sessionState = MutableStateFlow<SessionState>(
        SessionState.Countdown(BreathingSession.COUNTDOWN_SECONDS)
    )
    val sessionState: StateFlow<SessionState> = _sessionState.asStateFlow()

    private val _checkIn = MutableStateFlow<CheckInState>(CheckInState.Asking)
    val checkIn: StateFlow<CheckInState> = _checkIn.asStateFlow()

    private val _hapticCues = MutableSharedFlow<HapticCue>(extraBufferCapacity = 8)
    val hapticCues: SharedFlow<HapticCue> = _hapticCues.asSharedFlow()

    private var sessionJob: Job? = null

    /** Seconds of fully finished steps in the running session; the step in progress isn't counted yet. */
    private var breathedSeconds = 0
    private var currentStepSeconds = 0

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

    fun onFeelingSelected(feeling: CheckInFeeling) {
        val training = _uiState.value?.training ?: return
        if (_checkIn.value is CheckInState.Thinking) return

        val mood = CheckIn.followUpMood(training.name, feeling)
        if (mood == null) {
            _checkIn.value = CheckInState.FeelingBetter
            return
        }

        _checkIn.value = CheckInState.Thinking(feeling)
        viewModelScope.launch {
            val result = trainingsRepository.generateTraining(mood)
            _checkIn.value = if (result == null) {
                CheckInState.Failed
            } else {
                CheckInState.Suggestion(
                    training = result.training,
                    isAiGenerated = result.source == GeneratedExercise.Source.OnDeviceAi,
                    isSameExercise = result.training.id == training.id,
                )
            }
        }
    }

    fun onCheckInReset() {
        _checkIn.value = CheckInState.Asking
    }

    private fun startSession() {
        val state = _uiState.value ?: return
        sessionJob?.cancel()
        // Restarting mid-way still counts what was breathed so far.
        recordSession()
        _checkIn.value = CheckInState.Asking
        sessionJob = viewModelScope.launch {
            BreathingSession(state.training, state.isInfiniteCycle, cues)
                .states()
                .collect { sessionState ->
                    trackProgress(sessionState)
                    _sessionState.value = sessionState
                }
        }
    }

    private fun trackProgress(state: SessionState) {
        when (state) {
            is SessionState.Countdown -> Unit
            is SessionState.Breathing -> {
                breathedSeconds += currentStepSeconds
                currentStepSeconds = state.step.duration
            }
            SessionState.Complete -> {
                breathedSeconds += currentStepSeconds
                currentStepSeconds = 0
                recordSession()
            }
        }
    }

    /**
     * Saves the breathed time and resets the counters, so each session is saved at most once.
     * Infinite-cycle sessions never complete, so they're saved when the user leaves or restarts.
     */
    private fun recordSession() {
        val training = _uiState.value?.training ?: return
        val seconds = breathedSeconds
        breathedSeconds = 0
        currentStepSeconds = 0
        if (seconds == 0) return
        // Not viewModelScope: this also runs from onCleared, after that scope is cancelled.
        applicationScope.launch {
            sessionHistoryRepository.recordSession(training.id, training.name, seconds)
        }
    }

    override fun onCleared() {
        recordSession()
        speechPlayer.stop()
    }
}

fun StepType.label(): String = when (this) {
    StepType.INHALE -> "Inhale"
    StepType.EXHALE -> "Exhale"
    StepType.HOLD -> "Hold"
}
