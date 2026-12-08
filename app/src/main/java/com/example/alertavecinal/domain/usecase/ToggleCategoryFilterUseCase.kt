package com.example.alertavecinal.domain.usecase

import com.example.alertavecinal.domain.model.IncidentCategory
import com.example.alertavecinal.domain.repository.PreferencesRepository

class ToggleCategoryFilterUseCase(
    private val preferencesRepository: PreferencesRepository
) {
    suspend operator fun invoke(category: IncidentCategory) {
        preferencesRepository.toggleCategoryVisibility(category)
    }
}
