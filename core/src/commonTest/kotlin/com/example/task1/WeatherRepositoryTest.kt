package com.example.task1

import io.ktor.client.*
import io.ktor.client.engine.mock.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class WeatherRepositoryTest {

    private val successJson = """
        {
          "name": "London",
          "weather": [{"id": 800, "main": "Clear", "description": "clear sky", "icon": "01d"}],
          "main": {"temp": 20.5, "humidity": 60, "feels_like": 19.5, "temp_min": 18.0, "temp_max": 23.0},
          "wind": {"speed": 3.5, "deg": 180},
          "cod": 200
        }
    """.trimIndent()

    private val errorJson = """{"cod": "404", "message": "city not found"}"""

    private fun buildMockClient(
        responseBody: String,
        status: HttpStatusCode = HttpStatusCode.OK
    ): HttpClient = HttpClient(MockEngine { _ ->
        respond(
            content = responseBody,
            status = status,
            headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
        )
    }) {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true; isLenient = true })
        }
    }

    @Test
    fun `getWeather returns success with correct data`() = runTest {
        val client = buildMockClient(successJson)
        val repo = WeatherRepositoryImpl(httpClient = client)

        val result = repo.getWeather("London")

        assertTrue(result.isSuccess)
        val data = result.getOrNull()
        assertNotNull(data)
        assertEquals("London", data.cityName)
        assertEquals(20.5, data.temperature)
        assertEquals(60, data.humidity)
    }

    @Test
    fun `getWeather caches successful response`() = runTest {
        val client = buildMockClient(successJson)
        val repo = WeatherRepositoryImpl(httpClient = client)

        repo.getWeather("London")

        val cached = repo.getCachedWeather("London")
        assertNotNull(cached)
        assertEquals("London", cached.cityName)
    }

    @Test
    fun `getWeather returns cached data on network failure`() = runTest {
        val cache = WeatherCache()
        cache.put("London", WeatherData("London", 20.0, "Clear", "01d", 60, 3.0, 19.0))

        val failingClient = HttpClient(MockEngine { _ ->
            respondError(HttpStatusCode.ServiceUnavailable)
        }) {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
        }
        val repo = WeatherRepositoryImpl(httpClient = failingClient, cache = cache)

        val result = repo.getWeather("London")

        assertTrue(result.isSuccess)
        assertEquals("London", result.getOrNull()?.cityName)
    }

    @Test
    fun `getWeather returns failure when no cache and network fails`() = runTest {
        val failingClient = HttpClient(MockEngine { _ ->
            respondError(HttpStatusCode.ServiceUnavailable)
        }) {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
        }
        val repo = WeatherRepositoryImpl(httpClient = failingClient)

        val result = repo.getWeather("UnknownCity")

        assertTrue(result.isFailure)
    }

    @Test
    fun `getCachedCities returns all previously searched cities`() = runTest {
        val client = buildMockClient(successJson)
        val repo = WeatherRepositoryImpl(httpClient = client)

        repo.getWeather("London")

        val cities = repo.getCachedCities()
        assertTrue(cities.isNotEmpty())
    }
}