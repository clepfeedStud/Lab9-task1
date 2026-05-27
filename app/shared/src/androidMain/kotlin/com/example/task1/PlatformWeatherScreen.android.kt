package com.example.task1

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
actual fun PlatformWeatherScreen(
    uiState: WeatherUiState,
    searchedCities: List<String>,
    onSearch: (String) -> Unit,
    onCitySelect: (String) -> Unit
) {
    var searchText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .safeContentPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OutlinedTextField(
            value = searchText,
            onValueChange = { searchText = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("City name") },
            leadingIcon = { Text("🔍", fontSize = 18.sp) },
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = { onSearch(searchText) },
            modifier = Modifier.fillMaxWidth(),
            enabled = searchText.isNotBlank(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Search weather")
        }

        Spacer(Modifier.height(16.dp))

        when (val state = uiState) {
            is WeatherUiState.Idle -> {
                Text(
                    text = "Enter a city to check the weather",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            is WeatherUiState.Loading -> WeatherLoadingContent()
            is WeatherUiState.Success -> AndroidWeatherCard(state.data)
            is WeatherUiState.Error -> {
                WeatherErrorContent(state.message, state.cachedData)
                state.cachedData?.let { AndroidWeatherCard(it) }
            }
        }
    }
}

@Composable
private fun AndroidWeatherCard(data: WeatherData) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = data.cityName,
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(Modifier.height(16.dp))
            WeatherTemperatureDisplay(data)
            Spacer(Modifier.height(16.dp))
            HorizontalDivider()
            Spacer(Modifier.height(8.dp))
            WeatherDetailsSection(data)
        }
    }
}
