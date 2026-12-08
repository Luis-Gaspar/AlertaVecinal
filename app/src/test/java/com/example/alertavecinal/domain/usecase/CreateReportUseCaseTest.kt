package com.example.alertavecinal.domain.usecase

import com.example.alertavecinal.domain.model.IncidentCategory
import com.example.alertavecinal.domain.model.IncidentReport
import com.example.alertavecinal.domain.model.IncidentStatus
import com.example.alertavecinal.domain.repository.IncidentRepository
import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class CreateReportUseCaseTest {

    private lateinit var incidentRepository: IncidentRepository
    private lateinit var createReportUseCase: CreateReportUseCase

    @Before
    fun setUp() {
        incidentRepository = mockk()
        createReportUseCase = CreateReportUseCase(incidentRepository)
    }

    @Test
    fun `when title is too short, returns failure`() = runTest {
        val result = createReportUseCase(
            title = "Bch",
            description = "Descripción suficientemente larga para pasar",
            category = IncidentCategory.POTHOLE,
            latitude = 17.07,
            longitude = -96.72,
            localImageUri = "content://media/image"
        )
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is IllegalArgumentException)
    }

    @Test
    fun `when description is too short, returns failure`() = runTest {
        val result = createReportUseCase(
            title = "Bache grande",
            description = "Corto",
            category = IncidentCategory.POTHOLE,
            latitude = 17.07,
            longitude = -96.72,
            localImageUri = "content://media/image"
        )
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is IllegalArgumentException)
    }

    @Test
    fun `when image uri is blank, returns failure`() = runTest {
        val result = createReportUseCase(
            title = "Bache grande",
            description = "Descripción suficientemente larga para pasar",
            category = IncidentCategory.POTHOLE,
            latitude = 17.07,
            longitude = -96.72,
            localImageUri = ""
        )
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is IllegalArgumentException)
    }

    @Test
    fun `when coordinates are zero, returns failure`() = runTest {
        val result = createReportUseCase(
            title = "Bache grande",
            description = "Descripción suficientemente larga para pasar",
            category = IncidentCategory.POTHOLE,
            latitude = 0.0,
            longitude = 0.0,
            localImageUri = "content://media/image"
        )
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is IllegalArgumentException)
    }

    @Test
    fun `when all data valid, invokes repository and returns success`() = runTest {
        val expectedReport = IncidentReport(
            id = "1",
            title = "Bache grande",
            description = "Descripción suficientemente larga para pasar",
            category = IncidentCategory.POTHOLE,
            status = IncidentStatus.PENDING,
            latitude = 17.07,
            longitude = -96.72,
            imageData = "base64...",
            authorId = "user1",
            authorEmail = "user@test.com",
            createdAt = System.currentTimeMillis()
        )

        coEvery {
            incidentRepository.createIncident(any(), any(), any(), any(), any(), any())
        } returns Result.success(expectedReport)

        val result = createReportUseCase(
            title = "Bache grande",
            description = "Descripción suficientemente larga para pasar",
            category = IncidentCategory.POTHOLE,
            latitude = 17.07,
            longitude = -96.72,
            localImageUri = "content://media/image"
        )

        assertTrue(result.isSuccess)
        assertEquals(expectedReport, result.getOrNull())
        coVerify(exactly = 1) {
            incidentRepository.createIncident(
                title = "Bache grande",
                description = "Descripción suficientemente larga para pasar",
                category = IncidentCategory.POTHOLE,
                latitude = 17.07,
                longitude = -96.72,
                localImageUri = "content://media/image"
            )
        }
    }
}
