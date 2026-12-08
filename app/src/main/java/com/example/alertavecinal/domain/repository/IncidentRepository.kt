package com.example.alertavecinal.domain.repository

import com.example.alertavecinal.domain.model.GeoPoint
import com.example.alertavecinal.domain.model.IncidentCategory
import com.example.alertavecinal.domain.model.IncidentReport
import com.example.alertavecinal.domain.model.IncidentStatus
import kotlinx.coroutines.flow.Flow

interface IncidentRepository {
    fun observeIncidents(
        userLocation: GeoPoint?,
        radiusKm: Float,
        enabledCategories: Set<IncidentCategory>
    ): Flow<List<IncidentReport>>

    fun observeIncidentById(id: String): Flow<IncidentReport?>

    suspend fun createIncident(
        title: String,
        description: String,
        category: IncidentCategory,
        latitude: Double,
        longitude: Double,
        localImageUri: String
    ): Result<IncidentReport>

    suspend fun toggleConfirmationVote(incidentId: String): Result<Unit>

    suspend fun updateIncidentStatus(
        incidentId: String,
        newStatus: IncidentStatus
    ): Result<Unit>

    suspend fun syncPendingIncidents(): Result<Int>
}
