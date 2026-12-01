package com.gnesny.tripsplit.core.designsystem.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

/**
 * Fades and slides [content] up the first time it is shown, delayed by its [index] so lists
 * cascade in. The item remembers that it has appeared, so scrolling back does not replay it.
 */
@Composable
fun StaggeredAppear(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    var hasAppeared by rememberSaveable { mutableStateOf(false) }
    val progress = remember { Animatable(if (hasAppeared) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (!hasAppeared) {
            // The delay is part of the animation spec, so it runs on the frame clock like the motion itself.
            val delayMillis = index.coerceAtMost(MAX_STAGGERED_ITEMS) * STAGGER_MILLIS
            progress.animateTo(1f, tween(APPEAR_MILLIS, delayMillis, LinearOutSlowInEasing))
            hasAppeared = true
        }
    }
    Box(
        modifier = modifier.graphicsLayer {
            alpha = progress.value
            translationY = (1f - progress.value) * OFFSET.toPx()
        },
        content = content,
    )
}

private const val STAGGER_MILLIS = 60
private const val APPEAR_MILLIS = 450
private const val MAX_STAGGERED_ITEMS = 8
private val OFFSET = 32.dp
