package com.compensatuviaje.tracker.feature.vehicle

import com.compensatuviaje.tracker.model.Truck

sealed interface VehicleUiState {
    object Loading : VehicleUiState
    data class Content(
        val truck: Truck,
        val hasActiveTrip: Boolean,
        val isConfirming: Boolean = false
    ) : VehicleUiState
    data class Error(val message: String) : VehicleUiState
}
