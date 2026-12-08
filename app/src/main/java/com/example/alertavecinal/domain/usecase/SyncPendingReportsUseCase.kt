package com.example.alertavecinal.domain.usecase

import com.example.alertavecinal.domain.repository.IncidentRepository

class SyncPendingReportsUseCase(
    private val incidentRepository: IncidentRepository
) {
    suspend operator fun invoke(): Result<Int> {
        return incidentRepository.syncPendingIncidents()
    }
}
