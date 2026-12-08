package com.example.alertavecinal.domain.usecase

import com.example.alertavecinal.domain.model.GeoPoint
import com.example.alertavecinal.domain.model.IncidentReport
import com.example.alertavecinal.domain.repository.IncidentRepository
import com.example.alertavecinal.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest

class GetNearbyIncidentsUseCase(
    private val incidentRepository: IncidentRepository,
    private val preferencesRepository: PreferencesRepository
) {
    operator fun invoke(userLocation: GeoPoint?): Flow<List<IncidentReport>> {
        return preferencesRepository.userPreferences.flatMapLatest { prefs ->
            incidentRepository.observeIncidents(
                userLocation = userLocation,
                radiusKm = prefs.searchRadiusKm,
                enabledCategories = prefs.visibleCategories
            )
        }
    }
}
