package com.gnesny.tripsplit.feature.trips.create

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.gnesny.tripsplit.core.designsystem.theme.TripSplitTheme

@Preview
@Composable
private fun CreateTripScreenPreview() {
    TripSplitTheme {
        CreateTripScreen(
            state = CreateTripState(name = "Lisbon", members = listOf("Anna", "Ben", "Clara")),
            onIntent = {},
        )
    }
}
