package com.gnesny.tripsplit.feature.settleup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gnesny.tripsplit.core.designsystem.component.EmptyState
import com.gnesny.tripsplit.core.designsystem.component.MemberAvatar
import com.gnesny.tripsplit.core.designsystem.component.SectionHeader
import com.gnesny.tripsplit.core.designsystem.component.TripSplitTopBar
import com.gnesny.tripsplit.core.designsystem.format.DateFormatter
import com.gnesny.tripsplit.core.designsystem.format.MoneyFormatter
import com.gnesny.tripsplit.core.designsystem.theme.TripSplitTheme
import com.gnesny.tripsplit.core.domain.model.TripId
import com.gnesny.tripsplit.core.mvi.ObserveEffects
import com.gnesny.tripsplit.feature.settleup.resources.Res
import com.gnesny.tripsplit.feature.settleup.resources.settle_up_all_settled_message
import com.gnesny.tripsplit.feature.settleup.resources.settle_up_all_settled_title
import com.gnesny.tripsplit.feature.settleup.resources.settle_up_balances_header
import com.gnesny.tripsplit.feature.settleup.resources.settle_up_gets_back
import com.gnesny.tripsplit.feature.settleup.resources.settle_up_owes
import com.gnesny.tripsplit.feature.settleup.resources.settle_up_pays
import com.gnesny.tripsplit.feature.settleup.resources.settle_up_rates_cached
import com.gnesny.tripsplit.feature.settleup.resources.settle_up_rates_missing
import com.gnesny.tripsplit.feature.settleup.resources.settle_up_rates_not_needed
import com.gnesny.tripsplit.feature.settleup.resources.settle_up_rates_unavailable
import com.gnesny.tripsplit.feature.settleup.resources.settle_up_rates_updated
import com.gnesny.tripsplit.feature.settleup.resources.settle_up_refresh_rates
import com.gnesny.tripsplit.feature.settleup.resources.settle_up_settled
import com.gnesny.tripsplit.feature.settleup.resources.settle_up_title
import com.gnesny.tripsplit.feature.settleup.resources.settle_up_total_spent
import com.gnesny.tripsplit.feature.settleup.resources.settle_up_transfers_header
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun SettleUpRoute(
    tripId: TripId,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettleUpViewModel = koinViewModel { parametersOf(tripId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    ObserveEffects(viewModel.effects) { effect ->
        when (effect) {
            is SettleUpEffect.ShowMessage -> snackbarHostState.showSnackbar(getString(effect.message.text))
            SettleUpEffect.NavigateBack -> onBack()
        }
    }
    SettleUpScreen(
        state = state,
        onIntent = viewModel::onIntent,
        snackbarHostState = snackbarHostState,
        modifier = modifier,
    )
}

@Composable
fun SettleUpScreen(
    state: SettleUpState,
    onIntent: (SettleUpIntent) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TripSplitTopBar(
                title = stringResource(Res.string.settle_up_title),
                onBack = { onIntent(SettleUpIntent.Back) },
                actions = { RefreshAction(state.isRefreshing, onClick = { onIntent(SettleUpIntent.RefreshRates) }) },
            )
        },
    ) { padding ->
        if (state.isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), Alignment.Center) { CircularProgressIndicator() }
        } else {
            SettleUpContent(state, Modifier.padding(padding))
        }
    }
}

@Composable
private fun RefreshAction(isRefreshing: Boolean, onClick: () -> Unit) {
    if (isRefreshing) {
        CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.padding(12.dp).size(24.dp))
    } else {
        IconButton(onClick = onClick) {
            Icon(Icons.Filled.Refresh, contentDescription = stringResource(Res.string.settle_up_refresh_rates))
        }
    }
}

@Composable
private fun SettleUpContent(state: SettleUpState, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
    ) {
        RatesBanner(state.ratesStatus)
        if (state.ratesStatus is RatesStatus.Missing) return@Column

        SectionHeader(stringResource(Res.string.settle_up_transfers_header), Modifier.padding(start = 4.dp))
        if (state.transfers.isEmpty()) {
            EmptyState(
                icon = Icons.Filled.CheckCircle,
                title = stringResource(Res.string.settle_up_all_settled_title),
                message = stringResource(Res.string.settle_up_all_settled_message),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            state.transfers.forEach { TransferCard(it) }
        }

        SectionHeader(stringResource(Res.string.settle_up_balances_header), Modifier.padding(start = 4.dp))
        state.totalSpent?.let { total ->
            Text(
                text = stringResource(Res.string.settle_up_total_spent, MoneyFormatter.format(total)),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
            )
        }
        state.balances.forEach { BalanceRow(it) }
        Spacer(Modifier.size(24.dp))
    }
}

@Composable
private fun RatesBanner(status: RatesStatus) {
    val isWarning = status is RatesStatus.Missing
    val colors = MaterialTheme.colorScheme
    Surface(
        color = if (isWarning) colors.errorContainer else colors.surfaceContainer,
        contentColor = if (isWarning) colors.onErrorContainer else colors.onSurfaceVariant,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(16.dp)) {
            Icon(if (isWarning) Icons.Filled.Warning else Icons.Filled.Info, contentDescription = null)
            Text(
                text = status.description(),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(start = 12.dp),
            )
        }
    }
}

@Composable
private fun TransferCard(transfer: Transfer) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(16.dp)) {
            MemberAvatar(transfer.fromName)
            Icon(
                Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.padding(horizontal = 6.dp).size(18.dp),
            )
            MemberAvatar(transfer.toName)
            Text(
                text = stringResource(Res.string.settle_up_pays, transfer.fromName, transfer.toName),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f).padding(horizontal = 14.dp),
            )
            Text(
                text = MoneyFormatter.format(transfer.amount),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun BalanceRow(balance: MemberBalance) {
    val (label, color) = when {
        balance.net.isPositive -> stringResource(Res.string.settle_up_gets_back) to TripSplitTheme.balanceColors.owed
        balance.net.isNegative -> stringResource(Res.string.settle_up_owes) to TripSplitTheme.balanceColors.owes
        else -> stringResource(Res.string.settle_up_settled) to MaterialTheme.colorScheme.onSurfaceVariant
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 10.dp),
    ) {
        MemberAvatar(balance.name)
        Text(
            text = balance.name,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f).padding(horizontal = 14.dp),
        )
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = MoneyFormatter.format(balance.net, showPlusSign = true),
                style = MaterialTheme.typography.titleMedium,
                color = color,
            )
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = color.copy(alpha = SECONDARY_ALPHA))
        }
    }
}

@Composable
private fun RatesStatus.description(): String = when (this) {
    RatesStatus.NotNeeded -> stringResource(Res.string.settle_up_rates_not_needed)
    is RatesStatus.Cached -> stringResource(Res.string.settle_up_rates_cached, DateFormatter.dayMonth(updatedAt))
    is RatesStatus.Missing -> stringResource(
        Res.string.settle_up_rates_missing,
        currencies.joinToString { it.value },
    )
}

private val SettleUpMessage.text
    get() = when (this) {
        SettleUpMessage.RatesUpdated -> Res.string.settle_up_rates_updated
        SettleUpMessage.RatesUnavailable -> Res.string.settle_up_rates_unavailable
    }

private const val SECONDARY_ALPHA = 0.75f
