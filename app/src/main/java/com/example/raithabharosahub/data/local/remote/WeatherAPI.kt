package com.example.raithabharosahub.data.local.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

// 1. Data classes to catch the JSON response
data class WeatherResponse(val main: MainData, val weather: List<WeatherDesc>)
data class MainData(val temp: Double, val humidity: Int)
data class WeatherDesc(val description: String)

// 2. The Retrofit Interface
interface WeatherApiService {
    @GET("weather")
    suspend fun getCurrentWeather(
        @Query("q") location: String,
        @Query("appid") apiKey: String = "YOUR_API_KEY" // We will mock this later if needed
    ): WeatherResponse
}

// 3. The Retrofit Client Builder
object RetrofitClient {
    private const val BASE_URL = "https://api.openweathermap.org/data/2.5/"

    val apiService: WeatherApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(WeatherApiService::class.java)
    }
}