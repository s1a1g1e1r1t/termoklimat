package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Compress
import androidx.compose.material.icons.outlined.DeviceThermostat
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.HourlyTempPoint
import com.example.data.model.IndoorSensorSource
import com.example.data.model.OutdoorWeather
import com.example.data.model.TemperatureUnit
import com.example.data.remote.WeatherRepository
import com.example.ui.components.ThermalArcGauge
import com.example.ui.theme.LocalThermalColors
import com.example.ui.viewmodel.OutdoorWeatherUiState
import com.example.ui.viewmodel.ThermoDashboardUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

@Composable
fun MonitorScreen(
    uiState: ThermoDashboardUiState,
    onToggleUnit: () -> Unit,
    onRequestGps: () -> Unit,
    onOpenCityPicker: () -> Unit,
    onRefreshOutdoor: () -> Unit,
    onSaveSnapshot: () -> Unit,
    onOpenCalibration: () -> Unit,
    modifier: Modifier = Modifier
) {
    val thermalColors = LocalThermalColors.current
    val scrollState = rememberScrollState()

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val isWide = maxWidth >= 680.dp

        Column(
            modifier = Modifier
                .widthIn(max = 960.dp)
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "ТермоКлімат",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Кімнатний та вуличний монітор",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = onToggleUnit,
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("unit_toggle_button")
                    ) {
                        Text(
                            text = uiState.settings.unit.symbol,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }

                    FilledTonalButton(
                        onClick = onSaveSnapshot,
                        modifier = Modifier.testTag("save_snapshot_button"),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.BookmarkAdd,
                            contentDescription = "Зафіксувати замір",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Зафіксувати")
                    }
                }
            }

            // Thermal comparison banner when both readings are available
            val deltaC = uiState.thermalDeltaC
            AnimatedVisibility(visible = deltaC != null) {
                if (deltaC != null) {
                    ThermalDeltaBanner(
                        deltaC = deltaC,
                        indoorTempC = uiState.computedIndoorTempC,
                        unit = uiState.settings.unit
                    )
                }
            }

            // Dual-zone cards (stacked on phone, side-by-side on tablet/foldable)
            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    IndoorThermalCard(
                        uiState = uiState,
                        onOpenCalibration = onOpenCalibration,
                        modifier = Modifier.weight(1f)
                    )
                    OutdoorThermalCard(
                        uiState = uiState,
                        onRequestGps = onRequestGps,
                        onOpenCityPicker = onOpenCityPicker,
                        onRefreshOutdoor = onRefreshOutdoor,
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                IndoorThermalCard(
                    uiState = uiState,
                    onOpenCalibration = onOpenCalibration,
                    modifier = Modifier.fillMaxWidth()
                )
                OutdoorThermalCard(
                    uiState = uiState,
                    onRequestGps = onRequestGps,
                    onOpenCityPicker = onOpenCityPicker,
                    onRefreshOutdoor = onRefreshOutdoor,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Hourly outdoor forecast strip when ready
            val readyOutdoor = (uiState.outdoorState as? OutdoorWeatherUiState.Ready)?.weather
            if (readyOutdoor != null && readyOutdoor.hourlyPoints.isNotEmpty()) {
                HourlyForecastSection(
                    points = readyOutdoor.hourlyPoints,
                    unit = uiState.settings.unit,
                    accentColor = thermalColors.outdoorAccent
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun ThermalDeltaBanner(
    deltaC: Float,
    indoorTempC: Float?,
    unit: TemperatureUnit
) {
    val thermalColors = LocalThermalColors.current
    val comfortLabel = rememberComfortLabel(indoorTempC)
    val directionText = when {
        abs(deltaC) < 0.5f -> "Температура однакова в кімнаті та на вулиці"
        deltaC > 0f -> "У кімнаті тепліше на ${unit.formatDelta(deltaC).removePrefix("+")}"
        else -> "На вулиці тепліше на ${unit.formatDelta(abs(deltaC)).removePrefix("+")}"
    }

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, thermalColors.cardBorder.copy(alpha = 0.5f)),
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Різниця Δt: ${unit.formatDelta(deltaC)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = directionText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (comfortLabel != null) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = comfortLabel.second.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = comfortLabel.first,
                        style = MaterialTheme.typography.labelLarge,
                        color = comfortLabel.second,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun IndoorThermalCard(
    uiState: ThermoDashboardUiState,
    onOpenCalibration: () -> Unit,
    modifier: Modifier = Modifier
) {
    val thermalColors = LocalThermalColors.current
    val indoor = uiState.indoor
    val unit = uiState.settings.unit
    val roomTempC = uiState.computedIndoorTempC

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, thermalColors.indoorAccent.copy(alpha = 0.35f)),
        tonalElevation = 2.dp,
        modifier = modifier.testTag("indoor_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                thermalColors.indoorAccent.copy(alpha = 0.16f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.85f, size.height * 0.12f),
                            radius = size.maxDimension * 0.7f
                        ),
                        center = Offset(size.width * 0.85f, size.height * 0.12f),
                        radius = size.maxDimension * 0.7f
                    )
                }
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(thermalColors.indoorContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Home,
                            contentDescription = null,
                            tint = thermalColors.indoorAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "У кімнаті",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = indoor.source.labelUk,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(
                    onClick = onOpenCalibration,
                    modifier = Modifier.testTag("indoor_calibrate_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Tune,
                        contentDescription = "Калібрування",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            ThermalArcGauge(
                temperatureCelsius = roomTempC,
                unit = unit,
                minRangeC = 10f,
                maxRangeC = 38f,
                accentColor = thermalColors.indoorAccent,
                subtitle = if (indoor.source == IndoorSensorSource.AMBIENT_SENSOR) "Точний датчик" else "Кімнатна оцінка",
                gaugeSize = 166.dp
            )

            if (indoor.isCharging && indoor.source == IndoorSensorSource.BATTERY_ESTIMATE) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = thermalColors.alertAccent.copy(alpha = 0.12f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Bolt,
                            contentDescription = null,
                            tint = thermalColors.alertAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Заряджається • можливий нагрів корпусу",
                            style = MaterialTheme.typography.labelSmall,
                            color = thermalColors.alertAccent
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TelemetryChip(
                    icon = Icons.Outlined.DeviceThermostat,
                    label = "Батарея",
                    value = unit.format(indoor.rawBatteryTempC),
                    modifier = Modifier.weight(1f)
                )
                TelemetryChip(
                    icon = Icons.Outlined.Tune,
                    label = "Поправка",
                    value = unit.formatDelta(uiState.settings.calibrationOffsetC),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onOpenCalibration() }
                )
            }

            if (indoor.relativeHumidityPercent != null || indoor.pressureHpa != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (indoor.relativeHumidityPercent != null) {
                        TelemetryChip(
                            icon = Icons.Outlined.WaterDrop,
                            label = "Вологість",
                            value = "${indoor.relativeHumidityPercent.toInt()}%",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (indoor.pressureHpa != null) {
                        TelemetryChip(
                            icon = Icons.Outlined.Compress,
                            label = "Тиск",
                            value = "${indoor.pressureHpa.toInt()} гПа",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OutdoorThermalCard(
    uiState: ThermoDashboardUiState,
    onRequestGps: () -> Unit,
    onOpenCityPicker: () -> Unit,
    onRefreshOutdoor: () -> Unit,
    modifier: Modifier = Modifier
) {
    val thermalColors = LocalThermalColors.current
    val unit = uiState.settings.unit

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, thermalColors.outdoorAccent.copy(alpha = 0.35f)),
        tonalElevation = 2.dp,
        modifier = modifier.testTag("outdoor_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                thermalColors.outdoorAccent.copy(alpha = 0.16f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.15f, size.height * 0.12f),
                            radius = size.maxDimension * 0.7f
                        ),
                        center = Offset(size.width * 0.15f, size.height * 0.12f),
                        radius = size.maxDimension * 0.7f
                    )
                }
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(thermalColors.outdoorContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WbSunny,
                            contentDescription = null,
                            tint = thermalColors.outdoorAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "На вулиці",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        val cityLabel = when (val state = uiState.outdoorState) {
                            is OutdoorWeatherUiState.Ready -> state.weather.cityName
                            else -> uiState.settings.savedCityName ?: "Локація не обрана"
                        }
                        Text(
                            text = cityLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = thermalColors.outdoorAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.clickable { onOpenCityPicker() }
                        )
                    }
                }

                Row {
                    IconButton(
                        onClick = onOpenCityPicker,
                        modifier = Modifier.testTag("pick_city_icon_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = "Обрати місто",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onRefreshOutdoor,
                        modifier = Modifier.testTag("refresh_outdoor_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = "Оновити погоду",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            when (val outdoorState = uiState.outdoorState) {
                is OutdoorWeatherUiState.NeedsLocation -> {
                    OutdoorSetupPrompt(
                        onRequestGps = onRequestGps,
                        onOpenCityPicker = onOpenCityPicker
                    )
                }

                is OutdoorWeatherUiState.Loading -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(
                            color = thermalColors.outdoorAccent,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "Отримання вуличної температури...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                is OutdoorWeatherUiState.Error -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = outdoorState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onRefreshOutdoor,
                                modifier = Modifier.testTag("retry_outdoor_button")
                            ) {
                                Text("Повторити")
                            }
                            OutlinedButton(onClick = onOpenCityPicker) {
                                Text("Обрати місто")
                            }
                        }
                    }
                }

                is OutdoorWeatherUiState.Ready -> {
                    OutdoorReadyContent(
                        weather = outdoorState.weather,
                        unit = unit,
                        accentColor = thermalColors.outdoorAccent
                    )
                }
            }
        }
    }
}

@Composable
private fun OutdoorSetupPrompt(
    onRequestGps: () -> Unit,
    onOpenCityPicker: () -> Unit
) {
    val thermalColors = LocalThermalColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Оберіть місто або дозвольте геолокацію, щоб бачити точну температуру на вулиці в реальному часі.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onRequestGps,
                colors = ButtonDefaults.buttonColors(containerColor = thermalColors.outdoorAccent),
                modifier = Modifier
                    .weight(1f)
                    .testTag("gps_setup_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.MyLocation,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Геолокація")
            }
            OutlinedButton(
                onClick = onOpenCityPicker,
                modifier = Modifier
                    .weight(1f)
                    .testTag("city_setup_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.LocationOn,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Місто")
            }
        }
    }
}

@Composable
private fun OutdoorReadyContent(
    weather: OutdoorWeather,
    unit: TemperatureUnit,
    accentColor: Color
) {
    ThermalArcGauge(
        temperatureCelsius = weather.tempC,
        unit = unit,
        minRangeC = -25f,
        maxRangeC = 42f,
        accentColor = accentColor,
        subtitle = WeatherRepository.describeWeatherCodeUk(weather.weatherCode),
        gaugeSize = 166.dp
    )

    Spacer(modifier = Modifier.height(4.dp))

    val minMaxText = if (weather.minTempC != null && weather.maxTempC != null) {
        " • Мін ${unit.format(weather.minTempC, 0)} / Макс ${unit.format(weather.maxTempC, 0)}"
    } else {
        ""
    }
    Text(
        text = "Відчувається як ${unit.format(weather.apparentTempC)}$minMaxText",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    Spacer(modifier = Modifier.height(14.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TelemetryChip(
            icon = Icons.Outlined.WaterDrop,
            label = "Вологість",
            value = "${weather.humidityPercent}%",
            modifier = Modifier.weight(1f)
        )
        TelemetryChip(
            icon = Icons.Outlined.Air,
            label = "Вітер",
            value = "${weather.windSpeedKmh.toInt()} км/г",
            modifier = Modifier.weight(1f)
        )
        TelemetryChip(
            icon = Icons.Outlined.Compress,
            label = "Тиск",
            value = "${weather.pressureHpa.toInt()} гПа",
            modifier = Modifier.weight(1f)
        )
    }

    Spacer(modifier = Modifier.height(8.dp))
    val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(weather.updatedAtMillis))
    Text(
        text = "Оновлено о $timeStr",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun HourlyForecastSection(
    points: List<HourlyTempPoint>,
    unit: TemperatureUnit,
    accentColor: Color
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Погодинна температура на вулиці",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(12.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(points) { point ->
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = point.timeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Icon(
                                imageVector = weatherCodeIcon(point.weatherCode),
                                contentDescription = WeatherRepository.describeWeatherCodeUk(point.weatherCode),
                                tint = accentColor,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = unit.format(point.tempC, decimals = 0),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TelemetryChip(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun rememberComfortLabel(indoorTempC: Float?): Pair<String, Color>? {
    if (indoorTempC == null) return null
    val thermalColors = LocalThermalColors.current
    return when {
        indoorTempC < 17f -> "Прохолодно" to thermalColors.outdoorAccent
        indoorTempC < 20f -> "Свіжо" to thermalColors.comfortAccent
        indoorTempC <= 23.5f -> "Комфортно" to thermalColors.comfortAccent
        indoorTempC <= 26.5f -> "Тепло" to thermalColors.indoorAccent
        else -> "Спекотно" to thermalColors.alertAccent
    }
}

private fun weatherCodeIcon(code: Int): ImageVector = when (code) {
    0, 1 -> Icons.Rounded.WbSunny
    2, 3, 45, 48 -> Icons.Rounded.Cloud
    71, 73, 75, 77, 85, 86 -> Icons.Rounded.AcUnit
    95, 96, 99 -> Icons.Rounded.Thunderstorm
    else -> Icons.Rounded.NightsStay
}
