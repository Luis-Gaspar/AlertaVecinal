package com.example.alertavecinal.domain.usecase

import com.example.alertavecinal.domain.model.UserSession
import com.example.alertavecinal.domain.repository.AuthRepository

class RegisterUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): Result<UserSession> {
        val trimmedEmail = email.trim()
        val emailRegex = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$".toRegex()
        if (!trimmedEmail.matches(emailRegex)) {
            return Result.failure(IllegalArgumentException("Formato de correo electrónico inválido."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("La contraseña debe tener al menos 6 caracteres."))
        }
        return authRepository.register(trimmedEmail, password)
    }
}
