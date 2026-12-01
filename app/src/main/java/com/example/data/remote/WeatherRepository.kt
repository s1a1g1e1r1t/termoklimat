package com.example.data.remote

import androidx.annotation.StringRes
import com.example.R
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
            ?: error("Missing current weather payload")

        val currentHourPrefix = current.time.take(13)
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

    suspend fun searchCities(
        query: String,
        languageCode: String = "uk"
    ): Result<List<CitySearchResult>> = runCatching {
        val trimmed = query.trim()
        if (trimmed.length < 2) return@runCatching emptyList()
        val response = geocodingApi.searchCities(name = trimmed, language = languageCode)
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
        @StringRes
        fun describeWeatherCodeRes(code: Int): Int = when (code) {
            0 -> R.string.weather_clear
            1 -> R.string.weather_mostly_clear
            2 -> R.string.weather_partly_cloudy
            3 -> R.string.weather_overcast
            45, 48 -> R.string.weather_fog
            51, 53, 55 -> R.string.weather_drizzle
            56, 57 -> R.string.weather_freezing_drizzle
            61, 63, 65 -> R.string.weather_rain
            66, 67 -> R.string.weather_freezing_rain
            71, 73, 75 -> R.string.weather_snow
            77 -> R.string.weather_snow_grains
            80, 81, 82 -> R.string.weather_showers
            85, 86 -> R.string.weather_snow_showers
            95 -> R.string.weather_thunderstorm
            96, 99 -> R.string.weather_thunderstorm_hail
            else -> R.string.weather_cloudy
        }
    }
}
