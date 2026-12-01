package com.gnesny.tripsplit.core.designsystem.motion

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape

/** Provided by the navigation host so screens can animate elements across destinations. */
@OptIn(ExperimentalSharedTransitionApi::class)
val LocalSharedTransitionScope = compositionLocalOf<SharedTransitionScope?> { null }

/** The enter/exit scope of the destination currently being composed. */
val LocalNavAnimatedVisibilityScope = compositionLocalOf<AnimatedVisibilityScope?> { null }

/**
 * A box whose bounds morph into the box with the same [key] on the next screen.
 * Outside a navigation transition (previews, screenshot tests) it is a plain clipped box.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SharedBoundsBox(
    key: Any,
    modifier: Modifier = Modifier,
    shape: Shape = RectangleShape,
    content: @Composable BoxScope.() -> Unit,
) {
    val transitionScope = LocalSharedTransitionScope.current
    val visibilityScope = LocalNavAnimatedVisibilityScope.current
    val shared = if (transitionScope != null && visibilityScope != null) {
        with(transitionScope) {
            Modifier.sharedBounds(
                sharedContentState = rememberSharedContentState(key),
                animatedVisibilityScope = visibilityScope,
                clipInOverlayDuringTransition = OverlayClip(shape),
            )
        }
    } else {
        Modifier
    }
    Box(modifier = modifier.then(shared).clip(shape), content = content)
}

/** Shared-element key of a trip's cover, used by the trip card and the trip header. */
fun tripCoverKey(tripId: Long): String = "trip-cover-$tripId"
