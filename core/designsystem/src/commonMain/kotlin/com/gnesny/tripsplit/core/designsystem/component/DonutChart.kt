package com.gnesny.tripsplit.core.designsystem.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gnesny.tripsplit.core.designsystem.theme.TripSplitTheme

/**
 * A ring chart whose slices sweep in clockwise from twelve o'clock.
 * [content] is centered inside the ring, typically a total.
 */
@Composable
fun DonutChart(
    slices: List<ChartSlice>,
    modifier: Modifier = Modifier,
    thickness: Dp = 18.dp,
    content: @Composable BoxScope.() -> Unit = {},
) {
    // Sweep in once per saved slice set, so navigating back to the chart does not replay it.
    var sweptSlices by rememberSaveable { mutableIntStateOf(0) }
    val sweep = remember { Animatable(if (sweptSlices == slices.hashCode()) 1f else 0f) }
    LaunchedEffect(slices) {
        if (sweptSlices != slices.hashCode()) {
            sweep.snapTo(0f)
            sweep.animateTo(1f, tween(SWEEP_DURATION_MILLIS, easing = FastOutSlowInEasing))
            sweptSlices = slices.hashCode()
        }
    }
    val trackColor = TripSplitTheme.colors.chartTrack
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val strokeWidth = thickness.toPx()
            val diameter = size.minDimension - strokeWidth
            val topLeft = Offset((size.width - diameter) / 2, (size.height - diameter) / 2)
            val arcSize = Size(diameter, diameter)
            drawCircle(trackColor, radius = diameter / 2, style = Stroke(strokeWidth))

            val total = slices.sumOf { it.value.toDouble() }.toFloat()
            if (total <= 0f) return@Canvas
            val gap = if (slices.size > 1) GAP_DEGREES else 0f
            var start = START_ANGLE
            slices.forEach { slice ->
                val angle = FULL_CIRCLE * slice.value / total
                val visible = (angle - gap).coerceAtLeast(0f) * sweep.value
                drawArc(
                    color = slice.color,
                    startAngle = start * sweep.value + START_ANGLE * (1 - sweep.value),
                    sweepAngle = visible,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(strokeWidth),
                )
                start += angle
            }
        }
        content()
    }
}

private const val START_ANGLE = -90f
private const val FULL_CIRCLE = 360f
private const val GAP_DEGREES = 3f
private const val SWEEP_DURATION_MILLIS = 1_000

@Preview
@Composable
private fun DonutChartPreview() {
    TripSplitTheme {
        DonutChart(
            slices = listOf(
                ChartSlice(420f, Color(0xFF0B6B60)),
                ChartSlice(345f, Color(0xFFB4492A)),
                ChartSlice(111f, Color(0xFF5B5BD6)),
            ),
            modifier = Modifier.size(160.dp),
        ) {
            Text("€876")
        }
    }
}
