package com.gnesny.tripsplit.core.designsystem.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Deep lagoon teal + warm sunset coral: a calm "travel" palette with a clear owes/owed contrast.
internal object Palette {
    val Lagoon10 = Color(0xFF00201C)
    val Lagoon20 = Color(0xFF003731)
    val Lagoon30 = Color(0xFF005048)
    val Lagoon40 = Color(0xFF0B6B60)
    val Lagoon80 = Color(0xFF7DD6C8)
    val Lagoon90 = Color(0xFFB8F0E5)

    val Coral30 = Color(0xFF7A2E17)
    val Coral40 = Color(0xFFB4492A)
    val Coral80 = Color(0xFFFFB59E)
    val Coral90 = Color(0xFFFFDBD0)

    val Sand10 = Color(0xFF1B1C1A)
    val Sand30 = Color(0xFF474744)
    val Sand90 = Color(0xFFE4E2DD)
    val Sand95 = Color(0xFFF2F0EA)
    val Sand98 = Color(0xFFFBF9F4)
    val Sand99 = Color(0xFFFFFCF7)

    // Dark surfaces keep a hint of the lagoon instead of flat grey.
    val Night6 = Color(0xFF0D1513)
    val Night10 = Color(0xFF141D1B)
    val Night14 = Color(0xFF1A2422)
    val Night18 = Color(0xFF212C29)
    val Night24 = Color(0xFF2A3633)
    val Night90 = Color(0xFFDCE5E1)

    val Slate50 = Color(0xFF6F7975)
    val Slate60 = Color(0xFF899390)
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
    tertiary = Palette.Lagoon80,
    background = Palette.Night6,
    onBackground = Palette.Night90,
    surface = Palette.Night6,
    onSurface = Palette.Night90,
    surfaceVariant = Palette.Night24,
    onSurfaceVariant = Palette.Slate80,
    surfaceContainerLowest = Palette.Night10,
    surfaceContainerLow = Palette.Night14,
    surfaceContainer = Palette.Night14,
    surfaceContainerHigh = Palette.Night18,
    surfaceContainerHighest = Palette.Night24,
    outline = Palette.Slate60,
    outlineVariant = Palette.Night24,
)

/** Semantic colors Material 3 has no slot for. */
@Immutable
data class ExtendedColors(
    /** The group owes this member money. */
    val owed: Color,
    /** This member owes the group money. */
    val owes: Color,
    /** Raised cards on the [androidx.compose.material3.ColorScheme.background]. */
    val card: Color,
    /** Unfilled part of charts and progress bars. */
    val chartTrack: Color,
)

internal val LightExtendedColors = ExtendedColors(
    owed = Palette.Mint40,
    owes = Palette.Coral40,
    card = Color.White,
    chartTrack = Palette.Sand90,
)

internal val DarkExtendedColors = ExtendedColors(
    owed = Palette.Mint80,
    owes = Palette.Coral80,
    card = Palette.Night14,
    chartTrack = Palette.Night24,
)

internal val LagoonGradientStart = Palette.Lagoon40
internal val LagoonGradientEnd = Palette.Lagoon20
