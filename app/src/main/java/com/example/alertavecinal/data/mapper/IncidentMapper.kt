package com.example.alertavecinal.data.mapper

import com.example.alertavecinal.data.local.entity.IncidentEntity
import com.example.alertavecinal.data.remote.dto.IncidentDto
import com.example.alertavecinal.domain.model.IncidentCategory
import com.example.alertavecinal.domain.model.IncidentReport
import com.example.alertavecinal.domain.model.IncidentStatus

fun IncidentDto.toEntity(isSynced: Boolean = true): IncidentEntity {
    return IncidentEntity(
        id = id,
        title = title,
        description = description,
        category = category,
        status = status,
        latitude = latitude,
        longitude = longitude,
        imageData = imageData,
        authorId = authorId,
        authorEmail = authorEmail,
        createdAt = createdAt,
        confirmedByUserIdsJson = confirmedByUserIds.joinToString(","),
        isSynced = isSynced
    )
}

fun IncidentReport.toEntity(isSynced: Boolean): IncidentEntity {
    return IncidentEntity(
        id = id,
        title = title,
        description = description,
        category = category.name,
        status = status.name,
        latitude = latitude,
        longitude = longitude,
        imageData = imageData,
        authorId = authorId,
        authorEmail = authorEmail,
        createdAt = createdAt,
        confirmedByUserIdsJson = confirmedByUserIds.joinToString(","),
        isSynced = isSynced
    )
}

fun IncidentEntity.toDto(): IncidentDto {
    val usersList = if (confirmedByUserIdsJson.isBlank()) {
        emptyList()
    } else {
        confirmedByUserIdsJson.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }
    return IncidentDto(
        id = id,
        title = title,
        description = description,
        category = category,
        status = status,
        latitude = latitude,
        longitude = longitude,
        imageData = imageData,
        authorId = authorId,
        authorEmail = authorEmail,
        createdAt = createdAt,
        confirmedByUserIds = usersList
    )
}

fun IncidentEntity.toDomain(): IncidentReport {
    val usersList = if (confirmedByUserIdsJson.isBlank()) {
        emptyList()
    } else {
        confirmedByUserIdsJson.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }
    val cat = runCatching { IncidentCategory.valueOf(category) }.getOrDefault(IncidentCategory.OTHER)
    val stat = runCatching { IncidentStatus.valueOf(status) }.getOrDefault(IncidentStatus.PENDING)

    return IncidentReport(
        id = id,
        title = title,
        description = description,
        category = cat,
        status = stat,
        latitude = latitude,
        longitude = longitude,
        imageData = imageData,
        authorId = authorId,
        authorEmail = authorEmail,
        createdAt = createdAt,
        confirmedByUserIds = usersList,
        isSynced = isSynced
    )
}
