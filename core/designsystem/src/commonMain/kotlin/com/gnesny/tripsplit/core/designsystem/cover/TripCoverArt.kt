package com.gnesny.tripsplit.core.designsystem.cover

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

/** Draws [cover] as a flat travel-poster landscape that scales to any size. */
@Composable
fun TripCoverArt(
    cover: TripCover,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier) { drawTripCover(cover) }
}

private fun DrawScope.drawTripCover(cover: TripCover) {
    drawRect(Brush.verticalGradient(listOf(cover.skyTop, cover.skyBottom)))
    drawSun(cover.sun)
    val (big, small) = when (cover.landscape) {
        Landscape.Mountains -> Offset(0.16f, 0.18f) to Offset(0.46f, 0.3f)
        Landscape.Waves -> Offset(0.22f, 0.26f) to Offset(0.52f, 0.16f)
        Landscape.Hills -> Offset(0.34f, 0.14f) to Offset(0.1f, 0.3f)
    }
    drawCloud(center = Offset(size.width * big.x, size.height * big.y), width = size.width * 0.16f)
    drawCloud(center = Offset(size.width * small.x, size.height * small.y), width = size.width * 0.1f)
    val (far, near) = when (cover.landscape) {
        Landscape.Mountains -> ridge(FarPeaks) to ridge(NearPeaks)
        Landscape.Waves -> wave(baseline = 0.64f, amplitude = 0.045f, phase = 0f) to
            wave(baseline = 0.8f, amplitude = 0.05f, phase = PI.toFloat())
        Landscape.Hills -> hills(baseline = 0.62f, bumps = 3) to hills(baseline = 0.8f, bumps = 2)
    }
    drawPath(far, cover.farLayer)
    drawPath(near, cover.nearLayer)
}

private fun DrawScope.drawSun(color: Color) {
    val center = Offset(size.width * 0.76f, size.height * 0.4f)
    val radius = size.height * 0.15f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(color.copy(alpha = 0.55f), Color.Transparent),
            center = center,
            radius = radius * 2.8f,
        ),
        radius = radius * 2.8f,
        center = center,
    )
    drawCircle(color = color, radius = radius, center = center)
}

private fun DrawScope.drawCloud(center: Offset, width: Float) {
    val height = width * 0.28f
    val cloud = Color.White.copy(alpha = 0.28f)
    drawRoundRect(
        color = cloud,
        topLeft = Offset(center.x - width / 2, center.y - height / 2),
        size = Size(width, height),
        cornerRadius = CornerRadius(height / 2),
    )
    drawCircle(cloud, radius = height * 0.75f, center = Offset(center.x - width * 0.08f, center.y - height * 0.35f))
}

// Ridge outlines as (x, y) fractions of the canvas, left to right.
private val FarPeaks = listOf(
    0f to 0.6f,
    0.12f to 0.46f,
    0.24f to 0.56f,
    0.4f to 0.32f,
    0.55f to 0.54f,
    0.7f to 0.42f,
    0.86f to 0.58f,
    1f to 0.48f,
)
private val NearPeaks = listOf(
    0f to 0.8f,
    0.18f to 0.6f,
    0.32f to 0.75f,
    0.5f to 0.58f,
    0.68f to 0.8f,
    0.84f to 0.64f,
    1f to 0.76f,
)

private fun DrawScope.ridge(points: List<Pair<Float, Float>>) = Path().apply {
    moveTo(0f, size.height)
    points.forEach { (x, y) -> lineTo(x * size.width, y * size.height) }
    lineTo(size.width, size.height)
    close()
}

private fun DrawScope.wave(baseline: Float, amplitude: Float, phase: Float) = Path().apply {
    moveTo(0f, size.height)
    for (step in 0..WAVE_STEPS) {
        val x = step / WAVE_STEPS.toFloat()
        val y = baseline + amplitude * sin(x * WAVE_PERIODS * 2 * PI.toFloat() + phase)
        lineTo(x * size.width, y * size.height)
    }
    lineTo(size.width, size.height)
    close()
}

private fun DrawScope.hills(baseline: Float, bumps: Int) = Path().apply {
    val bumpWidth = size.width / bumps
    val top = (baseline - HILL_HEIGHT) * size.height
    moveTo(0f, size.height)
    lineTo(0f, baseline * size.height)
    repeat(bumps) { index ->
        val start = index * bumpWidth
        quadraticTo(start + bumpWidth / 2, top, start + bumpWidth, baseline * size.height)
    }
    lineTo(size.width, size.height)
    close()
}

private const val WAVE_STEPS = 48
private const val WAVE_PERIODS = 1.5f
private const val HILL_HEIGHT = 0.2f

@Preview
@Composable
private fun TripCoverArtPreview() {
    TripCoverArt(TripCover.forTrip(seed = 3), Modifier.fillMaxWidth().height(160.dp))
}
