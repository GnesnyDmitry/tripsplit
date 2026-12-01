package com.gnesny.tripsplit.core.data.di

import com.gnesny.tripsplit.core.data.db.TripSplitDatabase
import com.gnesny.tripsplit.core.data.remote.FrankfurterApi
import com.gnesny.tripsplit.core.data.remote.HttpClientFactory
import com.gnesny.tripsplit.core.data.repository.OfflineFirstExchangeRateRepository
import com.gnesny.tripsplit.core.data.repository.SqlExpenseRepository
import com.gnesny.tripsplit.core.data.repository.SqlTripRepository
import com.gnesny.tripsplit.core.domain.repository.ExchangeRateRepository
import com.gnesny.tripsplit.core.domain.repository.ExpenseRepository
import com.gnesny.tripsplit.core.domain.repository.TripRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import org.koin.core.module.Module
import org.koin.dsl.module
import kotlin.time.Clock

/** Provides the SQL driver and the HTTP engine of the current platform. */
internal expect val platformDataModule: Module

val dataModule: Module = module {
    includes(platformDataModule)

    single<Clock> { Clock.System }
    single { TripSplitDatabase(driver = get()) }
    single { FrankfurterApi(HttpClientFactory.create(engine = get())) }

    single<TripRepository> { SqlTripRepository(get(), get(), Dispatchers.IO) }
    single<ExpenseRepository> { SqlExpenseRepository(get(), get(), Dispatchers.IO) }
    single<ExchangeRateRepository> { OfflineFirstExchangeRateRepository(get(), get(), get(), Dispatchers.IO) }
}
