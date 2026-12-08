package com.example.alertavecinal.domain.usecase

import com.example.alertavecinal.domain.model.IncidentCategory
import com.example.alertavecinal.domain.model.IncidentReport
import com.example.alertavecinal.domain.repository.IncidentRepository

class CreateReportUseCase(
    private val incidentRepository: IncidentRepository
) {
    suspend operator fun invoke(
        title: String,
        description: String,
        category: IncidentCategory,
        latitude: Double,
        longitude: Double,
        localImageUri: String
    ): Result<IncidentReport> {
        val trimmedTitle = title.trim()
        val trimmedDesc = description.trim()

        if (trimmedTitle.length < 4) {
            return Result.failure(IllegalArgumentException("El título debe tener al menos 4 caracteres."))
        }
        if (trimmedDesc.length < 10) {
            return Result.failure(IllegalArgumentException("La descripción debe tener al menos 10 caracteres."))
        }
        if (latitude == 0.0 && longitude == 0.0) {
            return Result.failure(IllegalArgumentException("Las coordenadas geográficas no son válidas."))
        }
        if (localImageUri.isBlank()) {
            return Result.failure(IllegalArgumentException("Se requiere evidencia fotográfica."))
        }

        return incidentRepository.createIncident(
            title = trimmedTitle,
            description = trimmedDesc,
            category = category,
            latitude = latitude,
            longitude = longitude,
            localImageUri = localImageUri
        )
    }
}
