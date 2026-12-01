package com.gnesny.tripsplit.feature.expenses.add

import app.cash.turbine.test
import com.gnesny.tripsplit.core.domain.model.CurrencyCode
import com.gnesny.tripsplit.core.domain.model.Money
import com.gnesny.tripsplit.core.testing.FakeExpenseRepository
import com.gnesny.tripsplit.core.testing.FakeTripRepository
import com.gnesny.tripsplit.core.testing.MainDispatcherTest
import com.gnesny.tripsplit.core.testing.TestData
import com.gnesny.tripsplit.core.testing.TestData.anna
import com.gnesny.tripsplit.core.testing.TestData.ben
import com.gnesny.tripsplit.core.testing.TestData.clara
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AddExpenseViewModelTest : MainDispatcherTest() {

    private val expenses = FakeExpenseRepository()

    private fun createViewModel() =
        AddExpenseViewModel(TestData.lisbon.id, FakeTripRepository(listOf(TestData.lisbon)), expenses)

    private fun TestScope.loadedViewModel() = createViewModel().also { testScheduler.advanceUntilIdle() }

    @Test
    fun `defaults to trip currency, first payer and an even split between everyone`() = runTest(testDispatcher) {
        val viewModel = createViewModel()

        viewModel.state.test {
            assertTrue(awaitItem().isLoading)

            val loaded = awaitItem()
            assertEquals(CurrencyCode.EUR, loaded.currency)
            assertEquals(CurrencyCode.EUR, loaded.currencies.first())
            assertEquals(anna.id, loaded.paidBy)
            assertEquals(setOf(anna.id, ben.id, clara.id), loaded.splitAmong)
        }
    }

    @Test
    fun `validates the amount and previews the share per person`() = runTest(testDispatcher) {
        val viewModel = loadedViewModel()

        viewModel.onIntent(AddExpenseIntent.AmountChanged("12.345"))
        assertTrue(viewModel.state.value.showAmountError)

        viewModel.onIntent(AddExpenseIntent.AmountChanged("90"))
        viewModel.onIntent(AddExpenseIntent.ParticipantToggled(clara.id))
        assertFalse(viewModel.state.value.showAmountError)
        assertEquals(Money(4_500, CurrencyCode.EUR), viewModel.state.value.sharePerPerson)
    }

    @Test
    fun `cannot save without a title or with nobody in the split`() = runTest(testDispatcher) {
        val viewModel = loadedViewModel()
        viewModel.onIntent(AddExpenseIntent.AmountChanged("30"))
        assertFalse(viewModel.state.value.canSave)

        viewModel.onIntent(AddExpenseIntent.TitleChanged("Taxi"))
        assertTrue(viewModel.state.value.canSave)

        listOf(anna, ben, clara).forEach { viewModel.onIntent(AddExpenseIntent.ParticipantToggled(it.id)) }
        assertFalse(viewModel.state.value.canSave)
        assertNull(viewModel.state.value.sharePerPerson)
    }

    @Test
    fun `save stores the expense and closes the screen`() = runTest(testDispatcher) {
        val viewModel = loadedViewModel()
        viewModel.onIntent(AddExpenseIntent.TitleChanged(" Surf lesson "))
        viewModel.onIntent(AddExpenseIntent.AmountChanged("37,50"))
        viewModel.onIntent(AddExpenseIntent.CurrencySelected(CurrencyCode.USD))
        viewModel.onIntent(AddExpenseIntent.PayerSelected(ben.id))

        viewModel.effects.test {
            viewModel.onIntent(AddExpenseIntent.Save)
            assertEquals(AddExpenseEffect.ExpenseSaved, awaitItem())
        }

        val saved = expenses.observeAllExpenses().first().single()
        assertEquals("Surf lesson", saved.title)
        assertEquals(Money(3_750, CurrencyCode.USD), saved.amount)
        assertEquals(ben.id, saved.paidBy)
    }
}
