package com.gnesny.tripsplit.feature.settleup.di

import com.gnesny.tripsplit.core.domain.model.TripId
import com.gnesny.tripsplit.feature.settleup.SettleUpViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val settleUpModule = module {
    viewModel { (tripId: TripId) -> SettleUpViewModel(tripId, get(), get()) }
}
