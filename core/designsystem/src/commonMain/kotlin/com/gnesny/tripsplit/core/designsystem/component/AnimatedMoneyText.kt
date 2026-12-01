package com.gnesny.tripsplit.core.designsystem.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import com.gnesny.tripsplit.core.designsystem.format.MoneyFormatter
import com.gnesny.tripsplit.core.designsystem.theme.withTabularFigures
import com.gnesny.tripsplit.core.domain.model.Money
import kotlin.math.roundToLong

/**
 * Shows [money] and counts up to it on first display and whenever the amount changes.
 * The last shown amount is saved, so returning to a screen only animates what changed.
 * Intermediate frames are rounded; the final frame always shows the exact amount.
 */
@Composable
fun AnimatedMoneyText(
    money: Money,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    showPlusSign: Boolean = false,
) {
    val target = money.minorUnits.toFloat()
    var lastShown by rememberSaveable { mutableFloatStateOf(0f) }
    val animatable = remember { Animatable(lastShown) }
    LaunchedEffect(target) {
        animatable.animateTo(target, tween(COUNT_DURATION_MILLIS))
        lastShown = target
    }
    val shown = if (animatable.value == target) money.minorUnits else animatable.value.roundToLong()
    Text(
        text = MoneyFormatter.format(money.copy(minorUnits = shown), showPlusSign),
        style = style.withTabularFigures(),
        color = color,
        maxLines = 1,
        modifier = modifier,
    )
}

private const val COUNT_DURATION_MILLIS = 900
