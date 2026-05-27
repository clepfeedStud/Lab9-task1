package com.example.task1

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class WeatherCacheTest {

    private fun sampleData(city: String = "London") = WeatherData(
        cityName = city,
        temperature = 20.0,
        description = "Clear sky",
        iconCode = "01d",
        humidity = 60,
        windSpeed = 3.5,
        feelsLike = 19.0
    )

    @Test
    fun `get returns null for unknown city`() {
        val cache = WeatherCache()
        assertNull(cache.get("UnknownCity"))
    }

    @Test
    fun `put and get returns stored data`() {
        val cache = WeatherCache()
        val data = sampleData("London")
        cache.put("London", data)
        assertEquals(data, cache.get("London"))
    }

    @Test
    fun `get is case insensitive`() {
        val cache = WeatherCache()
        val data = sampleData("London")
        cache.put("London", data)
        assertEquals(data, cache.get("london"))
        assertEquals(data, cache.get("LONDON"))
    }

    @Test
    fun `put normalizes key to lowercase`() {
        val cache = WeatherCache()
        val data = sampleData("Paris")
        cache.put("PARIS", data)
        assertEquals(data, cache.get("paris"))
    }

    @Test
    fun `clear removes all entries`() {
        val cache = WeatherCache()
        cache.put("London", sampleData("London"))
        cache.put("Paris", sampleData("Paris"))
        cache.clear()
        assertEquals(0, cache.size())
        assertNull(cache.get("London"))
    }

    @Test
    fun `getCities returns all stored cities`() {
        val cache = WeatherCache()
        cache.put("London", sampleData("London"))
        cache.put("Paris", sampleData("Paris"))
        val cities = cache.getCities()
        assertEquals(2, cities.size)
        assertTrue(cities.contains("london"))
        assertTrue(cities.contains("paris"))
    }

    @Test
    fun `size tracks number of entries`() {
        val cache = WeatherCache()
        assertEquals(0, cache.size())
        cache.put("London", sampleData())
        assertEquals(1, cache.size())
        cache.put("Paris", sampleData("Paris"))
        assertEquals(2, cache.size())
    }
}