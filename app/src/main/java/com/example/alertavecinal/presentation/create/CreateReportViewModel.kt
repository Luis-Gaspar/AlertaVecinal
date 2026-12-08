package com.example.alertavecinal.presentation.create

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alertavecinal.domain.model.IncidentCategory
import com.example.alertavecinal.domain.repository.LocationRepository
import com.example.alertavecinal.domain.usecase.CreateReportUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreateReportViewModel @Inject constructor(
    private val createReportUseCase: CreateReportUseCase,
    private val locationRepository: LocationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateReportUiState())
    val uiState: StateFlow<CreateReportUiState> = _uiState.asStateFlow()

    init {
        refreshLocation()
    }

    fun refreshLocation() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingLocation = true) }
            locationRepository.getCurrentLocation().fold(
                onSuccess = { loc ->
                    _uiState.update { it.copy(latitude = loc.latitude, longitude = loc.longitude, isLoadingLocation = false) }
                },
                onFailure = {
                    _uiState.update { it.copy(isLoadingLocation = false, errorMessage = "No se pudo obtener la ubicación GPS") }
                }
            )
        }
    }

    fun onTitleChanged(title: String) {
        _uiState.update { it.copy(title = title, errorMessage = null) }
    }

    fun onDescriptionChanged(description: String) {
        _uiState.update { it.copy(description = description, errorMessage = null) }
    }

    fun onCategorySelected(category: IncidentCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun onImageCaptured(uri: String) {
        _uiState.update { it.copy(capturedImageUri = uri, errorMessage = null) }
    }

    fun submitReport(onSuccess: () -> Unit) {
        val state = _uiState.value
        if (state.capturedImageUri.isNullOrBlank()) {
            _uiState.update { it.copy(errorMessage = "Debes adjuntar o tomar una foto") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val result = createReportUseCase(
                title = state.title,
                description = state.description,
                category = state.selectedCategory,
                latitude = state.latitude,
                longitude = state.longitude,
                localImageUri = state.capturedImageUri!!
            )

            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isSubmitting = false, isSuccess = true) }
                    onSuccess()
                },
                onFailure = { error ->
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = error.localizedMessage ?: "Error al crear reporte") }
                }
            )
        }
    }
}
