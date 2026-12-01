package com.gnesny.tripsplit.feature.trips.list

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.gnesny.tripsplit.core.designsystem.theme.TripSplitTheme
import com.gnesny.tripsplit.core.domain.model.CurrencyCode
import com.gnesny.tripsplit.core.domain.model.Money
import com.gnesny.tripsplit.core.domain.model.TripId

private val PreviewTrips = TripsState(
    isLoading = false,
    trips = listOf(
        TripCard(TripId(1), "Lisbon", listOf("Anna", "Ben", "Clara", "Dan"), 6, Money(94_020, CurrencyCode.EUR)),
        TripCard(TripId(2), "Tokyo", listOf("Anna", "Mika"), 12, Money(186_400, CurrencyCode.of("JPY"))),
    ),
)

@Preview
@Composable
private fun TripsScreenPreview() {
    TripSplitTheme(darkTheme = false) { TripsScreen(PreviewTrips, onIntent = {}) }
}

@Preview
@Composable
private fun TripsScreenDarkPreview() {
    TripSplitTheme(darkTheme = true) { TripsScreen(PreviewTrips, onIntent = {}) }
}

@Preview
@Composable
private fun TripsScreenEmptyPreview() {
    TripSplitTheme { TripsScreen(TripsState(isLoading = false), onIntent = {}) }
}
