package com.autogenie.inhaleexhale.feature.home.model

import com.autogenie.inhaleexhale.domain.trainings.model.Training

/** Step durations of one cycle, e.g. "4 · 7 · 8". */
val Training.rhythm: String
    get() = steps.joinToString(" · ") { it.duration.toString() }

/** Rounded session length, e.g. "1 min" or "45 s". */
val Training.durationLabel: String
    get() = if (totalSeconds < 60) "$totalSeconds s" else "${(totalSeconds + 30) / 60} min"
