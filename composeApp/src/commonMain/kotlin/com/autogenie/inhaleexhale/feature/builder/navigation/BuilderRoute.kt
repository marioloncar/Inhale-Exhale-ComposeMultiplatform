package com.autogenie.inhaleexhale.feature.builder.navigation

import kotlinx.serialization.Serializable

/** Navigation route of the exercise builder; [id] is non-empty when editing an existing custom exercise. */
@Serializable
data class BuilderRoute(val id: String = "")
