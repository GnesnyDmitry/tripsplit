package com.gnesny.tripsplit.feature.expenses.detail

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.gnesny.tripsplit.core.designsystem.theme.TripSplitTheme
import com.gnesny.tripsplit.core.domain.model.CurrencyCode
import com.gnesny.tripsplit.core.domain.model.ExpenseId
import com.gnesny.tripsplit.core.domain.model.Money
import com.gnesny.tripsplit.core.domain.model.TripId
import kotlin.time.Instant

private val PreviewDetail = TripDetailState(
    tripId = TripId(1),
    isLoading = false,
    tripName = "Lisbon",
    memberNames = listOf("Anna", "Ben", "Clara"),
    totalSpent = Money(61_640, CurrencyCode.EUR),
    expenses = listOf(
        ExpenseRow(
            id = ExpenseId(2),
            title = "Dinner at Time Out Market",
            amount = Money(9_640, CurrencyCode.EUR),
            amountInBaseCurrency = null,
            paidByName = "Clara",
            participantCount = 3,
            createdAt = Instant.parse("2026-11-22T20:00:00Z"),
        ),
        ExpenseRow(
            id = ExpenseId(1),
            title = "Apartment in Alfama",
            amount = Money(52_000, CurrencyCode.EUR),
            amountInBaseCurrency = null,
            paidByName = "Anna",
            participantCount = 3,
            createdAt = Instant.parse("2026-11-20T12:00:00Z"),
        ),
    ),
    spending = listOf(
        MemberSpending("Anna", Money(52_000, CurrencyCode.EUR)),
        MemberSpending("Clara", Money(9_640, CurrencyCode.EUR)),
    ),
)

@Preview
@Composable
private fun TripDetailScreenPreview() {
    TripSplitTheme(darkTheme = false) { TripDetailScreen(PreviewDetail, onIntent = {}) }
}

@Preview
@Composable
private fun TripDetailScreenDarkPreview() {
    TripSplitTheme(darkTheme = true) { TripDetailScreen(PreviewDetail, onIntent = {}) }
}

@Preview
@Composable
private fun TripDetailScreenEmptyPreview() {
    TripSplitTheme {
        TripDetailScreen(PreviewDetail.copy(expenses = emptyList(), spending = emptyList()), onIntent = {})
    }
}
