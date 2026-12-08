package com.example.alertavecinal.domain.usecase

import com.example.alertavecinal.domain.repository.PreferencesRepository
import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class UpdateSearchRadiusUseCaseTest {

    private lateinit var preferencesRepository: PreferencesRepository
    private lateinit var updateSearchRadiusUseCase: UpdateSearchRadiusUseCase

    @Before
    fun setUp() {
        preferencesRepository = mockk(relaxed = true)
        updateSearchRadiusUseCase = UpdateSearchRadiusUseCase(preferencesRepository)
    }

    @Test
    fun `when valid radius provided, delegates to repository`() = runTest {
        updateSearchRadiusUseCase(10.0f)
        coVerify { preferencesRepository.updateSearchRadius(10.0f) }
    }

    @Test
    fun `when radius is too low, clamps to minimum 1_0f`() = runTest {
        updateSearchRadiusUseCase(0.5f)
        coVerify { preferencesRepository.updateSearchRadius(1.0f) }
    }

    @Test
    fun `when radius is too high, clamps to maximum 50_0f`() = runTest {
        updateSearchRadiusUseCase(100.0f)
        coVerify { preferencesRepository.updateSearchRadius(50.0f) }
    }
}
