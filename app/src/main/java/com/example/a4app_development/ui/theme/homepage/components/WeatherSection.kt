package com.example.a4app_development.ui.theme.homepage.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

// Data models for OpenWeather response
data class WeatherResponse(
    val main: Main,
    val weather: List<Weather>,
    val name: String
)

data class Main(val temp: Float)
data class Weather(val main: String)

// Composable that displays current weather
@Composable
fun WeatherSection() {
    // Get context and UI state
    val context = LocalContext.current
    var temperature by remember { mutableStateOf("...") }
    var condition by remember { mutableStateOf("Loading") }
    var location by remember { mutableStateOf("") }

    // For the first time launch, check location permission and fetch weather
    LaunchedEffect(Unit) {
        val hasPermission = ActivityCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (hasPermission) {
            val client = LocationServices.getFusedLocationProviderClient(context)
            val loc = client.lastLocation.await()
            loc?.let {
                val weather = fetchWeather(it.latitude, it.longitude)
                temperature = "${weather?.main?.temp?.toInt()}°C"
                condition = weather?.weather?.firstOrNull()?.main ?: "--"
                location = weather?.name ?: ""
            }
        }
    }
    // Display weather info
    Column(horizontalAlignment = Alignment.End) {
        Text(condition, color = Color.Black)
        Text("$temperature - $location", color = Color.Black)
    }
}
// Performs API call using Retrofit
suspend fun fetchWeather(lat: Double, lon: Double): WeatherResponse? = withContext(Dispatchers.IO) {
    try {
        val retrofit = Retrofit.Builder()
            .baseUrl("https://api.openweathermap.org/data/2.5/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val api = retrofit.create(OpenWeatherApi::class.java)
        return@withContext api.getCurrentWeather(lat, lon, "a7f7e34d892b94d341f19b3252f8c992")
    } catch (e: Exception) {
        null
    }
}
// Retrofit API interface for OpenWeather
interface OpenWeatherApi {
    @GET("weather")
    suspend fun getCurrentWeather(
        @Query("lat") lat: Double,
        @Query("lon") lon: Double,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric"
    ): WeatherResponse
}
