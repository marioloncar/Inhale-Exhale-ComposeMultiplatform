package com.autogenie.inhaleexhale.feature.splash.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.autogenie.inhaleexhale.core.ui.theme.BrandGreen
import com.autogenie.inhaleexhale.core.ui.theme.BrandGreenDark
import com.autogenie.inhaleexhale.core.ui.theme.BrandGreenLight
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Picks up where the app icon leaves off: the same gradient, and the icon's breath wave
 * drawing itself (inhale, hold, exhale) before the name fades in.
 */
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val wave = remember { Animatable(0f) }
    val title = remember { Animatable(0f) }
    val screen = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        launch {
            delay(TITLE_DELAY_MS)
            title.animateTo(1f, tween(TITLE_MS, easing = LinearOutSlowInEasing))
        }
        wave.animateTo(1f, tween(WAVE_MS, easing = FastOutSlowInEasing))
        delay(HOLD_MS)
        screen.animateTo(0f, tween(FADE_OUT_MS))
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = screen.value }
            .background(
                Brush.linearGradient(
                    0f to BrandGreenLight,
                    0.5f to BrandGreen,
                    1f to BrandGreenDark,
                )
            )
            .semantics { contentDescription = "Inhale Exhale" },
        contentAlignment = Alignment.Center,
    ) {
        // Soft light in the corner, as on the icon and the exercise cards.
        Canvas(Modifier.fillMaxSize()) {
            drawRect(
                Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.28f), Color.Transparent),
                    center = Offset(size.width * 0.9f, size.height * 0.08f),
                    radius = size.maxDimension * 0.55f,
                )
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Canvas(
                Modifier
                    .width(260.dp)
                    .aspectRatio(VIEW_WIDTH / VIEW_HEIGHT)
            ) {
                drawBreathWave(progress = wave.value)
            }

            Spacer(Modifier.height(36.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer {
                    alpha = title.value
                    translationY = (1f - title.value) * 16.dp.toPx()
                },
            ) {
                Text(
                    text = "Inhale · Exhale",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.5.sp,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Find your rhythm",
                    color = Color.White.copy(alpha = 0.8f),
                    style = MaterialTheme.typography.titleMedium,
                    letterSpacing = 1.sp,
                )
            }
        }
    }
}

/**
 * The icon's wave (art/app-icon.svg, 108-unit grid), traced up to [progress].
 * The view box is cropped around the wave with room for the dot's halo.
 */
private fun DrawScope.drawBreathWave(progress: Float) {
    val scale = size.width / VIEW_WIDTH
    fun p(x: Float, y: Float) = Offset((x - VIEW_LEFT) * scale, (y - VIEW_TOP) * scale)

    val full = Path().apply {
        val start = p(22f, 66f)
        moveTo(start.x, start.y)
        cubicTo(p(30f, 66f), p(33f, 44f), p(42f, 44f))
        p(58f, 44f).let { lineTo(it.x, it.y) }
        cubicTo(p(67f, 44f), p(71f, 66f), p(80f, 66f))
        p(86f, 66f).let { lineTo(it.x, it.y) }
    }
    val measure = PathMeasure().apply { setPath(full, false) }
    val drawn = Path().also { measure.getSegment(0f, measure.length * progress, it, true) }
    val head = measure.getPosition(measure.length * progress)

    // A glow that swells as the wave is drawn, like lungs filling.
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.18f), Color.Transparent),
            center = p(54f, 55f),
            radius = 44f * scale,
        ),
        radius = (32f + 12f * progress) * scale,
        center = p(54f, 55f),
    )

    val stroke = Stroke(width = 4.8f * scale, cap = StrokeCap.Round, join = StrokeJoin.Round)
    drawPath(full, Color.White.copy(alpha = 0.18f), style = stroke)
    drawPath(drawn, Color.White, style = stroke)

    drawCircle(Color.White.copy(alpha = 0.3f), radius = 9.5f * scale, center = head)
    drawCircle(Color.White, radius = 5.5f * scale, center = head)
}

private fun Path.cubicTo(c1: Offset, c2: Offset, end: Offset) =
    cubicTo(c1.x, c1.y, c2.x, c2.y, end.x, end.y)

// View box around the wave in icon units: x 12..96, y 30..80.
private const val VIEW_LEFT = 12f
private const val VIEW_TOP = 30f
private const val VIEW_WIDTH = 84f
private const val VIEW_HEIGHT = 50f

private const val WAVE_MS = 1_400
private const val TITLE_DELAY_MS = 500L
private const val TITLE_MS = 700
private const val HOLD_MS = 350L
private const val FADE_OUT_MS = 400
