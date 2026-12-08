package com.example.alertavecinal.presentation.map

import com.example.alertavecinal.domain.model.GeoPoint
import com.example.alertavecinal.domain.model.IncidentReport

data class MapFeedUiState(
    val incidents: List<IncidentReport> = emptyList(),
    val userLocation: GeoPoint? = null,
    val searchRadiusKm: Float = 5.0f,
    val pendingSyncCount: Int = 0,
    val isMapMode: Boolean = true,
    val isSyncing: Boolean = false,
    val statusMessage: String? = null
)
