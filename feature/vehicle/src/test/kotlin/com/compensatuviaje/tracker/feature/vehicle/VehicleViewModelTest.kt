package com.compensatuviaje.tracker.feature.vehicle

import com.compensatuviaje.tracker.domain.SessionRepository
import com.compensatuviaje.tracker.model.Session
import com.compensatuviaje.tracker.model.Truck
import com.compensatuviaje.tracker.testing.FakeTripRepository
import com.compensatuviaje.tracker.testing.SampleData
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class VehicleViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var fakeSessionRepository: FakeSessionRepository
    private lateinit var fakeTripRepository: FakeTripRepository
    private lateinit var viewModel: VehicleViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeSessionRepository = FakeSessionRepository(SampleData.session)
        fakeTripRepository = FakeTripRepository()
        viewModel = VehicleViewModel(fakeSessionRepository, fakeTripRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        AssociatedTruckRegistry.clear()
    }

    @Test
    fun `when session has valid truck then state is Content`() = runTest(testDispatcher) {
        // Given setup session is Carlos Mendoza with truck-uuid-123
        // When VM initializes
        testScheduler.advanceUntilIdle()

        // Then
        val state = viewModel.uiState.value
        assertThat(state).isInstanceOf(VehicleUiState.Content::class.java)
        val content = state as VehicleUiState.Content
        assertThat(content.truck.id).isEqualTo("truck-uuid-123")
        assertThat(content.truck.licensePlate).isEqualTo("XYZ-987")
        assertThat(content.hasActiveTrip).isFalse()
    }

    @Test
    fun `when confirm click then associates truck and triggers callback`() = runTest(testDispatcher) {
        testScheduler.advanceUntilIdle()

        var callbackCalled = false
        viewModel.onConfirm {
            callbackCalled = true
        }
        testScheduler.advanceUntilIdle()

        // Verify truck was associated in our registry
        val associatedTruckId = AssociatedTruckRegistry.getAssociatedTruck(fakeTripRepository)
        assertThat(associatedTruckId).isEqualTo("truck-uuid-123")
        assertThat(callbackCalled).isTrue()
    }

    @Test
    fun `when session is null then state is Error`() = runTest(testDispatcher) {
        // Given
        fakeSessionRepository.setSession(SampleData.session) // initial setup
        testScheduler.advanceUntilIdle()

        // When
        fakeSessionRepository.logout() // session becomes null
        testScheduler.advanceUntilIdle()

        // Then
        val state = viewModel.uiState.value
        assertThat(state).isInstanceOf(VehicleUiState.Error::class.java)
        val error = state as VehicleUiState.Error
        assertThat(error.message).contains("No se encontró información del vehículo")
    }

    @Test
    fun `when truck license plate is blank then state is Error`() = runTest(testDispatcher) {
        // Given a session with a blank/invalid truck license plate
        val invalidTruck = Truck("truck-uuid-123", "   ", "heavy_duty")
        val invalidSession = Session("eyJfaketoken", "Carlos Mendoza", invalidTruck)

        // When
        fakeSessionRepository.setSession(invalidSession)
        testScheduler.advanceUntilIdle()

        // Then
        val state = viewModel.uiState.value
        assertThat(state).isInstanceOf(VehicleUiState.Error::class.java)
        val error = state as VehicleUiState.Error
        assertThat(error.message).contains("No se encontró información del vehículo")
    }

    @Test
    fun `when confirming then ignores subsequent confirm calls`() = runTest(testDispatcher) {
        testScheduler.advanceUntilIdle()

        // Verify initial state is Content with isConfirming = false
        var content = viewModel.uiState.value as VehicleUiState.Content
        assertThat(content.isConfirming).isFalse()

        // Call onConfirm once
        var callbackCount = 0
        viewModel.onConfirm {
            callbackCount++
        }

        // The state should immediately update to isConfirming = true
        content = viewModel.uiState.value as VehicleUiState.Content
        assertThat(content.isConfirming).isTrue()

        // Call onConfirm again while isConfirming is true
        viewModel.onConfirm {
            callbackCount++
        }

        testScheduler.advanceUntilIdle()

        // Callback should only have been called once
        assertThat(callbackCount).isEqualTo(1)
    }

    // Fake implementation of SessionRepository for isolation testing
    class FakeSessionRepository(initialSession: Session? = null) : SessionRepository {
        private val _current = MutableStateFlow<Session?>(initialSession)
        override val current = _current.asStateFlow()

        override suspend fun setSession(session: Session) {
            _current.value = session
        }

        override suspend fun logout() {
            _current.value = null
        }
    }
}
