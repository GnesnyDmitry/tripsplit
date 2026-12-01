package com.gnesny.tripsplit.feature.settleup

import com.gnesny.tripsplit.core.domain.model.CurrencyCode
import com.gnesny.tripsplit.core.domain.model.Money
import kotlin.time.Instant

data class SettleUpState(
    val isLoading: Boolean = true,
    val totalSpent: Money? = null,
    val balances: List<MemberBalance> = emptyList(),
    val transfers: List<Transfer> = emptyList(),
    val ratesStatus: RatesStatus = RatesStatus.NotNeeded,
    val isRefreshing: Boolean = false,
)

data class MemberBalance(val name: String, val net: Money)

data class Transfer(val fromName: String, val toName: String, val amount: Money)

sealed interface RatesStatus {
    /** Every expense is in the trip currency. */
    data object NotNeeded : RatesStatus

    data class Cached(val updatedAt: Instant) : RatesStatus

    data class Missing(val currencies: List<CurrencyCode>) : RatesStatus
}

sealed interface SettleUpIntent {
    data object RefreshRates : SettleUpIntent

    data object Back : SettleUpIntent
}

sealed interface SettleUpEffect {
    data class ShowMessage(val message: SettleUpMessage) : SettleUpEffect

    data object NavigateBack : SettleUpEffect
}

enum class SettleUpMessage { RatesUpdated, RatesUnavailable }
