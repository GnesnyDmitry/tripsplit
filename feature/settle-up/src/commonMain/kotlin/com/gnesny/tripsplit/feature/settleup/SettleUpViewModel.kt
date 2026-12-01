package com.gnesny.tripsplit.feature.settleup

import androidx.lifecycle.viewModelScope
import com.gnesny.tripsplit.core.domain.balance.BalanceResult
import com.gnesny.tripsplit.core.domain.model.TripId
import com.gnesny.tripsplit.core.domain.repository.ExchangeRateRepository
import com.gnesny.tripsplit.core.domain.repository.RatesRefreshResult
import com.gnesny.tripsplit.core.domain.usecase.ObserveTripBalancesUseCase
import com.gnesny.tripsplit.core.domain.usecase.TripBalances
import com.gnesny.tripsplit.core.mvi.MviViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class SettleUpViewModel(
    tripId: TripId,
    observeTripBalances: ObserveTripBalancesUseCase,
    private val exchangeRateRepository: ExchangeRateRepository,
) : MviViewModel<SettleUpState, SettleUpIntent, SettleUpEffect>(SettleUpState()) {

    init {
        observeTripBalances(tripId)
            .onEach { balances -> setState { balances.toState(isRefreshing) } }
            .launchIn(viewModelScope)
    }

    override fun onIntent(intent: SettleUpIntent) {
        when (intent) {
            SettleUpIntent.RefreshRates -> refreshRates()
            SettleUpIntent.Back -> sendEffect(SettleUpEffect.NavigateBack)
        }
    }

    private fun refreshRates() {
        if (currentState.isRefreshing) return
        setState { copy(isRefreshing = true) }
        viewModelScope.launch {
            val message = when (exchangeRateRepository.refresh()) {
                RatesRefreshResult.Updated -> SettleUpMessage.RatesUpdated
                RatesRefreshResult.Unavailable -> SettleUpMessage.RatesUnavailable
            }
            setState { copy(isRefreshing = false) }
            sendEffect(SettleUpEffect.ShowMessage(message))
        }
    }

    private fun TripBalances.toState(isRefreshing: Boolean): SettleUpState = when (val result = result) {
        is BalanceResult.MissingRates -> SettleUpState(
            isLoading = false,
            ratesStatus = RatesStatus.Missing(result.currencies.sortedBy { it.value }),
            isRefreshing = isRefreshing,
        )
        is BalanceResult.Ready -> SettleUpState(
            isLoading = false,
            totalSpent = result.sheet.totalSpent,
            balances = result.sheet.balances
                .map { MemberBalance(it.member.name, it.net) }
                .sortedByDescending { it.net.minorUnits },
            transfers = settlements.map { Transfer(it.from.name, it.to.name, it.amount) },
            ratesStatus = ratesStatus(),
            isRefreshing = isRefreshing,
        )
    }

    private fun TripBalances.ratesStatus(): RatesStatus {
        val needsRates = expenses.any { it.amount.currency != trip.baseCurrency }
        val updatedAt = rates?.updatedAt
        return if (needsRates && updatedAt != null) RatesStatus.Cached(updatedAt) else RatesStatus.NotNeeded
    }
}
