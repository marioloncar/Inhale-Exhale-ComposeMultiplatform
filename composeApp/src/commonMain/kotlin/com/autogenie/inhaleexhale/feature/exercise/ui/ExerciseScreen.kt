package com.autogenie.inhaleexhale.feature.exercise.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.autogenie.inhaleexhale.core.platform.KeepScreenOn
import com.autogenie.inhaleexhale.core.ui.component.BreathWave
import com.autogenie.inhaleexhale.core.ui.util.toColor
import com.autogenie.inhaleexhale.domain.session.SessionState
import com.autogenie.inhaleexhale.domain.trainings.model.StepType
import com.autogenie.inhaleexhale.feature.exercise.ExerciseViewModel
import com.autogenie.inhaleexhale.feature.exercise.HapticCue
import com.autogenie.inhaleexhale.feature.exercise.label
import kotlinx.coroutines.delay
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseScreen(
    viewModel: ExerciseViewModel,
    onBackClick: () -> Unit,
    onStartExercise: (String) -> Unit,
    onEditClick: (String) -> Unit,
) {
    KeepScreenOn()

    val haptics = LocalHapticFeedback.current
    LaunchedEffect(viewModel) {
        viewModel.hapticCues.collect { cue ->
            haptics.performHapticFeedback(
                when (cue) {
                    HapticCue.Light -> HapticFeedbackType.Confirm
                    HapticCue.Strong -> HapticFeedbackType.Reject
                }
            )
        }
    }

    val uiState by viewModel.uiState.collectAsState()
    val sessionState by viewModel.sessionState.collectAsState()
    val checkIn by viewModel.checkIn.collectAsState()
    val exercise = uiState ?: run {
        LoadingScreen()
        return
    }
    val training = exercise.training
    val baseColor = exercise.color.toColor()
    val isRunning = sessionState !is SessionState.Complete

    var showInfoDialog by remember { mutableStateOf(false) }

    val scale = remember { Animatable(1f) }

    // The session decides what happens when; the screen only animates it.
    LaunchedEffect(sessionState) {
        when (val state = sessionState) {
            is SessionState.Breathing -> {
                val target = when (state.step.type) {
                    StepType.INHALE -> 1.35f
                    StepType.EXHALE -> 0.65f
                    StepType.HOLD -> return@LaunchedEffect
                }
                scale.animateTo(
                    targetValue = target,
                    animationSpec = tween(
                        durationMillis = state.step.duration * 1000,
                        easing = FastOutSlowInEasing
                    )
                )
            }
            SessionState.Complete -> scale.animateTo(1f)
            is SessionState.Countdown -> scale.snapTo(1f)
        }
    }

    // Linear 0..1 progress through the current step; drives the ring, timer and wave marker.
    val stepProgress = remember { Animatable(0f) }
    LaunchedEffect(sessionState) {
        when (val state = sessionState) {
            is SessionState.Breathing -> {
                stepProgress.snapTo(0f)
                stepProgress.animateTo(1f, tween(state.step.duration * 1000, easing = LinearEasing))
            }
            SessionState.Complete -> stepProgress.snapTo(1f)
            is SessionState.Countdown -> stepProgress.snapTo(0f)
        }
    }
    val breathing = sessionState as? SessionState.Breathing
    val cycleProgress = when (val state = sessionState) {
        is SessionState.Breathing -> {
            val elapsedBefore = training.steps.take(state.stepIndex).sumOf { it.duration }
            (elapsedBefore + stepProgress.value * state.step.duration) / training.cycleSeconds
        }
        SessionState.Complete -> 1f
        is SessionState.Countdown -> 0f
    }

    val pulse: Float = if (isRunning) {
        val subtlePulse = rememberInfiniteTransition(label = "SubtlePulseTransition")
        subtlePulse.animateFloat(
            initialValue = 0.95f,
            targetValue = 1.05f,
            animationSpec = infiniteRepeatable(
                animation = tween(2000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "PulseAnimation"
        ).value
    } else {
        1.0f
    }

    val particles = remember {
        List(20) {
            Particle(
                offset = Offset(Random.nextFloat(), Random.nextFloat()),
                size = Random.nextFloat() * 6 + 2,
                speed = Random.nextFloat() * 0.002f + 0.0005f
            )
        }
    }

    if (showInfoDialog) {
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            title = { Text(training.name, color = MaterialTheme.colorScheme.onBackground) },
            text = { Text(training.description, color = MaterialTheme.colorScheme.onBackground) },
            confirmButton = {
                TextButton(onClick = { showInfoDialog = false }) {
                    Text("Close", color = MaterialTheme.colorScheme.primary)
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(training.name, color = MaterialTheme.colorScheme.onBackground) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
                    }
                },
                actions = {
                    if (training.isCustom) {
                        IconButton(onClick = { onEditClick(training.id) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit exercise", tint = MaterialTheme.colorScheme.onBackground)
                        }
                    }
                    IconButton(onClick = { showInfoDialog = true }) {
                        Icon(Icons.Default.Info, contentDescription = "Info", tint = MaterialTheme.colorScheme.onBackground)
                    }
                }
            )
        }
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {

            PulsatingRadialBackground(baseColor = baseColor, scaleFactor = scale.value)
            FloatingParticles(particles = particles, baseColor = baseColor)

            if (isRunning) Box(
                modifier = Modifier
                    .size(260.dp)
                    .scale(scale.value * pulse)
                    .background(baseColor.copy(alpha = 0.45f), CircleShape)
                    .blur(8.dp)
            )

            // Progress through the current step, drawn around the orb.
            val ringColor = MaterialTheme.colorScheme.onBackground
            if (isRunning) Canvas(Modifier.size(320.dp)) {
                val stroke = 4.dp.toPx()
                val arcSize = Size(size.width - stroke, size.height - stroke)
                val topLeft = Offset(stroke / 2, stroke / 2)
                drawArc(
                    color = ringColor.copy(alpha = 0.08f),
                    startAngle = 0f, sweepAngle = 360f, useCenter = false,
                    topLeft = topLeft, size = arcSize, style = Stroke(stroke),
                )
                if (breathing != null) {
                    drawArc(
                        color = baseColor,
                        startAngle = -90f, sweepAngle = 360f * stepProgress.value, useCenter = false,
                        topLeft = topLeft, size = arcSize, style = Stroke(stroke, cap = StrokeCap.Round),
                    )
                }
            }

            if (breathing != null) {
                val secondsLeft = (breathing.step.duration - (stepProgress.value * breathing.step.duration).toInt())
                    .coerceAtLeast(1)
                Text(
                    text = secondsLeft.toString(),
                    fontSize = 72.sp,
                    fontWeight = FontWeight.Light,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f)
                )
            }

            Column(
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 48.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (sessionState is SessionState.Breathing) {
                    // The whole cycle as a timeline, with a marker at the current moment.
                    BreathWave(
                        steps = training.steps,
                        color = baseColor,
                        progress = cycleProgress,
                        modifier = Modifier
                            .width(240.dp)
                            .height(44.dp)
                    )
                    Spacer(Modifier.height(16.dp))
                }
                when (val state = sessionState) {
                    is SessionState.Breathing -> {
                        Text(state.step.type.label(), fontSize = 30.sp, color = MaterialTheme.colorScheme.onBackground)
                        Text(
                            text = "Cycle ${state.cycle} / ${state.totalCycles}" + if (state.isInfinite) " (∞)" else "",
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                        )
                    }
                    SessionState.Complete, is SessionState.Countdown -> Unit
                }
            }

            if (sessionState is SessionState.Complete) {
                SessionComplete(
                    finished = training,
                    state = checkIn,
                    color = baseColor,
                    onFeelingSelected = viewModel::onFeelingSelected,
                    onStartExercise = onStartExercise,
                    onRestart = viewModel::onRestart,
                    onRetry = viewModel::onCheckInReset,
                    onDone = onBackClick,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            val countdown = sessionState as? SessionState.Countdown
            if (countdown != null) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background.copy(alpha = 0.45f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (countdown.secondsLeft > 0) countdown.secondsLeft.toString() else "Start",
                        fontSize = 64.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }
    }
}

@Composable
fun PulsatingRadialBackground(baseColor: Color, scaleFactor: Float) {
    val infiniteTransition = rememberInfiniteTransition(label = "RadialPulse")
    val radius by infiniteTransition.animateFloat(
        initialValue = 150f,
        targetValue = 450f,
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "Radius"
    )
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "Alpha"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    baseColor.copy(alpha = alpha),
                    baseColor.copy(alpha = alpha + 0.15f),
                    Color.Transparent
                ),
                center = Offset(size.width / 2, size.height / 2),
                radius = radius * scaleFactor,
                tileMode = TileMode.Clamp
            ),
            radius = radius * scaleFactor,
            center = Offset(size.width / 2, size.height / 2)
        )
    }
}

