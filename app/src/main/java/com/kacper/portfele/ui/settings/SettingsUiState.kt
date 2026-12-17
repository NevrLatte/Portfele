package com.kacper.portfele.ui.settings

data class SettingsUiState(
    val hideAmounts: Boolean = false,
    val sensorEnabled: Boolean = true,
    val hasProximitySensor: Boolean = true,
    val shakeEnabled: Boolean = true,
    val hasAccelerometer: Boolean = true,
    val accountEmail: String? = null,
    val ratesUpdatedAt: String = "",
    val isRefreshing: Boolean = false,
    val isOffline: Boolean = false,
    val appVersion: String = "1.0"
)
