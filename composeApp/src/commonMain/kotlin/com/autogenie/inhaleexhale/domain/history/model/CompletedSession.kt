package com.autogenie.inhaleexhale.domain.history.model

import kotlin.time.Instant

/** One breathing session the user finished (or breathed long enough in to count). */
data class CompletedSession(
    val trainingId: String,
    val trainingName: String,
    val completedAt: Instant,
    val durationSeconds: Int,
)
