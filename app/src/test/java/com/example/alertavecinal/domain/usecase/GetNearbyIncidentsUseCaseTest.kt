package com.example.alertavecinal.domain.usecase

import app.cash.turbine.test
import com.example.alertavecinal.domain.model.*
import com.example.alertavecinal.domain.repository.IncidentRepository
import com.example.alertavecinal.domain.repository.PreferencesRepository
import io.mockk.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class GetNearbyIncidentsUseCaseTest {

    private lateinit var incidentRepository: IncidentRepository
    private lateinit var preferencesRepository: PreferencesRepository
    private lateinit var getNearbyIncidentsUseCase: GetNearbyIncidentsUseCase

    private val preferencesFlow = MutableStateFlow(UserPreferences(searchRadiusKm = 5.0f, visibleCategories = IncidentCategory.entries.toSet()))
    private val incidentsFlow = MutableStateFlow<List<IncidentReport>>(emptyList())

    @Before
    fun setUp() {
        incidentRepository = mockk()
        preferencesRepository = mockk()

        every { preferencesRepository.userPreferences } returns preferencesFlow
        every { incidentRepository.observeIncidents(any(), any(), any()) } returns incidentsFlow

        getNearbyIncidentsUseCase = GetNearbyIncidentsUseCase(incidentRepository, preferencesRepository)
    }

    @Test
    fun `when preferences change, use case emits filtered incidents automatically`() = runTest {
        val location = GeoPoint(17.0, -96.0)
        val mockIncident = IncidentReport(
            id = "1",
            title = "Bache",
            description = "Bache en calle",
            category = IncidentCategory.POTHOLE,
            status = IncidentStatus.PENDING,
            latitude = 17.0,
            longitude = -96.0,
            imageData = "",
            authorId = "u1",
            authorEmail = "u1@test.com",
            createdAt = 123L
        )

        getNearbyIncidentsUseCase(location).test {
            assertEquals(emptyList<IncidentReport>(), awaitItem())

            incidentsFlow.value = listOf(mockIncident)
            assertEquals(listOf(mockIncident), awaitItem())

            preferencesFlow.value = UserPreferences(searchRadiusKm = 10.0f, visibleCategories = setOf(IncidentCategory.LIGHTING))
            coVerify { incidentRepository.observeIncidents(location, 10.0f, setOf(IncidentCategory.LIGHTING)) }

            cancelAndIgnoreRemainingEvents()
        }
    }
}
