package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import com.example.data.model.TemperatureUnit
import com.example.data.model.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "thermo_settings")

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val IS_FAHRENHEIT = booleanPreferencesKey("is_fahrenheit")
        val CALIBRATION_OFFSET_C = floatPreferencesKey("calibration_offset_c")
        val SAVED_CITY_NAME = stringPreferencesKey("saved_city_name")
        val SAVED_LATITUDE = doublePreferencesKey("saved_latitude")
        val SAVED_LONGITUDE = doublePreferencesKey("saved_longitude")
        val USE_GPS_LOCATION = booleanPreferencesKey("use_gps_location")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        val isFahrenheit = prefs[Keys.IS_FAHRENHEIT] ?: false
        UserSettings(
            unit = if (isFahrenheit) TemperatureUnit.FAHRENHEIT else TemperatureUnit.CELSIUS,
            calibrationOffsetC = prefs[Keys.CALIBRATION_OFFSET_C] ?: 0f,
            savedCityName = prefs[Keys.SAVED_CITY_NAME],
            savedLatitude = prefs[Keys.SAVED_LATITUDE],
            savedLongitude = prefs[Keys.SAVED_LONGITUDE],
            useGpsLocation = prefs[Keys.USE_GPS_LOCATION] ?: false,
            language = AppLanguage.fromTag(prefs[Keys.APP_LANGUAGE])
        )
    }

    suspend fun setTemperatureUnit(unit: TemperatureUnit) {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_FAHRENHEIT] = (unit == TemperatureUnit.FAHRENHEIT)
        }
    }

    suspend fun setCalibrationOffset(offsetC: Float) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CALIBRATION_OFFSET_C] = offsetC.coerceIn(-10f, 10f)
        }
    }

    suspend fun saveLocation(cityName: String, latitude: Double, longitude: Double, useGps: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SAVED_CITY_NAME] = cityName
            prefs[Keys.SAVED_LATITUDE] = latitude
            prefs[Keys.SAVED_LONGITUDE] = longitude
            prefs[Keys.USE_GPS_LOCATION] = useGps
        }
    }

    suspend fun setAppLanguage(language: AppLanguage) {
        context.dataStore.edit { prefs ->
            if (language == AppLanguage.SYSTEM) {
                prefs.remove(Keys.APP_LANGUAGE)
            } else {
                prefs[Keys.APP_LANGUAGE] = language.tag ?: ""
            }
        }
    }
}
