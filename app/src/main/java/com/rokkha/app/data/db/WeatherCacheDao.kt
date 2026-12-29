// DAO for reading and replacing the single latest local weather snapshot.
package com.rokkha.app.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WeatherCacheDao {
    @Query("SELECT * FROM weather_cache WHERE cacheId = 1 LIMIT 1")
    fun observeLatest(): Flow<WeatherCacheEntity?>

    @Query("SELECT * FROM weather_cache WHERE cacheId = 1 LIMIT 1")
    suspend fun getLatest(): WeatherCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(snapshot: WeatherCacheEntity)

    @Query("DELETE FROM weather_cache")
    suspend fun clear()
}
