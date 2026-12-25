package com.autogenie.inhaleexhale.feature.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.autogenie.inhaleexhale.domain.history.SessionHistoryRepository
import com.autogenie.inhaleexhale.domain.history.model.CompletedSession
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.todayIn
import kotlin.time.Clock

class ProgressViewModel(
    sessionHistoryRepository: SessionHistoryRepository,
) : ViewModel() {

    val uiState: StateFlow<ProgressUiState> = combine(
        sessionHistoryRepository.observeStats(),
        sessionHistoryRepository.observeRecentSessions(RECENT_LIMIT),
    ) { stats, sessions ->
        val zone = TimeZone.currentSystemDefault()
        val today = Clock.System.todayIn(zone)
        ProgressUiState(
            stats = stats,
            recentSessions = sessions.map { it.toUi(today, zone) },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProgressUiState())

    private fun CompletedSession.toUi(today: LocalDate, zone: TimeZone): SessionItemUi {
        val dateTime = completedAt.toLocalDateTime(zone)
        val date = dateTime.date
        return SessionItemUi(
            trainingName = trainingName,
            dayLabel = when (date) {
                today -> "Today"
                today.minus(DatePeriod(days = 1)) -> "Yesterday"
                else -> "${date.month.name.take(3).lowercase().replaceFirstChar { it.uppercase() }} ${date.day}"
            },
            timeLabel = "${dateTime.hour.pad()}:${dateTime.minute.pad()}",
            durationLabel = if (durationSeconds < 60) "${durationSeconds}s" else "${durationSeconds / 60} min",
        )
    }

    private fun Int.pad() = toString().padStart(2, '0')

    private companion object {
        const val RECENT_LIMIT = 30
    }
}
