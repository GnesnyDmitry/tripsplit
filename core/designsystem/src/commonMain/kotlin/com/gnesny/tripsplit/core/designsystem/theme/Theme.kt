package com.gnesny.tripsplit.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp

private val LocalBalanceColors = staticCompositionLocalOf { LightBalanceColors }

private val TripSplitShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

@Composable
fun TripSplitTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalBalanceColors provides if (darkTheme) DarkBalanceColors else LightBalanceColors,
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = tripSplitTypography(),
            shapes = TripSplitShapes,
            content = content,
        )
    }
}

/** Access to design tokens that extend [MaterialTheme]. */
object TripSplitTheme {
    val balanceColors: BalanceColors
        @Composable
        @ReadOnlyComposable
        get() = LocalBalanceColors.current

    val heroGradient: Brush
        get() = Brush.linearGradient(listOf(LagoonGradientStart, LagoonGradientEnd))
}
