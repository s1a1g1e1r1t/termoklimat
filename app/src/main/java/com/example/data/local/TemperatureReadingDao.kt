package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TemperatureReadingDao {
    @Query("SELECT * FROM temperature_readings ORDER BY timestampMillis DESC LIMIT 100")
    fun getRecentReadings(): Flow<List<TemperatureReadingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReading(reading: TemperatureReadingEntity)

    @Query("DELETE FROM temperature_readings WHERE id = :id")
    suspend fun deleteReadingById(id: Int)

    @Query("DELETE FROM temperature_readings")
    suspend fun clearAll()
}
