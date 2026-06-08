package com.compensatuviaje.tracker.feature.connectivity.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import com.compensatuviaje.tracker.domain.ConnectivityMonitor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.stateIn

import kotlinx.coroutines.flow.map

class ConnectivityMonitorImpl(
    context: Context,
    externalScope: CoroutineScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
) : ConnectivityMonitor {

    private val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private val statusFlow = callbackFlow<NetworkStatus> {
        // Emit initial value
        trySend(getNetworkStatus())

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
                val status = when {
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> NetworkStatus.Wifi
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> NetworkStatus.Cellular
                    else -> NetworkStatus.Cellular
                }
                trySend(status)
            }

            override fun onLost(network: Network) {
                trySend(getNetworkStatus())
            }
        }

        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        connectivityManager.registerNetworkCallback(request, callback)

        awaitClose {
            // Evita fugas de memoria desregistrando el callback al cerrar el scope
            connectivityManager.unregisterNetworkCallback(callback)
        }
    }

    val status: StateFlow<NetworkStatus> = statusFlow
        .stateIn(
            scope = externalScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = getNetworkStatus()
        )

    override val isOnline: Flow<Boolean> = status.map { it != NetworkStatus.Offline }

    private fun getNetworkStatus(): NetworkStatus {
        val activeNetwork = connectivityManager.activeNetwork ?: return NetworkStatus.Offline
        val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork) ?: return NetworkStatus.Offline
        return when {
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> NetworkStatus.Wifi
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> NetworkStatus.Cellular
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) -> NetworkStatus.Cellular
            else -> NetworkStatus.Offline
        }
    }
}
