package com.example.task1

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import kotlin.test.*

@OptIn(ExperimentalCoroutinesApi::class)
class WeatherIntegrationTest {

    private val testDispatcher = StandardTestDispatcher()

    private fun makeData(city: String, temp: Double = 20.0) = WeatherData(
        cityName = city,
        temperature = temp,
        description = "Clear",
        iconCode = "01d",
        humidity = 55,
        windSpeed = 2.5,
        feelsLike = temp - 1
    )

    private inner class FakeRepository(
        private val results: Map<String, WeatherData> = emptyMap()
    ) : WeatherRepository {
        private val cache = WeatherCache()

        override suspend fun getWeather(city: String): Result<WeatherData> {
            val data = results[city.lowercase()]
            return if (data != null) {
                cache.put(city, data)
                Result.success(data)
            } else {
                val cached = cache.get(city)
                if (cached != null) Result.success(cached)
                else Result.failure(Exception("City not found: $city"))
            }
        }

        override fun getCachedWeather(city: String): WeatherData? = cache.get(city)
        override fun getCachedCities(): List<String> = cache.getCities()

        fun seedCache(city: String, data: WeatherData) = cache.put(city, data)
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
    fun `full search flow - idle to success`() = runTest {
        val repo = FakeRepository(mapOf("london" to makeData("London")))
        val vm = WeatherViewModel(repo)

        assertIs<WeatherUiState.Idle>(vm.uiState.value)

        vm.searchWeather("London")
        advanceUntilIdle()

        val state = vm.uiState.value
        assertIs<WeatherUiState.Success>(state)
        assertEquals("London", state.data.cityName)
    }

    @Test
    fun `offline mode - shows cached data when network unavailable`() = runTest {
        val repo = FakeRepository()
        repo.seedCache("london", makeData("London", 18.0))
        val vm = WeatherViewModel(repo)

        vm.searchWeather("London")
        advanceUntilIdle()

        val state = vm.uiState.value
        assertIs<WeatherUiState.Success>(state)
        assertEquals("London", state.data.cityName)
        assertEquals(18.0, state.data.temperature)
    }

    @Test
    fun `city history is tracked after successful searches`() = runTest {
        val repo = FakeRepository(mapOf(
            "london" to makeData("London"),
            "paris" to makeData("Paris")
        ))
        val vm = WeatherViewModel(repo)

        vm.searchWeather("London")
        advanceUntilIdle()
        vm.searchWeather("Paris")
        advanceUntilIdle()

        val cities = vm.searchedCities.value
        assertEquals(2, cities.size)
        assertTrue("london" in cities)
        assertTrue("paris" in cities)
    }

    @Test
    fun `select city shows cached data instantly`() = runTest {
        val repo = FakeRepository(mapOf("london" to makeData("London")))
        val vm = WeatherViewModel(repo)

        vm.searchWeather("London")
        advanceUntilIdle()
        vm.selectCity("london")

        val state = vm.uiState.value
        assertIs<WeatherUiState.Success>(state)
        assertEquals("London", state.data.cityName)
    }

    @Test
    fun `failed search with no cache transitions to Error`() = runTest {
        val repo = FakeRepository()
        val vm = WeatherViewModel(repo)

        vm.searchWeather("Atlantis")
        advanceUntilIdle()

        assertIs<WeatherUiState.Error>(vm.uiState.value)
    }

    @Test
    fun `error state contains cached data when available`() = runTest {
        val repo = FakeRepository()
        repo.seedCache("london", makeData("London"))

        val errorRepo = object : WeatherRepository {
            override suspend fun getWeather(city: String): Result<WeatherData> =
                Result.failure(Exception("Timeout"))
            override fun getCachedWeather(city: String): WeatherData? =
                repo.getCachedWeather(city)
            override fun getCachedCities(): List<String> = repo.getCachedCities()
        }

        val vm = WeatherViewModel(errorRepo)
        vm.searchWeather("London")
        advanceUntilIdle()

        val state = vm.uiState.value
        assertIs<WeatherUiState.Error>(state)
        assertNotNull(state.cachedData)
        assertEquals("London", state.cachedData?.cityName)
    }
}