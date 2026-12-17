package com.kacper.portfele.data.settings

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Ustawienia użytkownika zapamiętywane po restarcie aplikacji. */
data class AppSettings(
    val hideAmounts: Boolean = false,
    val proximitySensorEnabled: Boolean = true,
    val shakeEnabled: Boolean = true
)

interface SettingsRepository {

    val settings: StateFlow<AppSettings>

    fun setHideAmounts(value: Boolean)

    fun setProximitySensorEnabled(value: Boolean)

    fun setShakeEnabled(value: Boolean)
}

/** Zapisuje ustawienia w SharedPreferences i udostępnia je jako StateFlow. */
class SharedPreferencesSettingsRepository(
    context: Context,
    fileName: String = FILE_NAME
) : SettingsRepository {

    private val preferences = context.getSharedPreferences(fileName, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(
        AppSettings(
            hideAmounts = preferences.getBoolean(KEY_HIDE_AMOUNTS, false),
            proximitySensorEnabled = preferences.getBoolean(KEY_PROXIMITY_SENSOR, true),
            shakeEnabled = preferences.getBoolean(KEY_SHAKE, true)
        )
    )
    override val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    override fun setHideAmounts(value: Boolean) {
        preferences.edit().putBoolean(KEY_HIDE_AMOUNTS, value).apply()
        _settings.update { it.copy(hideAmounts = value) }
    }

    override fun setProximitySensorEnabled(value: Boolean) {
        preferences.edit().putBoolean(KEY_PROXIMITY_SENSOR, value).apply()
        _settings.update { it.copy(proximitySensorEnabled = value) }
    }

    override fun setShakeEnabled(value: Boolean) {
        preferences.edit().putBoolean(KEY_SHAKE, value).apply()
        _settings.update { it.copy(shakeEnabled = value) }
    }

    private companion object {
        const val FILE_NAME = "portfele_settings"
        const val KEY_HIDE_AMOUNTS = "hide_amounts"
        const val KEY_PROXIMITY_SENSOR = "proximity_sensor_enabled"
        const val KEY_SHAKE = "shake_enabled"
    }
}
