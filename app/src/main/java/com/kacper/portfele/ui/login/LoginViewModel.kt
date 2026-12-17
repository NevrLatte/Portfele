package com.kacper.portfele.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.kacper.portfele.AppContainer
import com.kacper.portfele.data.auth.AuthRepository
import com.kacper.portfele.data.auth.AuthResult
import com.kacper.portfele.ui.common.toUserMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null) }
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.update { it.copy(confirmPassword = value, errorMessage = null) }
    }

    fun onTogglePasswordVisible() {
        _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
    }

    fun onSwitchMode() {
        _uiState.update {
            it.copy(
                mode = if (it.mode == LoginMode.SIGN_IN) LoginMode.REGISTER else LoginMode.SIGN_IN,
                confirmPassword = "",
                showErrors = false,
                errorMessage = null
            )
        }
    }

    /** Sprawdza formularz, a potem loguje albo zakłada konto. Po sukcesie AppNavHost sam pokaże portfele. */
    fun submit() {
        val current = _uiState.value
        if (current.isBusy) return
        if (!current.isValid) {
            _uiState.update { it.copy(showErrors = true, errorMessage = null) }
            return
        }
        _uiState.update { it.copy(showErrors = true, isBusy = true, errorMessage = null) }
        viewModelScope.launch {
            val result = when (current.mode) {
                LoginMode.SIGN_IN -> authRepository.signIn(current.email, current.password)
                LoginMode.REGISTER -> authRepository.register(current.email, current.password)
            }
            _uiState.update {
                when (result) {
                    AuthResult.Success -> LoginUiState(email = current.email.trim())
                    is AuthResult.Failure -> it.copy(isBusy = false, errorMessage = result.error.toUserMessage())
                }
            }
        }
    }

    /** Wysyła e-mail z linkiem do zmiany hasła. */
    fun resetPassword() {
        val current = _uiState.value
        if (current.isBusy) return
        if (emailErrorFor(current.email) != null) {
            _uiState.update {
                it.copy(errorMessage = "Wpisz adres e-mail, na który wyślemy link do zmiany hasła.")
            }
            return
        }
        _uiState.update { it.copy(isBusy = true, errorMessage = null) }
        viewModelScope.launch {
            when (val result = authRepository.sendPasswordReset(current.email)) {
                AuthResult.Success -> {
                    _message.value = "Wysłaliśmy link do zmiany hasła na ${current.email.trim()}"
                    _uiState.update { it.copy(isBusy = false) }
                }
                is AuthResult.Failure -> _uiState.update {
                    it.copy(isBusy = false, errorMessage = result.error.toUserMessage())
                }
            }
        }
    }

    fun onMessageShown() {
        _message.value = null
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                LoginViewModel(container.authRepository)
            }
        }
    }
}
