package com.example.task1

sealed class WeatherUiState {
    data object Idle : WeatherUiState()
    data object Loading : WeatherUiState()
    data class Success(val data: WeatherData) : WeatherUiState()
    data class Error(
        val message: String,
        val cachedData: WeatherData? = null
    ) : WeatherUiState()
}