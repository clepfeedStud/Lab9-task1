package com.example.task1

class WeatherCache {
    private val cache = mutableMapOf<String, WeatherData>()

    fun get(city: String): WeatherData? = cache[city.lowercase().trim()]

    fun put(city: String, data: WeatherData) {
        cache[city.lowercase().trim()] = data
    }

    fun getCities(): List<String> = cache.keys.toList()

    fun clear() = cache.clear()

    fun size(): Int = cache.size
}