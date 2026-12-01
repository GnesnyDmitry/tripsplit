package com.gnesny.tripsplit.core.data.di

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.gnesny.tripsplit.core.data.db.TripSplitDatabase
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.darwin.Darwin
import org.koin.core.module.Module
import org.koin.dsl.module

internal actual val platformDataModule: Module = module {
    single<SqlDriver> { NativeSqliteDriver(TripSplitDatabase.Schema, DATABASE_NAME) }
    single<HttpClientEngine> { Darwin.create() }
}

private const val DATABASE_NAME = "tripsplit.db"
