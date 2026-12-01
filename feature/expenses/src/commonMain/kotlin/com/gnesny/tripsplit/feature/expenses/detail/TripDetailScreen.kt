package com.gnesny.tripsplit.feature.expenses.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gnesny.tripsplit.core.designsystem.component.AvatarStack
import com.gnesny.tripsplit.core.designsystem.component.EmptyState
import com.gnesny.tripsplit.core.designsystem.component.MemberAvatar
import com.gnesny.tripsplit.core.designsystem.component.SectionHeader
import com.gnesny.tripsplit.core.designsystem.component.TripSplitTopBar
import com.gnesny.tripsplit.core.designsystem.format.DateFormatter
import com.gnesny.tripsplit.core.designsystem.format.MoneyFormatter
import com.gnesny.tripsplit.core.designsystem.theme.TripSplitTheme
import com.gnesny.tripsplit.core.domain.model.TripId
import com.gnesny.tripsplit.core.mvi.ObserveEffects
import com.gnesny.tripsplit.feature.expenses.resources.Res
import com.gnesny.tripsplit.feature.expenses.resources.trip_detail_add_expense
import com.gnesny.tripsplit.feature.expenses.resources.trip_detail_converted
import com.gnesny.tripsplit.feature.expenses.resources.trip_detail_delete_expense
import com.gnesny.tripsplit.feature.expenses.resources.trip_detail_empty_message
import com.gnesny.tripsplit.feature.expenses.resources.trip_detail_empty_title
import com.gnesny.tripsplit.feature.expenses.resources.trip_detail_expenses_header
import com.gnesny.tripsplit.feature.expenses.resources.trip_detail_paid_by
import com.gnesny.tripsplit.feature.expenses.resources.trip_detail_row_subtitle
import com.gnesny.tripsplit.feature.expenses.resources.trip_detail_settle_up
import com.gnesny.tripsplit.feature.expenses.resources.trip_detail_split_count
import com.gnesny.tripsplit.feature.expenses.resources.trip_detail_total_spent
import com.gnesny.tripsplit.feature.expenses.resources.trip_detail_total_unavailable
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun TripDetailRoute(
    tripId: TripId,
    onAddExpense: (TripId) -> Unit,
    onSettleUp: (TripId) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TripDetailViewModel = koinViewModel { parametersOf(tripId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ObserveEffects(viewModel.effects) { effect ->
        when (effect) {
            is TripDetailEffect.NavigateToAddExpense -> onAddExpense(effect.tripId)
            is TripDetailEffect.NavigateToSettleUp -> onSettleUp(effect.tripId)
            TripDetailEffect.NavigateBack -> onBack()
        }
    }
    TripDetailScreen(state = state, onIntent = viewModel::onIntent, modifier = modifier)
}

@Composable
fun TripDetailScreen(
    state: TripDetailState,
    onIntent: (TripDetailIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { TripSplitTopBar(title = state.tripName, onBack = { onIntent(TripDetailIntent.Back) }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { onIntent(TripDetailIntent.AddExpense) },
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text(stringResource(Res.string.trip_detail_add_expense)) },
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary,
            )
        },
    ) { padding ->
        if (state.isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), Alignment.Center) { CircularProgressIndicator() }
        } else {
            ExpenseList(state, onIntent, PaddingValues(top = padding.calculateTopPadding()))
        }
    }
}

@Composable
private fun ExpenseList(
    state: TripDetailState,
    onIntent: (TripDetailIntent) -> Unit,
    contentPadding: PaddingValues,
) {
    LazyColumn(contentPadding = contentPadding, modifier = Modifier.fillMaxSize()) {
        item {
            SummaryCard(state, onSettleUp = { onIntent(TripDetailIntent.SettleUp) })
        }
        item {
            SectionHeader(
                text = stringResource(Res.string.trip_detail_expenses_header),
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }
        if (state.expenses.isEmpty()) {
            item {
                EmptyState(
                    icon = Icons.Filled.ShoppingCart,
                    title = stringResource(Res.string.trip_detail_empty_title),
                    message = stringResource(Res.string.trip_detail_empty_message),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        items(state.expenses, key = { it.id.value }) { expense ->
            SwipeToDelete(onDelete = { onIntent(TripDetailIntent.DeleteExpense(expense.id)) }) {
                ExpenseRowItem(expense)
            }
        }
        item { Spacer(Modifier.size(96.dp)) }
    }
}

@Composable
private fun SummaryCard(state: TripDetailState, onSettleUp: () -> Unit) {
    Column(
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .fillMaxWidth()
            .background(TripSplitTheme.heroGradient, MaterialTheme.shapes.large)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        val onHero = MaterialTheme.colorScheme.onPrimary
        Text(
            text = stringResource(Res.string.trip_detail_total_spent),
            style = MaterialTheme.typography.labelLarge,
            color = onHero.copy(alpha = 0.8f),
        )
        Text(
            text = state.totalSpent?.let(MoneyFormatter::format)
                ?: stringResource(Res.string.trip_detail_total_unavailable),
            style = if (state.totalSpent != null) {
                MaterialTheme.typography.displayMedium
            } else {
                MaterialTheme.typography.titleMedium
            },
            color = onHero,
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
        ) {
            AvatarStack(state.memberNames, size = 32.dp, modifier = Modifier.weight(1f))
            Button(
                onClick = onSettleUp,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    contentColor = MaterialTheme.colorScheme.primary,
                ),
            ) {
                Text(stringResource(Res.string.trip_detail_settle_up))
            }
        }
    }
}

@Composable
private fun ExpenseRowItem(expense: ExpenseRow) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        MemberAvatar(expense.paidByName, size = 44.dp)
        Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
            Text(expense.title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = stringResource(
                    Res.string.trip_detail_row_subtitle,
                    stringResource(Res.string.trip_detail_paid_by, expense.paidByName),
                    pluralStringResource(
                        Res.plurals.trip_detail_split_count,
                        expense.participantCount,
                        expense.participantCount
                    ),
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(MoneyFormatter.format(expense.amount), style = MaterialTheme.typography.titleMedium)
            Text(
                text = expense.amountInBaseCurrency
                    ?.let { stringResource(Res.string.trip_detail_converted, MoneyFormatter.format(it)) }
                    ?: DateFormatter.dayMonth(expense.createdAt),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SwipeToDelete(onDelete: () -> Unit, content: @Composable () -> Unit) {
    val dismissState = rememberSwipeToDismissBoxState()
    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        onDismiss = { value -> if (value == SwipeToDismissBoxValue.EndToStart) onDelete() },
        backgroundContent = {
            Box(
                contentAlignment = Alignment.CenterEnd,
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.errorContainer)
                    .padding(horizontal = 24.dp),
            ) {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = stringResource(Res.string.trip_detail_delete_expense),
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
        },
    ) {
        content()
    }
}
