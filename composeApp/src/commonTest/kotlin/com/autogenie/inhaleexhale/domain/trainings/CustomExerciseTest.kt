package com.autogenie.inhaleexhale.domain.trainings

import com.autogenie.inhaleexhale.domain.trainings.model.Category
import com.autogenie.inhaleexhale.domain.trainings.model.StepType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CustomExerciseTest {

    private fun build(
        name: String = "Box",
        inhale: Int = 4,
        hold1: Int = 4,
        exhale: Int = 4,
        hold2: Int = 4,
        cycles: Int = 5,
    ) = CustomExercise.build("", name, Category.Focus, inhale, hold1, exhale, hold2, cycles)

    @Test
    fun buildsAllFourStepsInOrder() {
        val training = build()
        assertEquals(
            listOf(StepType.INHALE, StepType.HOLD, StepType.EXHALE, StepType.HOLD),
            training.steps.map { it.type },
        )
        assertEquals(80, training.totalSeconds)
        assertTrue(training.isCustom)
    }

    @Test
    fun skipsZeroSecondHolds() {
        val training = build(hold1 = 0, hold2 = 0)
        assertEquals(listOf(StepType.INHALE, StepType.EXHALE), training.steps.map { it.type })
        assertEquals("Your own 4-4 rhythm", training.summary)
    }

    @Test
    fun clampsOutOfRangeValues() {
        val training = build(inhale = 0, exhale = 99, hold1 = -3, hold2 = 0, cycles = 1000)
        assertEquals(listOf(1, 20), training.steps.map { it.duration })
        assertEquals(CustomExercise.CYCLES.last, training.cycles)
    }

    @Test
    fun trimsNameAndFallsBackWhenBlank() {
        assertEquals(CustomExercise.DEFAULT_NAME, build(name = "   ").name)
        assertEquals("Calm", build(name = "  Calm ").name)
        assertEquals(CustomExercise.MAX_NAME_LENGTH, build(name = "x".repeat(100)).name.length)
    }
}
