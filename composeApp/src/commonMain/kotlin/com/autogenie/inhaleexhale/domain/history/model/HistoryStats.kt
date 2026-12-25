package com.autogenie.inhaleexhale.domain.history.model

import kotlinx.datetime.LocalDate

data class HistoryStats(
    /** Consecutive days with a session, ending today (or yesterday, so the streak isn't lost before you breathe today). */
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val totalSessions: Int = 0,
    val totalSeconds: Int = 0,
    val practicedToday: Boolean = false,
    /** The last seven days, oldest first, ending with today. */
    val lastSevenDays: List<DayActivity> = emptyList(),
)

data class DayActivity(
    val date: LocalDate,
    val seconds: Int,
)
