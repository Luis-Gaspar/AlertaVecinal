package com.example.alertavecinal.domain.usecase

import com.example.alertavecinal.domain.repository.AuthRepository

class LogoutUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke() {
        authRepository.logout()
    }
}
