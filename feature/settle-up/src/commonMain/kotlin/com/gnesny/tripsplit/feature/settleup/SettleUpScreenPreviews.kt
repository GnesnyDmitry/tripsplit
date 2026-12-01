package com.gnesny.tripsplit.feature.settleup

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.gnesny.tripsplit.core.designsystem.theme.TripSplitTheme
import com.gnesny.tripsplit.core.domain.model.CurrencyCode
import com.gnesny.tripsplit.core.domain.model.Money
import kotlin.time.Instant

private val PreviewSettleUp = SettleUpState(
    isLoading = false,
    totalSpent = Money(61_640, CurrencyCode.EUR),
    balances = listOf(
        MemberBalance("Anna", Money(31_453, CurrencyCode.EUR)),
        MemberBalance("Clara", Money(-10_907, CurrencyCode.EUR)),
        MemberBalance("Ben", Money(-20_546, CurrencyCode.EUR)),
    ),
    transfers = listOf(
        Transfer("Ben", "Anna", Money(20_546, CurrencyCode.EUR)),
        Transfer("Clara", "Anna", Money(10_907, CurrencyCode.EUR)),
    ),
    ratesStatus = RatesStatus.Cached(Instant.parse("2026-11-30T15:00:00Z")),
)

@Preview
@Composable
private fun SettleUpScreenPreview() {
    TripSplitTheme(darkTheme = false) { SettleUpScreen(PreviewSettleUp, onIntent = {}) }
}

@Preview
@Composable
private fun SettleUpScreenDarkPreview() {
    TripSplitTheme(darkTheme = true) { SettleUpScreen(PreviewSettleUp, onIntent = {}) }
}

@Preview
@Composable
private fun SettleUpScreenSettledPreview() {
    TripSplitTheme {
        SettleUpScreen(
            PreviewSettleUp.copy(
                balances = PreviewSettleUp.balances.map { it.copy(net = Money(0, CurrencyCode.EUR)) },
                transfers = emptyList(),
            ),
            onIntent = {},
        )
    }
}
