// Periodically refreshes forecast, caches it locally, and posts only new risk alerts.
package com.rokkha.app.service

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.rokkha.app.data.db.AppDatabase
import com.rokkha.app.data.db.WeatherCacheEntity
import com.rokkha.app.data.weather.WeatherRepository
import com.rokkha.app.data.weather.WeatherResult
import com.rokkha.app.domain.RiskRules
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.concurrent.TimeUnit

class WeatherWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val latitude = inputData.getDouble(KEY_LATITUDE, Double.NaN)
        val longitude = inputData.getDouble(KEY_LONGITUDE, Double.NaN)
        if (!latitude.isFinite() || !longitude.isFinite() ||
            latitude !in -90.0..90.0 || longitude !in -180.0..180.0
        ) return Result.failure()

        return try {
            when (val result = WeatherRepository().fetchForecast(latitude, longitude)) {
                is WeatherResult.Success -> {
                    val json = Json { encodeDefaults = true }.encodeToString(result.forecast)
                    AppDatabase.getInstance(applicationContext).weatherCacheDao().save(
                        WeatherCacheEntity(
                            latitude = latitude,
                            longitude = longitude,
                            responseJson = json,
                            cachedAtEpochMillis = System.currentTimeMillis()
                        )
                    )
                    WeatherRiskNotifier.notifyIfNeeded(
                        applicationContext,
                        RiskRules.evaluate(result.forecast)
                    )
                    Result.success()
                }
                is WeatherResult.Failure -> Result.retry()
            }
        } catch (_: Exception) {
            Result.retry()
        }
    }

    companion object {
        const val KEY_LATITUDE = "weather_latitude"
        const val KEY_LONGITUDE = "weather_longitude"
        private const val UNIQUE_WORK_NAME = "rokkha_periodic_weather_refresh"

        /** Schedule after location permission is granted and a usable location is available. */
        fun schedule(context: Context, latitude: Double, longitude: Double) {
            if (!latitude.isFinite() || !longitude.isFinite() ||
                latitude !in -90.0..90.0 || longitude !in -180.0..180.0
            ) return

            val request = PeriodicWorkRequestBuilder<WeatherWorker>(3, TimeUnit.HOURS)
                .setInputData(workDataOf(
                    KEY_LATITUDE to latitude,
                    KEY_LONGITUDE to longitude
                ))
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                )
                .setBackoffCriteria(
                    androidx.work.BackoffPolicy.EXPONENTIAL,
                    30,
                    TimeUnit.SECONDS
                )
                .build()

            WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
                UNIQUE_WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                request
            )
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context.applicationContext)
                .cancelUniqueWork(UNIQUE_WORK_NAME)
        }
    }
}
