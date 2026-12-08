package com.example.alertavecinal.presentation.map

import com.example.alertavecinal.MainDispatcherRule
import com.example.alertavecinal.domain.model.GeoPoint
import com.example.alertavecinal.domain.model.IncidentCategory
import com.example.alertavecinal.domain.model.IncidentReport
import com.example.alertavecinal.domain.model.IncidentStatus
import com.example.alertavecinal.domain.repository.AuthRepository
import com.example.alertavecinal.domain.repository.LocationRepository
import com.example.alertavecinal.domain.usecase.GetNearbyIncidentsUseCase
import com.example.alertavecinal.domain.usecase.ObserveUserPreferencesUseCase
import com.example.alertavecinal.domain.usecase.SyncPendingReportsUseCase
import io.mockk.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MapFeedViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var getNearbyIncidentsUseCase: GetNearbyIncidentsUseCase
    private lateinit var observeUserPreferencesUseCase: ObserveUserPreferencesUseCase
    private lateinit var locationRepository: LocationRepository
    private lateinit var syncPendingReportsUseCase: SyncPendingReportsUseCase
    private lateinit var authRepository: AuthRepository
    private lateinit var viewModel: MapFeedViewModel

    @Before
    fun setUp() {
        getNearbyIncidentsUseCase = mockk()
        observeUserPreferencesUseCase = mockk()
        locationRepository = mockk(relaxed = true)
        syncPendingReportsUseCase = mockk()
        authRepository = mockk(relaxed = true)

        coEvery { locationRepository.getCurrentLocation() } returns Result.success(GeoPoint(17.0, -96.0))
        every { observeUserPreferencesUseCase() } returns flowOf()
        every { getNearbyIncidentsUseCase(any()) } returns flowOf(
            listOf(
                IncidentReport("1", "Synced", "Desc", IncidentCategory.POTHOLE, IncidentStatus.PENDING, 0.0, 0.0, "", "", "", 0L, isSynced = true),
                IncidentReport("2", "Unsynced", "Desc", IncidentCategory.LIGHTING, IncidentStatus.PENDING, 0.0, 0.0, "", "", "", 0L, isSynced = false)
            )
        )

        viewModel = MapFeedViewModel(
            getNearbyIncidentsUseCase,
            observeUserPreferencesUseCase,
            locationRepository,
            syncPendingReportsUseCase,
            authRepository
        )
    }

    @Test
    fun `pendingSyncCount reflects unsynced reports count`() = runTest {
        val state = viewModel.uiState.value
        assertEquals(2, state.incidents.size)
        assertEquals(1, state.pendingSyncCount)
    }

    @Test
    fun `syncNow invokes syncPendingReportsUseCase and shows confirmation`() = runTest {
        coEvery { syncPendingReportsUseCase() } returns Result.success(1)

        viewModel.syncNow()

        val state = viewModel.uiState.value
        assertFalse(state.isSyncing)
        assertEquals("Se sincronizaron 1 reportes", state.statusMessage)
        coVerify(exactly = 1) { syncPendingReportsUseCase() }
    }
}
