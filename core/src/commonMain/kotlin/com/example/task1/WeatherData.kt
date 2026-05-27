package com.example.task1

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WeatherResponse(
    val name: String,
    val weather: List<WeatherDescription>,
    val main: MainWeatherData,
    val wind: WindData,
    val cod: Int = 200
)

@Serializable
data class WeatherDescription(
    val id: Int = 0,
    val main: String,
    val description: String,
    val icon: String
)

@Serializable
data class MainWeatherData(
    val temp: Double,
    val humidity: Int,
    @SerialName("feels_like") val feelsLike: Double,
    @SerialName("temp_min") val tempMin: Double,
    @SerialName("temp_max") val tempMax: Double
)

@Serializable
data class WindData(
    val speed: Double,
    val deg: Int = 0
)

data class WeatherData(
    val cityName: String,
    val temperature: Double,
    val description: String,
    val iconCode: String,
    val humidity: Int,
    val windSpeed: Double,
    val feelsLike: Double
) {
    val temperatureFormatted: String get() = "${temperature.toInt()}°C"
    val feelsLikeFormatted: String get() = "${feelsLike.toInt()}°C"
    val humidityFormatted: String get() = "$humidity%"
    val windSpeedFormatted: String get() = "$windSpeed m/s"
}

fun WeatherResponse.toWeatherData() = WeatherData(
    cityName = name,
    temperature = main.temp,
    description = weather.firstOrNull()?.description
        ?.replaceFirstChar { it.uppercase() } ?: "",
    iconCode = weather.firstOrNull()?.icon ?: "01d",
    humidity = main.humidity,
    windSpeed = wind.speed,
    feelsLike = main.feelsLike
)

fun weatherEmoji(iconCode: String): String = when {
    iconCode.startsWith("01") -> "☀️"
    iconCode.startsWith("02") -> "⛅"
    iconCode.startsWith("03") -> "🌥️"
    iconCode.startsWith("04") -> "☁️"
    iconCode.startsWith("09") -> "🌧️"
    iconCode.startsWith("10") -> "🌦️"
    iconCode.startsWith("11") -> "⛈️"
    iconCode.startsWith("13") -> "❄️"
    iconCode.startsWith("50") -> "🌫️"
    else -> "🌤️"
}