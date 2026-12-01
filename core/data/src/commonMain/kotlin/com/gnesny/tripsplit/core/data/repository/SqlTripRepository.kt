package com.gnesny.tripsplit.core.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.gnesny.tripsplit.core.data.db.TripSplitDatabase
import com.gnesny.tripsplit.core.data.local.toDomain
import com.gnesny.tripsplit.core.domain.model.NewTrip
import com.gnesny.tripsplit.core.domain.model.Trip
import com.gnesny.tripsplit.core.domain.model.TripId
import com.gnesny.tripsplit.core.domain.repository.TripRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext
import kotlin.time.Clock

internal class SqlTripRepository(
    database: TripSplitDatabase,
    private val clock: Clock,
    private val ioDispatcher: CoroutineDispatcher,
) : TripRepository {

    private val queries = database.tripQueries

    override fun observeTrips(): Flow<List<Trip>> = combine(
        queries.selectAll().asFlow().mapToList(ioDispatcher),
        queries.selectAllMembers().asFlow().mapToList(ioDispatcher),
    ) { trips, members ->
        val membersByTrip = members.groupBy { it.trip_id }
        trips.map { it.toDomain(membersByTrip[it.id].orEmpty()) }
    }

    override fun observeTrip(id: TripId): Flow<Trip?> = combine(
        queries.selectById(id.value).asFlow().mapToOneOrNull(ioDispatcher),
        queries.selectMembersByTrip(id.value).asFlow().mapToList(ioDispatcher),
    ) { trip, members -> trip?.toDomain(members) }

    override suspend fun createTrip(trip: NewTrip): TripId = withContext(ioDispatcher) {
        queries.transactionWithResult {
            queries.insert(trip.name.trim(), trip.baseCurrency.value, clock.now().toEpochMilliseconds())
            val tripId = queries.lastInsertedId().executeAsOne()
            trip.memberNames.forEach { queries.insertMember(tripId, it.trim()) }
            TripId(tripId)
        }
    }
}
