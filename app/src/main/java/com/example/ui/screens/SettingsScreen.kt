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
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.TemperatureUnit
import com.example.ui.theme.LocalThermalColors
import com.example.ui.theme.appString
import com.example.ui.viewmodel.ThermoDashboardUiState

@Composable
fun SettingsScreen(
    uiState: ThermoDashboardUiState,
    onSelectLanguage: (AppLanguage) -> Unit,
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
                    text = appString(R.string.settings_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = appString(R.string.settings_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Language selection card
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
                        text = appString(R.string.language_section_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        AppLanguage.entries.forEachIndexed { index, lang ->
                            val labelRes = when (lang) {
                                AppLanguage.SYSTEM -> R.string.lang_system
                                AppLanguage.UKRAINIAN -> R.string.lang_ukrainian
                                AppLanguage.ENGLISH -> R.string.lang_english
                            }
                            SegmentedButton(
                                selected = uiState.settings.language == lang,
                                onClick = { onSelectLanguage(lang) },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = AppLanguage.entries.size
                                ),
                                modifier = Modifier.testTag("lang_segment_${lang.name}")
                            ) {
                                Text(
                                    text = appString(labelRes),
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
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
                        text = appString(R.string.units_section_title),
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
                                    appString(
                                        if (item == TemperatureUnit.CELSIUS) {
                                            R.string.unit_celsius
                                        } else {
                                            R.string.unit_fahrenheit
                                        }
                                    )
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
                            text = appString(R.string.calibration_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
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
                            Text(" ${appString(R.string.reset_action)}")
                        }
                    }

                    Text(
                        text = appString(
                            R.string.calibration_summary_format,
                            unit.formatDelta(uiState.settings.calibrationOffsetC),
                            unit.format(uiState.computedIndoorTempC)
                        ),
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
                            Icon(Icons.Outlined.Remove, contentDescription = appString(R.string.decrease_offset_cd))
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
                            Icon(Icons.Outlined.Add, contentDescription = appString(R.string.increase_offset_cd))
                        }
                    }

                    Text(
                        text = appString(R.string.calibration_explanation),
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
                        text = appString(R.string.location_section_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    val citySummary = uiState.settings.savedCityName?.let { city ->
                        val mode = appString(
                            if (uiState.settings.useGpsLocation) {
                                R.string.location_mode_gps
                            } else {
                                R.string.location_mode_manual
                            }
                        )
                        appString(R.string.current_city_format, city, mode)
                    } ?: appString(R.string.no_city_selected)

                    Text(
                        text = citySummary,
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
                            Text(" ${appString(R.string.detect_gps_button)}")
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
                            Text(" ${appString(R.string.choose_city)}")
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
                            text = appString(R.string.diagnostics_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    DiagnosticRow(
                        name = appString(R.string.diag_ambient_label),
                        value = if (uiState.indoor.hasAmbientSensor) {
                            unit.format(uiState.indoor.rawAmbientTempC)
                        } else {
                            appString(R.string.diag_not_installed)
                        }
                    )
                    HorizontalDivider(thickness = 0.5.dp)
                    DiagnosticRow(
                        name = appString(R.string.diag_battery_label),
                        value = buildString {
                            append(unit.format(uiState.indoor.rawBatteryTempC))
                            uiState.indoor.batteryVoltageMv?.let { append(" ($it mV)") }
                        }
                    )
                    HorizontalDivider(thickness = 0.5.dp)
                    DiagnosticRow(
                        name = appString(R.string.diag_humidity_label),
                        value = if (uiState.indoor.hasHumiditySensor) {
                            uiState.indoor.relativeHumidityPercent?.let { "${it.toInt()}%" }
                                ?: appString(R.string.diag_waiting)
                        } else {
                            appString(R.string.diag_absent)
                        }
                    )
                    HorizontalDivider(thickness = 0.5.dp)
                    DiagnosticRow(
                        name = appString(R.string.diag_pressure_label),
                        value = if (uiState.indoor.hasPressureSensor) {
                            uiState.indoor.pressureHpa?.let {
                                appString(R.string.pressure_value_format, it.toInt())
                            } ?: appString(R.string.diag_waiting)
                        } else {
                            appString(R.string.diag_absent)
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
