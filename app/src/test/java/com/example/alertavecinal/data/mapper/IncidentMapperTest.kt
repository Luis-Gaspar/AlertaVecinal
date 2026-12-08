package com.example.alertavecinal.data.mapper

import com.example.alertavecinal.data.local.entity.IncidentEntity
import com.example.alertavecinal.data.remote.dto.IncidentDto
import com.example.alertavecinal.domain.model.IncidentCategory
import com.example.alertavecinal.domain.model.IncidentStatus
import org.junit.Assert.*
import org.junit.Test

class IncidentMapperTest {

    @Test
    fun `test complete mapping IncidentDto to Entity to Domain and back to Dto`() {
        val dto = IncidentDto(
            id = "test_id",
            title = "Test Title",
            description = "Test Description",
            category = "POTHOLE",
            status = "PENDING",
            latitude = 17.07,
            longitude = -96.72,
            imageData = "base64data",
            authorId = "author1",
            authorEmail = "author@test.com",
            createdAt = 1000L,
            confirmedByUserIds = listOf("user1", "user2")
        )

        val entity = dto.toEntity(isSynced = true)
        assertEquals("test_id", entity.id)
        assertEquals("POTHOLE", entity.category)
        assertEquals("user1,user2", entity.confirmedByUserIdsJson)
        assertTrue(entity.isSynced)

        val domain = entity.toDomain()
        assertEquals("test_id", domain.id)
        assertEquals(IncidentCategory.POTHOLE, domain.category)
        assertEquals(IncidentStatus.PENDING, domain.status)
        assertEquals(listOf("user1", "user2"), domain.confirmedByUserIds)
        assertEquals(2, domain.voteCount)

        val mappedDto = entity.toDto()
        assertEquals(dto.id, mappedDto.id)
        assertEquals(dto.confirmedByUserIds, mappedDto.confirmedByUserIds)
    }

    @Test
    fun `test fallback for unknown category and status`() {
        val entity = IncidentEntity(
            id = "1",
            title = "Title",
            description = "Desc",
            category = "UNKNOWN_CAT",
            status = "UNKNOWN_STAT",
            latitude = 0.0,
            longitude = 0.0,
            imageData = "",
            authorId = "",
            authorEmail = "",
            createdAt = 0L,
            confirmedByUserIdsJson = "",
            isSynced = true
        )

        val domain = entity.toDomain()
        assertEquals(IncidentCategory.OTHER, domain.category)
        assertEquals(IncidentStatus.PENDING, domain.status)
        assertTrue(domain.confirmedByUserIds.isEmpty())
    }
}
