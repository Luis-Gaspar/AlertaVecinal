package com.example.alertavecinal.domain.usecase

import com.example.alertavecinal.domain.model.UserSession
import com.example.alertavecinal.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow

class ObserveAuthSessionUseCase(
    private val authRepository: AuthRepository
) {
    operator fun invoke(): Flow<UserSession?> {
        return authRepository.currentUser
    }
}
