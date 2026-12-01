package com.example.data.remote

import com.example.data.model.CitySearchResult
import com.example.data.model.HourlyTempPoint
import com.example.data.model.OutdoorWeather

class WeatherRepository(
    private val weatherApi: WeatherApiService = OpenMeteoClient.weatherApi,
    private val geocodingApi: GeocodingApiService = OpenMeteoClient.geocodingApi
) {
    suspend fun fetchOutdoorWeather(
        cityName: String,
        latitude: Double,
        longitude: Double
    ): Result<OutdoorWeather> = runCatching {
        val response = weatherApi.getForecast(latitude = latitude, longitude = longitude)
        val current = response.current
            ?: error("Не вдалося отримати поточні погодні дані.")

        val currentHourPrefix = current.time.take(13) // e.g. "2026-11-30T21"
        val hourlyPoints = buildList {
            val hourly = response.hourly
            if (hourly != null) {
                val startIndex = hourly.time.indexOfFirst { it.startsWith(currentHourPrefix) }
                    .let { if (it >= 0) it else 0 }
                val endIndex = minOf(startIndex + 12, hourly.time.size)
                for (i in startIndex until endIndex) {
                    val timeIso = hourly.time.getOrNull(i) ?: continue
                    val temp = hourly.temperature2m.getOrNull(i) ?: continue
                    val code = hourly.weatherCode.getOrNull(i) ?: 0
                    val shortHour = timeIso.substringAfter("T").take(5)
                    add(HourlyTempPoint(timeLabel = shortHour, tempC = temp, weatherCode = code))
                }
            }
        }

        OutdoorWeather(
            cityName = cityName,
            latitude = latitude,
            longitude = longitude,
            tempC = current.temperature2m,
            apparentTempC = current.apparentTemperature,
            humidityPercent = current.relativeHumidity2m,
            windSpeedKmh = current.windSpeed10m,
            pressureHpa = current.surfacePressure,
            weatherCode = current.weatherCode,
            isDay = current.isDay == 1,
            minTempC = response.daily?.temperature2mMin?.firstOrNull(),
            maxTempC = response.daily?.temperature2mMax?.firstOrNull(),
            hourlyPoints = hourlyPoints,
            updatedAtMillis = System.currentTimeMillis()
        )
    }

    suspend fun searchCities(query: String): Result<List<CitySearchResult>> = runCatching {
        val trimmed = query.trim()
        if (trimmed.length < 2) return@runCatching emptyList()
        val response = geocodingApi.searchCities(name = trimmed)
        response.results.orEmpty().map { dto ->
            CitySearchResult(
                id = dto.id,
                name = dto.name,
                adminRegion = dto.admin1,
                country = dto.country,
                latitude = dto.latitude,
                longitude = dto.longitude
            )
        }
    }

    companion object {
        fun describeWeatherCodeUk(code: Int): String = when (code) {
            0 -> "Ясно"
            1 -> "Переважно ясно"
            2 -> "Мінлива хмарність"
            3 -> "Похмуро"
            45, 48 -> "Туман"
            51, 53, 55 -> "Мряка"
            56, 57 -> "Крижана мряка"
            61, 63, 65 -> "Дощ"
            66, 67 -> "Крижаний дощ"
            71, 73, 75 -> "Сніг"
            77 -> "Снігова крупа"
            80, 81, 82 -> "Злива"
            85, 86 -> "Снігопад"
            95 -> "Гроза"
            96, 99 -> "Гроза з градом"
            else -> "Хмарно"
        }
    }
}
