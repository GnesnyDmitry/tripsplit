package com.gnesny.tripsplit.core.designsystem.cover

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import com.gnesny.tripsplit.core.designsystem.motion.SharedBoundsBox
import com.gnesny.tripsplit.core.designsystem.motion.tripCoverKey

/**
 * A trip's generated cover with [content] on top. A bottom scrim keeps white text readable.
 * The cover morphs between the trip card and the trip header during navigation.
 */
@Composable
fun TripCoverBox(
    tripId: Long,
    modifier: Modifier = Modifier,
    shape: Shape = RectangleShape,
    content: @Composable BoxScope.() -> Unit,
) {
    val cover = remember(tripId) { TripCover.forTrip(tripId) }
    SharedBoundsBox(key = tripCoverKey(tripId), shape = shape, modifier = modifier) {
        TripCoverArt(cover, Modifier.matchParentSize())
        Box(
            Modifier
                .matchParentSize()
                .background(Brush.verticalGradient(0.35f to Color.Transparent, 1f to Scrim)),
        )
        content()
    }
}

private val Scrim = Color.Black.copy(alpha = 0.45f)
