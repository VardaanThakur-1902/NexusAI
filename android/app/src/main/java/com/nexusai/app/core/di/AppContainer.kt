package com.nexusai.app.core.di

import com.nexusai.app.core.network.RetrofitClient
import com.nexusai.app.data.remote.api.HealthApi
import com.nexusai.app.data.repository.HealthRepositoryImpl
import com.nexusai.app.domain.repository.HealthRepository
import com.nexusai.app.domain.usecase.CheckBackendHealthUseCase

object AppContainer {

    private val healthApi: HealthApi by lazy {

        RetrofitClient.retrofit.create(
            HealthApi::class.java
        )
    }

    private val healthRepository: HealthRepository by lazy {

        HealthRepositoryImpl(healthApi)
    }

    val checkBackendHealthUseCase by lazy {

        CheckBackendHealthUseCase(
            healthRepository
        )
    }
}