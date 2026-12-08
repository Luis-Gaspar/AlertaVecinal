package com.example.alertavecinal.di

import com.example.alertavecinal.domain.repository.AuthRepository
import com.example.alertavecinal.domain.repository.IncidentRepository
import com.example.alertavecinal.domain.repository.PreferencesRepository
import com.example.alertavecinal.domain.usecase.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {

    @Provides
    @Singleton
    fun provideGetNearbyIncidentsUseCase(
        incidentRepository: IncidentRepository,
        preferencesRepository: PreferencesRepository
    ): GetNearbyIncidentsUseCase {
        return GetNearbyIncidentsUseCase(incidentRepository, preferencesRepository)
    }

    @Provides
    @Singleton
    fun provideCreateReportUseCase(
        incidentRepository: IncidentRepository
    ): CreateReportUseCase {
        return CreateReportUseCase(incidentRepository)
    }

    @Provides
    @Singleton
    fun provideToggleVoteUseCase(
        incidentRepository: IncidentRepository
    ): ToggleVoteUseCase {
        return ToggleVoteUseCase(incidentRepository)
    }

    @Provides
    @Singleton
    fun provideUpdateIncidentStatusUseCase(
        incidentRepository: IncidentRepository
    ): UpdateIncidentStatusUseCase {
        return UpdateIncidentStatusUseCase(incidentRepository)
    }

    @Provides
    @Singleton
    fun provideSyncPendingReportsUseCase(
        incidentRepository: IncidentRepository
    ): SyncPendingReportsUseCase {
        return SyncPendingReportsUseCase(incidentRepository)
    }

    @Provides
    @Singleton
    fun provideLoginUseCase(
        authRepository: AuthRepository
    ): LoginUseCase {
        return LoginUseCase(authRepository)
    }

    @Provides
    @Singleton
    fun provideRegisterUseCase(
        authRepository: AuthRepository
    ): RegisterUseCase {
        return RegisterUseCase(authRepository)
    }

    @Provides
    @Singleton
    fun provideLogoutUseCase(
        authRepository: AuthRepository
    ): LogoutUseCase {
        return LogoutUseCase(authRepository)
    }

    @Provides
    @Singleton
    fun provideObserveAuthSessionUseCase(
        authRepository: AuthRepository
    ): ObserveAuthSessionUseCase {
        return ObserveAuthSessionUseCase(authRepository)
    }

    @Provides
    @Singleton
    fun provideObserveUserPreferencesUseCase(
        preferencesRepository: PreferencesRepository
    ): ObserveUserPreferencesUseCase {
        return ObserveUserPreferencesUseCase(preferencesRepository)
    }

    @Provides
    @Singleton
    fun provideUpdateSearchRadiusUseCase(
        preferencesRepository: PreferencesRepository
    ): UpdateSearchRadiusUseCase {
        return UpdateSearchRadiusUseCase(preferencesRepository)
    }

    @Provides
    @Singleton
    fun provideToggleCategoryFilterUseCase(
        preferencesRepository: PreferencesRepository
    ): ToggleCategoryFilterUseCase {
        return ToggleCategoryFilterUseCase(preferencesRepository)
    }

    @Provides
    @Singleton
    fun provideSetDarkThemeUseCase(
        preferencesRepository: PreferencesRepository
    ): SetDarkThemeUseCase {
        return SetDarkThemeUseCase(preferencesRepository)
    }
}
