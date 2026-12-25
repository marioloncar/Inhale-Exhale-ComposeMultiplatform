package com.autogenie.inhaleexhale.domain.history

import com.autogenie.inhaleexhale.domain.history.model.CompletedSession
import com.autogenie.inhaleexhale.domain.history.model.DayActivity
import com.autogenie.inhaleexhale.domain.history.model.HistoryStats
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime

/**
 * Turns raw session history into streaks and weekly totals.
 *
 * Pure function of its inputs (no clock, no storage), so every edge case is unit tested.
 * Days are calendar days in [timeZone], so a session at 23:50 and one at 00:10 are two days.
 */
object HistoryStatsCalculator {

    fun calculate(
        sessions: List<CompletedSession>,
        today: LocalDate,
        timeZone: TimeZone,
    ): HistoryStats {
        val secondsByDay: Map<LocalDate, Int> = sessions
            .groupBy { it.completedAt.toLocalDateTime(timeZone).date }
            .mapValues { (_, daySessions) -> daySessions.sumOf { it.durationSeconds } }
        val days = secondsByDay.keys

        val lastSevenDays = (6 downTo 0).map { daysAgo ->
            val date = today.minus(DatePeriod(days = daysAgo))
            DayActivity(date, secondsByDay[date] ?: 0)
        }

        return HistoryStats(
            currentStreak = currentStreak(days, today),
            longestStreak = longestStreak(days),
            totalSessions = sessions.size,
            totalSeconds = sessions.sumOf { it.durationSeconds },
            practicedToday = today in days,
            lastSevenDays = lastSevenDays,
        )
    }

    private fun currentStreak(days: Set<LocalDate>, today: LocalDate): Int {
        val yesterday = today.minus(DatePeriod(days = 1))
        var day = when {
            today in days -> today
            yesterday in days -> yesterday
            else -> return 0
        }
        var streak = 0
        while (day in days) {
            streak++
            day = day.minus(DatePeriod(days = 1))
        }
        return streak
    }

    private fun longestStreak(days: Set<LocalDate>): Int {
        var longest = 0
        for (day in days) {
            // Only count from the first day of each run, so the whole thing stays O(n).
            if (day.minus(DatePeriod(days = 1)) in days) continue
            var length = 1
            var next = day.plus(DatePeriod(days = 1))
            while (next in days) {
                length++
                next = next.plus(DatePeriod(days = 1))
            }
            longest = maxOf(longest, length)
        }
        return longest
    }
}
