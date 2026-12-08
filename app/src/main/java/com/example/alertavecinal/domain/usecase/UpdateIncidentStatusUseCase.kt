package com.example.alertavecinal.domain.usecase

import com.example.alertavecinal.domain.model.IncidentStatus
import com.example.alertavecinal.domain.repository.IncidentRepository

class UpdateIncidentStatusUseCase(
    private val incidentRepository: IncidentRepository
) {
    suspend operator fun invoke(incidentId: String, newStatus: IncidentStatus): Result<Unit> {
        if (incidentId.isBlank()) {
            return Result.failure(IllegalArgumentException("ID de incidencia inválido."))
        }
        return incidentRepository.updateIncidentStatus(incidentId, newStatus)
    }
}
