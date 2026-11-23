package com.kacper.portfele.ui.settings

import android.hardware.Sensor
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kacper.portfele.ui.common.rememberAppContainer

@Composable
fun SettingsDestination(
    privacyMode: Boolean,
    onPrivacyModeChange: (Boolean) -> Unit,
    sensorEnabled: Boolean,
    onSensorEnabledChange: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    val container = rememberAppContainer()
    val viewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.factory(container))
    val state by viewModel.uiState.collectAsState()
    val message by viewModel.message.collectAsState()
    val context = LocalContext.current
    val hasSensor = remember {
        val sensorManager = context.getSystemService(SensorManager::class.java)
        sensorManager?.getDefaultSensor(Sensor.TYPE_PROXIMITY) != null
    }

    SettingsScreen(
        state = state.copy(
            hideAmounts = privacyMode,
            sensorEnabled = sensorEnabled && hasSensor,
            hasProximitySensor = hasSensor
        ),
        message = message,
        onMessageShown = viewModel::onMessageShown,
        onBack = onBack,
        onHideAmountsChange = onPrivacyModeChange,
        onSensorChange = onSensorEnabledChange,
        onRefreshRates = viewModel::refresh
    )
}
