package com.gnesny.tripsplit.feature.expenses.di

import com.gnesny.tripsplit.core.domain.model.TripId
import com.gnesny.tripsplit.feature.expenses.add.AddExpenseViewModel
import com.gnesny.tripsplit.feature.expenses.detail.TripDetailViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val expensesModule = module {
    viewModel { (tripId: TripId) -> TripDetailViewModel(tripId, get(), get()) }
    viewModel { (tripId: TripId) -> AddExpenseViewModel(tripId, get(), get()) }
}
