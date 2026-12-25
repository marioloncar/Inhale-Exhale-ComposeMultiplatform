package com.autogenie.inhaleexhale.data.history

import com.autogenie.inhaleexhale.data.history.source.local.SessionDao
import com.autogenie.inhaleexhale.data.history.source.local.SessionEntity
import com.autogenie.inhaleexhale.domain.history.HistoryStatsCalculator
import com.autogenie.inhaleexhale.domain.history.MIN_RECORDED_SECONDS
import com.autogenie.inhaleexhale.domain.history.SessionHistoryRepository
import com.autogenie.inhaleexhale.domain.history.model.CompletedSession
import com.autogenie.inhaleexhale.domain.history.model.HistoryStats
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlin.time.Clock
import kotlin.time.Instant

class SessionHistoryRepositoryImpl(
    private val dao: SessionDao,
    private val clock: Clock = Clock.System,
    private val timeZone: () -> TimeZone = { TimeZone.currentSystemDefault() },
) : SessionHistoryRepository {

    override fun observeStats(): Flow<HistoryStats> =
        dao.observeAll().map { entities ->
            val zone = timeZone()
            HistoryStatsCalculator.calculate(
                sessions = entities.map { it.toDomain() },
                today = clock.todayIn(zone),
                timeZone = zone,
            )
        }

    override fun observeRecentSessions(limit: Int): Flow<List<CompletedSession>> =
        dao.observeRecent(limit).map { entities -> entities.map { it.toDomain() } }

    override suspend fun recordSession(trainingId: String, trainingName: String, durationSeconds: Int) {
        if (durationSeconds < MIN_RECORDED_SECONDS) return
        dao.insert(
            SessionEntity(
                trainingId = trainingId,
                trainingName = trainingName,
                completedAtEpochMs = clock.now().toEpochMilliseconds(),
                durationSeconds = durationSeconds,
            )
        )
    }

    private fun SessionEntity.toDomain() = CompletedSession(
        trainingId = trainingId,
        trainingName = trainingName,
        completedAt = Instant.fromEpochMilliseconds(completedAtEpochMs),
        durationSeconds = durationSeconds,
    )
}
