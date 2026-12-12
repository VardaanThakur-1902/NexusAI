package com.nexusai.app.domain.model

data class HealthStatus(
    val success: Boolean,
    val application: String,
    val status: String,
    val version: String,
    val timestamp: String
)