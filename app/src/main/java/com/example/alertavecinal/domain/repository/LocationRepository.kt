package com.example.alertavecinal.domain.repository

import com.example.alertavecinal.domain.model.GeoPoint
import kotlinx.coroutines.flow.Flow

interface LocationRepository {
    suspend fun getCurrentLocation(): Result<GeoPoint>
    fun observeLocationUpdates(): Flow<GeoPoint>
}
