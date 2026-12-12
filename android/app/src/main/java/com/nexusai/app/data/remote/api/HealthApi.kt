package com.nexusai.app.data.remote.api

import com.nexusai.app.data.remote.dto.HealthDto
import retrofit2.http.GET

interface HealthApi {

    @GET("api/v1/health")
    suspend fun getHealth(): HealthDto
}