package com.kacper.portfele.ui.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kacper.portfele.ui.common.AppIcons
import com.kacper.portfele.ui.theme.PortfeleTheme

/** Ekran logowania i rejestracji. */
@Composable
fun LoginScreen(
    state: LoginUiState,
    message: String?,
    onMessageShown: () -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onTogglePasswordVisible: () -> Unit,
    onSubmit: () -> Unit,
    onForgotPassword: () -> Unit,
    onSwitchMode: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val isRegister = state.mode == LoginMode.REGISTER
    val emailError = state.emailError
    val passwordError = state.passwordError
    val confirmPasswordError = state.confirmPasswordError
    val passwordTransformation = if (state.passwordVisible) {
        VisualTransformation.None
    } else {
        PasswordVisualTransformation()
    }

    LaunchedEffect(message) {
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            onMessageShown()
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(Modifier.height(24.dp))
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(72.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = AppIcons.Wallet,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
            Text(
                text = "Portfele",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = if (isRegister) {
                    "Załóż konto, aby korzystać z aplikacji"
                } else {
                    "Zaloguj się, aby zobaczyć swoje portfele"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = state.email,
                onValueChange = onEmailChange,
                label = { Text("E-mail") },
                placeholder = { Text("np. jan@example.com") },
                isError = emailError != null,
                supportingText = if (emailError != null) {
                    { Text(emailError) }
                } else {
                    null
                },
                singleLine = true,
                enabled = !state.isBusy,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.password,
                onValueChange = onPasswordChange,
                label = { Text("Hasło") },
                isError = passwordError != null,
                supportingText = when {
                    passwordError != null -> {
                        { Text(passwordError) }
                    }
                    isRegister -> {
                        { Text("Co najmniej $MIN_PASSWORD_LENGTH znaków") }
                    }
                    else -> null
                },
                singleLine = true,
                enabled = !state.isBusy,
                visualTransformation = passwordTransformation,
                trailingIcon = {
                    IconButton(onClick = onTogglePasswordVisible) {
                        Icon(
                            imageVector = if (state.passwordVisible) AppIcons.EyeOff else AppIcons.Eye,
                            contentDescription = if (state.passwordVisible) "Ukryj hasło" else "Pokaż hasło"
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = if (isRegister) ImeAction.Next else ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { onSubmit() }),
                modifier = Modifier.fillMaxWidth()
            )

            if (isRegister) {
                OutlinedTextField(
                    value = state.confirmPassword,
                    onValueChange = onConfirmPasswordChange,
                    label = { Text("Powtórz hasło") },
                    isError = confirmPasswordError != null,
                    supportingText = if (confirmPasswordError != null) {
                        { Text(confirmPasswordError) }
                    } else {
                        null
                    },
                    singleLine = true,
                    enabled = !state.isBusy,
                    visualTransformation = passwordTransformation,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { onSubmit() }),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (state.errorMessage != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = AppIcons.Alert,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = state.errorMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            Button(
                onClick = onSubmit,
                enabled = !state.isBusy,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                if (state.isBusy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(if (isRegister) "Załóż konto" else "Zaloguj się")
                }
            }

            if (!isRegister) {
                TextButton(onClick = onForgotPassword, enabled = !state.isBusy) {
                    Text("Nie pamiętasz hasła?")
                }
            }

            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onSwitchMode, enabled = !state.isBusy) {
                Text(if (isRegister) "Masz już konto? Zaloguj się" else "Nie masz konta? Załóż je")
            }
        }
    }
}

@Preview(name = "Logowanie", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun LoginLightPreview() {
    PortfeleTheme(darkTheme = false) {
        LoginScreen(
            state = LoginUiState(email = "kacper@example.com"),
            message = null,
            onMessageShown = {},
            onEmailChange = {},
            onPasswordChange = {},
            onConfirmPasswordChange = {},
            onTogglePasswordVisible = {},
            onSubmit = {},
            onForgotPassword = {},
            onSwitchMode = {}
        )
    }
}

@Preview(name = "Rejestracja z błędami", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun LoginRegisterDarkPreview() {
    PortfeleTheme(darkTheme = true) {
        LoginScreen(
            state = LoginUiState(
                mode = LoginMode.REGISTER,
                email = "kacper@",
                password = "123",
                confirmPassword = "1234",
                showErrors = true,
                errorMessage = "Konto z tym adresem już istnieje. Zaloguj się."
            ),
            message = null,
            onMessageShown = {},
            onEmailChange = {},
            onPasswordChange = {},
            onConfirmPasswordChange = {},
            onTogglePasswordVisible = {},
            onSubmit = {},
            onForgotPassword = {},
            onSwitchMode = {}
        )
    }
}
