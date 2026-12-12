package com.nexusai.app.data.repository

import com.nexusai.app.data.remote.api.HealthApi
import com.nexusai.app.domain.model.HealthStatus
import com.nexusai.app.domain.repository.HealthRepository

class HealthRepositoryImpl(
    private val healthApi: HealthApi
) : HealthRepository {

    override suspend fun getHealth(): HealthStatus {

        val response = healthApi.getHealth()

        return HealthStatus(
            success = response.success,
            application = response.application,
            status = response.status,
            version = response.version,
            timestamp = response.timestamp
        )
    }
}