package com.example.alertavecinal.presentation.auth

import com.example.alertavecinal.MainDispatcherRule
import com.example.alertavecinal.domain.model.UserSession
import com.example.alertavecinal.domain.usecase.LoginUseCase
import com.example.alertavecinal.domain.usecase.RegisterUseCase
import io.mockk.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var loginUseCase: LoginUseCase
    private lateinit var registerUseCase: RegisterUseCase
    private lateinit var authViewModel: AuthViewModel

    @Before
    fun setUp() {
        loginUseCase = mockk()
        registerUseCase = mockk()
        authViewModel = AuthViewModel(loginUseCase, registerUseCase)
    }

    @Test
    fun `when login success, updates state to authenticated`() = runTest {
        coEvery { loginUseCase(any(), any()) } returns Result.success(UserSession("123", "test@test.com"))

        authViewModel.onEmailChanged("test@test.com")
        authViewModel.onPasswordChanged("password123")
        authViewModel.authenticate()

        val state = authViewModel.uiState.value
        assertFalse(state.isLoading)
        assertTrue(state.isAuthenticated)
        assertNull(state.errorMessage)
    }

    @Test
    fun `when login failure, sets error message`() = runTest {
        coEvery { loginUseCase(any(), any()) } returns Result.failure(Exception("Credenciales inválidas"))

        authViewModel.onEmailChanged("test@test.com")
        authViewModel.onPasswordChanged("wrongpassword")
        authViewModel.authenticate()

        val state = authViewModel.uiState.value
        assertFalse(state.isLoading)
        assertFalse(state.isAuthenticated)
        assertEquals("Credenciales inválidas", state.errorMessage)
    }
}
