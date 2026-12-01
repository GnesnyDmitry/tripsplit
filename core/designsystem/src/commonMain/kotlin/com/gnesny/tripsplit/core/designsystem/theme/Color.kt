package com.gnesny.tripsplit.core.designsystem.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Deep lagoon teal + warm sunset coral: a calm "travel" palette with a clear owes/owed contrast.
internal object Palette {
    val Lagoon10 = Color(0xFF00201C)
    val Lagoon20 = Color(0xFF003731)
    val Lagoon30 = Color(0xFF005048)
    val Lagoon40 = Color(0xFF0B6B60)
    val Lagoon80 = Color(0xFF7DD6C8)
    val Lagoon90 = Color(0xFFB8F0E5)
    val Lagoon95 = Color(0xFFDDF7F1)

    val Coral30 = Color(0xFF7A2E17)
    val Coral40 = Color(0xFFB4492A)
    val Coral80 = Color(0xFFFFB59E)
    val Coral90 = Color(0xFFFFDBD0)

    val Sand10 = Color(0xFF1B1C1A)
    val Sand20 = Color(0xFF30312E)
    val Sand30 = Color(0xFF474744)
    val Sand90 = Color(0xFFE4E2DD)
    val Sand95 = Color(0xFFF2F0EA)
    val Sand98 = Color(0xFFFBF9F4)
    val Sand99 = Color(0xFFFFFCF7)

    val Slate50 = Color(0xFF6F7975)
    val Slate80 = Color(0xFFBFC9C4)

    val Mint40 = Color(0xFF1E7A4C)
    val Mint80 = Color(0xFF8BD8A9)
}

internal val LightColors = lightColorScheme(
    primary = Palette.Lagoon40,
    onPrimary = Color.White,
    primaryContainer = Palette.Lagoon90,
    onPrimaryContainer = Palette.Lagoon10,
    secondary = Palette.Coral40,
    onSecondary = Color.White,
    secondaryContainer = Palette.Coral90,
    onSecondaryContainer = Palette.Coral30,
    tertiary = Palette.Lagoon30,
    background = Palette.Sand98,
    onBackground = Palette.Sand10,
    surface = Palette.Sand98,
    onSurface = Palette.Sand10,
    surfaceVariant = Palette.Sand90,
    onSurfaceVariant = Palette.Sand30,
    surfaceContainerLowest = Palette.Sand99,
    surfaceContainerLow = Palette.Sand95,
    surfaceContainer = Palette.Sand95,
    surfaceContainerHigh = Palette.Sand90,
    outline = Palette.Slate50,
    outlineVariant = Palette.Slate80,
)

internal val DarkColors = darkColorScheme(
    primary = Palette.Lagoon80,
    onPrimary = Palette.Lagoon20,
    primaryContainer = Palette.Lagoon30,
    onPrimaryContainer = Palette.Lagoon90,
    secondary = Palette.Coral80,
    onSecondary = Palette.Coral30,
    secondaryContainer = Palette.Coral30,
    onSecondaryContainer = Palette.Coral90,
    background = Palette.Sand10,
    onBackground = Palette.Sand90,
    surface = Palette.Sand10,
    onSurface = Palette.Sand90,
    surfaceVariant = Palette.Sand30,
    onSurfaceVariant = Palette.Slate80,
    surfaceContainer = Palette.Sand20,
    outline = Palette.Slate50,
)

/** Semantic colors Material 3 has no slot for. */
data class BalanceColors(val owed: Color, val owes: Color)

internal val LightBalanceColors = BalanceColors(owed = Palette.Mint40, owes = Palette.Coral40)
internal val DarkBalanceColors = BalanceColors(owed = Palette.Mint80, owes = Palette.Coral80)

internal val LagoonGradientStart = Palette.Lagoon40
internal val LagoonGradientEnd = Palette.Lagoon20
