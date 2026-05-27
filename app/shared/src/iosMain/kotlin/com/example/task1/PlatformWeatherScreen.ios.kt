package com.example.task1

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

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
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(48.dp))

        // iOS-style search bar — borderless, rounded background
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 8.dp)
            ) {
                Text("🔍", modifier = Modifier.padding(start = 4.dp, end = 4.dp))
                TextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Search city...") },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        unfocusedContainerColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent
                    )
                )
                if (searchText.isNotBlank()) {
                    TextButton(onClick = { onSearch(searchText) }) {
                        Text("Search")
                    }
                }
            }
        }

        if (searchedCities.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            IosSegmentedControl(
                cities = searchedCities,
                selectedCity = (uiState as? WeatherUiState.Success)
                    ?.data?.cityName?.lowercase(),
                onCitySelected = onCitySelect
            )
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
            is WeatherUiState.Success -> IosWeatherCard(state.data)
            is WeatherUiState.Error -> {
                WeatherErrorContent(state.message, state.cachedData)
                state.cachedData?.let { IosWeatherCard(it) }
            }
        }
    }
}

@Composable
private fun IosSegmentedControl(
    cities: List<String>,
    selectedCity: String?,
    onCitySelected: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(2.dp)
    ) {
        cities.forEach { city ->
            val isSelected = city.lowercase() == selectedCity?.lowercase()
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.surface
                        else Color.Transparent
                    )
                    .clickable { onCitySelected(city) }
                    .padding(vertical = 6.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = city.replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun IosWeatherCard(data: WeatherData) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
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
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
            Spacer(Modifier.height(8.dp))
            WeatherDetailsSection(data)
        }
    }
}