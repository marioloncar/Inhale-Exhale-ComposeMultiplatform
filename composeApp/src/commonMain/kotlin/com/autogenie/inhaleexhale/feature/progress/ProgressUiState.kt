package com.autogenie.inhaleexhale.feature.progress

import com.autogenie.inhaleexhale.domain.history.model.HistoryStats

data class ProgressUiState(
    val stats: HistoryStats = HistoryStats(),
    val recentSessions: List<SessionItemUi> = emptyList(),
)

data class SessionItemUi(
    val trainingName: String,
    /** "Today", "Yesterday" or a short date such as "Dec 21". */
    val dayLabel: String,
    val timeLabel: String,
    val durationLabel: String,
)
