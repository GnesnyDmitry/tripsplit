package com.gnesny.tripsplit.feature.expenses.add

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gnesny.tripsplit.core.designsystem.component.AnimatedMoneyText
import com.gnesny.tripsplit.core.designsystem.component.CurrencyDropdown
import com.gnesny.tripsplit.core.designsystem.component.MemberAvatar
import com.gnesny.tripsplit.core.designsystem.component.SectionHeader
import com.gnesny.tripsplit.core.designsystem.component.TripSplitTopBar
import com.gnesny.tripsplit.core.designsystem.theme.TripSplitTheme
import com.gnesny.tripsplit.core.domain.model.Member
import com.gnesny.tripsplit.core.domain.model.MemberId
import com.gnesny.tripsplit.core.domain.model.Money
import com.gnesny.tripsplit.core.domain.model.TripId
import com.gnesny.tripsplit.core.mvi.ObserveEffects
import com.gnesny.tripsplit.feature.expenses.resources.Res
import com.gnesny.tripsplit.feature.expenses.resources.add_expense_amount_error
import com.gnesny.tripsplit.feature.expenses.resources.add_expense_amount_label
import com.gnesny.tripsplit.feature.expenses.resources.add_expense_currency_label
import com.gnesny.tripsplit.feature.expenses.resources.add_expense_description_label
import com.gnesny.tripsplit.feature.expenses.resources.add_expense_description_placeholder
import com.gnesny.tripsplit.feature.expenses.resources.add_expense_paid_by_header
import com.gnesny.tripsplit.feature.expenses.resources.add_expense_per_person
import com.gnesny.tripsplit.feature.expenses.resources.add_expense_save
import com.gnesny.tripsplit.feature.expenses.resources.add_expense_split_header
import com.gnesny.tripsplit.feature.expenses.resources.add_expense_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun AddExpenseRoute(
    tripId: TripId,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AddExpenseViewModel = koinViewModel { parametersOf(tripId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ObserveEffects(viewModel.effects) { effect ->
        when (effect) {
            AddExpenseEffect.ExpenseSaved, AddExpenseEffect.NavigateBack -> onFinish()
        }
    }
    AddExpenseScreen(state = state, onIntent = viewModel::onIntent, modifier = modifier)
}

@Composable
fun AddExpenseScreen(
    state: AddExpenseState,
    onIntent: (AddExpenseIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TripSplitTopBar(
                title = stringResource(Res.string.add_expense_title),
                onBack = { onIntent(AddExpenseIntent.Back) },
            )
        },
        bottomBar = {
            Button(
                onClick = { onIntent(AddExpenseIntent.Save) },
                enabled = state.canSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(16.dp)
                    .height(56.dp),
            ) {
                Text(stringResource(Res.string.add_expense_save))
            }
        },
    ) { padding ->
        if (state.isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), Alignment.Center) { CircularProgressIndicator() }
        } else {
            ExpenseForm(state, onIntent, Modifier.padding(padding))
        }
    }
}

@Composable
private fun ExpenseForm(
    state: AddExpenseState,
    onIntent: (AddExpenseIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
    ) {
        AmountInput(state, onIntent)
        OutlinedTextField(
            value = state.title,
            onValueChange = { onIntent(AddExpenseIntent.TitleChanged(it)) },
            label = { Text(stringResource(Res.string.add_expense_description_label)) },
            placeholder = { Text(stringResource(Res.string.add_expense_description_placeholder)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
        )
        SectionHeader(stringResource(Res.string.add_expense_paid_by_header))
        MemberChips(
            members = state.members,
            isSelected = { it == state.paidBy },
            onClick = { onIntent(AddExpenseIntent.PayerSelected(it)) },
        )
        SectionHeader(stringResource(Res.string.add_expense_split_header))
        MemberChips(
            members = state.members,
            isSelected = { it in state.splitAmong },
            onClick = { onIntent(AddExpenseIntent.ParticipantToggled(it)) },
        )
        state.sharePerPerson?.let { share ->
            SharePreview(share, Modifier.padding(top = 20.dp))
        }
    }
}

@Composable
private fun AmountInput(state: AddExpenseState, onIntent: (AddExpenseIntent) -> Unit) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.padding(top = 8.dp),
    ) {
        CurrencyDropdown(
            selected = state.currency,
            options = state.currencies,
            label = stringResource(Res.string.add_expense_currency_label),
            onSelect = { onIntent(AddExpenseIntent.CurrencySelected(it)) },
            modifier = Modifier.width(132.dp),
        )
        OutlinedTextField(
            value = state.amountInput,
            onValueChange = { onIntent(AddExpenseIntent.AmountChanged(it)) },
            label = { Text(stringResource(Res.string.add_expense_amount_label)) },
            isError = state.showAmountError,
            supportingText = if (state.showAmountError) {
                { Text(stringResource(Res.string.add_expense_amount_error)) }
            } else {
                null
            },
            textStyle = MaterialTheme.typography.titleLarge,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun MemberChips(
    members: List<Member>,
    isSelected: (MemberId) -> Boolean,
    onClick: (MemberId) -> Unit,
) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        members.forEach { member ->
            FilterChip(
                selected = isSelected(member.id),
                onClick = { onClick(member.id) },
                label = { Text(member.name) },
                leadingIcon = { MemberAvatar(member.name, size = 24.dp) },
            )
        }
    }
}

@Composable
private fun SharePreview(share: Money, modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.Bottom,
        modifier = modifier
            .fillMaxWidth()
            .background(TripSplitTheme.heroGradient, MaterialTheme.shapes.medium)
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        AnimatedMoneyText(share, style = MaterialTheme.typography.headlineMedium, color = Color.White)
        Text(
            text = stringResource(Res.string.add_expense_per_person),
            style = MaterialTheme.typography.titleMedium,
            color = Color.White.copy(alpha = 0.85f),
            modifier = Modifier.padding(start = 8.dp, bottom = 3.dp),
        )
    }
}
