package com.gnesny.tripsplit.feature.trips.list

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gnesny.tripsplit.core.designsystem.component.AvatarStack
import com.gnesny.tripsplit.core.designsystem.component.EmptyState
import com.gnesny.tripsplit.core.designsystem.format.MoneyFormatter
import com.gnesny.tripsplit.core.designsystem.theme.TripSplitTheme
import com.gnesny.tripsplit.core.domain.model.TripId
import com.gnesny.tripsplit.core.mvi.ObserveEffects
import com.gnesny.tripsplit.feature.trips.resources.Res
import com.gnesny.tripsplit.feature.trips.resources.trips_card_summary
import com.gnesny.tripsplit.feature.trips.resources.trips_empty_message
import com.gnesny.tripsplit.feature.trips.resources.trips_empty_title
import com.gnesny.tripsplit.feature.trips.resources.trips_expense_count
import com.gnesny.tripsplit.feature.trips.resources.trips_member_count
import com.gnesny.tripsplit.feature.trips.resources.trips_new_trip
import com.gnesny.tripsplit.feature.trips.resources.trips_subtitle
import com.gnesny.tripsplit.feature.trips.resources.trips_title
import com.gnesny.tripsplit.feature.trips.resources.trips_total_spent
import com.gnesny.tripsplit.feature.trips.resources.trips_total_unavailable
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun TripsRoute(
    onOpenTrip: (TripId) -> Unit,
    onCreateTrip: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TripsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ObserveEffects(viewModel.effects) { effect ->
        when (effect) {
            is TripsEffect.NavigateToTrip -> onOpenTrip(effect.id)
            TripsEffect.NavigateToCreateTrip -> onCreateTrip()
        }
    }
    TripsScreen(state = state, onIntent = viewModel::onIntent, modifier = modifier)
}

@Composable
fun TripsScreen(
    state: TripsState,
    onIntent: (TripsIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { onIntent(TripsIntent.CreateTrip) },
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text(stringResource(Res.string.trips_new_trip)) },
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary,
            )
        },
    ) { padding ->
        when {
            state.isLoading -> Box(Modifier.fillMaxSize().padding(padding), Alignment.Center) {
                CircularProgressIndicator()
            }
            else -> TripList(state.trips, onIntent, PaddingValues(top = padding.calculateTopPadding()))
        }
    }
}

@Composable
private fun TripList(
    trips: List<TripCard>,
    onIntent: (TripsIntent) -> Unit,
    contentPadding: PaddingValues,
) {
    LazyColumn(
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item { Header(Modifier.padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 8.dp)) }
        if (trips.isEmpty()) {
            item {
                EmptyState(
                    icon = Icons.Filled.Place,
                    title = stringResource(Res.string.trips_empty_title),
                    message = stringResource(Res.string.trips_empty_message),
                    modifier = Modifier.fillMaxWidth().padding(top = 48.dp),
                )
            }
        }
        items(trips, key = { it.id.value }) { trip ->
            TripCardItem(
                trip = trip,
                onClick = { onIntent(TripsIntent.OpenTrip(trip.id)) },
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
        item { Spacer(Modifier.size(96.dp)) }
    }
}

@Composable
private fun Header(modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(
            text = stringResource(Res.string.trips_title),
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = stringResource(Res.string.trips_subtitle),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun TripCardItem(
    trip: TripCard,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(TripSplitTheme.heroGradient, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.Place, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                }
                Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                    Text(trip.name, style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = stringResource(
                            Res.string.trips_card_summary,
                            pluralStringResource(
                                Res.plurals.trips_member_count,
                                trip.memberNames.size,
                                trip.memberNames.size
                            ),
                            pluralStringResource(Res.plurals.trips_expense_count, trip.expenseCount, trip.expenseCount),
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                AvatarStack(trip.memberNames)
            }
            TotalSpent(trip)
        }
    }
}

@Composable
private fun TotalSpent(trip: TripCard) {
    Column {
        Text(
            text = stringResource(Res.string.trips_total_spent),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (trip.totalSpent != null) {
            Text(
                text = MoneyFormatter.format(trip.totalSpent),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        } else {
            Text(
                text = stringResource(Res.string.trips_total_unavailable),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