@Composable
fun FloatingParticles(particles: List<Particle>, baseColor: Color) {
    val infiniteTransition = rememberInfiniteTransition(label = "Particles")

    val animatedParticles = particles.map { particle ->
        val animatedY = infiniteTransition.animateFloat(
            initialValue = particle.offset.y,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween((4000 / particle.speed).toInt(), easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ), label = "Y"
        )
        val animatedX = infiniteTransition.animateFloat(
            initialValue = particle.offset.x,
            targetValue = particle.offset.x + Random.nextFloat() * 0.1f - 0.05f,
            animationSpec = infiniteRepeatable(
                animation = tween((5000 / particle.speed).toInt(), easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ), label = "X"
        )
        val animatedAlpha = infiniteTransition.animateFloat(
            initialValue = 0.2f,
            targetValue = 0.7f,
            animationSpec = infiniteRepeatable(
                animation = tween(3000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ), label = "Alpha"
        )
        val animatedSize = infiniteTransition.animateFloat(
            initialValue = particle.size,
            targetValue = particle.size * (0.5f + Random.nextFloat()),
            animationSpec = infiniteRepeatable(
                animation = tween(2500, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ), label = "Size"
        )

        Triple(animatedX, animatedY, Pair(animatedSize, animatedAlpha))
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val centerX = size.width / 2
        val centerY = size.height / 2

        animatedParticles.forEach { triple ->
            val (xAnim, yAnim, sizeAlpha) = triple
            val (radiusAnim, alphaAnim) = sizeAlpha
            val x = xAnim.value * size.width
            val y = yAnim.value * size.height
            val radius = radiusAnim.value
            val alpha = alphaAnim.value

            drawCircle(
                color = baseColor.copy(alpha = alpha),
                radius = radius,
                center = Offset(centerX + x - size.width / 2, centerY + y - size.height / 2)
            )
        }
    }
}

data class Particle(val offset: Offset, val size: Float, val speed: Float)


@Composable
private fun LoadingScreen() {
    Box(Modifier.fillMaxSize(), Alignment.Center) {
        Text("Loading...", color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
    }
}
