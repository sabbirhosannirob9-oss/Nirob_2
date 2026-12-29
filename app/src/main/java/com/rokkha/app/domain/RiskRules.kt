// Centralized weather risk thresholds for Rokkha V1; these are heuristics, not official alerts.
package com.rokkha.app.domain

import com.rokkha.app.data.weather.WeatherResponse

enum class WeatherRisk(val title: String, val detail: String) {
    STORM("ঝড়ো হাওয়া", "সর্বোচ্চ বাতাসের গতি ৬০ কিমি/ঘণ্টা বা বেশি হতে পারে।"),
    HEAVY_RAIN("ভারী বৃষ্টি / বন্যার ঝুঁকি", "পূর্বাভাসে বৃষ্টির পরিমাণ ৫০ মিমি বা বেশি।"),
    HEAT("তাপপ্রবাহ", "সর্বোচ্চ তাপমাত্রা ৪০° সেলসিয়াস বা বেশি।"),
    COLD("তীব্র শীত", "সর্বনিম্ন তাপমাত্রা ৮° সেলসিয়াস বা কম।")
}

object RiskRules {
    const val WIND_MAX_KMH = 60.0
    const val PRECIPITATION_SUM_MM = 50.0
    const val TEMPERATURE_MAX_C = 40.0
    const val TEMPERATURE_MIN_C = 8.0

    fun evaluate(forecast: WeatherResponse): List<WeatherRisk> {
        val daily = forecast.daily ?: return emptyList()
        val risks = mutableListOf<WeatherRisk>()

        if (daily.windSpeedMaxKmh.filterNotNull().any { it >= WIND_MAX_KMH }) {
            risks += WeatherRisk.STORM
        }
        if (daily.precipitationSumMm.filterNotNull().any { it >= PRECIPITATION_SUM_MM }) {
            risks += WeatherRisk.HEAVY_RAIN
        }
        if (daily.temperatureMaxC.filterNotNull().any { it >= TEMPERATURE_MAX_C }) {
            risks += WeatherRisk.HEAT
        }
        if (daily.temperatureMinC.filterNotNull().any { it <= TEMPERATURE_MIN_C }) {
            risks += WeatherRisk.COLD
        }
        return risks
    }
}
