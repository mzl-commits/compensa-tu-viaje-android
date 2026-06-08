package com.compensatuviaje.tracker.feature.connectivity

import app.cash.turbine.test
import com.compensatuviaje.tracker.domain.ConnectivityMonitor
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.yield
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ConnectivityMonitorTest {

    @Test
    fun `secuencia offline to online to offline works correctly`() = runTest {
        // Given a fake connectivity monitor starting offline
        val fakeMonitor = FakeConnectivityMonitor(initial = false)

        // When/Then collecting with Turbine
        fakeMonitor.isOnline.test {
            // Initial state
            assertThat(awaitItem()).isFalse()

            // Transition to online
            fakeMonitor.set(true)
            assertThat(awaitItem()).isTrue()

            // Transition to offline
            fakeMonitor.set(false)
            assertThat(awaitItem()).isFalse()
        }
    }

    @Test
    fun `initial state is emitted immediately upon subscription`() = runTest {
        // Given starting online
        val fakeMonitor = FakeConnectivityMonitor(initial = true)

        // Then first item should be true immediately
        fakeMonitor.isOnline.test {
            assertThat(awaitItem()).isTrue()
        }
    }

    @Test
    fun `when subscription scope is cancelled then subscription count decreases`() = runTest {
        // Given
        val fakeMonitor = FakeConnectivityMonitor(initial = true)
        val collectionJob = launch {
            fakeMonitor.isOnline.collect {}
        }
        testScheduler.advanceUntilIdle() // let collection start

        // Verify that there is exactly 1 subscriber
        assertThat(fakeMonitor.subscriptionCount.value).isEqualTo(1)

        // When cancelling the collection job
        collectionJob.cancel()
        testScheduler.advanceUntilIdle() // let cancellation propagate

        // Then subscription count should return to 0 (no memory leaks)
        assertThat(fakeMonitor.subscriptionCount.value).isEqualTo(0)
    }

    // Fake connectivity monitor implementation for testing client modules and flow transitions
    class FakeConnectivityMonitor(initial: Boolean = true) : ConnectivityMonitor {
        private val _online = MutableStateFlow(initial)
        override val isOnline = _online.asStateFlow()

        val subscriptionCount get() = _online.subscriptionCount

        fun set(value: Boolean) {
            _online.value = value
        }
    }
}
