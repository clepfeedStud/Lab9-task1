package com.example.task1

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import kotlin.test.*

@OptIn(ExperimentalCoroutinesApi::class)
class WeatherViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private val successData = WeatherData(
        cityName = "London",
        temperature = 20.0,
        description = "Clear sky",
        iconCode = "01d",
        humidity = 60,
        windSpeed = 3.5,
        feelsLike = 19.0
    )

    private val fakeSuccessRepo = object : WeatherRepository {
        override suspend fun getWeather(city: String): Result<WeatherData> =
            Result.success(successData.copy(cityName = city))
        override fun getCachedWeather(city: String): WeatherData? = successData
        override fun getCachedCities(): List<String> = listOf("london")
    }

    private val fakeErrorRepo = object : WeatherRepository {
        override suspend fun getWeather(city: String): Result<WeatherData> =
            Result.failure(Exception("Network error"))
        override fun getCachedWeather(city: String): WeatherData? = null
        override fun getCachedCities(): List<String> = emptyList()
    }

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state is Idle`() {
        val vm = WeatherViewModel(fakeSuccessRepo)
        assertIs<WeatherUiState.Idle>(vm.uiState.value)
    }

    @Test
    fun `searchWeather transitions through Loading to Success`() = runTest {
        val vm = WeatherViewModel(fakeSuccessRepo)
        vm.searchWeather("London")
        advanceUntilIdle()
        assertIs<WeatherUiState.Success>(vm.uiState.value)
    }

    @Test
    fun `searchWeather with blank city does nothing`() = runTest {
        val vm = WeatherViewModel(fakeSuccessRepo)
        vm.searchWeather("   ")
        advanceUntilIdle()
        assertIs<WeatherUiState.Idle>(vm.uiState.value)
    }

    @Test
    fun `searchWeather on failure transitions to Error`() = runTest {
        val vm = WeatherViewModel(fakeErrorRepo)
        vm.searchWeather("InvalidCity")
        advanceUntilIdle()
        assertIs<WeatherUiState.Error>(vm.uiState.value)
    }

    @Test
    fun `searchWeather adds city to searchedCities`() = runTest {
        val vm = WeatherViewModel(fakeSuccessRepo)
        vm.searchWeather("London")
        advanceUntilIdle()
        assertTrue("london" in vm.searchedCities.value)
    }

    @Test
    fun `searchWeather does not add duplicate cities`() = runTest {
        val vm = WeatherViewModel(fakeSuccessRepo)
        vm.searchWeather("London")
        advanceUntilIdle()
        vm.searchWeather("London")
        advanceUntilIdle()
        assertEquals(1, vm.searchedCities.value.size)
    }

    @Test
    fun `selectCity uses cached data when available`() = runTest {
        val vm = WeatherViewModel(fakeSuccessRepo)
        vm.selectCity("London")
        val state = vm.uiState.value
        assertIs<WeatherUiState.Success>(state)
        assertEquals(successData, state.data)
    }
}