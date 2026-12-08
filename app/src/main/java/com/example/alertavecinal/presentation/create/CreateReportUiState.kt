package com.example.alertavecinal.presentation.create

import com.example.alertavecinal.domain.model.IncidentCategory

data class CreateReportUiState(
    val title: String = "",
    val description: String = "",
    val selectedCategory: IncidentCategory = IncidentCategory.POTHOLE,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val capturedImageUri: String? = null,
    val isLoadingLocation: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)
