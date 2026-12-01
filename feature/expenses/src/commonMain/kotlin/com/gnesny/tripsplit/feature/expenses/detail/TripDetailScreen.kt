package com.gnesny.tripsplit.feature.expenses.detail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gnesny.tripsplit.core.designsystem.component.AnimatedMoneyText
import com.gnesny.tripsplit.core.designsystem.component.AvatarStack
import com.gnesny.tripsplit.core.designsystem.component.ChartSlice
import com.gnesny.tripsplit.core.designsystem.component.DonutChart
import com.gnesny.tripsplit.core.designsystem.component.EmptyState
import com.gnesny.tripsplit.core.designsystem.component.MemberAvatar
import com.gnesny.tripsplit.core.designsystem.component.SectionHeader
import com.gnesny.tripsplit.core.designsystem.component.TripSplitTopBar
import com.gnesny.tripsplit.core.designsystem.component.memberColor
import com.gnesny.tripsplit.core.designsystem.cover.TripCoverBox
import com.gnesny.tripsplit.core.designsystem.format.DateFormatter
import com.gnesny.tripsplit.core.designsystem.format.MoneyFormatter
import com.gnesny.tripsplit.core.designsystem.illustration.ReceiptIllustration
import com.gnesny.tripsplit.core.designsystem.motion.StaggeredAppear
import com.gnesny.tripsplit.core.designsystem.resources.navigate_back
import com.gnesny.tripsplit.core.designsystem.theme.TripSplitTheme
import com.gnesny.tripsplit.core.designsystem.theme.withTabularFigures
import com.gnesny.tripsplit.core.domain.model.TripId
import com.gnesny.tripsplit.core.mvi.ObserveEffects
import com.gnesny.tripsplit.feature.expenses.resources.Res
import com.gnesny.tripsplit.feature.expenses.resources.trip_detail_add_expense
import com.gnesny.tripsplit.feature.expenses.resources.trip_detail_converted
import com.gnesny.tripsplit.feature.expenses.resources.trip_detail_delete_expense
import com.gnesny.tripsplit.feature.expenses.resources.trip_detail_empty_message
import com.gnesny.tripsplit.feature.expenses.resources.trip_detail_empty_title
import com.gnesny.tripsplit.feature.expenses.resources.trip_detail_expenses_header
import com.gnesny.tripsplit.feature.expenses.resources.trip_detail_expenses_label
import com.gnesny.tripsplit.feature.expenses.resources.trip_detail_paid_by
import com.gnesny.tripsplit.feature.expenses.resources.trip_detail_row_subtitle
import com.gnesny.tripsplit.feature.expenses.resources.trip_detail_settle_up
import com.gnesny.tripsplit.feature.expenses.resources.trip_detail_split_count
import com.gnesny.tripsplit.feature.expenses.resources.trip_detail_total_spent
import com.gnesny.tripsplit.feature.expenses.resources.trip_detail_total_unavailable
import com.gnesny.tripsplit.feature.expenses.resources.trip_detail_who_paid
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import kotlin.math.roundToInt
import com.gnesny.tripsplit.core.designsystem.resources.Res as DesignRes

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
    val listState = rememberLazyListState()
    val isHeaderVisible by remember { derivedStateOf { listState.firstVisibleItemIndex == 0 } }
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        // The cover header is drawn edge-to-edge behind the status bar.
        contentWindowInsets = WindowInsets(0),
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { onIntent(TripDetailIntent.AddExpense) },
                expanded = isHeaderVisible,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text(stringResource(Res.string.trip_detail_add_expense)) },
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary,
                modifier = Modifier.navigationBarsPadding(),
            )
        },
    ) { padding ->
        if (state.isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), Alignment.Center) { CircularProgressIndicator() }
        } else {
            Box(Modifier.fillMaxSize()) {
                ExpenseList(state, onIntent, listState)
                AnimatedVisibility(
                    visible = !isHeaderVisible,
                    enter = fadeIn() + slideInVertically { -it },
                    exit = fadeOut() + slideOutVertically { -it },
                ) {
                    TripSplitTopBar(title = state.tripName, onBack = { onIntent(TripDetailIntent.Back) })
                }
            }
        }
    }
}

