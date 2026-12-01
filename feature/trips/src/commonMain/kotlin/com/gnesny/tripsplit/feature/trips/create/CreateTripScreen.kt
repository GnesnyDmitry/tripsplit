package com.gnesny.tripsplit.feature.trips.create

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gnesny.tripsplit.core.designsystem.component.CurrencyDropdown
import com.gnesny.tripsplit.core.designsystem.component.MemberAvatar
import com.gnesny.tripsplit.core.designsystem.component.SectionHeader
import com.gnesny.tripsplit.core.designsystem.component.TripSplitTopBar
import com.gnesny.tripsplit.core.domain.model.TripId
import com.gnesny.tripsplit.core.mvi.ObserveEffects
import com.gnesny.tripsplit.feature.trips.resources.Res
import com.gnesny.tripsplit.feature.trips.resources.create_trip_add_member
import com.gnesny.tripsplit.feature.trips.resources.create_trip_currency_hint
import com.gnesny.tripsplit.feature.trips.resources.create_trip_currency_label
import com.gnesny.tripsplit.feature.trips.resources.create_trip_member_duplicate
import com.gnesny.tripsplit.feature.trips.resources.create_trip_member_label
import com.gnesny.tripsplit.feature.trips.resources.create_trip_members_hint
import com.gnesny.tripsplit.feature.trips.resources.create_trip_name_label
import com.gnesny.tripsplit.feature.trips.resources.create_trip_name_placeholder
import com.gnesny.tripsplit.feature.trips.resources.create_trip_people_header
import com.gnesny.tripsplit.feature.trips.resources.create_trip_remove_member
import com.gnesny.tripsplit.feature.trips.resources.create_trip_save
import com.gnesny.tripsplit.feature.trips.resources.create_trip_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CreateTripRoute(
    onTripCreate: (TripId) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CreateTripViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ObserveEffects(viewModel.effects) { effect ->
        when (effect) {
            is CreateTripEffect.TripCreated -> onTripCreate(effect.id)
            CreateTripEffect.NavigateBack -> onBack()
        }
    }
    CreateTripScreen(state = state, onIntent = viewModel::onIntent, modifier = modifier)
}

@Composable
fun CreateTripScreen(
    state: CreateTripState,
    onIntent: (CreateTripIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TripSplitTopBar(
                title = stringResource(Res.string.create_trip_title),
                onBack = { onIntent(CreateTripIntent.Back) },
            )
        },
        bottomBar = {
            Button(
                onClick = { onIntent(CreateTripIntent.Save) },
                enabled = state.canSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(16.dp)
                    .height(56.dp),
            ) {
                Text(stringResource(Res.string.create_trip_save))
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            OutlinedTextField(
                value = state.name,
                onValueChange = { onIntent(CreateTripIntent.NameChanged(it)) },
                label = { Text(stringResource(Res.string.create_trip_name_label)) },
                placeholder = { Text(stringResource(Res.string.create_trip_name_placeholder)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            )
            CurrencyDropdown(
                selected = state.currency,
                options = state.currencies,
                label = stringResource(Res.string.create_trip_currency_label),
                onSelect = { onIntent(CreateTripIntent.CurrencySelected(it)) },
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            )
            Text(
                text = stringResource(Res.string.create_trip_currency_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp),
            )
            SectionHeader(stringResource(Res.string.create_trip_people_header))
            MemberInput(state, onIntent)
            MemberChips(state.members, onRemove = { onIntent(CreateTripIntent.RemoveMember(it)) })
            if (state.members.size < CreateTripState.MIN_MEMBERS) {
                Text(
                    text = stringResource(Res.string.create_trip_members_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 12.dp),
                )
            }
        }
    }
}

@Composable
private fun MemberInput(state: CreateTripState, onIntent: (CreateTripIntent) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(
            value = state.memberInput,
            onValueChange = { onIntent(CreateTripIntent.MemberInputChanged(it)) },
            label = { Text(stringResource(Res.string.create_trip_member_label)) },
            isError = state.memberError != null,
            supportingText = state.memberError?.let { error -> { Text(error.message()) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { onIntent(CreateTripIntent.AddMember) }),
            modifier = Modifier.weight(1f),
        )
        FilledTonalIconButton(
            onClick = { onIntent(CreateTripIntent.AddMember) },
            modifier = Modifier.padding(start = 12.dp).size(52.dp),
        ) {
            Icon(Icons.Filled.Add, contentDescription = stringResource(Res.string.create_trip_add_member))
        }
    }
}

@Composable
private fun MemberChips(members: List<String>, onRemove: (String) -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(top = 8.dp).animateContentSize(),
    ) {
        members.forEach { name ->
            InputChip(
                selected = false,
                onClick = { onRemove(name) },
                label = { Text(name) },
                avatar = { MemberAvatar(name, size = 24.dp) },
                trailingIcon = {
                    Icon(
                        Icons.Filled.Close,
                        contentDescription = stringResource(Res.string.create_trip_remove_member, name),
                        modifier = Modifier.size(18.dp),
                    )
                },
            )
        }
    }
}

@Composable
private fun MemberError.message(): String = when (this) {
    MemberError.Duplicate -> stringResource(Res.string.create_trip_member_duplicate)
}
