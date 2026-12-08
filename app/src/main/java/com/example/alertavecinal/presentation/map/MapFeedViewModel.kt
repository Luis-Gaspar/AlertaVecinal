package com.example.alertavecinal.presentation.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alertavecinal.domain.model.GeoPoint
import com.example.alertavecinal.domain.repository.AuthRepository
import com.example.alertavecinal.domain.repository.LocationRepository
import com.example.alertavecinal.domain.usecase.GetNearbyIncidentsUseCase
import com.example.alertavecinal.domain.usecase.ObserveUserPreferencesUseCase
import com.example.alertavecinal.domain.usecase.SyncPendingReportsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MapFeedViewModel @Inject constructor(
    private val getNearbyIncidentsUseCase: GetNearbyIncidentsUseCase,
    private val observeUserPreferencesUseCase: ObserveUserPreferencesUseCase,
    private val locationRepository: LocationRepository,
    private val syncPendingReportsUseCase: SyncPendingReportsUseCase,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MapFeedUiState())
    val uiState: StateFlow<MapFeedUiState> = _uiState.asStateFlow()

    init {
        loadUserLocation()
        observePreferencesAndIncidents()
    }

    private fun loadUserLocation() {
        viewModelScope.launch {
            locationRepository.getCurrentLocation().onSuccess { loc ->
                _uiState.update { it.copy(userLocation = loc) }
            }
        }
    }

    private fun observePreferencesAndIncidents() {
        viewModelScope.launch {
            observeUserPreferencesUseCase().collect { prefs ->
                _uiState.update { it.copy(searchRadiusKm = prefs.searchRadiusKm) }
            }
        }
        viewModelScope.launch {
            getNearbyIncidentsUseCase(_uiState.value.userLocation).collect { incidents ->
                _uiState.update { state ->
                    state.copy(
                        incidents = incidents,
                        pendingSyncCount = incidents.count { !it.isSynced }
                    )
                }
            }
        }
    }

    fun updateUserLocation(location: GeoPoint) {
        _uiState.update { it.copy(userLocation = location) }
    }

    fun toggleViewMode() {
        _uiState.update { it.copy(isMapMode = !it.isMapMode) }
    }

    fun syncNow() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true, statusMessage = "Sincronizando reportes...") }
            val result = syncPendingReportsUseCase()
            result.fold(
                onSuccess = { count ->
                    _uiState.update { it.copy(isSyncing = false, statusMessage = "Se sincronizaron $count reportes") }
                },
                onFailure = {
                    _uiState.update { it.copy(isSyncing = false, statusMessage = "Error al sincronizar") }
                }
            )
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            authRepository.logout()
            onLoggedOut()
        }
    }
}
