// Repository that fetches Open-Meteo forecasts and exposes safe result states.
package com.rokkha.app.data.weather

import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import okhttp3.MediaType.Companion.toMediaType
import java.io.IOException
import java.util.concurrent.TimeUnit

sealed interface WeatherResult {
    data class Success(val forecast: WeatherResponse) : WeatherResult
    data class Failure(val message: String, val cause: Throwable? = null) : WeatherResult
}

class WeatherRepository(
    private val api: WeatherApi = createApi()
) {
    suspend fun fetchForecast(latitude: Double, longitude: Double): WeatherResult {
        if (!latitude.isFinite() || !longitude.isFinite() ||
            latitude !in -90.0..90.0 || longitude !in -180.0..180.0
        ) {
            return WeatherResult.Failure("অবস্থানের তথ্য সঠিক নয়")
        }

        return try {
            WeatherResult.Success(api.getForecast(latitude, longitude))
        } catch (error: IOException) {
            WeatherResult.Failure("ইন্টারনেট সংযোগ পাওয়া যায়নি", error)
        } catch (error: Exception) {
            WeatherResult.Failure("আবহাওয়ার তথ্য আনা যায়নি", error)
        }
    }

    companion object {
        private fun createApi(): WeatherApi {
            val json = Json { ignoreUnknownKeys = true; isLenient = true }
            val client = OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .callTimeout(25, TimeUnit.SECONDS)
                .build()

            return Retrofit.Builder()
                .baseUrl("https://api.open-meteo.com/")
                .client(client)
                .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
                .build()
                .create(WeatherApi::class.java)
        }
    }
}
