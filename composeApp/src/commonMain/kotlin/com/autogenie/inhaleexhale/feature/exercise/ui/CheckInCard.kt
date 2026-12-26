package com.autogenie.inhaleexhale.feature.exercise.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.autogenie.inhaleexhale.core.ui.component.BreathWave
import com.autogenie.inhaleexhale.domain.checkin.CheckInFeeling
import com.autogenie.inhaleexhale.domain.trainings.model.Training
import com.autogenie.inhaleexhale.feature.exercise.CheckInState

/**
 * Replaces the orb when a session completes: a short summary, then
 * "How do you feel now?" and, if useful, a suggested next exercise.
 */
@Composable
fun SessionComplete(
    finished: Training,
    state: CheckInState,
    color: Color,
    onFeelingSelected: (CheckInFeeling) -> Unit,
    onStartExercise: (String) -> Unit,
    onRestart: () -> Unit,
    onRetry: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Well done",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "${finished.cycles} ${if (finished.cycles == 1) "cycle" else "cycles"} · " +
                "${finished.durationLabel()} of ${finished.name}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(32.dp))

        AnimatedContent(
            targetState = state,
            transitionSpec = {
                (fadeIn() + slideInVertically { it / 8 }) togetherWith fadeOut()
            },
            contentKey = { it::class },
            label = "CheckIn",
        ) { current ->
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                when (current) {
                    CheckInState.Asking -> Asking(color, onFeelingSelected, onRestart)
                    is CheckInState.Thinking -> Thinking(finished, color)
                    CheckInState.FeelingBetter -> FeelingBetter(color, onRestart, onDone)
                    is CheckInState.Suggestion -> Suggestion(current, color, onStartExercise, onDone)
                    CheckInState.Failed -> Failed(color, onRetry, onDone)
                }
            }
        }
    }
}

