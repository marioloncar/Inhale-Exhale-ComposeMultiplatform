package com.autogenie.inhaleexhale.domain.history

import com.autogenie.inhaleexhale.domain.history.model.CompletedSession
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atTime
import kotlinx.datetime.toInstant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class HistoryStatsCalculatorTest {

    private val zone = TimeZone.UTC
    private val today = LocalDate(2026, 12, 25)

    private fun session(date: LocalDate, hour: Int = 12, minute: Int = 0, seconds: Int = 60) = CompletedSession(
        trainingId = "box",
        trainingName = "Box breathing",
        completedAt = date.atTime(hour, minute).toInstant(zone),
        durationSeconds = seconds,
    )

    private fun calculate(vararg sessions: CompletedSession) =
        HistoryStatsCalculator.calculate(sessions.toList(), today, zone)

    private fun day(dayOfMonth: Int) = LocalDate(2026, 12, dayOfMonth)

    @Test
    fun noSessions_givesEmptyStats() {
        val stats = calculate()

        assertEquals(0, stats.currentStreak)
        assertEquals(0, stats.longestStreak)
        assertEquals(0, stats.totalSessions)
        assertFalse(stats.practicedToday)
        assertEquals(7, stats.lastSevenDays.size)
        assertTrue(stats.lastSevenDays.all { it.seconds == 0 })
    }

    @Test
    fun consecutiveDaysEndingToday_countAsStreak() {
        val stats = calculate(session(day(23)), session(day(24)), session(day(25)))

        assertEquals(3, stats.currentStreak)
        assertTrue(stats.practicedToday)
    }

    @Test
    fun streakEndingYesterday_isKeptUntilTheDayIsOver() {
        val stats = calculate(session(day(23)), session(day(24)))

        assertEquals(2, stats.currentStreak)
        assertFalse(stats.practicedToday)
    }

    @Test
    fun missedDay_resetsCurrentStreak_butKeepsLongest() {
        val stats = calculate(
            session(day(18)), session(day(19)), session(day(20)), session(day(21)),
            session(day(25)),
        )

        assertEquals(1, stats.currentStreak)
        assertEquals(4, stats.longestStreak)
    }

    @Test
    fun lastSessionTwoDaysAgo_meansNoStreak() {
        assertEquals(0, calculate(session(day(23))).currentStreak)
    }

    @Test
    fun severalSessionsOnOneDay_countAsOneStreakDay_andAddUpTime() {
        val stats = calculate(
            session(day(25), hour = 8, seconds = 120),
            session(day(25), hour = 20, seconds = 180),
        )

        assertEquals(1, stats.currentStreak)
        assertEquals(2, stats.totalSessions)
        assertEquals(300, stats.totalSeconds)
        assertEquals(300, stats.lastSevenDays.last().seconds)
    }

    @Test
    fun streakCrossesMonthBoundary() {
        val stats = HistoryStatsCalculator.calculate(
            listOf(session(LocalDate(2026, 11, 30)), session(LocalDate(2026, 12, 1))),
            today = LocalDate(2026, 12, 1),
            timeZone = zone,
        )

        assertEquals(2, stats.currentStreak)
    }

    @Test
    fun days_useTheGivenTimeZone() {
        // 23:30 UTC on the 24th is already the 25th in Zagreb (UTC+1).
        val lateEvening = session(day(24), hour = 23, minute = 30)
        val zagreb = TimeZone.of("Europe/Zagreb")

        assertTrue(HistoryStatsCalculator.calculate(listOf(lateEvening), today, zagreb).practicedToday)
        assertFalse(HistoryStatsCalculator.calculate(listOf(lateEvening), today, zone).practicedToday)
    }

    @Test
    fun lastSevenDays_runOldestToToday() {
        val stats = calculate(session(day(19), seconds = 90))

        assertEquals(day(19), stats.lastSevenDays.first().date)
        assertEquals(today, stats.lastSevenDays.last().date)
        assertEquals(90, stats.lastSevenDays.first().seconds)
    }
}
