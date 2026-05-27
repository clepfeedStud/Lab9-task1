package com.example.task1

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Rule
import org.junit.Test

class WeatherScreenUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val sampleData = WeatherData(
        cityName = "London",
        temperature = 20.0,
        description = "Clear sky",
        iconCode = "01d",
        humidity = 60,
        windSpeed = 3.5,
        feelsLike = 19.0
    )

    @Test
    fun `idle state shows prompt text`() {
        composeTestRule.setContent {
            MaterialTheme {
                PlatformWeatherScreen(
                    uiState = WeatherUiState.Idle,
                    searchedCities = emptyList(),
                    onSearch = {},
                    onCitySelect = {}
                )
            }
        }
        composeTestRule
            .onNodeWithText("Enter a city name to get weather information")
            .assertIsDisplayed()
    }

    @Test
    fun `loading state does not show idle or error content`() {
        composeTestRule.setContent {
            MaterialTheme {
                PlatformWeatherScreen(
                    uiState = WeatherUiState.Loading,
                    searchedCities = emptyList(),
                    onSearch = {},
                    onCitySelect = {}
                )
            }
        }
        composeTestRule
            .onNodeWithText("Enter a city name to get weather information")
            .assertDoesNotExist()
        composeTestRule
            .onNodeWithText("Failed to load weather")
            .assertDoesNotExist()
    }

    @Test
    fun `success state shows city name`() {
        composeTestRule.setContent {
            MaterialTheme {
                PlatformWeatherScreen(
                    uiState = WeatherUiState.Success(sampleData),
                    searchedCities = emptyList(),
                    onSearch = {},
                    onCitySelect = {}
                )
            }
        }
        composeTestRule.onNodeWithText("London").assertIsDisplayed()
    }

    @Test
    fun `success state shows temperature`() {
        composeTestRule.setContent {
            MaterialTheme {
                PlatformWeatherScreen(
                    uiState = WeatherUiState.Success(sampleData),
                    searchedCities = emptyList(),
                    onSearch = {},
                    onCitySelect = {}
                )
            }
        }
        composeTestRule.onNodeWithText("20°C").assertIsDisplayed()
    }

    @Test
    fun `success state shows humidity`() {
        composeTestRule.setContent {
            MaterialTheme {
                PlatformWeatherScreen(
                    uiState = WeatherUiState.Success(sampleData),
                    searchedCities = emptyList(),
                    onSearch = {},
                    onCitySelect = {}
                )
            }
        }
        composeTestRule.onNodeWithText("60%").assertIsDisplayed()
    }

    @Test
    fun `error state shows error message`() {
        composeTestRule.setContent {
            MaterialTheme {
                PlatformWeatherScreen(
                    uiState = WeatherUiState.Error("Network error"),
                    searchedCities = emptyList(),
                    onSearch = {},
                    onCitySelect = {}
                )
            }
        }
        composeTestRule.onNodeWithText("Failed to load weather").assertIsDisplayed()
        composeTestRule.onNodeWithText("Network error").assertIsDisplayed()
    }

    @Test
    fun `error state with cache shows cached data notice`() {
        composeTestRule.setContent {
            MaterialTheme {
                PlatformWeatherScreen(
                    uiState = WeatherUiState.Error("Timeout", sampleData),
                    searchedCities = emptyList(),
                    onSearch = {},
                    onCitySelect = {}
                )
            }
        }
        composeTestRule
            .onNodeWithText("Showing cached data for London")
            .assertIsDisplayed()
    }
}
