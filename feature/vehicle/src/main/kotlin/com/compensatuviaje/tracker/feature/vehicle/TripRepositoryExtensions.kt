package com.compensatuviaje.tracker.feature.vehicle

import com.compensatuviaje.tracker.domain.TripRepository
import java.util.concurrent.ConcurrentHashMap

/**
 * Memory registry to store the truck association for [TripRepository] instances
 * without needing to modify the core domain model or interfaces.
 */
object AssociatedTruckRegistry {
    private val associations = ConcurrentHashMap<TripRepository, String>()

    fun associate(repository: TripRepository, truckId: String) {
        associations[repository] = truckId
    }

    fun getAssociatedTruck(repository: TripRepository): String? {
        return associations[repository]
    }

    fun clear() {
        associations.clear()
    }
}

/**
 * Extension function on [TripRepository] to associate a truck ID with the repository context.
 */
suspend fun TripRepository.associateTruck(truckId: String) {
    AssociatedTruckRegistry.associate(this, truckId)
}
