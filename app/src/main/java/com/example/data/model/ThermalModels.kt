package com.example.data.model

import androidx.annotation.StringRes
import com.example.R
import java.util.Locale

enum class AppLanguage(val tag: String?) {
    SYSTEM(null),
    UKRAINIAN("uk"),
    ENGLISH("en");

    fun resolveLocale(): Locale {
        return when (this) {
            SYSTEM -> Locale.getDefault()
            UKRAINIAN -> Locale("uk", "UA")
            ENGLISH -> Locale.ENGLISH
        }
    }

    fun resolveApiLanguageCode(): String {
        val locale = resolveLocale()
        return if (locale.language.equals("uk", ignoreCase = true)) "uk" else "en"
    }

    companion object {
        fun fromTag(tag: String?): AppLanguage = when (tag) {
            "uk" -> UKRAINIAN
            "en" -> ENGLISH
            else -> SYSTEM
        }
    }
}

sealed interface UiText {
    data class Res(@StringRes val resId: Int, val args: List<Any> = emptyList()) : UiText
    data class Dynamic(val value: String) : UiText
}

enum class TemperatureUnit(val symbol: String) {
    CELSIUS("°C"),
    FAHRENHEIT("°F");

    fun format(celsius: Float?, decimals: Int = 1): String {
        if (celsius == null) return "—$symbol"
        val converted = convert(celsius)
        return String.format(Locale.US, "%.${decimals}f%s", converted, symbol)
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
        return String.format(Locale.US, "%s%.1f%s", sign, value, symbol)
    }
}

enum class IndoorSensorSource(@StringRes val labelResId: Int) {
    AMBIENT_SENSOR(R.string.source_ambient_sensor),
    BATTERY_ESTIMATE(R.string.source_battery_estimate),
    UNAVAILABLE(R.string.source_unavailable);

    companion object {
        fun fromStoredLabel(label: String): IndoorSensorSource = when (label) {
            AMBIENT_SENSOR.name, "Датчик повітря" -> AMBIENT_SENSOR
            BATTERY_ESTIMATE.name, "Термодатчик батареї" -> BATTERY_ESTIMATE
            else -> UNAVAILABLE
        }
    }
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
    val useGpsLocation: Boolean = false,
    val language: AppLanguage = AppLanguage.SYSTEM
)
