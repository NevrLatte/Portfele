package com.kacper.portfele.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.kacper.portfele.AppContainer
import com.kacper.portfele.data.auth.AuthRepository
import com.kacper.portfele.data.auth.AuthUser
import com.kacper.portfele.data.sensor.isPrivacyActive
import com.kacper.portfele.data.settings.AppSettings
import com.kacper.portfele.data.settings.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** Stan wspólny dla całej aplikacji: zalogowany użytkownik, ustawienia i tryb prywatności. */
class AppViewModel(
    private val settingsRepository: SettingsRepository,
    private val authRepository: AuthRepository,
    isCovered: StateFlow<Boolean>
) : ViewModel() {

    val currentUser: StateFlow<AuthUser?> = authRepository.currentUser

    val settings: StateFlow<AppSettings> = settingsRepository.settings

    /** Czy ukryć kwoty na wszystkich ekranach (ustawienie użytkownika + czujnik zbliżeniowy). */
    val privacyMode: StateFlow<Boolean> = combine(settings, isCovered) { current, covered ->
        isPrivacyActive(current, covered)
    }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = isPrivacyActive(settings.value, isCovered.value)
        )

    fun togglePrivacy() {
        settingsRepository.setHideAmounts(!settings.value.hideAmounts)
    }

    fun setHideAmounts(value: Boolean) {
        settingsRepository.setHideAmounts(value)
    }

    fun setProximitySensorEnabled(value: Boolean) {
        settingsRepository.setProximitySensorEnabled(value)
    }

    fun setShakeEnabled(value: Boolean) {
        settingsRepository.setShakeEnabled(value)
    }

    fun signOut() {
        authRepository.signOut()
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                AppViewModel(
                    settingsRepository = container.settingsRepository,
                    authRepository = container.authRepository,
                    isCovered = container.privacySensors.isCovered
                )
            }
        }
    }
}
