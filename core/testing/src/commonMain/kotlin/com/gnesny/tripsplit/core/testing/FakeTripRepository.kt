package com.gnesny.tripsplit.core.testing

import com.gnesny.tripsplit.core.domain.model.Member
import com.gnesny.tripsplit.core.domain.model.MemberId
import com.gnesny.tripsplit.core.domain.model.NewTrip
import com.gnesny.tripsplit.core.domain.model.Trip
import com.gnesny.tripsplit.core.domain.model.TripId
import com.gnesny.tripsplit.core.domain.repository.TripRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlin.time.Instant

class FakeTripRepository(initial: List<Trip> = emptyList()) : TripRepository {

    private val trips = MutableStateFlow(initial)
    private var nextId = (initial.maxOfOrNull { it.id.value } ?: 0L) + 1

    val created = mutableListOf<NewTrip>()

    override fun observeTrips(): Flow<List<Trip>> = trips

    override fun observeTrip(id: TripId): Flow<Trip?> = trips.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun createTrip(trip: NewTrip): TripId {
        created += trip
        val id = TripId(nextId++)
        val members = trip.memberNames.mapIndexed { index, name -> Member(MemberId(index + 1L), name) }
        trips.update { it + Trip(id, trip.name, trip.baseCurrency, members, Instant.fromEpochSeconds(0)) }
        return id
    }
}
