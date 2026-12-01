package com.gnesny.tripsplit.feature.trips.list

import androidx.lifecycle.viewModelScope
import com.gnesny.tripsplit.core.domain.repository.ExchangeRateRepository
import com.gnesny.tripsplit.core.domain.usecase.ObserveTripOverviewsUseCase
import com.gnesny.tripsplit.core.domain.usecase.TripOverview
import com.gnesny.tripsplit.core.mvi.MviViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class TripsViewModel(
    observeTripOverviews: ObserveTripOverviewsUseCase,
    exchangeRateRepository: ExchangeRateRepository,
) : MviViewModel<TripsState, TripsIntent, TripsEffect>(TripsState()) {

    init {
        observeTripOverviews()
            .onEach { overviews -> setState { copy(isLoading = false, trips = overviews.map { it.toCard() }) } }
            .launchIn(viewModelScope)
        // The home screen is the app's entry point: keep the offline rates cache fresh in the background.
        viewModelScope.launch { exchangeRateRepository.refresh() }
    }

    override fun onIntent(intent: TripsIntent) {
        when (intent) {
            is TripsIntent.OpenTrip -> sendEffect(TripsEffect.NavigateToTrip(intent.id))
            TripsIntent.CreateTrip -> sendEffect(TripsEffect.NavigateToCreateTrip)
        }
    }

    private fun TripOverview.toCard() = TripCard(
        id = trip.id,
        name = trip.name,
        memberNames = trip.members.map { it.name },
        expenseCount = expenseCount,
        totalSpent = totalSpent,
    )
}
