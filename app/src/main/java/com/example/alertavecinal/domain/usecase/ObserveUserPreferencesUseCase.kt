package com.example.alertavecinal.domain.usecase

import com.example.alertavecinal.domain.model.UserPreferences
import com.example.alertavecinal.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow

class ObserveUserPreferencesUseCase(
    private val preferencesRepository: PreferencesRepository
) {
    operator fun invoke(): Flow<UserPreferences> {
        return preferencesRepository.userPreferences
    }
}
