package com.example.alertavecinal.domain.usecase

import com.example.alertavecinal.domain.repository.PreferencesRepository

class SetDarkThemeUseCase(
    private val preferencesRepository: PreferencesRepository
) {
    suspend operator fun invoke(enabled: Boolean) {
        preferencesRepository.setDarkTheme(enabled)
    }
}
