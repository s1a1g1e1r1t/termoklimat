package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "temperature_readings")
data class TemperatureReadingEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestampMillis: Long,
    val indoorTempC: Float?,
    val outdoorTempC: Float?,
    val indoorSourceLabel: String,
    val outdoorCity: String?,
    val outdoorHumidityPercent: Int?,
    val pressureHpa: Float?
)
