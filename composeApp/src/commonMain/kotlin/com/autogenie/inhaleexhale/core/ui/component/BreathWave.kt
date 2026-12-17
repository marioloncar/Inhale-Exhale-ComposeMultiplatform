package com.autogenie.inhaleexhale.core.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.autogenie.inhaleexhale.domain.trainings.model.StepType
import com.autogenie.inhaleexhale.domain.trainings.model.TrainingStep

/**
 * Draws one breathing cycle as a wave: inhales rise, holds stay flat, exhales fall.
 * Width is proportional to time, so every exercise gets its own recognizable shape.
 *
 * @param progress optional position in the cycle (0..1); draws a marker there and
 * dims the part of the wave that is still ahead.
 */
@Composable
fun BreathWave(
    steps: List<TrainingStep>,
    color: Color,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 3.dp,
    progress: Float? = null,
) {
    val shape = remember(steps) { BreathShape(steps) }

    Canvas(modifier) {
        if (shape.totalSeconds <= 0) return@Canvas
        val stroke = strokeWidth.toPx()
        val markerRadius = stroke * 2.2f
        val inset = if (progress != null) markerRadius else stroke
        val top = inset
        val bottom = size.height - inset
        val width = size.width

        fun point(fraction: Float) = Offset(
            x = fraction * width,
            y = bottom - shape.levelAt(fraction) * (bottom - top),
        )

        val samples = 96
        val line = Path().apply {
            for (i in 0..samples) {
                val p = point(i / samples.toFloat())
                if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
            }
        }
        val area = Path().apply {
            addPath(line)
            lineTo(width, size.height)
            lineTo(0f, size.height)
            close()
        }

        drawPath(
            path = area,
            brush = Brush.verticalGradient(listOf(color.copy(alpha = 0.28f), color.copy(alpha = 0f))),
        )

        val lineStroke = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
        if (progress == null) {
            drawPath(line, color, style = lineStroke)
        } else {
            val p = progress.coerceIn(0f, 1f)
            drawPath(line, color.copy(alpha = 0.3f), style = lineStroke)
            // Redraw the part already breathed at full strength.
            clipRect(right = p * width) { drawPath(line, color, style = lineStroke) }
            val marker = point(p)
            drawCircle(color.copy(alpha = 0.25f), radius = markerRadius * 1.8f, center = marker)
            drawCircle(color, radius = markerRadius, center = marker)
        }
    }
}

/** Lung fill level (0 = empty, 1 = full) over one cycle. */
private class BreathShape(private val steps: List<TrainingStep>) {

    val totalSeconds: Int = steps.sumOf { it.duration }

    // Level reached at the end of each step. Consecutive inhales (e.g. the physiological
    // sigh) share the rise: with two inhales before an exhale, the first reaches 0.65.
    private val targets: List<Float> = run {
        var level = 0f
        steps.mapIndexed { index, step ->
            level = when (step.type) {
                StepType.EXHALE -> 0f
                StepType.HOLD -> level
                StepType.INHALE -> {
                    val remainingInhales = steps.drop(index)
                        .takeWhile { it.type != StepType.EXHALE }
                        .count { it.type == StepType.INHALE }
                    level + (1f - level) * if (remainingInhales > 1) 0.65f else 1f
                }
            }
            level
        }
    }

    fun levelAt(fraction: Float): Float {
        var time = fraction * totalSeconds
        var start = 0f
        steps.forEachIndexed { index, step ->
            val end = targets[index]
            if (time <= step.duration || index == steps.lastIndex) {
                val t = (time / step.duration).coerceIn(0f, 1f)
                return start + (end - start) * easeInOut(t)
            }
            time -= step.duration
            start = end
        }
        return 0f
    }

    private fun easeInOut(t: Float) = t * t * (3 - 2 * t)
}
