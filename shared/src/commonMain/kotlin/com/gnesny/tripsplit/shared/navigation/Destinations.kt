package com.gnesny.tripsplit.shared.navigation

import kotlinx.serialization.Serializable

@Serializable
internal data object TripsDestination

@Serializable
internal data object CreateTripDestination

@Serializable
internal data class TripDetailDestination(val tripId: Long)

@Serializable
internal data class AddExpenseDestination(val tripId: Long)

@Serializable
internal data class SettleUpDestination(val tripId: Long)
