package com.example.task1

import androidx.compose.foundation.border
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
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Weather",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
        )

        // Desktop search row with clear outlined borders
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                modifier = Modifier.weight(1f),
                label = { Text("City name") },
                singleLine = true,
                shape = RoundedCornerShape(4.dp)
            )
            OutlinedButton(
                onClick = { onSearch(searchText) },
                enabled = searchText.isNotBlank(),
                shape = RoundedCornerShape(4.dp)
            ) {
                Text("Search")
            }
        }

        if (searchedCities.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "History:",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(end = 8.dp)
                )
                searchedCities.forEach { city ->
                    TextButton(
                        onClick = { onCitySelect(city) },
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(city.replaceFirstChar { it.uppercase() })
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        when (val state = uiState) {
            is WeatherUiState.Idle -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline)
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Enter a city name to get weather information",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            is WeatherUiState.Loading -> WeatherLoadingContent()
            is WeatherUiState.Success -> DesktopWeatherCard(state.data)
            is WeatherUiState.Error -> {
                WeatherErrorContent(state.message, state.cachedData)
                state.cachedData?.let { DesktopWeatherCard(it) }
            }
        }
    }
}

@Composable
private fun DesktopWeatherCard(data: WeatherData) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline)
            .padding(24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column {
                Text(
                    text = data.cityName,
                    style = MaterialTheme.typography.headlineMedium
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = data.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = weatherEmoji(data.iconCode), fontSize = 48.sp)
                Spacer(Modifier.width(12.dp))
                Text(
                    text = data.temperatureFormatted,
                    style = MaterialTheme.typography.displaySmall
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        HorizontalDivider()
        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            DesktopStatColumn("Feels like", data.feelsLikeFormatted)
            VerticalDivider(modifier = Modifier.height(48.dp))
            DesktopStatColumn("Humidity", data.humidityFormatted)
            VerticalDivider(modifier = Modifier.height(48.dp))
            DesktopStatColumn("Wind", data.windSpeedFormatted)
        }
    }
}

@Composable
private fun DesktopStatColumn(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge
        )
    }
}