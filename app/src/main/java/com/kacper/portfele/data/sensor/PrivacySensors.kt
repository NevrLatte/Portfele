package com.kacper.portfele.data.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.kacper.portfele.data.settings.AppSettings
import com.kacper.portfele.data.settings.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlin.math.min

/** Kwoty są ukryte, gdy użytkownik włączył ukrywanie albo gdy włączony czujnik zbliżeniowy jest zasłonięty. */
fun isPrivacyActive(settings: AppSettings, isCovered: Boolean): Boolean =
    settings.hideAmounts || (settings.proximitySensorEnabled && isCovered)

/**
 * Obsługa czujników prywatności: zasłonięcie czujnika zbliżeniowego ukrywa kwoty,
 * a potrząśnięcie telefonem przełącza ukrywanie.
 */
class PrivacySensors(
    context: Context,
    private val settingsRepository: SettingsRepository,
    private val scope: CoroutineScope,
    private val shakeDetector: ShakeDetector = ShakeDetector()
) {

    private val sensorManager: SensorManager? = context.getSystemService(SensorManager::class.java)
    private val proximitySensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_PROXIMITY)
    private val accelerometer: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        context.getSystemService(VibratorManager::class.java)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Vibrator::class.java)
    }

    val hasProximity: Boolean = proximitySensor != null
    val hasAccelerometer: Boolean = accelerometer != null

    private val _isCovered = MutableStateFlow(false)
    val isCovered: StateFlow<Boolean> = _isCovered.asStateFlow()

    private var job: Job? = null
    private var proximityRegistered = false
    private var accelerometerRegistered = false

    private val proximityListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            val sensor = proximitySensor ?: return
            val distance = event.values.firstOrNull() ?: return
            _isCovered.value = distance < min(sensor.maximumRange, NEAR_DISTANCE_CM)
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
    }

    private val accelerometerListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            if (event.values.size < 3) return
            val shaken = shakeDetector.onSample(
                x = event.values[0],
                y = event.values[1],
                z = event.values[2],
                timeMs = event.timestamp / 1_000_000L
            )
            if (shaken) {
                val current = settingsRepository.settings.value
                settingsRepository.setHideAmounts(!current.hideAmounts)
                vibrateShort()
            }
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
    }

    /** Włącza czujniki zgodnie z ustawieniami i reaguje na zmianę ustawień. Wywoływana w MainActivity.onStart. */
    fun start() {
        if (job != null) return
        job = scope.launch(Dispatchers.Main.immediate) {
            settingsRepository.settings
                .map { it.proximitySensorEnabled to it.shakeEnabled }
                .distinctUntilChanged()
                .collect { (proximityOn, shakeOn) ->
                    updateProximity(proximityOn)
                    updateAccelerometer(shakeOn)
                }
        }
    }

    /** Wyłącza oba czujniki. Wywoływana w MainActivity.onStop. */
    fun stop() {
        job?.cancel()
        job = null
        updateProximity(false)
        updateAccelerometer(false)
    }

    private fun vibrateShort() {
        val device = vibrator ?: return
        if (!device.hasVibrator()) return
        device.vibrate(VibrationEffect.createOneShot(VIBRATION_MS, VibrationEffect.DEFAULT_AMPLITUDE))
    }

    private fun updateProximity(enabled: Boolean) {
        if (!enabled) _isCovered.value = false
        val manager = sensorManager ?: return
        val sensor = proximitySensor ?: return
        if (enabled && !proximityRegistered) {
            proximityRegistered = manager.registerListener(
                proximityListener,
                sensor,
                SensorManager.SENSOR_DELAY_NORMAL
            )
        } else if (!enabled && proximityRegistered) {
            manager.unregisterListener(proximityListener)
            proximityRegistered = false
        }
    }

    private fun updateAccelerometer(enabled: Boolean) {
        val manager = sensorManager ?: return
        val sensor = accelerometer ?: return
        if (enabled && !accelerometerRegistered) {
            shakeDetector.reset()
            accelerometerRegistered = manager.registerListener(
                accelerometerListener,
                sensor,
                SensorManager.SENSOR_DELAY_GAME
            )
        } else if (!enabled && accelerometerRegistered) {
            manager.unregisterListener(accelerometerListener)
            accelerometerRegistered = false
            shakeDetector.reset()
        }
    }

    private companion object {
        const val NEAR_DISTANCE_CM = 5f
        const val VIBRATION_MS = 40L
    }
}
