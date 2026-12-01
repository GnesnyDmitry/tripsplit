package com.gnesny.tripsplit.shared.di

import com.gnesny.tripsplit.core.data.di.dataModule
import com.gnesny.tripsplit.core.domain.balance.BalanceCalculator
import com.gnesny.tripsplit.core.domain.balance.SettleUpPlanner
import com.gnesny.tripsplit.core.domain.usecase.ObserveTripBalancesUseCase
import com.gnesny.tripsplit.core.domain.usecase.ObserveTripOverviewsUseCase
import com.gnesny.tripsplit.feature.expenses.di.expensesModule
import com.gnesny.tripsplit.feature.settleup.di.settleUpModule
import com.gnesny.tripsplit.feature.trips.di.tripsModule
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

private val domainModule = module {
    singleOf(::BalanceCalculator)
    singleOf(::SettleUpPlanner)
    factoryOf(::ObserveTripBalancesUseCase)
    factoryOf(::ObserveTripOverviewsUseCase)
}

val appModules = listOf(dataModule, domainModule, tripsModule, expensesModule, settleUpModule)

/** Single entry point for DI on every platform; Android adds `androidContext` via [platformConfig]. */
fun initKoin(platformConfig: KoinAppDeclaration = {}) {
    startKoin {
        platformConfig()
        modules(appModules)
    }
}
