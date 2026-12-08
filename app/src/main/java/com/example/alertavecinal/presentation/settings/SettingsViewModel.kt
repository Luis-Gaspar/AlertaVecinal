package com.example.alertavecinal.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alertavecinal.domain.model.IncidentCategory
import com.example.alertavecinal.domain.model.UserPreferences
import com.example.alertavecinal.domain.usecase.ObserveUserPreferencesUseCase
import com.example.alertavecinal.domain.usecase.SetDarkThemeUseCase
import com.example.alertavecinal.domain.usecase.ToggleCategoryFilterUseCase
import com.example.alertavecinal.domain.usecase.UpdateSearchRadiusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    observeUserPreferencesUseCase: ObserveUserPreferencesUseCase,
    private val updateSearchRadiusUseCase: UpdateSearchRadiusUseCase,
    private val toggleCategoryFilterUseCase: ToggleCategoryFilterUseCase,
    private val setDarkThemeUseCase: SetDarkThemeUseCase
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = observeUserPreferencesUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

    fun updateRadius(radius: Float) {
        viewModelScope.launch {
            updateSearchRadiusUseCase(radius)
        }
    }

    fun toggleCategory(category: IncidentCategory) {
        viewModelScope.launch {
            toggleCategoryFilterUseCase(category)
        }
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch {
            setDarkThemeUseCase(enabled)
        }
    }
}
