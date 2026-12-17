package com.kacper.portfele.ui.login

const val MIN_PASSWORD_LENGTH = 6

private val EMAIL_REGEX = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

enum class LoginMode { SIGN_IN, REGISTER }

data class LoginUiState(
    val mode: LoginMode = LoginMode.SIGN_IN,
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val passwordVisible: Boolean = false,
    val showErrors: Boolean = false,
    val isBusy: Boolean = false,
    val errorMessage: String? = null
) {
    val emailError: String?
        get() = if (showErrors) emailErrorFor(email) else null

    val passwordError: String?
        get() = if (showErrors) passwordErrorFor(password, mode) else null

    val confirmPasswordError: String?
        get() = if (showErrors) confirmPasswordErrorFor(password, confirmPassword, mode) else null

    val isValid: Boolean
        get() = emailErrorFor(email) == null &&
            passwordErrorFor(password, mode) == null &&
            confirmPasswordErrorFor(password, confirmPassword, mode) == null
}

/** Walidacja pól formularza logowania. Każda funkcja zwraca treść błędu albo null, gdy pole jest poprawne. */
fun emailErrorFor(email: String): String? = when {
    email.isBlank() -> "Podaj adres e-mail"
    !EMAIL_REGEX.matches(email.trim()) -> "Nieprawidłowy adres e-mail"
    else -> null
}

fun passwordErrorFor(password: String, mode: LoginMode): String? = when {
    password.isEmpty() -> "Podaj hasło"
    mode == LoginMode.REGISTER && password.length < MIN_PASSWORD_LENGTH ->
        "Hasło musi mieć co najmniej $MIN_PASSWORD_LENGTH znaków"
    else -> null
}

fun confirmPasswordErrorFor(password: String, confirmPassword: String, mode: LoginMode): String? =
    if (mode == LoginMode.REGISTER && confirmPassword != password) "Hasła nie są takie same" else null
