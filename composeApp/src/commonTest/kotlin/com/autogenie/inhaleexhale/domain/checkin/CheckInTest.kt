package com.autogenie.inhaleexhale.domain.checkin

import com.autogenie.inhaleexhale.data.trainings.source.generator.RuleBasedExerciseGenerator
import com.autogenie.inhaleexhale.domain.trainings.model.Category
import com.autogenie.inhaleexhale.domain.trainings.model.MAX_MOOD_LENGTH
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CheckInTest {

    @Test
    fun calmer_needsNoFollowUp() {
        assertNull(CheckIn.followUpMood("Box Breathing", CheckInFeeling.Calmer))
    }

    @Test
    fun followUp_mentionsTheFinishedExercise() {
        val mood = assertNotNull(CheckIn.followUpMood("Box Breathing", CheckInFeeling.StillTense))
        assertTrue("Box Breathing" in mood)
    }

    @Test
    fun followUp_fitsTheMoodLimit_evenWithALongExerciseName() {
        val longName = "7-11 Anti-Anxiety Breathing for Very Long Evenings"
        CheckInFeeling.entries.forEach { feeling ->
            val mood = CheckIn.followUpMood(longName, feeling) ?: return@forEach
            assertTrue(mood.length <= MAX_MOOD_LENGTH, "$feeling: ${mood.length} chars")
        }
    }

    @Test
    fun followUp_leadsTheKeywordFallbackToASensibleCategory() {
        fun category(feeling: CheckInFeeling) =
            RuleBasedExerciseGenerator.categoryFor(CheckIn.followUpMood("Box Breathing", feeling)!!)

        assertEquals(Category.StressRelief, category(CheckInFeeling.Same))
        assertEquals(Category.StressRelief, category(CheckInFeeling.StillTense))
        assertEquals(Category.Energy, category(CheckInFeeling.Tired))
    }
}
