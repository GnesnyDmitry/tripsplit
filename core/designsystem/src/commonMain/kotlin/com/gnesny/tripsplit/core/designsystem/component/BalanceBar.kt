package com.gnesny.tripsplit.core.designsystem.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gnesny.tripsplit.core.designsystem.theme.TripSplitTheme
import kotlin.math.absoluteValue

/**
 * A diverging bar centered on zero: [fraction] in `-1..1` grows left in the "owes" color
 * or right in the "owed" color. The bar springs from the center whenever the value changes.
 */
@Composable
fun BalanceBar(
    fraction: Float,
    modifier: Modifier = Modifier,
    thickness: Dp = 10.dp,
) {
    val animated = remember { Animatable(0f) }
    LaunchedEffect(fraction) {
        animated.animateTo(
            targetValue = fraction.coerceIn(-1f, 1f),
            animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
        )
    }
    val colors = TripSplitTheme.colors
    val centerTick = MaterialTheme.colorScheme.outline
    Canvas(modifier.fillMaxWidth().height(thickness)) {
        val radius = CornerRadius(size.height / 2)
        val half = size.width / 2
        drawRoundRect(colors.chartTrack, cornerRadius = radius)
        val length = half * animated.value.absoluteValue
        if (length > 0f) {
            drawRoundRect(
                color = if (animated.value > 0f) colors.owed else colors.owes,
                topLeft = Offset(if (animated.value > 0f) half else half - length, 0f),
                size = Size(length, size.height),
                cornerRadius = radius,
            )
        }
        val tick = 2.dp.toPx()
        drawRect(centerTick, Offset(half - tick / 2, 0f), Size(tick, size.height))
    }
}

@Preview
@Composable
private fun BalanceBarPreview() {
    TripSplitTheme {
        Column(Modifier.padding(16.dp)) {
            BalanceBar(fraction = 0.8f, modifier = Modifier.padding(vertical = 8.dp))
            BalanceBar(fraction = -0.45f, modifier = Modifier.padding(vertical = 8.dp))
            BalanceBar(fraction = 0f, modifier = Modifier.padding(vertical = 8.dp))
        }
    }
}
