package com.example.task1

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun App() {
    val vm = viewModel { WeatherViewModel() }
    val uiState by vm.uiState.collectAsState()
    val searchedCities by vm.searchedCities.collectAsState()

    MaterialTheme {
        PlatformWeatherScreen(
            uiState = uiState,
            searchedCities = searchedCities,
            onSearch = vm::searchWeather,
            onCitySelect = vm::selectCity
        )
    }
}

@Composable
expect fun PlatformWeatherScreen(
    uiState: WeatherUiState,
    searchedCities: List<String>,
    onSearch: (String) -> Unit,
    onCitySelect: (String) -> Unit
)