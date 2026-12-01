package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.TemperatureUnit
import com.example.ui.theme.LocalThermalColors
import com.example.ui.viewmodel.ThermoDashboardUiState

@Composable
fun SettingsScreen(
    uiState: ThermoDashboardUiState,
    onSelectUnit: (TemperatureUnit) -> Unit,
    onCalibrationChange: (Float) -> Unit,
    onResetCalibration: () -> Unit,
    onRequestGps: () -> Unit,
    onOpenCityPicker: () -> Unit,
    modifier: Modifier = Modifier
) {
    val thermalColors = LocalThermalColors.current
    val unit = uiState.settings.unit
    val scrollState = rememberScrollState()

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column {
                Text(
                    text = "Налаштування",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Калібрування датчиків, одиниці та локація",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Temperature Unit card
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Одиниці вимірювання",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        TemperatureUnit.entries.forEachIndexed { index, item ->
                            SegmentedButton(
                                selected = unit == item,
                                onClick = { onSelectUnit(item) },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = TemperatureUnit.entries.size
                                ),
                                modifier = Modifier.testTag("unit_segment_${item.name}")
                            ) {
                                Text(
                                    if (item == TemperatureUnit.CELSIUS) "Цельсій (°C)" else "Фаренгейт (°F)"
                                )
                            }
                        }
                    }
                }
            }

            // Calibration card
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Калібрування кімнатного датчика",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        TextButton(
                            onClick = onResetCalibration,
                            modifier = Modifier.testTag("reset_calibration_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.RestartAlt,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(" Скинути")
                        }
                    }

                    Text(
                        text = "Поточна поправка: ${unit.formatDelta(uiState.settings.calibrationOffsetC)} • Результат: ${unit.format(uiState.computedIndoorTempC)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = thermalColors.indoorAccent
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(
                            onClick = { onCalibrationChange(uiState.settings.calibrationOffsetC - 0.5f) },
                            modifier = Modifier.testTag("calibration_minus_button")
                        ) {
                            Icon(Icons.Outlined.Remove, contentDescription = "Зменшити на 0.5°C")
                        }

                        Slider(
                            value = uiState.settings.calibrationOffsetC,
                            onValueChange = onCalibrationChange,
                            valueRange = -10f..10f,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("calibration_slider")
                        )

                        IconButton(
                            onClick = { onCalibrationChange(uiState.settings.calibrationOffsetC + 0.5f) },
                            modifier = Modifier.testTag("calibration_plus_button")
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = "Збільшити на 0.5°C")
                        }
                    }

                    Text(
                        text = "Більшість смартфонів не мають окремого термометра повітря, тому температура в кімнаті оцінюється за датчиком батареї. Для максимальної точності залиште телефон у спокої на 10–15 хв без зарядки та звірте зі звичайним кімнатним термометром.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Location preferences
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Локація для погоди на вулиці",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = uiState.settings.savedCityName?.let {
                            val mode = if (uiState.settings.useGpsLocation) "GPS" else "Обрано вручну"
                            "Поточне місто: $it ($mode)"
                        } ?: "Місто ще не обрано",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onRequestGps,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_gps_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.MyLocation,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(" Визначити GPS")
                        }
                        OutlinedButton(
                            onClick = onOpenCityPicker,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_city_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(" Обрати місто")
                        }
                    }
                }
            }

            // Hardware Sensor Diagnostics
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Sensors,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Діагностика датчиків пристрою",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    DiagnosticRow(
                        name = "Термометр повітря (Ambient)",
                        value = if (uiState.indoor.hasAmbientSensor) {
                            unit.format(uiState.indoor.rawAmbientTempC)
                        } else {
                            "Не встановлено виробником"
                        }
                    )
                    HorizontalDivider(thickness = 0.5.dp)
                    DiagnosticRow(
                        name = "Термодатчик батареї",
                        value = buildString {
                            append(unit.format(uiState.indoor.rawBatteryTempC))
                            uiState.indoor.batteryVoltageMv?.let { append(" (${it} мВ)") }
                        }
                    )
                    HorizontalDivider(thickness = 0.5.dp)
                    DiagnosticRow(
                        name = "Датчик вологості",
                        value = if (uiState.indoor.hasHumiditySensor) {
                            uiState.indoor.relativeHumidityPercent?.let { "${it.toInt()}%" } ?: "Очікування..."
                        } else {
                            "Відсутній"
                        }
                    )
                    HorizontalDivider(thickness = 0.5.dp)
                    DiagnosticRow(
                        name = "Барометр",
                        value = if (uiState.indoor.hasPressureSensor) {
                            uiState.indoor.pressureHpa?.let { "${it.toInt()} гПа" } ?: "Очікування..."
                        } else {
                            "Відсутній"
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun DiagnosticRow(name: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
