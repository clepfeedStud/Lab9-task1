package com.example.task1

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class WeatherDataTest {

    private fun buildResponse(
        name: String = "London",
        temp: Double = 22.5,
        feelsLike: Double = 21.0,
        humidity: Int = 65,
        windSpeed: Double = 4.2,
        icon: String = "01d",
        description: String = "clear sky"
    ) = WeatherResponse(
        name = name,
        weather = listOf(WeatherDescription(main = "Clear", description = description, icon = icon)),
        main = MainWeatherData(
            temp = temp,
            humidity = humidity,
            feelsLike = feelsLike,
            tempMin = temp - 2,
            tempMax = temp + 2
        ),
        wind = WindData(speed = windSpeed)
    )

    @Test
    fun `toWeatherData maps all fields correctly`() {
        val response = buildResponse()
        val data = response.toWeatherData()

        assertEquals("London", data.cityName)
        assertEquals(22.5, data.temperature)
        assertEquals(21.0, data.feelsLike)
        assertEquals(65, data.humidity)
        assertEquals(4.2, data.windSpeed)
        assertEquals("01d", data.iconCode)
    }

    @Test
    fun `toWeatherData capitalizes description`() {
        val response = buildResponse(description = "light rain")
        val data = response.toWeatherData()
        assertEquals("Light rain", data.description)
    }

    @Test
    fun `temperatureFormatted rounds to int`() {
        val data = WeatherData("London", 22.7, "Clear", "01d", 60, 3.0, 21.0)
        assertEquals("22°C", data.temperatureFormatted)
    }

    @Test
    fun `humidityFormatted appends percent`() {
        val data = WeatherData("London", 20.0, "Clear", "01d", 75, 3.0, 19.0)
        assertEquals("75%", data.humidityFormatted)
    }

    @Test
    fun `windSpeedFormatted appends unit`() {
        val data = WeatherData("London", 20.0, "Clear", "01d", 60, 5.5, 19.0)
        assertEquals("5.5 m/s", data.windSpeedFormatted)
    }

    @Test
    fun `weatherEmoji returns correct emoji for clear sky`() {
        assertEquals("☀️", weatherEmoji("01d"))
        assertEquals("☀️", weatherEmoji("01n"))
    }

    @Test
    fun `weatherEmoji returns correct emoji for rain`() {
        assertTrue(weatherEmoji("09d") == "🌧️")
        assertTrue(weatherEmoji("10d") == "🌦️")
    }

    @Test
    fun `toWeatherData handles missing weather list gracefully`() {
        val response = WeatherResponse(
            name = "Empty",
            weather = emptyList(),
            main = MainWeatherData(10.0, 50, 9.0, 8.0, 12.0),
            wind = WindData(2.0)
        )
        val data = response.toWeatherData()
        assertEquals("", data.description)
        assertEquals("01d", data.iconCode)
    }
}