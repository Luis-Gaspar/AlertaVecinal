package com.example.alertavecinal.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alertavecinal.domain.model.IncidentReport
import com.example.alertavecinal.domain.model.IncidentStatus
import com.example.alertavecinal.domain.repository.IncidentRepository
import com.example.alertavecinal.domain.usecase.ToggleVoteUseCase
import com.example.alertavecinal.domain.usecase.UpdateIncidentStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class IncidentDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    incidentRepository: IncidentRepository,
    private val toggleVoteUseCase: ToggleVoteUseCase,
    private val updateIncidentStatusUseCase: UpdateIncidentStatusUseCase
) : ViewModel() {

    private val incidentId: String = savedStateHandle.get<String>("incidentId").orEmpty()

    val incident: StateFlow<IncidentReport?> = incidentRepository.observeIncidentById(incidentId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun toggleVote() {
        viewModelScope.launch {
            toggleVoteUseCase(incidentId)
        }
    }

    fun updateStatus(newStatus: IncidentStatus) {
        viewModelScope.launch {
            updateIncidentStatusUseCase(incidentId, newStatus)
        }
    }
}
