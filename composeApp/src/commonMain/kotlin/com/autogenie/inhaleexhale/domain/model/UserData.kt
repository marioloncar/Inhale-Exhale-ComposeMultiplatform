package com.autogenie.inhaleexhale.domain.model

data class UserData(
    val selectedTheme: Pair<String, List<String>>,
    val useInfiniteCycles: Boolean,
)
