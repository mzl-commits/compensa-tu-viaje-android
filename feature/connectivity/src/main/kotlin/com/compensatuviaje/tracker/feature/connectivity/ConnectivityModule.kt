package com.compensatuviaje.tracker.feature.connectivity

import android.content.Context
import com.compensatuviaje.tracker.domain.ConnectivityMonitor
import com.compensatuviaje.tracker.feature.connectivity.data.ConnectivityMonitorImpl

/**
 * Manual Dependency Injection module for feature:connectivity.
 */
object ConnectivityModule {
    private var monitorInstance: ConnectivityMonitor? = null

    fun init(context: Context) {
        if (monitorInstance == null) {
            synchronized(this) {
                if (monitorInstance == null) {
                    monitorInstance = ConnectivityMonitorImpl(context.applicationContext)
                }
            }
        }
    }

    fun provideConnectivityMonitor(): ConnectivityMonitor {
        return checkNotNull(monitorInstance) { "ConnectivityModule has not been initialized. Call init() first." }
    }
}