@Composable
private fun ExpenseList(
    state: TripDetailState,
    onIntent: (TripDetailIntent) -> Unit,
    listState: LazyListState,
) {
    val navigationBars = WindowInsets.navigationBars.asPaddingValues()
    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(bottom = navigationBars.calculateBottomPadding() + FabClearance),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(key = HEADER_KEY) {
            TripHeader(
                state = state,
                onBack = { onIntent(TripDetailIntent.Back) },
                onSettleUp = { onIntent(TripDetailIntent.SettleUp) },
            )
        }
        if (state.spending.isNotEmpty()) {
            item(key = SPENDING_KEY) {
                StaggeredAppear(index = 0) {
                    SpendingCard(state, Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp))
                }
            }
        }
        item(key = EXPENSES_HEADER_KEY) {
            SectionHeader(
                text = stringResource(Res.string.trip_detail_expenses_header),
                modifier = Modifier.padding(horizontal = 24.dp),
            )
        }
        if (state.expenses.isEmpty()) {
            item(key = EMPTY_KEY) {
                EmptyState(
                    title = stringResource(Res.string.trip_detail_empty_title),
                    message = stringResource(Res.string.trip_detail_empty_message),
                    illustration = { ReceiptIllustration() },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        itemsIndexed(state.expenses, key = { _, expense -> expense.id.value }) { index, expense ->
            StaggeredAppear(index = index + 1, modifier = Modifier.animateItem()) {
                SwipeToDelete(onDelete = { onIntent(TripDetailIntent.DeleteExpense(expense.id)) }) {
                    ExpenseRowItem(expense)
                }
            }
        }
    }
}

@Composable
private fun TripHeader(
    state: TripDetailState,
    onBack: () -> Unit,
    onSettleUp: () -> Unit,
) {
    TripCoverBox(
        tripId = state.tripId.value,
        shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.statusBarsPadding().padding(start = 8.dp, end = 8.dp, top = 4.dp, bottom = 20.dp)) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.background(Color.Black.copy(alpha = 0.18f), CircleShape),
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(DesignRes.string.navigate_back),
                    tint = Color.White,
                )
            }
            Spacer(Modifier.height(56.dp))
            Column(Modifier.padding(horizontal = 16.dp)) {
                Text(state.tripName, style = MaterialTheme.typography.displaySmall, color = Color.White)
                Text(
                    text = stringResource(Res.string.trip_detail_total_spent).uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.padding(top = 16.dp),
                )
                if (state.totalSpent != null) {
                    AnimatedMoneyText(
                        money = state.totalSpent,
                        style = MaterialTheme.typography.displayMedium,
                        color = Color.White,
                    )
                } else {
                    Text(
                        text = stringResource(Res.string.trip_detail_total_unavailable),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                ) {
                    AvatarStack(
                        names = state.memberNames,
                        size = 34.dp,
                        borderColor = Color.White,
                        modifier = Modifier.weight(1f),
                    )
                    Button(
                        onClick = onSettleUp,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = HeaderButtonContent,
                        ),
                    ) {
                        Text(stringResource(Res.string.trip_detail_settle_up))
                    }
                }
            }
        }
    }
}

@Composable
private fun SpendingCard(state: TripDetailState, modifier: Modifier = Modifier) {
    val total = state.spending.sumOf { it.paid.minorUnits }.coerceAtLeast(1)
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = TripSplitTheme.colors.card),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(stringResource(Res.string.trip_detail_who_paid), style = MaterialTheme.typography.titleLarge)
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 16.dp)) {
                DonutChart(
                    slices = state.spending.map { ChartSlice(it.paid.minorUnits.toFloat(), memberColor(it.name)) },
                    modifier = Modifier.size(128.dp),
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = state.expenses.size.toString(),
                            style = MaterialTheme.typography.headlineLarge.withTabularFigures(),
                        )
                        Text(
                            text = pluralStringResource(Res.plurals.trip_detail_expenses_label, state.expenses.size),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f).padding(start = 20.dp),
                ) {
                    state.spending.forEach { member ->
                        SpendingLegendRow(member, percent = (member.paid.minorUnits * 100f / total).roundToInt())
                    }
                }
            }
        }
    }
}

@Composable
private fun SpendingLegendRow(member: MemberSpending, percent: Int) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(10.dp).background(memberColor(member.name), CircleShape))
        Column(Modifier.weight(1f).padding(start = 10.dp)) {
            Text(member.name, style = MaterialTheme.typography.titleSmall)
            Text(
                text = "$percent%",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = MoneyFormatter.format(member.paid),
            style = MaterialTheme.typography.titleSmall.withTabularFigures(),
        )
    }
}

@Composable
private fun ExpenseRowItem(expense: ExpenseRow) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 24.dp, vertical = 12.dp),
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
                        expense.participantCount,
                    ),
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = MoneyFormatter.format(expense.amount),
                style = MaterialTheme.typography.titleMedium.withTabularFigures(),
            )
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

private const val HEADER_KEY = "header"
private const val SPENDING_KEY = "spending"
private const val EXPENSES_HEADER_KEY = "expenses-header"
private const val EMPTY_KEY = "empty"
private val FabClearance = 88.dp

/** Deep lagoon reads well on white over every cover palette. */
private val HeaderButtonContent = Color(0xFF0B3B36)
