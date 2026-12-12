package com.nexusai.app.domain.usecase

import com.nexusai.app.domain.model.HealthStatus
import com.nexusai.app.domain.repository.HealthRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CheckBackendHealthUseCaseTest {

    @Test
    fun `returns backend health status`() = runTest {

        val expected = HealthStatus(
            success = true,
            application = "NexusAI Backend",
            status = "UP",
            version = "1.0.0",
            timestamp = "2026-12-12T00:00:00Z"
        )

        val repository = object : HealthRepository {

            override suspend fun getHealth(): HealthStatus {

                return expected
            }
        }

        val useCase =
            CheckBackendHealthUseCase(repository)

        val result = useCase()

        assertTrue(result.success)
        assertEquals("UP", result.status)
        assertEquals(expected, result)
    }
}