@Composable
private fun Asking(color: Color, onFeelingSelected: (CheckInFeeling) -> Unit, onRestart: () -> Unit) {
    Text("How do you feel now?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(16.dp))

    // 2 x 2 grid of large, easy-to-hit tiles.
    CheckInFeeling.entries.chunked(2).forEach { row ->
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            row.forEach { feeling ->
                FeelingTile(feeling, color, onClick = { onFeelingSelected(feeling) }, modifier = Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(12.dp))
    }

    TextButton(onClick = onRestart) {
        Text("Restart exercise", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun FeelingTile(feeling: CheckInFeeling, color: Color, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(color.copy(alpha = 0.12f))
            .border(1.dp, color.copy(alpha = 0.25f), shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(feeling.emoji, fontSize = 32.sp)
        Spacer(Modifier.height(6.dp))
        Text(feeling.label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun Thinking(finished: Training, color: Color) {
    // The finished exercise's wave, with the dot looping: a loader in the app's own language.
    val progress by rememberInfiniteTransition(label = "Thinking").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2_400, easing = LinearEasing), RepeatMode.Restart),
        label = "WaveProgress",
    )
    Spacer(Modifier.height(8.dp))
    BreathWave(
        steps = finished.steps,
        color = color,
        progress = progress,
        modifier = Modifier
            .width(200.dp)
            .height(48.dp),
    )
    Spacer(Modifier.height(16.dp))
    Text("Finding what could help next…", style = MaterialTheme.typography.bodyLarge)
}

@Composable
private fun FeelingBetter(color: Color, onRestart: () -> Unit, onDone: () -> Unit) {
    Text("😌", fontSize = 48.sp)
    Spacer(Modifier.height(12.dp))
    Text(
        "Nice. A few minutes of slow breathing is often all it takes.",
        style = MaterialTheme.typography.bodyLarge,
        textAlign = TextAlign.Center,
    )
    Spacer(Modifier.height(24.dp))
    PrimaryButton("Done", color, onDone)
    TextButton(onClick = onRestart) {
        Text("Breathe again", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun Suggestion(
    suggestion: CheckInState.Suggestion,
    color: Color,
    onStartExercise: (String) -> Unit,
    onDone: () -> Unit,
) {
    val training = suggestion.training
    Text(
        text = if (suggestion.isSameExercise) "One more round could help" else "This could help next",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
    )
    Spacer(Modifier.height(16.dp))

    // Styled like the exercise cards on Home.
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.linearGradient(listOf(color, color.copy(alpha = 0.6f))))
            .clickable(role = Role.Button) { onStartExercise(training.id) }
            .padding(20.dp),
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (suggestion.isAiGenerated) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Made for you", style = MaterialTheme.typography.labelMedium, color = Color.White)
                    Spacer(Modifier.weight(1f))
                } else {
                    Spacer(Modifier.weight(1f))
                }
                Text(
                    text = training.durationLabel(),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    modifier = Modifier
                        .background(Color.White.copy(alpha = 0.22f), RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
            Spacer(Modifier.height(12.dp))
            BreathWave(
                steps = training.steps,
                color = Color.White,
                strokeWidth = 2.5.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            )
            Spacer(Modifier.height(12.dp))
            Text(training.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
            Text(training.summary, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f))
        }
    }
    Spacer(Modifier.height(20.dp))
    PrimaryButton("Start", color) { onStartExercise(training.id) }
    TextButton(onClick = onDone) {
        Text("Not now", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun Failed(color: Color, onRetry: () -> Unit, onDone: () -> Unit) {
    Text(
        "Couldn't find a suggestion right now.",
        style = MaterialTheme.typography.bodyLarge,
        textAlign = TextAlign.Center,
    )
    Spacer(Modifier.height(24.dp))
    PrimaryButton("Try again", color, onRetry)
    TextButton(onClick = onDone) {
        Text("Done", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun PrimaryButton(text: String, color: Color, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Color.White),
        shape = RoundedCornerShape(50),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
    ) {
        Text(text, style = MaterialTheme.typography.titleMedium)
    }
}

private val CheckInFeeling.emoji: String
    get() = when (this) {
        CheckInFeeling.Calmer -> "😌"
        CheckInFeeling.Same -> "😐"
        CheckInFeeling.StillTense -> "😣"
        CheckInFeeling.Tired -> "🥱"
    }

private val CheckInFeeling.label: String
    get() = when (this) {
        CheckInFeeling.Calmer -> "Calmer"
        CheckInFeeling.Same -> "About the same"
        CheckInFeeling.StillTense -> "Still tense"
        CheckInFeeling.Tired -> "Tired"
    }

private fun Training.durationLabel(): String {
    val minutes = (totalSeconds + 30) / 60
    return if (minutes < 1) "$totalSeconds s" else "$minutes min"
}

private val previewTraining = Training(
    id = "478", name = "4-7-8 Breathing", category = com.autogenie.inhaleexhale.domain.trainings.model.Category.Sleep,
    summary = "Calms the nervous system", description = "", cycles = 4,
    steps = listOf(
        com.autogenie.inhaleexhale.domain.trainings.model.TrainingStep(com.autogenie.inhaleexhale.domain.trainings.model.StepType.INHALE, 4),
        com.autogenie.inhaleexhale.domain.trainings.model.TrainingStep(com.autogenie.inhaleexhale.domain.trainings.model.StepType.HOLD, 7),
        com.autogenie.inhaleexhale.domain.trainings.model.TrainingStep(com.autogenie.inhaleexhale.domain.trainings.model.StepType.EXHALE, 8),
    ),
)

@Composable
private fun SessionCompletePreview(state: CheckInState) {
    com.autogenie.inhaleexhale.core.ui.theme.AppTheme {
        Box(Modifier.background(MaterialTheme.colorScheme.background)) {
            SessionComplete(previewTraining, state, Color(0xFF3DB86F), {}, {}, {}, {}, {})
        }
    }
}

@org.jetbrains.compose.ui.tooling.preview.Preview
@Composable
private fun SessionCompleteAskingPreview() = SessionCompletePreview(CheckInState.Asking)

@org.jetbrains.compose.ui.tooling.preview.Preview
@Composable
private fun SessionCompleteSuggestionPreview() = SessionCompletePreview(
    CheckInState.Suggestion(previewTraining, isAiGenerated = true, isSameExercise = false)
)
