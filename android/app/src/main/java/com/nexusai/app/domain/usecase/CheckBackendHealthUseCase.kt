package com.nexusai.app.domain.usecase

import com.nexusai.app.domain.model.HealthStatus
import com.nexusai.app.domain.repository.HealthRepository

class CheckBackendHealthUseCase(
    private val repository: HealthRepository
) {

    suspend operator fun invoke(): HealthStatus {

        return repository.getHealth()
    }
}