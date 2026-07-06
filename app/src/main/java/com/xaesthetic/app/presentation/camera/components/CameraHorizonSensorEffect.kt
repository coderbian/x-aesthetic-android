package com.xaesthetic.app.presentation.camera.components

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import kotlin.math.atan2

@Composable
fun CameraHorizonSensorEffect(
    enabled: Boolean,
    onAngleChanged: (Float) -> Unit,
) {
    val context = LocalContext.current

    DisposableEffect(enabled, context) {
        if (!enabled) {
            onDispose { }
        } else {
            val sensorManager = context.getSystemService(SensorManager::class.java)
            val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    val x = event.values.getOrNull(0) ?: return
                    val y = event.values.getOrNull(1) ?: return
                    val angle = Math.toDegrees(atan2(x.toDouble(), y.toDouble())).toFloat()
                    onAngleChanged(angle)
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }

            if (accelerometer != null) {
                sensorManager.registerListener(
                    listener,
                    accelerometer,
                    SensorManager.SENSOR_DELAY_UI,
                )
            }

            onDispose {
                sensorManager.unregisterListener(listener)
            }
        }
    }
}
