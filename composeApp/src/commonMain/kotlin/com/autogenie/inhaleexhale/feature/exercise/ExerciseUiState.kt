package com.autogenie.inhaleexhale.feature.exercise

import com.autogenie.inhaleexhale.domain.checkin.CheckInFeeling
import com.autogenie.inhaleexhale.domain.trainings.model.Training

data class ExerciseUiState(
    val training: Training,
    val color: String,
    val isInfiniteCycle: Boolean,
)

/** The "How do you feel now?" card shown when a session completes. */
sealed interface CheckInState {
    data object Asking : CheckInState

    data class Thinking(val feeling: CheckInFeeling) : CheckInState

    /** The session helped; nothing else to suggest. */
    data object FeelingBetter : CheckInState

    data class Suggestion(
        val training: Training,
        /** True if an on-device model created it, false if picked by keyword matching. */
        val isAiGenerated: Boolean,
        /** The suggestion is the exercise just finished (the fallback had nothing else). */
        val isSameExercise: Boolean,
    ) : CheckInState

    data object Failed : CheckInState
}

/** Haptic feedback requested by the session; performed by the screen. */
enum class HapticCue { Light, Strong }
