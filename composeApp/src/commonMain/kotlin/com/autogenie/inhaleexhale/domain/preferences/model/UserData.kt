package com.autogenie.inhaleexhale.domain.preferences.model

data class UserData(
    val theme: ThemeColors,
    val useInfiniteCycles: Boolean,
)

/** A named color theme; [colors] are ARGB hex strings such as "#FF4CAF50". */
data class ThemeColors(
    val name: String,
    val colors: List<String>,
)
