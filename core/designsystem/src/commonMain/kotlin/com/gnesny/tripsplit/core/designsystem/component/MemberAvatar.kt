package com.gnesny.tripsplit.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.absoluteValue

private val AvatarColors = listOf(
    Color(0xFF0B6B60),
    Color(0xFFB4492A),
    Color(0xFF5B5BD6),
    Color(0xFFC07A00),
    Color(0xFF2A7AB4),
    Color(0xFF9C3F8E),
    Color(0xFF1E7A4C),
)

/** A stable color for a member, shared by their avatar and their slice in charts. */
fun memberColor(name: String): Color = AvatarColors[name.hashCode().absoluteValue % AvatarColors.size]

/** Circle with the member's initial; the color is stable for a given name. */
@Composable
fun MemberAvatar(
    name: String,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .background(memberColor(name), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = name.trim().take(1).uppercase(),
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.42f).sp,
        )
    }
}

/** Overlapping avatars, e.g. trip members on a card. */
@Composable
fun AvatarStack(
    names: List<String>,
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
    maxVisible: Int = 4,
    borderColor: Color = MaterialTheme.colorScheme.surfaceContainerLowest,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(-size / 3),
    ) {
        names.take(maxVisible).forEach { name ->
            MemberAvatar(
                name = name,
                size = size,
                modifier = Modifier.border(2.dp, borderColor, CircleShape),
            )
        }
    }
}
