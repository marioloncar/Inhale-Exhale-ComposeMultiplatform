package com.autogenie.inhaleexhale.data.generator

import com.autogenie.inhaleexhale.data.generator.data.FallbackExerciseGenerator
import com.autogenie.inhaleexhale.data.generator.data.GeneratedTrainingParser
import com.autogenie.inhaleexhale.data.generator.data.RuleBasedExerciseGenerator
import com.autogenie.inhaleexhale.data.generator.domain.ExerciseGenerator
import com.autogenie.inhaleexhale.data.generator.domain.GeneratedExercise
import com.autogenie.inhaleexhale.data.trainings.domain.model.Category
import com.autogenie.inhaleexhale.data.trainings.domain.model.StepType
import com.autogenie.inhaleexhale.data.trainings.domain.model.Training
import com.autogenie.inhaleexhale.data.trainings.domain.model.TrainingStep
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GeneratedTrainingParserTest {

    private val validJson = """
        {"name":"Calm Down","category":"Stress Relief","summary":"Slow exhales","description":"Helps you relax.",
         "cycles":5,"steps":[{"type":"inhale","duration":4},{"type":"hold","duration":2},{"type":"exhale","duration":6}]}
    """.trimIndent()

    @Test
    fun parsesValidJson() {
        val training = assertNotNull(GeneratedTrainingParser.parse(validJson, id = "ai_test"))

        assertEquals("ai_test", training.id)
        assertEquals("Calm Down", training.name)
        assertEquals(Category.StressRelief, training.category)
        assertEquals(5, training.cycles)
        assertEquals(listOf(StepType.INHALE, StepType.HOLD, StepType.EXHALE), training.steps.map { it.type })
    }

    @Test
    fun ignoresTextAndMarkdownAroundJson() {
        val raw = "Sure! Here you go:\n```json\n$validJson\n```\nBreathe well."
        assertNotNull(GeneratedTrainingParser.parse(raw))
    }

    @Test
    fun clampsUnsafeDurations() {
        val raw = """{"name":"x","cycles":4,"steps":[{"type":"inhale","duration":0},{"type":"hold","duration":30},{"type":"exhale","duration":99}]}"""
        val steps = assertNotNull(GeneratedTrainingParser.parse(raw)).steps

        assertEquals(GeneratedTrainingParser.MIN_STEP_SECONDS, steps[0].duration)
        assertEquals(GeneratedTrainingParser.MAX_HOLD_SECONDS, steps[1].duration)
        assertEquals(GeneratedTrainingParser.MAX_STEP_SECONDS, steps[2].duration)
    }

    @Test
    fun capsTotalSessionLength() {
        val raw = """{"name":"x","cycles":500,"steps":[{"type":"inhale","duration":10},{"type":"exhale","duration":10}]}"""
        val training = assertNotNull(GeneratedTrainingParser.parse(raw))

        val totalSeconds = training.cycles * training.steps.sumOf { it.duration }
        assertTrue(totalSeconds <= GeneratedTrainingParser.MAX_SESSION_SECONDS)
    }

    @Test
    fun rejectsExerciseWithoutExhale() {
        val raw = """{"name":"x","steps":[{"type":"inhale","duration":4},{"type":"hold","duration":4}]}"""
        assertNull(GeneratedTrainingParser.parse(raw))
    }

    @Test
    fun rejectsGarbage() {
        assertNull(GeneratedTrainingParser.parse("I can't help with that."))
        assertNull(GeneratedTrainingParser.parse("{ not json }"))
    }

    @Test
    fun unknownCategoryFallsBackToStressRelief() {
        val raw = """{"category":"Yoga","steps":[{"type":"inhale","duration":4},{"type":"exhale","duration":4}]}"""
        assertEquals(Category.StressRelief, assertNotNull(GeneratedTrainingParser.parse(raw)).category)
    }
}

class RuleBasedExerciseGeneratorTest {

    private val builtIn = listOf(
        training("box", Category.Focus),
        training("478", Category.Sleep),
        training("energizing", Category.Energy),
        training("7_11", Category.StressRelief),
    )

    @Test
    fun mapsKeywordsToCategories() {
        assertEquals(Category.Sleep, RuleBasedExerciseGenerator.categoryFor("I can't sleep"))
        assertEquals(Category.StressRelief, RuleBasedExerciseGenerator.categoryFor("Feeling ANXIOUS"))
        assertEquals(Category.Focus, RuleBasedExerciseGenerator.categoryFor("need to study"))
        assertEquals(Category.Energy, RuleBasedExerciseGenerator.categoryFor("so tired today"))
        assertEquals(Category.StressRelief, RuleBasedExerciseGenerator.categoryFor("hmm"))
    }

    @Test
    fun picksBuiltInTrainingFromMatchingCategory() = runTest {
        val generator = RuleBasedExerciseGenerator { listOf(training("ai_old", Category.Sleep)) + builtIn }

        val result = assertNotNull(generator.generate("can't sleep"))

        assertEquals("478", result.training.id)
        assertEquals(GeneratedExercise.Source.RuleBased, result.source)
    }
}

class FallbackExerciseGeneratorTest {

    private val expected = GeneratedExercise(training("478", Category.Sleep), GeneratedExercise.Source.RuleBased)

    @Test
    fun fallsThroughFailingAndEmptyGenerators() = runTest {
        val generator = FallbackExerciseGenerator(
            listOf(
                ExerciseGenerator { throw IllegalStateException("model crashed") },
                ExerciseGenerator { null },
                ExerciseGenerator { expected },
            )
        )

        assertEquals(expected, generator.generate("anything"))
    }

    @Test
    fun returnsNullWhenAllFail() = runTest {
        assertNull(FallbackExerciseGenerator(listOf(ExerciseGenerator { null })).generate("x"))
    }
}

private fun training(id: String, category: Category) = Training(
    id = id,
    name = id,
    category = category,
    summary = "",
    description = "",
    cycles = 4,
    steps = listOf(TrainingStep(StepType.INHALE, 4), TrainingStep(StepType.EXHALE, 4)),
)
