package com.example.task1

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class WeatherViewModel(
    private val repository: WeatherRepository = WeatherRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Idle)
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    private val _searchedCities = MutableStateFlow<List<String>>(emptyList())
    val searchedCities: StateFlow<List<String>> = _searchedCities.asStateFlow()

    fun searchWeather(city: String) {
        if (city.isBlank()) return
        println("WeatherVM: searchWeather called for '$city'")
        viewModelScope.launch {
            println("WeatherVM: coroutine started for '$city'")
            _uiState.value = WeatherUiState.Loading
            val result = try {
                repository.getWeather(city)
            } catch (e: Exception) {
                println("WeatherVM: exception in getWeather: ${e::class.simpleName}: ${e.message}")
                Result.failure(e)
            }
            println("WeatherVM: result isSuccess=${result.isSuccess}")
            _uiState.value = result.fold(
                onSuccess = { data ->
                    addCity(city)
                    WeatherUiState.Success(data)
                },
                onFailure = { e ->
                    println("WeatherVM: failure: ${e::class.simpleName}: ${e.message}")
                    WeatherUiState.Error(
                        message = e.message ?: "Unknown error",
                        cachedData = repository.getCachedWeather(city)
                    )
                }
            )
        }
    }

    fun selectCity(city: String) {
        val cached = repository.getCachedWeather(city)
        if (cached != null) {
            _uiState.value = WeatherUiState.Success(cached)
        } else {
            searchWeather(city)
        }
    }

    private fun addCity(city: String) {
        val normalized = city.trim().lowercase()
        if (normalized !in _searchedCities.value) {
            _searchedCities.value = _searchedCities.value + normalized
        }
    }
}