// Room entities for locally cached forecasts and emergency contacts; no server storage is used.
package com.rokkha.app.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "weather_cache")
data class WeatherCacheEntity(
    @PrimaryKey val cacheId: Int = 1,
    val latitude: Double,
    val longitude: Double,
    val responseJson: String,
    val cachedAtEpochMillis: Long
)

@Entity(tableName = "emergency_contacts")
data class EmergencyContactEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phoneNumber: String,
    val priority: Int,
    val createdAtEpochMillis: Long = System.currentTimeMillis()
)
