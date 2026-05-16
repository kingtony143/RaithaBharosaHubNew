package com.example.raithabharosahub.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.raithabharosahub.data.local.remote.AppDatabase
import com.example.raithabharosahub.data.local.remote.CropHistory
import com.example.raithabharosahub.data.local.remote.FarmerProfile
import com.example.raithabharosahub.data.local.remote.RetrofitClient
import com.example.raithabharosahub.utils.DataGenerator
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class MarketPrice(val cropName: String, val price: String, val isUp: Boolean)

data class AppState(
    val farmerName: String = "",
    val primaryCrop: String = "",
    val location: String = "Bengaluru",
    val sowingIndex: Int = 0,
    val moistureLevel: Int = 0,
    val statusMessage: String = "Analyzing...",
    val isGo: Boolean = false,
    val history: List<CropHistory> = emptyList(),
    val currentTemp: Double = 0.0,
    val humidity: Int = 0,
    val weatherDescription: String = "",
    val marketPrices: List<MarketPrice> = emptyList()
)

class MainViewModel(private val database: AppDatabase) : ViewModel() {
    private val _uiState = MutableStateFlow(AppState())
    val uiState: StateFlow<AppState> = _uiState.asStateFlow()

    private val _isKannada = MutableStateFlow(false)
    val isKannada: StateFlow<Boolean> = _isKannada.asStateFlow()

    private var historyJob: Job? = null

    init {
        runSimulation()
        fetchWeather(_uiState.value.location)
        loadMarketPrices()
    }

    fun toggleLanguage() { _isKannada.value = !_isKannada.value }

    private fun runSimulation() {
        viewModelScope.launch {
            while (true) {
                val currentMoisture = DataGenerator.generateMoistureLevel()
                calculateSmartSowingIndex(currentMoisture, _uiState.value.currentTemp, _uiState.value.humidity)
                delay(3000)
            }
        }
    }

    private fun calculateSmartSowingIndex(moisture: Int, temp: Double, humidity: Int) {
        var score = 100
        if (moisture !in 15..25) score -= 25
        if (temp !in 20.0..32.0) score -= 25
        if (humidity !in 40..80) score -= 20
        val status = when {
            score >= 80 -> "GO: Ideal Sowing Conditions"
            score >= 50 -> "CAUTION: Sub-optimal weather"
            else -> "WAIT: Conditions not suitable"
        }
        _uiState.update { it.copy(moistureLevel = moisture, sowingIndex = score.coerceIn(10, 100), statusMessage = status, isGo = score >= 75) }
    }

    fun fetchWeather(location: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(location = location) }
            try {
                val response = RetrofitClient.apiService.getCurrentWeather(location)
                _uiState.update { it.copy(currentTemp = response.main.temp - 273.15, humidity = response.main.humidity, weatherDescription = response.weather.firstOrNull()?.description ?: "Clear") }
            } catch (e: Exception) {
                _uiState.update { it.copy(currentTemp = 28.0, humidity = 60, weatherDescription = "Sunny") }
            }
        }
    }

    private fun loadMarketPrices() {
        _uiState.update { it.copy(marketPrices = listOf(
            MarketPrice("Sugarcane", "₹3,150", true),
            MarketPrice("Paddy", "₹2,183", false),
            MarketPrice("Ragi", "₹3,846", true),
            MarketPrice("Maize", "₹2,090", true)
        ))}
    }

    fun saveProfile(username: String, crop: String) {
        viewModelScope.launch {
            database.raithaDao().registerUser(FarmerProfile(username, crop, _uiState.value.location))
            _uiState.update { it.copy(farmerName = username, primaryCrop = crop) }
            loadHistory(username)
        }
    }

    fun updateLocation(newLocation: String) {
        val username = _uiState.value.farmerName
        if (username.isNotBlank()) {
            viewModelScope.launch {
                database.raithaDao().registerUser(FarmerProfile(username, _uiState.value.primaryCrop, newLocation))
                fetchWeather(newLocation)
            }
        }
    }

    fun updatePrimaryCrop(newCrop: String) {
        val username = _uiState.value.farmerName
        if (username.isNotBlank()) {
            viewModelScope.launch {
                database.raithaDao().registerUser(FarmerProfile(username, newCrop, _uiState.value.location))
                _uiState.update { it.copy(primaryCrop = newCrop) }
            }
        }
    }

    fun handleAuth(username: String, isLoginMode: Boolean, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            val user = database.raithaDao().loginUser(username)
            if (isLoginMode) {
                if (user != null) {
                    _uiState.update { it.copy(farmerName = user.username, primaryCrop = user.primaryCrop, location = user.location) }
                    loadHistory(user.username)
                    fetchWeather(user.location)
                    onResult(null)
                } else onResult("User not found")
            } else {
                if (user != null) onResult("Already registered") else onResult(null)
            }
        }
    }

    private fun loadHistory(username: String) {
        historyJob?.cancel()
        historyJob = viewModelScope.launch {
            database.raithaDao().getHistory(username).collect { list -> _uiState.update { it.copy(history = list) } }
        }
    }

    fun addCropHistory(season: String, yield: String, n: Int, p: Int, k: Int) {
        val state = _uiState.value
        if (state.farmerName.isNotBlank()) {
            viewModelScope.launch { database.raithaDao().addHistory(CropHistory(0, state.farmerName, season, state.primaryCrop, yield, n, p, k)) }
        }
    }

    fun deleteCropHistory(history: CropHistory) { viewModelScope.launch { database.raithaDao().deleteHistory(history) } }

    fun clearAllHistory() {
        val username = _uiState.value.farmerName
        viewModelScope.launch {
            _uiState.value.history.forEach { database.raithaDao().deleteHistory(it) }
        }
    }

    fun logout() {
        historyJob?.cancel()
        _uiState.value = AppState()
    }
}

fun isPasswordValid(password: String): Boolean = password.length >= 8 && password.any { it.isDigit() }
