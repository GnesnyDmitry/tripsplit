package com.gnesny.tripsplit.feature.trips.create

import androidx.lifecycle.viewModelScope
import com.gnesny.tripsplit.core.domain.model.NewTrip
import com.gnesny.tripsplit.core.domain.repository.TripRepository
import com.gnesny.tripsplit.core.mvi.MviViewModel
import kotlinx.coroutines.launch

class CreateTripViewModel(
    private val tripRepository: TripRepository,
) : MviViewModel<CreateTripState, CreateTripIntent, CreateTripEffect>(CreateTripState()) {

    override fun onIntent(intent: CreateTripIntent) {
        when (intent) {
            is CreateTripIntent.NameChanged -> setState { copy(name = intent.name) }
            is CreateTripIntent.CurrencySelected -> setState { copy(currency = intent.currency) }
            is CreateTripIntent.MemberInputChanged -> setState { copy(memberInput = intent.input, memberError = null) }
            CreateTripIntent.AddMember -> addMember()
            is CreateTripIntent.RemoveMember -> setState { copy(members = members - intent.name) }
            CreateTripIntent.Save -> save()
            CreateTripIntent.Back -> sendEffect(CreateTripEffect.NavigateBack)
        }
    }

    private fun addMember() {
        val name = currentState.memberInput.trim()
        when {
            name.isEmpty() -> Unit
            currentState.members.any { it.equals(name, ignoreCase = true) } ->
                setState { copy(memberError = MemberError.Duplicate) }
            else -> setState { copy(members = members + name, memberInput = "", memberError = null) }
        }
    }

    private fun save() {
        val state = currentState
        if (!state.canSave) return
        setState { copy(isSaving = true) }
        viewModelScope.launch {
            val id = tripRepository.createTrip(NewTrip(state.name.trim(), state.currency, state.members))
            sendEffect(CreateTripEffect.TripCreated(id))
        }
    }
}
