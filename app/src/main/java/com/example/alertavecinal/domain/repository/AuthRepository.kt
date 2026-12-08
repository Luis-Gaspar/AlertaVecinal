package com.example.alertavecinal.domain.repository

import com.example.alertavecinal.domain.model.UserSession
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val currentUser: Flow<UserSession?>
    fun getCurrentUserSync(): UserSession?
    suspend fun login(email: String, password: String): Result<UserSession>
    suspend fun register(email: String, password: String): Result<UserSession>
    suspend fun logout()
}
