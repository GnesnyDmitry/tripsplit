package com.gnesny.tripsplit.feature.trips.create

import app.cash.turbine.test
import com.gnesny.tripsplit.core.domain.model.CurrencyCode
import com.gnesny.tripsplit.core.domain.model.NewTrip
import com.gnesny.tripsplit.core.domain.model.TripId
import com.gnesny.tripsplit.core.testing.FakeTripRepository
import com.gnesny.tripsplit.core.testing.MainDispatcherTest
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CreateTripViewModelTest : MainDispatcherTest() {

    private val repository = FakeTripRepository()
    private val viewModel = CreateTripViewModel(repository)

    @Test
    fun `adds trimmed members and clears the input`() {
        viewModel.addMember(" Anna ")

        assertEquals(listOf("Anna"), viewModel.state.value.members)
        assertEquals("", viewModel.state.value.memberInput)
    }

    @Test
    fun `rejects a duplicate member case-insensitively until the input changes`() {
        viewModel.addMember("Anna")
        viewModel.addMember("anna")

        assertEquals(listOf("Anna"), viewModel.state.value.members)
        assertEquals(MemberError.Duplicate, viewModel.state.value.memberError)

        viewModel.onIntent(CreateTripIntent.MemberInputChanged("Ann"))
        assertNull(viewModel.state.value.memberError)
    }

    @Test
    fun `can save only with a name and at least two members`() {
        viewModel.onIntent(CreateTripIntent.NameChanged("Lisbon"))
        viewModel.addMember("Anna")
        assertFalse(viewModel.state.value.canSave)

        viewModel.addMember("Ben")
        assertTrue(viewModel.state.value.canSave)

        viewModel.onIntent(CreateTripIntent.RemoveMember("Anna"))
        assertFalse(viewModel.state.value.canSave)
    }

    @Test
    fun `save creates the trip and reports its id`() = runTest(testDispatcher) {
        viewModel.onIntent(CreateTripIntent.NameChanged(" Lisbon "))
        viewModel.onIntent(CreateTripIntent.CurrencySelected(CurrencyCode.USD))
        viewModel.addMember("Anna")
        viewModel.addMember("Ben")

        viewModel.effects.test {
            viewModel.onIntent(CreateTripIntent.Save)

            assertEquals(CreateTripEffect.TripCreated(TripId(1)), awaitItem())
        }
        assertEquals(listOf(NewTrip("Lisbon", CurrencyCode.USD, listOf("Anna", "Ben"))), repository.created)
    }

    @Test
    fun `save is ignored while the form is invalid`() = runTest(testDispatcher) {
        viewModel.onIntent(CreateTripIntent.Save)
        testScheduler.advanceUntilIdle()

        assertTrue(repository.created.isEmpty())
    }

    private fun CreateTripViewModel.addMember(name: String) {
        onIntent(CreateTripIntent.MemberInputChanged(name))
        onIntent(CreateTripIntent.AddMember)
    }
}
