package com.gnesny.tripsplit.feature.trips.di

import com.gnesny.tripsplit.feature.trips.create.CreateTripViewModel
import com.gnesny.tripsplit.feature.trips.list.TripsViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val tripsModule = module {
    viewModelOf(::TripsViewModel)
    viewModelOf(::CreateTripViewModel)
}
