package com.example.alertavecinal.domain.repository

import com.example.alertavecinal.domain.model.IncidentCategory
import com.example.alertavecinal.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

interface PreferencesRepository {
    val userPreferences: Flow<UserPreferences>
    suspend fun updateSearchRadius(radiusKm: Float)
    suspend fun toggleCategoryVisibility(category: IncidentCategory)
    suspend fun setDarkTheme(enabled: Boolean)
}
