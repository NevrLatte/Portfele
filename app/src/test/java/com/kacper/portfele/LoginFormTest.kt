package com.kacper.portfele

import com.kacper.portfele.data.auth.AuthError
import com.kacper.portfele.ui.common.toUserMessage
import com.kacper.portfele.ui.login.LoginMode
import com.kacper.portfele.ui.login.LoginUiState
import com.kacper.portfele.ui.login.confirmPasswordErrorFor
import com.kacper.portfele.ui.login.emailErrorFor
import com.kacper.portfele.ui.login.passwordErrorFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LoginFormTest {

    @Test
    fun email_validAndInvalid() {
        assertNull(emailErrorFor("kacper@example.com"))
        assertNull(emailErrorFor("  kacper@example.com  "))
        assertEquals("Podaj adres e-mail", emailErrorFor(" "))
        assertEquals("Nieprawidłowy adres e-mail", emailErrorFor("kacper@"))
        assertEquals("Nieprawidłowy adres e-mail", emailErrorFor("kacper.example.com"))
        assertEquals("Nieprawidłowy adres e-mail", emailErrorFor("ka cper@example.com"))
    }

    @Test
    fun password_signInOnlyRequiresAnyPassword() {
        assertEquals("Podaj hasło", passwordErrorFor("", LoginMode.SIGN_IN))
        assertNull(passwordErrorFor("123", LoginMode.SIGN_IN))
    }

    @Test
    fun password_registerRequiresSixCharacters() {
        assertEquals("Hasło musi mieć co najmniej 6 znaków", passwordErrorFor("12345", LoginMode.REGISTER))
        assertNull(passwordErrorFor("123456", LoginMode.REGISTER))
    }

    @Test
    fun confirmPassword_checkedOnlyWhenRegistering() {
        assertNull(confirmPasswordErrorFor("123456", "", LoginMode.SIGN_IN))
        assertEquals("Hasła nie są takie same", confirmPasswordErrorFor("123456", "123457", LoginMode.REGISTER))
        assertNull(confirmPasswordErrorFor("123456", "123456", LoginMode.REGISTER))
    }

    @Test
    fun errorsHiddenUntilSubmit() {
        val untouched = LoginUiState()
        assertFalse(untouched.isValid)
        assertNull(untouched.emailError)
        assertNull(untouched.passwordError)

        val submitted = untouched.copy(showErrors = true)
        assertNotNull(submitted.emailError)
        assertNotNull(submitted.passwordError)
    }

    @Test
    fun validRegisterForm() {
        val state = LoginUiState(
            mode = LoginMode.REGISTER,
            email = "kacper@example.com",
            password = "tajne123",
            confirmPassword = "tajne123"
        )
        assertTrue(state.isValid)
    }

    @Test
    fun everyAuthErrorHasPolishMessage() {
        AuthError.entries.forEach { error ->
            assertTrue(error.toUserMessage().isNotBlank())
        }
        assertEquals("Nieprawidłowy e-mail lub hasło.", AuthError.INVALID_CREDENTIALS.toUserMessage())
    }
}
