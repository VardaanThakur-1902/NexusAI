package com.nexusai.app.domain.repository

import com.nexusai.app.domain.model.HealthStatus

interface HealthRepository {

    suspend fun getHealth(): HealthStatus
}