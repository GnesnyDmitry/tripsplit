package com.gnesny.tripsplit.core.data

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.gnesny.tripsplit.core.data.db.TripSplitDatabase
import kotlin.time.Clock
import kotlin.time.Instant

internal fun inMemoryDatabase(): TripSplitDatabase {
    val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
    TripSplitDatabase.Schema.create(driver)
    return TripSplitDatabase(driver)
}

internal class FixedClock(private val instant: Instant) : Clock {
    override fun now(): Instant = instant
}
