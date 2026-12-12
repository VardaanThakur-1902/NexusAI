package com.nexusai.app.presentation.health

import com.nexusai.app.domain.model.HealthStatus

sealed interface HealthUiState {

    data object Loading : HealthUiState

    data class Success(
        val health: HealthStatus
    ) : HealthUiState

    data class Error(
        val message: String
    ) : HealthUiState
}