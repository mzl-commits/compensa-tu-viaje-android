package com.compensatuviaje.tracker.feature.connectivity.data

sealed interface NetworkStatus {
    object Wifi : NetworkStatus
    object Cellular : NetworkStatus
    object Offline : NetworkStatus
}
