package com.kacper.portfele.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kacper.portfele.ui.common.AppIcons
import com.kacper.portfele.ui.theme.PortfeleTheme

data class SettingsUiState(
    val hideAmounts: Boolean = false,
    val sensorEnabled: Boolean = true,
    val hasProximitySensor: Boolean = true,
    val shakeEnabled: Boolean = true,
    val hasAccelerometer: Boolean = true,
    val accountEmail: String? = null,
    val ratesUpdatedAt: String = "28.10.2026, 12:15",
    val isRefreshing: Boolean = false,
    val isOffline: Boolean = false,
    val appVersion: String = "1.0"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: SettingsUiState,
    message: String?,
    onMessageShown: () -> Unit,
    onBack: () -> Unit,
    onHideAmountsChange: (Boolean) -> Unit,
    onSensorChange: (Boolean) -> Unit,
    onRefreshRates: () -> Unit,
    onShakeChange: (Boolean) -> Unit = {},
    onSignOut: () -> Unit = {}
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var showSignOutDialog by remember { mutableStateOf(false) }

    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            title = { Text("Wylogować się?") },
            text = { Text("Twoje portfele zostaną na tym telefonie. Aby je zobaczyć, zaloguj się ponownie.") },
            confirmButton = {
                TextButton(onClick = {
                    showSignOutDialog = false
                    onSignOut()
                }) {
                    Text("Wyloguj")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog = false }) {
                    Text("Anuluj")
                }
            }
        )
    }

    LaunchedEffect(message) {
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            onMessageShown()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ustawienia") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = AppIcons.ArrowBack, contentDescription = "Wstecz")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            SectionHeader("Konto")
            ListItem(
                headlineContent = { Text("Zalogowano jako") },
                supportingContent = { Text(state.accountEmail ?: "—") },
                trailingContent = {
                    OutlinedButton(onClick = { showSignOutDialog = true }) {
                        Text("Wyloguj")
                    }
                }
            )

            SectionDivider()
            SectionHeader("Prywatność")
            SwitchRow(
                title = "Ukrywaj kwoty",
                subtitle = "Kwoty wyświetlane jako ••••• zł",
                checked = state.hideAmounts,
                enabled = true,
                onCheckedChange = onHideAmountsChange
            )
            SwitchRow(
                title = "Ukrywaj po zasłonięciu czujnika",
                subtitle = if (state.hasProximitySensor) {
                    "Zasłoń górę telefonu dłonią — kwoty znikną na czas zasłonięcia"
                } else {
                    "Brak czujnika zbliżeniowego w tym urządzeniu"
                },
                checked = state.sensorEnabled,
                enabled = state.hasProximitySensor,
                onCheckedChange = onSensorChange
            )
            SwitchRow(
                title = "Potrząśnij, aby ukryć kwoty",
                subtitle = if (state.hasAccelerometer) {
                    "Potrząśnięcie telefonem włącza lub wyłącza ukrywanie kwot"
                } else {
                    "Brak akcelerometru w tym urządzeniu"
                },
                checked = state.shakeEnabled,
                enabled = state.hasAccelerometer,
                onCheckedChange = onShakeChange
            )

            SectionDivider()
            SectionHeader("Kursy walut")
            ListItem(
                headlineContent = { Text("Ostatnia aktualizacja") },
                supportingContent = {
                    Text(
                        if (state.isOffline) {
                            "${state.ratesUpdatedAt} · brak internetu"
                        } else {
                            "${state.ratesUpdatedAt} · tabela A NBP"
                        }
                    )
                },
                trailingContent = {
                    FilledTonalButton(
                        onClick = onRefreshRates,
                        enabled = !state.isRefreshing && !state.isOffline
                    ) {
                        if (state.isRefreshing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = AppIcons.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(text = "Odśwież", modifier = Modifier.padding(start = 6.dp))
                    }
                }
            )

            SectionDivider()
            SectionHeader("O aplikacji")
            ListItem(
                headlineContent = { Text("Wersja") },
                supportingContent = { Text(state.appVersion) }
            )
            ListItem(
                headlineContent = { Text("Źródło kursów") },
                supportingContent = { Text("Narodowy Bank Polski (api.nbp.pl)") }
            )
        }
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp)
    )
}

@Composable
private fun SectionDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        color = MaterialTheme.colorScheme.outlineVariant
    )
}

@Composable
private fun SwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val disabledAlpha = if (enabled) 1f else 0.5f
    ListItem(
        headlineContent = {
            Text(
                text = title,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = disabledAlpha)
            )
        },
        supportingContent = { Text(subtitle) },
        trailingContent = {
            Switch(checked = checked, onCheckedChange = null, enabled = enabled)
        },
        modifier = Modifier.toggleable(
            value = checked,
            enabled = enabled,
            role = Role.Switch,
            onValueChange = onCheckedChange
        )
    )
}

@Preview(name = "Jasny", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun SettingsLightPreview() {
    PortfeleTheme(darkTheme = false) {
        SettingsScreen(SettingsUiState(accountEmail = "kacper@example.com"), null, {}, {}, {}, {}, {})
    }
}

@Preview(name = "Ciemny", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun SettingsDarkPreview() {
    PortfeleTheme(darkTheme = true) {
        SettingsScreen(SettingsUiState(hideAmounts = true), null, {}, {}, {}, {}, {})
    }
}

@Preview(name = "Brak czujnika + odświeżanie", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun SettingsNoSensorPreview() {
    PortfeleTheme(darkTheme = false) {
        SettingsScreen(
            SettingsUiState(
                hasProximitySensor = false,
                sensorEnabled = false,
                hasAccelerometer = false,
                shakeEnabled = false,
                isRefreshing = true
            ),
            null, {}, {}, {}, {}, {}
        )
    }
}