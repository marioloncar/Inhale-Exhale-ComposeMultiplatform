package com.autogenie.inhaleexhale.feature.progress.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.autogenie.inhaleexhale.domain.history.model.DayActivity
import com.autogenie.inhaleexhale.domain.history.model.HistoryStats
import kotlinx.datetime.DayOfWeek

@Composable
fun StreakCard(
    stats: HistoryStats,
    primaryColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .background(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                shape = RoundedCornerShape(24.dp),
            )
            .padding(20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.LocalFireDepartment,
                contentDescription = null,
                tint = if (stats.currentStreak > 0) primaryColor else MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(32.dp),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = streakTitle(stats.currentStreak),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = streakSubtitle(stats),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (stats.totalSessions > 0) {
            Spacer(Modifier.height(16.dp))
            WeekBars(days = stats.lastSevenDays, color = primaryColor)
        }
    }
}

@Composable
private fun WeekBars(days: List<DayActivity>, color: Color) {
    val maxSeconds = days.maxOfOrNull { it.seconds }?.coerceAtLeast(1) ?: 1
    val description = days.joinToString { "${it.date.dayOfWeek.fullName()}: ${minutesLabel(it.seconds)}" }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .semantics { contentDescription = "Last 7 days. $description" },
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        days.forEachIndexed { index, day ->
            val isToday = index == days.lastIndex
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clearAndSetSemantics { },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    val fraction = day.seconds.toFloat() / maxSeconds
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            // Days without a session still get a small stub so the week stays readable.
                            .fillMaxHeight(fraction.coerceAtLeast(0.06f))
                            .background(
                                color = if (day.seconds > 0) color else color.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(6.dp),
                            ),
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = day.date.dayOfWeek.shortName(),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                    color = if (isToday) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private fun streakTitle(streak: Int): String = when (streak) {
    0 -> "No streak yet"
    1 -> "1 day streak"
    else -> "$streak day streak"
}

private fun streakSubtitle(stats: HistoryStats): String = when {
    stats.totalSessions == 0 -> "Finish a breathing session to start your streak."
    stats.practicedToday -> "You've breathed today. See you tomorrow."
    stats.currentStreak > 0 -> "Breathe today to keep your streak going."
    else -> "Start a session to begin a new streak."
}

private fun minutesLabel(seconds: Int): String = when {
    seconds == 0 -> "no session"
    seconds < 60 -> "under a minute"
    else -> "${seconds / 60} min"
}

private fun DayOfWeek.shortName(): String = fullName().take(1)

private fun DayOfWeek.fullName(): String = name.lowercase().replaceFirstChar { it.uppercase() }
