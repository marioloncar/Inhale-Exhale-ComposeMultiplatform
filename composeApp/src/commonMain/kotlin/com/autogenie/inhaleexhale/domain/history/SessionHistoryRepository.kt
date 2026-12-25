package com.autogenie.inhaleexhale.domain.history

import com.autogenie.inhaleexhale.domain.history.model.CompletedSession
import com.autogenie.inhaleexhale.domain.history.model.HistoryStats
import kotlinx.coroutines.flow.Flow

/** Shorter sessions (opened by mistake, stopped right away) don't count towards history or streaks. */
const val MIN_RECORDED_SECONDS = 30

interface SessionHistoryRepository {

    /** Streaks and weekly totals, updated whenever a session is recorded. */
    fun observeStats(): Flow<HistoryStats>

    /** The latest sessions, newest first. */
    fun observeRecentSessions(limit: Int): Flow<List<CompletedSession>>

    suspend fun recordSession(trainingId: String, trainingName: String, durationSeconds: Int)
}
