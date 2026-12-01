package com.gnesny.tripsplit.core.designsystem.cover

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import kotlin.math.absoluteValue

/** The silhouette drawn in front of a trip's sky. */
enum class Landscape { Mountains, Waves, Hills }

/**
 * A generated cover for a trip: a two-tone sky, a sun and two layers of landscape.
 * Every trip gets a stable cover from its id, so the list card and the trip header always match.
 */
@Immutable
data class TripCover(
    val skyTop: Color,
    val skyBottom: Color,
    val sun: Color,
    val farLayer: Color,
    val nearLayer: Color,
    val landscape: Landscape,
) {
    companion object {
        fun forTrip(seed: Long): TripCover {
            val index = seed.absoluteValue
            val palette = palettes[(index % palettes.size).toInt()]
            val landscape = Landscape.entries[(index % Landscape.entries.size).toInt()]
            return palette.copy(landscape = landscape)
        }

        private val palettes = listOf(
            // Lagoon
            TripCover(
                skyTop = Color(0xFF0B5F57),
                skyBottom = Color(0xFF5BB9A8),
                sun = Color(0xFFFFD58A),
                farLayer = Color(0xFF0A4F48),
                nearLayer = Color(0xFF053531),
                landscape = Landscape.Waves,
            ),
            // Sunset
            TripCover(
                skyTop = Color(0xFFB4492A),
                skyBottom = Color(0xFFF4A962),
                sun = Color(0xFFFFEBB8),
                farLayer = Color(0xFF8E3424),
                nearLayer = Color(0xFF5C1F1A),
                landscape = Landscape.Waves,
            ),
            // Dusk
            TripCover(
                skyTop = Color(0xFF34348A),
                skyBottom = Color(0xFFB27CC4),
                sun = Color(0xFFFFC9A3),
                farLayer = Color(0xFF2B2A68),
                nearLayer = Color(0xFF1B1A45),
                landscape = Landscape.Hills,
            ),
            // Alpine
            TripCover(
                skyTop = Color(0xFF1D5895),
                skyBottom = Color(0xFF93C6EA),
                sun = Color(0xFFFFF3C9),
                farLayer = Color(0xFF3A6290),
                nearLayer = Color(0xFF1B3552),
                landscape = Landscape.Mountains,
            ),
            // Citrus
            TripCover(
                skyTop = Color(0xFFC06A00),
                skyBottom = Color(0xFFF6CD61),
                sun = Color(0xFFFFF7DB),
                farLayer = Color(0xFF915000),
                nearLayer = Color(0xFF5E3400),
                landscape = Landscape.Hills,
            ),
            // Orchid
            TripCover(
                skyTop = Color(0xFF8E3A84),
                skyBottom = Color(0xFFF28FA7),
                sun = Color(0xFFFFE2C4),
                farLayer = Color(0xFF6A2964),
                nearLayer = Color(0xFF431A40),
                landscape = Landscape.Mountains,
            ),
        )
    }
}
