package com.compensatuviaje.tracker.feature.vehicle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.compensatuviaje.tracker.domain.SessionRepository
import com.compensatuviaje.tracker.domain.TripRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class VehicleViewModel(
    private val sessionRepository: SessionRepository,
    private val tripRepository: TripRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<VehicleUiState>(VehicleUiState.Loading)
    val uiState: StateFlow<VehicleUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                sessionRepository.current,
                tripRepository.activeTrip()
            ) { session, activeTrip ->
                session to activeTrip
            }.collect { (session, activeTrip) ->
                // Check if session and truck details are valid
                if (session == null || session.truck == null || session.truck.licensePlate.isBlank()) {
                    _uiState.value = VehicleUiState.Error("No se encontró información del vehículo. Cerrá sesión e intentá de nuevo.")
                } else {
                    val currentConfirming = (uiState.value as? VehicleUiState.Content)?.isConfirming ?: false
                    _uiState.value = VehicleUiState.Content(
                        truck = session.truck,
                        hasActiveTrip = activeTrip != null,
                        isConfirming = currentConfirming
                    )
                }
            }
        }
    }

    fun onConfirm(onSuccess: () -> Unit) {
        val currentState = uiState.value as? VehicleUiState.Content ?: return
        if (currentState.isConfirming) return

        _uiState.value = currentState.copy(isConfirming = true)

        viewModelScope.launch {
            try {
                tripRepository.associateTruck(currentState.truck.id)
                onSuccess()
            } catch (e: Exception) {
                _uiState.value = currentState.copy(isConfirming = false)
            }
        }
    }

    fun onLogout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            sessionRepository.logout()
            onLoggedOut()
        }
    }
}

class VehicleViewModelFactory(
    private val sessionRepository: SessionRepository,
    private val tripRepository: TripRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(VehicleViewModel::class.java)) {
            return VehicleViewModel(sessionRepository, tripRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
