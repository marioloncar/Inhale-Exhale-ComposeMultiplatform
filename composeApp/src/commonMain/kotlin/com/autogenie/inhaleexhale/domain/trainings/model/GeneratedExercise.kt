package com.autogenie.inhaleexhale.domain.trainings.model

data class GeneratedExercise(
    val training: Training,
    val source: Source,
) {
    enum class Source {
        /** A new exercise created by an on-device model. */
        OnDeviceAi,

        /** An existing built-in exercise picked by keyword matching. */
        RuleBased,
    }
}

const val MAX_MOOD_LENGTH = 200
