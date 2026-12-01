package com.gnesny.tripsplit.feature.expenses.add

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.gnesny.tripsplit.core.designsystem.theme.TripSplitTheme
import com.gnesny.tripsplit.core.domain.model.Member
import com.gnesny.tripsplit.core.domain.model.MemberId

private val PreviewMembers =
    listOf(Member(MemberId(1), "Anna"), Member(MemberId(2), "Ben"), Member(MemberId(3), "Clara"))

@Preview
@Composable
private fun AddExpenseScreenPreview() {
    TripSplitTheme {
        AddExpenseScreen(
            state = AddExpenseState(
                isLoading = false,
                title = "Sunset sailing",
                amountInput = "136",
                members = PreviewMembers,
                paidBy = MemberId(2),
                splitAmong = PreviewMembers.map { it.id }.toSet(),
            ),
            onIntent = {},
        )
    }
}
