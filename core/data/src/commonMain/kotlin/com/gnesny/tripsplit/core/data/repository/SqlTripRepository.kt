package com.gnesny.tripsplit.core.data.repository

import app.cash.sqldelight.coroutines.asFlow
import com.gnesny.tripsplit.core.data.db.TripSplitDatabase
import com.gnesny.tripsplit.core.data.local.toDomain
import com.gnesny.tripsplit.core.domain.model.NewTrip
import com.gnesny.tripsplit.core.domain.model.Trip
import com.gnesny.tripsplit.core.domain.model.TripId
import com.gnesny.tripsplit.core.domain.repository.TripRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlin.time.Clock

internal class SqlTripRepository(
    database: TripSplitDatabase,
    private val clock: Clock,
    private val ioDispatcher: CoroutineDispatcher,
) : TripRepository {

    private val queries = database.tripQueries

    // Members are only written together with their trip, so the trip table drives reloads and both
    // tables are read in one transaction: a trip is never observed without its members.
    override fun observeTrips(): Flow<List<Trip>> = queries.selectAll().asFlow().map { query ->
        readInTransaction {
            val membersByTrip = queries.selectAllMembers().executeAsList().groupBy { it.trip_id }
            query.executeAsList().map { it.toDomain(membersByTrip[it.id].orEmpty()) }
        }
    }

    override fun observeTrip(id: TripId): Flow<Trip?> = queries.selectById(id.value).asFlow().map { query ->
        readInTransaction {
            query.executeAsOneOrNull()?.toDomain(queries.selectMembersByTrip(id.value).executeAsList())
        }
    }

    override suspend fun createTrip(trip: NewTrip): TripId = withContext(ioDispatcher) {
        queries.transactionWithResult {
            queries.insert(trip.name.trim(), trip.baseCurrency.value, clock.now().toEpochMilliseconds())
            val tripId = queries.lastInsertedId().executeAsOne()
            trip.memberNames.forEach { queries.insertMember(tripId, it.trim()) }
            TripId(tripId)
        }
    }

    private suspend fun <T> readInTransaction(block: () -> T): T = withContext(ioDispatcher) {
        queries.transactionWithResult { block() }
    }
}
