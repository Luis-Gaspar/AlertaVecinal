package com.example.alertavecinal.di

import com.example.alertavecinal.data.local.datastore.PreferencesRepositoryImpl
import com.example.alertavecinal.data.location.LocationRepositoryImpl
import com.example.alertavecinal.data.repository.FirebaseAuthRepositoryImpl
import com.example.alertavecinal.data.repository.IncidentRepositoryImpl
import com.example.alertavecinal.domain.repository.AuthRepository
import com.example.alertavecinal.domain.repository.IncidentRepository
import com.example.alertavecinal.domain.repository.LocationRepository
import com.example.alertavecinal.domain.repository.PreferencesRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        impl: FirebaseAuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindIncidentRepository(
        impl: IncidentRepositoryImpl
    ): IncidentRepository

    @Binds
    @Singleton
    abstract fun bindPreferencesRepository(
        impl: PreferencesRepositoryImpl
    ): PreferencesRepository

    @Binds
    @Singleton
    abstract fun bindLocationRepository(
        impl: LocationRepositoryImpl
    ): LocationRepository
}
