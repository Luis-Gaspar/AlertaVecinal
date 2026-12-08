package com.example.alertavecinal.data.local.datastore

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.alertavecinal.domain.model.IncidentCategory
import com.example.alertavecinal.domain.model.UserPreferences
import com.example.alertavecinal.domain.repository.PreferencesRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

val Context.dataStore by preferencesDataStore(name = "user_preferences")

@Singleton
class PreferencesRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : PreferencesRepository {

    private object PreferencesKeys {
        val SEARCH_RADIUS_KM = floatPreferencesKey("search_radius_km")
        val VISIBLE_CATEGORIES = stringSetPreferencesKey("visible_categories")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
    }

    override val userPreferences: Flow<UserPreferences> = context.dataStore.data.map { preferences ->
        val radius = preferences[PreferencesKeys.SEARCH_RADIUS_KM] ?: 5.0f
        val categoriesStringSet = preferences[PreferencesKeys.VISIBLE_CATEGORIES]
        val categories = if (categoriesStringSet == null) {
            IncidentCategory.entries.toSet()
        } else {
            categoriesStringSet.mapNotNull { name ->
                runCatching { IncidentCategory.valueOf(name) }.getOrNull()
            }.toSet()
        }
        val darkTheme = preferences[PreferencesKeys.DARK_THEME] ?: false

        UserPreferences(
            searchRadiusKm = radius,
            visibleCategories = categories,
            darkTheme = darkTheme
        )
    }

    override suspend fun updateSearchRadius(radiusKm: Float) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.SEARCH_RADIUS_KM] = radiusKm
        }
    }

    override suspend fun toggleCategoryVisibility(category: IncidentCategory) {
        context.dataStore.edit { preferences ->
            val currentSet = preferences[PreferencesKeys.VISIBLE_CATEGORIES]
                ?: IncidentCategory.entries.map { it.name }.toSet()
            val newSet = if (currentSet.contains(category.name)) {
                currentSet - category.name
            } else {
                currentSet + category.name
            }
            preferences[PreferencesKeys.VISIBLE_CATEGORIES] = newSet
        }
    }

    override suspend fun setDarkTheme(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.DARK_THEME] = enabled
        }
    }
}
