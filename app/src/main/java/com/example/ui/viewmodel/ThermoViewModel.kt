package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.local.HistoryRepository
import com.example.data.local.TemperatureReadingEntity
import com.example.data.local.ThermoDatabase
import com.example.data.local.UserPreferencesRepository
import com.example.data.model.AppLanguage
import com.example.data.model.CitySearchResult
import com.example.data.model.IndoorTelemetry
import com.example.data.model.OutdoorWeather
import com.example.data.model.TemperatureUnit
import com.example.data.model.UiText
import com.example.data.model.UserSettings
import com.example.data.remote.WeatherRepository
import com.example.data.sensors.CoordinatesUnavailableException
import com.example.data.sensors.DeviceLocationProvider
import com.example.data.sensors.IndoorSensorManager
import com.example.data.sensors.LocationPermissionException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface OutdoorWeatherUiState {
    data object NeedsLocation : OutdoorWeatherUiState
    data object Loading : OutdoorWeatherUiState
    data class Ready(val weather: OutdoorWeather) : OutdoorWeatherUiState
    data class Error(val message: UiText) : OutdoorWeatherUiState
}

sealed interface CitySearchUiState {
    data object Idle : CitySearchUiState
    data object Loading : CitySearchUiState
    data class Results(val items: List<CitySearchResult>) : CitySearchUiState
    data class Error(val message: UiText) : CitySearchUiState
}

data class ThermoDashboardUiState(
    val settings: UserSettings = UserSettings(),
    val indoor: IndoorTelemetry = IndoorTelemetry(),
    val computedIndoorTempC: Float? = null,
    val outdoorState: OutdoorWeatherUiState = OutdoorWeatherUiState.NeedsLocation,
    val history: List<TemperatureReadingEntity> = emptyList(),
    val hasLocationPermission: Boolean = false
) {
    val thermalDeltaC: Float?
        get() {
            val indoorVal = computedIndoorTempC ?: return null
            val outdoorVal = (outdoorState as? OutdoorWeatherUiState.Ready)?.weather?.tempC ?: return null
            return indoorVal - outdoorVal
        }
}

class ThermoViewModel(application: Application) : AndroidViewModel(application) {

    private val sensorManager = IndoorSensorManager(application)
    private val locationProvider = DeviceLocationProvider(application)
    private val prefsRepo = UserPreferencesRepository(application)
    private val weatherRepo = WeatherRepository()
    private val historyRepo = HistoryRepository(
        ThermoDatabase.getInstance(application).temperatureReadingDao()
    )

    private val _outdoorState = MutableStateFlow<OutdoorWeatherUiState>(OutdoorWeatherUiState.NeedsLocation)
    private val _hasLocationPermission = MutableStateFlow(locationProvider.hasCoarseLocationPermission())

    private val _citySearchState = MutableStateFlow<CitySearchUiState>(CitySearchUiState.Idle)
    val citySearchState: StateFlow<CitySearchUiState> = _citySearchState.asStateFlow()

    private val _events = MutableSharedFlow<UiText>(extraBufferCapacity = 4)
    val events: SharedFlow<UiText> = _events.asSharedFlow()

    private var weatherJob: Job? = null
    private var searchJob: Job? = null

