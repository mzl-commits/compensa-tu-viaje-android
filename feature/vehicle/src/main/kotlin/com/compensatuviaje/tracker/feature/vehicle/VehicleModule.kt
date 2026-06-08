package com.compensatuviaje.tracker.feature.vehicle

import com.compensatuviaje.tracker.domain.SessionRepository
import com.compensatuviaje.tracker.domain.TripRepository

/**
 * Manual Dependency Injection module for feature:vehicle.
 */
object VehicleModule {
    private var sessionRepository: SessionRepository? = null
    private var tripRepository: TripRepository? = null

    fun init(
        sessionRepository: SessionRepository,
        tripRepository: TripRepository
    ) {
        this.sessionRepository = sessionRepository
        this.tripRepository = tripRepository
    }

    fun provideViewModelFactory(): VehicleViewModelFactory {
        val sessionRepo = checkNotNull(sessionRepository) { "VehicleModule has not been initialized. Call init() first." }
        val tripRepo = checkNotNull(tripRepository) { "VehicleModule has not been initialized. Call init() first." }
        return VehicleViewModelFactory(sessionRepo, tripRepo)
    }
}
