package com.autogenie.inhaleexhale.feature.exercise.navigation

import kotlinx.serialization.Serializable

/** Navigation route of the breathing session for the exercise with [id]. */
@Serializable
data class ExerciseRoute(val id: String)
