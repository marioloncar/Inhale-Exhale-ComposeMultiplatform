package com.autogenie.inhaleexhale.domain.session

import com.autogenie.inhaleexhale.domain.trainings.model.StepType
import com.autogenie.inhaleexhale.domain.trainings.model.Training
import com.autogenie.inhaleexhale.domain.trainings.model.TrainingStep
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Runs one breathing exercise: a countdown, then each step of every cycle, then completion.
 *
 * Pure Kotlin with no UI or platform code, so the whole timing logic can be unit tested
 * with virtual time. Side effects (voice, haptics) go through [BreathingCues].
 */
class BreathingSession(
    private val training: Training,
    private val isInfinite: Boolean,
    private val cues: BreathingCues,
) {

    /** Cold flow: collecting it runs the session; cancelling the collector stops it. */
    fun states(): Flow<SessionState> = flow {
        for (secondsLeft in COUNTDOWN_SECONDS downTo 0) {
            emit(SessionState.Countdown(secondsLeft))
            cues.countdownTick(secondsLeft)
            delay(SECOND_MS)
        }

        var cycle = 1
        var stepNumber = 0L
        while (true) {
            training.steps.forEachIndexed { index, step ->
                delay(STEP_LEAD_IN_MS)
                emit(
                    SessionState.Breathing(
                        step = step,
                        stepIndex = index,
                        cycle = cycle,
                        totalCycles = training.cycles,
                        isInfinite = isInfinite,
                        stepNumber = stepNumber++,
                    )
                )
                cues.stepStarted(step.type)
                delay(step.duration * SECOND_MS)
            }

            when {
                cycle < training.cycles -> cycle++
                isInfinite -> cycle = 1
                else -> break
            }
        }

        emit(SessionState.Complete)
        cues.completed()
    }

    companion object {
        const val COUNTDOWN_SECONDS = 3
        const val SECOND_MS = 1_000L
        const val STEP_LEAD_IN_MS = 500L
    }
}

sealed interface SessionState {

    /** [secondsLeft] counts down to 0, which is shown as "Start". */
    data class Countdown(val secondsLeft: Int) : SessionState

    data class Breathing(
        val step: TrainingStep,
        val stepIndex: Int,
        val cycle: Int,
        val totalCycles: Int,
        val isInfinite: Boolean,
        /** Increases with every step, so repeated identical steps are still distinct states. */
        val stepNumber: Long,
    ) : SessionState

    data object Complete : SessionState
}

/** Side effects triggered by the session; implemented by the presentation layer. */
interface BreathingCues {
    fun countdownTick(secondsLeft: Int)
    fun stepStarted(type: StepType)
    fun completed()
}
