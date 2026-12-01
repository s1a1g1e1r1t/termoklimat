package com.example.data.model

enum class TemperatureUnit(val symbol: String) {
    CELSIUS("°C"),
    FAHRENHEIT("°F");

    fun format(celsius: Float?, decimals: Int = 1): String {
        if (celsius == null) return "—$symbol"
        val converted = convert(celsius)
        return String.format(java.util.Locale.US, "%.${decimals}f%s", converted, symbol)
    }

    fun convert(celsius: Float): Float {
        return when (this) {
            CELSIUS -> celsius
            FAHRENHEIT -> celsius * 9f / 5f + 32f
        }
    }

    fun formatDelta(deltaCelsius: Float): String {
        val value = when (this) {
            CELSIUS -> deltaCelsius
            FAHRENHEIT -> deltaCelsius * 9f / 5f
        }
        val sign = if (value > 0.05f) "+" else ""
        return String.format(java.util.Locale.US, "%s%.1f%s", sign, value, symbol)
    }
}

enum class IndoorSensorSource(val labelUk: String) {
    AMBIENT_SENSOR("Датчик повітря"),
    BATTERY_ESTIMATE("Термодатчик батареї"),
    UNAVAILABLE("Датчик недоступний")
}

data class IndoorTelemetry(
    val rawAmbientTempC: Float? = null,
    val rawBatteryTempC: Float? = null,
    val relativeHumidityPercent: Float? = null,
    val pressureHpa: Float? = null,
    val isCharging: Boolean = false,
    val batteryVoltageMv: Int? = null,
    val hasAmbientSensor: Boolean = false,
    val hasHumiditySensor: Boolean = false,
    val hasPressureSensor: Boolean = false,
    val source: IndoorSensorSource = IndoorSensorSource.UNAVAILABLE
) {
    fun computeRoomTempC(calibrationOffsetC: Float): Float? {
        return when (source) {
            IndoorSensorSource.AMBIENT_SENSOR -> rawAmbientTempC?.plus(calibrationOffsetC)
            IndoorSensorSource.BATTERY_ESTIMATE -> {
                val battery = rawBatteryTempC ?: return null
                // Batteries typically run slightly warmer than ambient air, especially while charging
                val thermalCompensation = if (isCharging) -6.5f else -3.8f
                battery + thermalCompensation + calibrationOffsetC
            }
            IndoorSensorSource.UNAVAILABLE -> null
        }
    }
}

data class HourlyTempPoint(
    val timeLabel: String,
    val tempC: Float,
    val weatherCode: Int
)

data class OutdoorWeather(
    val cityName: String,
    val latitude: Double,
    val longitude: Double,
    val tempC: Float,
    val apparentTempC: Float,
    val humidityPercent: Int,
    val windSpeedKmh: Float,
    val pressureHpa: Float,
    val weatherCode: Int,
    val isDay: Boolean,
    val minTempC: Float?,
    val maxTempC: Float?,
    val hourlyPoints: List<HourlyTempPoint>,
    val updatedAtMillis: Long
)

data class CitySearchResult(
    val id: Long,
    val name: String,
    val adminRegion: String?,
    val country: String?,
    val latitude: Double,
    val longitude: Double
) {
    val displaySubtitle: String
        get() = listOfNotNull(adminRegion?.takeIf { it.isNotBlank() }, country?.takeIf { it.isNotBlank() })
            .joinToString(", ")
}

data class UserSettings(
    val unit: TemperatureUnit = TemperatureUnit.CELSIUS,
    val calibrationOffsetC: Float = 0f,
    val savedCityName: String? = null,
    val savedLatitude: Double? = null,
    val savedLongitude: Double? = null,
    val useGpsLocation: Boolean = false
)
