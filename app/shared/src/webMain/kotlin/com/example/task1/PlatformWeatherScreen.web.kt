package com.example.task1

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp

@Composable
actual fun PlatformWeatherScreen(
    uiState: WeatherUiState,
    searchedCities: List<String>,
    onSearch: (String) -> Unit,
    onCitySelect: (String) -> Unit
) {
    var searchText by remember { mutableStateOf("") }
    val windowInfo = LocalWindowInfo.current
    val containerWidth = windowInfo.containerSize.width

    val maxContentWidth = when {
        containerWidth < 600 -> Modifier.fillMaxWidth()
        containerWidth < 1024 -> Modifier.widthIn(max = 700.dp).fillMaxWidth()
        else -> Modifier.widthIn(max = 1000.dp).fillMaxWidth()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Responsive search bar
        Row(
            modifier = maxContentWidth.padding(bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                modifier = Modifier.weight(1f),
                label = { Text("Search city") },
                singleLine = true,
                shape = RoundedCornerShape(8.dp)
            )
            Button(
                onClick = { onSearch(searchText) },
                enabled = searchText.isNotBlank(),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Search")
            }
        }

        if (searchedCities.isNotEmpty()) {
            Row(
                modifier = maxContentWidth.padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.Start
            ) {
                searchedCities.forEach { city ->
                    FilterChip(
                        selected = (uiState as? WeatherUiState.Success)
                            ?.data?.cityName?.lowercase() == city,
                        onClick = { onCitySelect(city) },
                        label = { Text(city.replaceFirstChar { it.uppercase() }) },
                        modifier = Modifier.padding(end = 4.dp)
                    )
                }
            }
        }

        when (val state = uiState) {
            is WeatherUiState.Idle -> {
                Box(
                    modifier = maxContentWidth.padding(top = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Enter a city name to get weather",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            is WeatherUiState.Loading -> WeatherLoadingContent(modifier = maxContentWidth)
            is WeatherUiState.Success -> {
                WebWeatherCard(
                    data = state.data,
                    isWide = containerWidth >= 600,
                    modifier = maxContentWidth
                )
            }
            is WeatherUiState.Error -> {
                WeatherErrorContent(
                    message = state.message,
                    cachedData = state.cachedData,
                    modifier = maxContentWidth
                )
                state.cachedData?.let {
                    WebWeatherCard(
                        data = it,
                        isWide = containerWidth >= 600,
                        modifier = maxContentWidth
                    )
                }
            }
        }
    }
}

@Composable
private fun WebWeatherCard(
    data: WeatherData,
    isWide: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp)
    ) {
        if (isWide) {
            Row(
                modifier = Modifier.padding(24.dp).fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = data.cityName,
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Spacer(Modifier.height(8.dp))
                    WeatherTemperatureDisplay(data)
                }
                VerticalDivider(modifier = Modifier.height(160.dp).padding(horizontal = 16.dp))
                WeatherDetailsSection(data, modifier = Modifier.weight(1f))
            }
        } else {
            Column(
                modifier = Modifier.padding(20.dp).fillMaxWidth(),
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
}