package com.kacper.portfele.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kacper.portfele.ui.common.rememberAppContainer

@Composable
fun SettingsDestination(
    hideAmounts: Boolean,
    onHideAmountsChange: (Boolean) -> Unit,
    sensorEnabled: Boolean,
    onSensorEnabledChange: (Boolean) -> Unit,
    shakeEnabled: Boolean,
    onShakeEnabledChange: (Boolean) -> Unit,
    accountEmail: String?,
    onSignOut: () -> Unit,
    onBack: () -> Unit
) {
    val container = rememberAppContainer()
    val viewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.factory(container))
    val state by viewModel.uiState.collectAsState()
    val message by viewModel.message.collectAsState()
    val hasProximity = container.privacySensors.hasProximity
    val hasAccelerometer = container.privacySensors.hasAccelerometer

    SettingsScreen(
        state = state.copy(
            hideAmounts = hideAmounts,
            sensorEnabled = sensorEnabled && hasProximity,
            hasProximitySensor = hasProximity,
            shakeEnabled = shakeEnabled && hasAccelerometer,
            hasAccelerometer = hasAccelerometer,
            accountEmail = accountEmail
        ),
        message = message,
        onMessageShown = viewModel::onMessageShown,
        onBack = onBack,
        onHideAmountsChange = onHideAmountsChange,
        onSensorChange = onSensorEnabledChange,
        onRefreshRates = viewModel::refresh,
        onShakeChange = onShakeEnabledChange,
        onSignOut = onSignOut
    )
}