    val uiState: StateFlow<ThermoDashboardUiState> = combine(
        prefsRepo.settingsFlow,
        sensorManager.observeIndoorTelemetry(),
        _outdoorState,
        historyRepo.recentReadings,
        _hasLocationPermission
    ) { settings, indoor, outdoor, history, hasPermission ->
        ThermoDashboardUiState(
            settings = settings,
            indoor = indoor,
            computedIndoorTempC = indoor.computeRoomTempC(settings.calibrationOffsetC),
            outdoorState = outdoor,
            history = history,
            hasLocationPermission = hasPermission
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ThermoDashboardUiState(
            hasLocationPermission = locationProvider.hasCoarseLocationPermission()
        )
    )

    init {
        viewModelScope.launch {
            val initialSettings = prefsRepo.settingsFlow.first()
            if (initialSettings.useGpsLocation && locationProvider.hasCoarseLocationPermission()) {
                fetchOutdoorViaGps()
            } else if (
                initialSettings.savedCityName != null &&
                initialSettings.savedLatitude != null &&
                initialSettings.savedLongitude != null
            ) {
                fetchOutdoorForCoordinates(
                    cityName = initialSettings.savedCityName,
                    latitude = initialSettings.savedLatitude,
                    longitude = initialSettings.savedLongitude
                )
            }
        }
    }

    fun onLocationPermissionResult(granted: Boolean) {
        _hasLocationPermission.value = granted
        if (granted) {
            fetchOutdoorViaGps()
        } else {
            _events.tryEmit(UiText.Res(R.string.err_location_denied))
        }
    }

    fun fetchOutdoorViaGps() {
        weatherJob?.cancel()
        weatherJob = viewModelScope.launch {
            _outdoorState.value = OutdoorWeatherUiState.Loading
            val activeLocale = uiState.value.settings.language.resolveLocale()
            locationProvider.getCurrentLocation(activeLocale)
                .onSuccess { coords ->
                    prefsRepo.saveLocation(
                        cityName = coords.cityName,
                        latitude = coords.latitude,
                        longitude = coords.longitude,
                        useGps = true
                    )
                    loadWeather(coords.cityName, coords.latitude, coords.longitude)
                }
                .onFailure { error ->
                    val msg = when (error) {
                        is LocationPermissionException -> UiText.Res(R.string.err_location_permission_required)
                        is CoordinatesUnavailableException -> UiText.Res(R.string.err_location_unavailable)
                        else -> UiText.Res(R.string.err_location_failed)
                    }
                    _outdoorState.value = OutdoorWeatherUiState.Error(msg)
                }
        }
    }

    fun refreshOutdoorWeather() {
        val currentSettings = uiState.value.settings
        if (currentSettings.useGpsLocation && locationProvider.hasCoarseLocationPermission()) {
            fetchOutdoorViaGps()
        } else if (
            currentSettings.savedCityName != null &&
            currentSettings.savedLatitude != null &&
            currentSettings.savedLongitude != null
        ) {
            fetchOutdoorForCoordinates(
                cityName = currentSettings.savedCityName,
                latitude = currentSettings.savedLatitude,
                longitude = currentSettings.savedLongitude
            )
        } else {
            _outdoorState.value = OutdoorWeatherUiState.NeedsLocation
        }
    }

    private fun fetchOutdoorForCoordinates(cityName: String, latitude: Double, longitude: Double) {
        weatherJob?.cancel()
        weatherJob = viewModelScope.launch {
            _outdoorState.value = OutdoorWeatherUiState.Loading
            loadWeather(cityName, latitude, longitude)
        }
    }

    private suspend fun loadWeather(cityName: String, latitude: Double, longitude: Double) {
        weatherRepo.fetchOutdoorWeather(cityName, latitude, longitude)
            .onSuccess { weather ->
                _outdoorState.value = OutdoorWeatherUiState.Ready(weather)
            }
            .onFailure {
                _outdoorState.value = OutdoorWeatherUiState.Error(
                    UiText.Res(R.string.err_weather_fetch)
                )
            }
    }

    fun searchCities(query: String) {
        searchJob?.cancel()
        val trimmed = query.trim()
        if (trimmed.length < 2) {
            _citySearchState.value = CitySearchUiState.Idle
            return
        }
        searchJob = viewModelScope.launch {
            _citySearchState.value = CitySearchUiState.Loading
            val langCode = uiState.value.settings.language.resolveApiLanguageCode()
            weatherRepo.searchCities(trimmed, languageCode = langCode)
                .onSuccess { items ->
                    _citySearchState.value = CitySearchUiState.Results(items)
                }
                .onFailure {
                    _citySearchState.value = CitySearchUiState.Error(
                        UiText.Res(R.string.err_city_search)
                    )
                }
        }
    }

    fun selectQuickCity(cityQuery: String) {
        weatherJob?.cancel()
        weatherJob = viewModelScope.launch {
            _outdoorState.value = OutdoorWeatherUiState.Loading
            val langCode = uiState.value.settings.language.resolveApiLanguageCode()
            weatherRepo.searchCities(cityQuery, languageCode = langCode)
                .onSuccess { results ->
                    val first = results.firstOrNull()
                    if (first != null) {
                        prefsRepo.saveLocation(
                            cityName = first.name,
                            latitude = first.latitude,
                            longitude = first.longitude,
                            useGps = false
                        )
                        loadWeather(first.name, first.latitude, first.longitude)
                    } else {
                        _outdoorState.value = OutdoorWeatherUiState.Error(
                            UiText.Res(R.string.err_city_not_found, listOf(cityQuery))
                        )
                    }
                }
                .onFailure {
                    _outdoorState.value = OutdoorWeatherUiState.Error(
                        UiText.Res(R.string.err_weather_fetch)
                    )
                }
        }
    }

    fun selectCity(city: CitySearchResult) {
        viewModelScope.launch {
            prefsRepo.saveLocation(
                cityName = city.name,
                latitude = city.latitude,
                longitude = city.longitude,
                useGps = false
            )
            fetchOutdoorForCoordinates(city.name, city.latitude, city.longitude)
            _citySearchState.value = CitySearchUiState.Idle
        }
    }

    fun clearCitySearch() {
        _citySearchState.value = CitySearchUiState.Idle
    }

    fun toggleTemperatureUnit() {
        viewModelScope.launch {
            val next = if (uiState.value.settings.unit == TemperatureUnit.CELSIUS) {
                TemperatureUnit.FAHRENHEIT
            } else {
                TemperatureUnit.CELSIUS
            }
            prefsRepo.setTemperatureUnit(next)
        }
    }

    fun setTemperatureUnit(unit: TemperatureUnit) {
        viewModelScope.launch {
            prefsRepo.setTemperatureUnit(unit)
        }
    }

    fun setAppLanguage(language: AppLanguage) {
        viewModelScope.launch {
            prefsRepo.setAppLanguage(language)
        }
    }

    fun setCalibrationOffset(offsetC: Float) {
        viewModelScope.launch {
            val rounded = kotlin.math.round(offsetC * 10f) / 10f
            prefsRepo.setCalibrationOffset(rounded)
        }
    }

    fun resetCalibration() {
        viewModelScope.launch {
            prefsRepo.setCalibrationOffset(0f)
        }
    }

    fun saveCurrentSnapshot() {
        val state = uiState.value
        val indoorTemp = state.computedIndoorTempC
        val outdoor = (state.outdoorState as? OutdoorWeatherUiState.Ready)?.weather
        if (indoorTemp == null && outdoor == null) {
            _events.tryEmit(UiText.Res(R.string.err_no_readings_to_save))
            return
        }
        viewModelScope.launch {
            historyRepo.saveSnapshot(
                indoorTempC = indoorTemp,
                outdoorTempC = outdoor?.tempC,
                indoorSourceLabel = state.indoor.source.name,
                outdoorCity = outdoor?.cityName,
                outdoorHumidityPercent = outdoor?.humidityPercent ?: state.indoor.relativeHumidityPercent?.toInt(),
                pressureHpa = state.indoor.pressureHpa ?: outdoor?.pressureHpa
            )
            _events.tryEmit(UiText.Res(R.string.msg_snapshot_saved))
        }
    }

    fun deleteHistoryItem(id: Int) {
        viewModelScope.launch {
            historyRepo.deleteById(id)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            historyRepo.clearAll()
            _events.tryEmit(UiText.Res(R.string.msg_history_cleared))
        }
    }
}
