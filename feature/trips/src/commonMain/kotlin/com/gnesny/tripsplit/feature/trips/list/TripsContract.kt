package com.gnesny.tripsplit.feature.trips.list

import com.gnesny.tripsplit.core.domain.model.Money
import com.gnesny.tripsplit.core.domain.model.TripId

data class TripsState(
    val isLoading: Boolean = true,
    val trips: List<TripCard> = emptyList(),
)

data class TripCard(
    val id: TripId,
    val name: String,
    val memberNames: List<String>,
    val expenseCount: Int,
    /** `null` while some expense currency has no exchange rate yet. */
    val totalSpent: Money?,
)

sealed interface TripsIntent {
    data class OpenTrip(val id: TripId) : TripsIntent

    data object CreateTrip : TripsIntent
}

sealed interface TripsEffect {
    data class NavigateToTrip(val id: TripId) : TripsEffect

    data object NavigateToCreateTrip : TripsEffect
}
