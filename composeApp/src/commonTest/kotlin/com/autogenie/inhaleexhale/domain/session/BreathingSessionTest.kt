package com.autogenie.inhaleexhale.domain.session

import com.autogenie.inhaleexhale.domain.session.SessionState.Breathing
import com.autogenie.inhaleexhale.domain.session.SessionState.Complete
import com.autogenie.inhaleexhale.domain.session.SessionState.Countdown
import com.autogenie.inhaleexhale.domain.trainings.model.Category
import com.autogenie.inhaleexhale.domain.trainings.model.StepType
import com.autogenie.inhaleexhale.domain.trainings.model.Training
import com.autogenie.inhaleexhale.domain.trainings.model.TrainingStep
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class BreathingSessionTest {

    private val cues = RecordingCues()

    private fun training(cycles: Int) = Training(
        id = "t",
        name = "Test",
        category = Category.Focus,
        summary = "",
        description = "",
        cycles = cycles,
        steps = listOf(
            TrainingStep(StepType.INHALE, 4),
            TrainingStep(StepType.HOLD, 2),
            TrainingStep(StepType.EXHALE, 6),
        ),
    )

    @Test
    fun countsDownThenRunsEveryStepOfEveryCycleThenCompletes() = runTest {
        val states = BreathingSession(training(cycles = 2), isInfinite = false, cues).states().toList()

        assertEquals(listOf(3, 2, 1, 0), states.filterIsInstance<Countdown>().map { it.secondsLeft })

        val steps = states.filterIsInstance<Breathing>()
        assertEquals(
            listOf(StepType.INHALE, StepType.HOLD, StepType.EXHALE, StepType.INHALE, StepType.HOLD, StepType.EXHALE),
            steps.map { it.step.type },
        )
        assertEquals(listOf(1, 1, 1, 2, 2, 2), steps.map { it.cycle })
        assertEquals(Complete, states.last())
    }

    @Test
    fun takesExactlyAsLongAsTheExercise() = runTest {
        BreathingSession(training(cycles = 2), isInfinite = false, cues).states().toList()

        val countdownMs = 4 * BreathingSession.SECOND_MS
        val cycleMs = 3 * BreathingSession.STEP_LEAD_IN_MS + (4 + 2 + 6) * BreathingSession.SECOND_MS
        assertEquals(countdownMs + 2 * cycleMs, currentTime)
    }

    @Test
    fun triggersCuesInOrder() = runTest {
        BreathingSession(training(cycles = 1), isInfinite = false, cues).states().toList()

        assertEquals(
            listOf("tick 3", "tick 2", "tick 1", "tick 0", "INHALE", "HOLD", "EXHALE", "completed"),
            cues.events,
        )
    }

    @Test
    fun infiniteModeRestartsAtCycleOneAndNeverCompletes() = runTest {
        val session = BreathingSession(training(cycles = 2), isInfinite = true, cues)

        // 4 countdown states + 3 cycles of 3 steps.
        val steps = session.states().take(4 + 9).toList().filterIsInstance<Breathing>()

        assertEquals(listOf(1, 1, 1, 2, 2, 2, 1, 1, 1), steps.map { it.cycle })
        assertEquals((0L..8L).toList(), steps.map { it.stepNumber })
        assertEquals(0, cues.events.count { it == "completed" })
    }

    @Test
    fun firstStateIsCountdown() = runTest {
        val first = BreathingSession(training(cycles = 1), isInfinite = false, cues).states().take(1).toList().single()
        assertIs<Countdown>(first)
    }

    private class RecordingCues : BreathingCues {
        val events = mutableListOf<String>()
        override fun countdownTick(secondsLeft: Int) { events += "tick $secondsLeft" }
        override fun stepStarted(type: StepType) { events += type.name }
        override fun completed() { events += "completed" }
    }
}
