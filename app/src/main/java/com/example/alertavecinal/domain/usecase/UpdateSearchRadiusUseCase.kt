package com.example.alertavecinal.domain.usecase

import com.example.alertavecinal.domain.repository.PreferencesRepository

class UpdateSearchRadiusUseCase(
    private val preferencesRepository: PreferencesRepository
) {
    suspend operator fun invoke(radiusKm: Float) {
        val clampedRadius = radiusKm.coerceIn(1.0f, 50.0f)
        preferencesRepository.updateSearchRadius(clampedRadius)
    }
}
