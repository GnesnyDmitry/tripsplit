package com.gnesny.tripsplit.feature.trips.create

import com.gnesny.tripsplit.core.domain.model.CurrencyCode
import com.gnesny.tripsplit.core.domain.model.SupportedCurrencies
import com.gnesny.tripsplit.core.domain.model.TripId

data class CreateTripState(
    val name: String = "",
    val currency: CurrencyCode = CurrencyCode.EUR,
    val currencies: List<CurrencyCode> = SupportedCurrencies.all,
    val memberInput: String = "",
    val memberError: MemberError? = null,
    val members: List<String> = emptyList(),
    val isSaving: Boolean = false,
) {
    val canSave: Boolean
        get() = name.isNotBlank() && members.size >= MIN_MEMBERS && !isSaving

    companion object {
        const val MIN_MEMBERS = 2
    }
}

enum class MemberError { Duplicate }

sealed interface CreateTripIntent {
    data class NameChanged(val name: String) : CreateTripIntent

    data class CurrencySelected(val currency: CurrencyCode) : CreateTripIntent

    data class MemberInputChanged(val input: String) : CreateTripIntent

    data object AddMember : CreateTripIntent

    data class RemoveMember(val name: String) : CreateTripIntent

    data object Save : CreateTripIntent

    data object Back : CreateTripIntent
}

sealed interface CreateTripEffect {
    data class TripCreated(val id: TripId) : CreateTripEffect

    data object NavigateBack : CreateTripEffect
}
