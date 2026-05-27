package com.example.task1

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

private const val API_KEY = "036cb1df3ed1584468c903f75c760f4a"
private const val BASE_URL = "https://api.openweathermap.org/data/2.5/weather"

interface WeatherRepository {
    suspend fun getWeather(city: String): Result<WeatherData>
    fun getCachedWeather(city: String): WeatherData?
    fun getCachedCities(): List<String>
}

class WeatherRepositoryImpl(
    private val httpClient: HttpClient = buildDefaultHttpClient(),
    private val cache: WeatherCache = WeatherCache(),
    private val apiKey: String = API_KEY
) : WeatherRepository {

    override suspend fun getWeather(city: String): Result<WeatherData> {
        println("WeatherRepo: getWeather('$city') called")
        return try {
            println("WeatherRepo: making HTTP request to $BASE_URL")
            val response: WeatherResponse = httpClient.get(BASE_URL) {
                parameter("q", city)
                parameter("appid", apiKey)
                parameter("units", "metric")
            }.body()
            println("WeatherRepo: got response for ${response.name}")
            val data = response.toWeatherData()
            cache.put(city, data)
            Result.success(data)
        } catch (e: Exception) {
            println("WeatherRepo: exception ${e::class.simpleName}: ${e.message}")
            e.printStackTrace()
            val cached = cache.get(city)
            if (cached != null) Result.success(cached)
            else Result.failure(e)
        }
    }

    override fun getCachedWeather(city: String): WeatherData? = cache.get(city)

    override fun getCachedCities(): List<String> = cache.getCities()
}

fun buildDefaultHttpClient(): HttpClient = HttpClient {
    install(ContentNegotiation) {
        json(Json {
            ignoreUnknownKeys = true
            isLenient = true
        })
    }
    install(HttpTimeout) {
        requestTimeoutMillis = 10_000
        connectTimeoutMillis = 5_000
        socketTimeoutMillis = 10_000
    }
}