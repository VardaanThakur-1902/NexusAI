package com.nexusai.app.data

import com.nexusai.app.data.remote.api.HealthApi
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Before
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class HealthApiTest {

    private lateinit var server: MockWebServer
    private lateinit var api: HealthApi

    @Before
    fun setup() {

        server = MockWebServer()
        server.start()

        api = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()
            .create(HealthApi::class.java)
    }

    @After
    fun tearDown() {

        server.shutdown()
    }

    @Test
    fun `health endpoint parses successful response`() =
        runTest {

            server.enqueue(
                MockResponse()
                    .setResponseCode(200)
                    .setHeader(
                        "Content-Type",
                        "application/json"
                    )
                    .setBody(
                        """
                        {
                          "success": true,
                          "application": "NexusAI Backend",
                          "status": "UP",
                          "version": "1.0.0",
                          "timestamp": "2026-12-12T00:00:00Z"
                        }
                        """.trimIndent()
                    )
            )

            val result = api.getHealth()

            assertTrue(result.success)
            assertEquals("UP", result.status)

            val request = server.takeRequest()

            assertEquals(
                "/api/v1/health",
                request.path
            )

            assertEquals(
                "GET",
                request.method
            )
        }
}