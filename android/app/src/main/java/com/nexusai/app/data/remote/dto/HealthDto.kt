package com.nexusai.app.data.remote.dto

data class HealthDto(
    val success: Boolean,
    val application: String,
    val status: String,
    val version: String,
    val timestamp: String
)