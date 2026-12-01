package com.gnesny.tripsplit.core.data.di

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.gnesny.tripsplit.core.data.db.TripSplitDatabase
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

internal actual val platformDataModule: Module = module {
    single<SqlDriver> { AndroidSqliteDriver(TripSplitDatabase.Schema, androidContext(), DATABASE_NAME) }
    single<HttpClientEngine> { OkHttp.create() }
}

private const val DATABASE_NAME = "tripsplit.db"
