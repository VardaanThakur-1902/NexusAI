package com.nexusai.app.presentation.health

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.nexusai.app.core.di.AppContainer
import com.nexusai.app.domain.usecase.CheckBackendHealthUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class HealthViewModel(
    private val checkBackendHealth:
    CheckBackendHealthUseCase
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<HealthUiState>(
            HealthUiState.Loading
        )

    val uiState: StateFlow<HealthUiState> =
        _uiState.asStateFlow()

    private var healthJob: Job? = null

    init {
        refreshHealth()
    }

    fun refreshHealth() {

        healthJob?.cancel()

        healthJob = viewModelScope.launch {

            _uiState.value = HealthUiState.Loading

            try {

                val health = checkBackendHealth()

                _uiState.value =
                    if (
                        health.success &&
                        health.status == "UP"
                    ) {
                        HealthUiState.Success(health)
                    } else {
                        HealthUiState.Error(
                            "Backend reported an unhealthy status."
                        )
                    }

            } catch (e: CancellationException) {

                throw e

            } catch (e: IOException) {

                _uiState.value = HealthUiState.Error(
                    "Cannot connect to NexusAI backend."
                )

            } catch (e: HttpException) {

                _uiState.value = HealthUiState.Error(
                    "Server returned HTTP ${e.code()}."
                )

            } catch (e: Exception) {

                _uiState.value = HealthUiState.Error(
                    "An unexpected error occurred."
                )
            }
        }
    }

    companion object {

        val Factory: ViewModelProvider.Factory =
            viewModelFactory {

                initializer {

                    HealthViewModel(
                        AppContainer.checkBackendHealthUseCase
                    )
                }
            }
    }
}