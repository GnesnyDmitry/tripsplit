package com.gnesny.tripsplit.feature.trips.list

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gnesny.tripsplit.core.designsystem.component.AnimatedMoneyText
import com.gnesny.tripsplit.core.designsystem.component.AvatarStack
import com.gnesny.tripsplit.core.designsystem.component.EmptyState
import com.gnesny.tripsplit.core.designsystem.cover.TripCoverBox
import com.gnesny.tripsplit.core.designsystem.illustration.SuitcaseIllustration
import com.gnesny.tripsplit.core.designsystem.motion.StaggeredAppear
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
    val listState = rememberLazyListState()
    val isAtTop by remember { derivedStateOf { listState.firstVisibleItemIndex == 0 } }
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { onIntent(TripsIntent.CreateTrip) },
                expanded = isAtTop,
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
            else -> TripList(
                trips = state.trips,
                onIntent = onIntent,
                listState = listState,
                contentPadding = PaddingValues(
                    top = padding.calculateTopPadding(),
                    bottom = padding.calculateBottomPadding() + FabClearance,
                ),
            )
        }
    }
}

@Composable
private fun TripList(
    trips: List<TripCard>,
    onIntent: (TripsIntent) -> Unit,
    listState: LazyListState,
    contentPadding: PaddingValues,
) {
    LazyColumn(
        state = listState,
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item { Header(Modifier.padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 4.dp)) }
        if (trips.isEmpty()) {
            item {
                EmptyState(
                    title = stringResource(Res.string.trips_empty_title),
                    message = stringResource(Res.string.trips_empty_message),
                    illustration = { SuitcaseIllustration() },
                    modifier = Modifier.fillMaxWidth().padding(top = 32.dp),
                )
            }
        }
        itemsIndexed(trips, key = { _, trip -> trip.id.value }) { index, trip ->
            StaggeredAppear(index = index, modifier = Modifier.animateItem()) {
                TripCardItem(
                    trip = trip,
                    onClick = { onIntent(TripsIntent.OpenTrip(trip.id)) },
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }
    }
}

@Composable
private fun Header(modifier: Modifier = Modifier) {
    Column(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LogoMark(Modifier.size(22.dp))
            Text(
                text = stringResource(Res.string.trips_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
        Text(
            text = stringResource(Res.string.trips_subtitle),
            style = MaterialTheme.typography.displayMedium,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

/** Two overlapping circles: one bill, split. */
@Composable
private fun LogoMark(modifier: Modifier = Modifier) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    Canvas(modifier) {
        val radius = size.height * 0.36f
        drawCircle(primary, radius, Offset(radius, size.height / 2))
        drawCircle(secondary.copy(alpha = 0.85f), radius, Offset(size.width - radius, size.height / 2))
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
        colors = CardDefaults.cardColors(containerColor = TripSplitTheme.colors.card),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        TripCoverBox(tripId = trip.id.value, modifier = Modifier.fillMaxWidth().height(132.dp)) {
            Column(Modifier.align(Alignment.BottomStart).padding(horizontal = 20.dp, vertical = 16.dp)) {
                Text(trip.name, style = MaterialTheme.typography.headlineMedium, color = Color.White)
                Text(
                    text = stringResource(
                        Res.string.trips_card_summary,
                        pluralStringResource(
                            Res.plurals.trips_member_count,
                            trip.memberNames.size,
                            trip.memberNames.size,
                        ),
                        pluralStringResource(Res.plurals.trips_expense_count, trip.expenseCount, trip.expenseCount),
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.85f),
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            AvatarStack(trip.memberNames, size = 32.dp, borderColor = TripSplitTheme.colors.card)
            Spacer(Modifier.weight(1f))
            TotalSpent(trip)
        }
    }
}

@Composable
private fun TotalSpent(trip: TripCard) {
    Column(horizontalAlignment = Alignment.End) {
        Text(
            text = stringResource(Res.string.trips_total_spent).uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (trip.totalSpent != null) {
            AnimatedMoneyText(
                money = trip.totalSpent,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
            )
        } else {
            Text(
                text = stringResource(Res.string.trips_total_unavailable),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private val FabClearance = 88.dp
