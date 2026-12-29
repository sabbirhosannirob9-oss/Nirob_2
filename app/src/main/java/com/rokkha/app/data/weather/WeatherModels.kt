// Serializable Open-Meteo response models used by Rokkha weather forecasts.
package com.rokkha.app.data.weather

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WeatherResponse(
    val latitude: Double? = null,
    val longitude: Double? = null,
    val timezone: String? = null,
    val current: CurrentWeather? = null,
    val hourly: HourlyWeather? = null,
    val daily: DailyWeather? = null
)

@Serializable
data class CurrentWeather(
    @SerialName("temperature_2m") val temperatureC: Double? = null,
    @SerialName("relative_humidity_2m") val humidityPercent: Int? = null,
    @SerialName("apparent_temperature") val apparentTemperatureC: Double? = null,
    @SerialName("is_day") val isDay: Int? = null,
    @SerialName("precipitation") val precipitationMm: Double? = null,
    @SerialName("weather_code") val weatherCode: Int? = null,
    @SerialName("wind_speed_10m") val windSpeedKmh: Double? = null,
    @SerialName("surface_pressure") val pressureHpa: Double? = null,
    @SerialName("uv_index") val uvIndex: Double? = null
)

@Serializable
data class HourlyWeather(
    val time: List<String> = emptyList(),
    @SerialName("temperature_2m") val temperatureC: List<Double?> = emptyList(),
    @SerialName("precipitation_probability") val precipitationProbability: List<Int?> = emptyList(),
    @SerialName("precipitation") val precipitationMm: List<Double?> = emptyList(),
    @SerialName("wind_speed_10m") val windSpeedKmh: List<Double?> = emptyList(),
    @SerialName("soil_moisture_0_to_7cm") val soilMoisture0To7: List<Double?> = emptyList(),
    @SerialName("soil_moisture_7_to_28cm") val soilMoisture7To28: List<Double?> = emptyList(),
    @SerialName("soil_moisture_28_to_100cm") val soilMoisture28To100: List<Double?> = emptyList(),
    @SerialName("soil_moisture_100_to_255cm") val soilMoisture100To255: List<Double?> = emptyList()
)

@Serializable
data class DailyWeather(
    val time: List<String> = emptyList(),
    @SerialName("temperature_2m_max") val temperatureMaxC: List<Double?> = emptyList(),
    @SerialName("temperature_2m_min") val temperatureMinC: List<Double?> = emptyList(),
    @SerialName("precipitation_sum") val precipitationSumMm: List<Double?> = emptyList(),
    @SerialName("wind_speed_10m_max") val windSpeedMaxKmh: List<Double?> = emptyList(),
    @SerialName("weather_code") val weatherCode: List<Int?> = emptyList(),
    val sunrise: List<String> = emptyList(),
    val sunset: List<String> = emptyList(),
    @SerialName("uv_index_max") val uvIndexMax: List<Double?> = emptyList()
)
