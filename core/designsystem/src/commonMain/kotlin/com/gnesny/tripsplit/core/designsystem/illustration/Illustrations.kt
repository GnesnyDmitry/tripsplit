package com.gnesny.tripsplit.core.designsystem.illustration

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gnesny.tripsplit.core.designsystem.component.memberColor
import com.gnesny.tripsplit.core.designsystem.theme.TripSplitTheme

// Small flat illustrations for empty states. They are drawn in a 1x1 unit space scaled to the canvas,
// read their colors from the theme and therefore follow dark mode.

/** A suitcase under a dotted flight path: no trips yet. */
@Composable
fun SuitcaseIllustration(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val card = TripSplitTheme.colors.card
    Canvas(modifier.size(DefaultSize)) {
        drawBackdrop(colors.primaryContainer)
        val flightPath = Path().apply {
            moveTo(u(0.12f), u(0.62f))
            cubicTo(u(0.2f), u(0.18f), u(0.62f), u(0.08f), u(0.84f), u(0.24f))
        }
        drawPath(
            path = flightPath,
            color = colors.primary.copy(alpha = 0.6f),
            style = Stroke(width = u(0.012f), cap = StrokeCap.Round, pathEffect = dashes(u(0.03f))),
        )
        rotate(degrees = 28f, pivot = Offset(u(0.86f), u(0.25f))) {
            val plane = Path().apply {
                moveTo(u(0.92f), u(0.25f))
                lineTo(u(0.8f), u(0.2f))
                lineTo(u(0.83f), u(0.25f))
                lineTo(u(0.8f), u(0.3f))
                close()
            }
            drawPath(plane, colors.primary)
        }

        val body = Rect(Offset(u(0.28f), u(0.42f)), Size(u(0.44f), u(0.36f)))
        drawRoundRect(
            color = colors.onPrimaryContainer.copy(alpha = 0.9f),
            topLeft = Offset(u(0.41f), u(0.32f)),
            size = Size(u(0.18f), u(0.14f)),
            cornerRadius = CornerRadius(u(0.04f)),
            style = Stroke(u(0.028f)),
        )
        drawCircle(colors.onPrimaryContainer, radius = u(0.025f), center = Offset(u(0.36f), u(0.8f)))
        drawCircle(colors.onPrimaryContainer, radius = u(0.025f), center = Offset(u(0.64f), u(0.8f)))
        drawRoundRect(colors.secondary, body.topLeft, body.size, CornerRadius(u(0.06f)))
        listOf(0.4f, 0.6f).forEach { x ->
            drawRect(card.copy(alpha = 0.85f), Offset(u(x - 0.02f), body.top), Size(u(0.04f), body.height))
        }
    }
}

/** A receipt with coins: a trip without expenses. */
@Composable
fun ReceiptIllustration(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val extended = TripSplitTheme.colors
    Canvas(modifier.size(DefaultSize)) {
        drawBackdrop(colors.primaryContainer)
        rotate(degrees = -8f, pivot = center) {
            val left = u(0.3f)
            val right = u(0.7f)
            val top = u(0.18f)
            val bottom = u(0.78f)
            val receipt = Path().apply {
                moveTo(left, top)
                lineTo(right, top)
                lineTo(right, bottom)
                val teeth = 6
                val step = (right - left) / teeth
                for (tooth in 0 until teeth) {
                    val x = right - tooth * step
                    lineTo(x - step / 2, bottom - u(0.04f))
                    lineTo(x - step, bottom)
                }
                close()
            }
            drawPath(receipt, extended.card)
            listOf(0.3f to 0.28f, 0.38f to 0.22f, 0.46f to 0.26f).forEach { (y, width) ->
                drawLine(
                    color = extended.chartTrack,
                    start = Offset(u(0.36f), u(y)),
                    end = Offset(u(0.36f + width), u(y)),
                    strokeWidth = u(0.03f),
                    cap = StrokeCap.Round,
                )
            }
            drawLine(
                color = colors.primary,
                start = Offset(u(0.36f), u(0.6f)),
                end = Offset(u(0.64f), u(0.6f)),
                strokeWidth = u(0.04f),
                cap = StrokeCap.Round,
            )
        }
        drawCoin(Offset(u(0.7f), u(0.74f)), colors.secondary, extended.card)
        drawCoin(Offset(u(0.78f), u(0.64f)), colors.tertiary, extended.card)
    }
}

/** A big check with confetti: everybody is square. */
@Composable
fun CelebrationIllustration(modifier: Modifier = Modifier) {
    val owed = TripSplitTheme.colors.owed
    val card = TripSplitTheme.colors.card
    val confetti = listOf("Anna", "Ben", "Clara", "Dan", "Eva", "Leo").map(::memberColor)
    Canvas(modifier.size(DefaultSize)) {
        drawBackdrop(owed.copy(alpha = 0.16f))
        val pieces = listOf(
            Offset(0.18f, 0.24f),
            Offset(0.8f, 0.2f),
            Offset(0.12f, 0.6f),
            Offset(0.86f, 0.56f),
            Offset(0.3f, 0.86f),
            Offset(0.72f, 0.88f),
        )
        pieces.forEachIndexed { index, position ->
            val at = Offset(u(position.x), u(position.y))
            rotate(degrees = index * 37f, pivot = at) {
                drawRoundRect(
                    color = confetti[index],
                    topLeft = at - Offset(u(0.035f), u(0.015f)),
                    size = Size(u(0.07f), u(0.03f)),
                    cornerRadius = CornerRadius(u(0.01f)),
                )
            }
        }
        drawCircle(owed, radius = u(0.24f), center = center)
        val check = Path().apply {
            moveTo(u(0.39f), u(0.51f))
            lineTo(u(0.47f), u(0.59f))
            lineTo(u(0.62f), u(0.43f))
        }
        drawPath(check, card, style = Stroke(u(0.05f), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

private val DefaultSize = 168.dp

/** Converts a unit-space coordinate to pixels. */
private fun DrawScope.u(fraction: Float): Float = fraction * size.minDimension

private fun DrawScope.drawBackdrop(color: Color) = drawCircle(color, radius = u(0.46f))

private fun DrawScope.drawCoin(center: Offset, color: Color, rim: Color) {
    drawCircle(color, radius = u(0.09f), center = center)
    drawCircle(rim.copy(alpha = 0.5f), radius = u(0.06f), center = center, style = Stroke(u(0.012f)))
}

private fun dashes(length: Float) = PathEffect.dashPathEffect(floatArrayOf(length, length * 0.8f))

@Preview
@Composable
private fun IllustrationsPreview() {
    TripSplitTheme {
        Row {
            SuitcaseIllustration()
            ReceiptIllustration()
            CelebrationIllustration()
        }
    }
}
