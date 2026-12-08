package com.example.alertavecinal.domain.usecase

import com.example.alertavecinal.domain.repository.IncidentRepository

class ToggleVoteUseCase(
    private val incidentRepository: IncidentRepository
) {
    suspend operator fun invoke(incidentId: String): Result<Unit> {
        if (incidentId.isBlank()) {
            return Result.failure(IllegalArgumentException("ID de incidencia inválido."))
        }
        return incidentRepository.toggleConfirmationVote(incidentId)
    }
}
