package com.kacper.portfele.ui.login

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kacper.portfele.ui.common.rememberAppContainer

@Composable
fun LoginDestination() {
    val container = rememberAppContainer()
    val viewModel: LoginViewModel = viewModel(factory = LoginViewModel.factory(container))
    val state by viewModel.uiState.collectAsState()
    val message by viewModel.message.collectAsState()

    LoginScreen(
        state = state,
        message = message,
        onMessageShown = viewModel::onMessageShown,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onConfirmPasswordChange = viewModel::onConfirmPasswordChange,
        onTogglePasswordVisible = viewModel::onTogglePasswordVisible,
        onSubmit = viewModel::submit,
        onForgotPassword = viewModel::resetPassword,
        onSwitchMode = viewModel::onSwitchMode
    )
}
