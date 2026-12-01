package com.example.data.local

import kotlinx.coroutines.flow.Flow

class HistoryRepository(private val dao: TemperatureReadingDao) {
    val recentReadings: Flow<List<TemperatureReadingEntity>> = dao.getRecentReadings()

    suspend fun saveSnapshot(
        indoorTempC: Float?,
        outdoorTempC: Float?,
        indoorSourceLabel: String,
        outdoorCity: String?,
        outdoorHumidityPercent: Int?,
        pressureHpa: Float?
    ) {
        dao.insertReading(
            TemperatureReadingEntity(
                timestampMillis = System.currentTimeMillis(),
                indoorTempC = indoorTempC,
                outdoorTempC = outdoorTempC,
                indoorSourceLabel = indoorSourceLabel,
                outdoorCity = outdoorCity,
                outdoorHumidityPercent = outdoorHumidityPercent,
                pressureHpa = pressureHpa
            )
        )
    }

    suspend fun deleteById(id: Int) = dao.deleteReadingById(id)

    suspend fun clearAll() = dao.clearAll()
}
