package com.example.data.sensors

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.BatteryManager
import androidx.core.content.ContextCompat
import com.example.data.model.IndoorSensorSource
import com.example.data.model.IndoorTelemetry
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

class IndoorSensorManager(private val context: Context) {

    fun observeIndoorTelemetry(): Flow<IndoorTelemetry> = callbackFlow {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val ambientSensor = sensorManager.getDefaultSensor(Sensor.TYPE_AMBIENT_TEMPERATURE)
        val humiditySensor = sensorManager.getDefaultSensor(Sensor.TYPE_RELATIVE_HUMIDITY)
        val pressureSensor = sensorManager.getDefaultSensor(Sensor.TYPE_PRESSURE)

        var currentState = IndoorTelemetry(
            hasAmbientSensor = ambientSensor != null,
            hasHumiditySensor = humiditySensor != null,
            hasPressureSensor = pressureSensor != null,
            source = if (ambientSensor != null) IndoorSensorSource.AMBIENT_SENSOR else IndoorSensorSource.UNAVAILABLE
        )

        fun updateBatteryFromIntent(intent: Intent?) {
            if (intent == null) return
            val tempTenths = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE)
            val batteryTempC = if (tempTenths != Int.MIN_VALUE) tempTenths / 10f else null
            val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
            val voltage = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1).takeIf { it > 0 }
            val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || plugged != 0

            val resolvedSource = when {
                currentState.hasAmbientSensor && currentState.rawAmbientTempC != null -> IndoorSensorSource.AMBIENT_SENSOR
                batteryTempC != null -> IndoorSensorSource.BATTERY_ESTIMATE
                else -> IndoorSensorSource.UNAVAILABLE
            }

            currentState = currentState.copy(
                rawBatteryTempC = batteryTempC,
                isCharging = isCharging,
                batteryVoltageMv = voltage,
                source = resolvedSource
            )
            trySend(currentState)
        }

        val batteryReceiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                updateBatteryFromIntent(intent)
            }
        }

        val sensorListener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val value = event.values.firstOrNull() ?: return
                currentState = when (event.sensor.type) {
                    Sensor.TYPE_AMBIENT_TEMPERATURE -> currentState.copy(
                        rawAmbientTempC = value,
                        source = IndoorSensorSource.AMBIENT_SENSOR
                    )
                    Sensor.TYPE_RELATIVE_HUMIDITY -> currentState.copy(
                        relativeHumidityPercent = value
                    )
                    Sensor.TYPE_PRESSURE -> currentState.copy(
                        pressureHpa = value
                    )
                    else -> currentState
                }
                trySend(currentState)
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        ambientSensor?.let {
            sensorManager.registerListener(sensorListener, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
        humiditySensor?.let {
            sensorManager.registerListener(sensorListener, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
        pressureSensor?.let {
            sensorManager.registerListener(sensorListener, it, SensorManager.SENSOR_DELAY_NORMAL)
        }

        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        val stickyIntent = ContextCompat.registerReceiver(
            context,
            batteryReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        updateBatteryFromIntent(stickyIntent)
        trySend(currentState)

        awaitClose {
            sensorManager.unregisterListener(sensorListener)
            runCatching { context.unregisterReceiver(batteryReceiver) }
        }
    }.distinctUntilChanged()
}
