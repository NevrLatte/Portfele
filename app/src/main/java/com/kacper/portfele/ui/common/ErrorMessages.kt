package com.kacper.portfele.ui.common

import com.kacper.portfele.data.auth.AuthError
import com.kacper.portfele.domain.model.AppError

/** Komunikaty błędów po polsku, gotowe do pokazania użytkownikowi. */
fun AppError.toUserMessage(): String = when (this) {
    AppError.NoInternet -> "Brak połączenia z internetem. Sprawdź sieć i spróbuj ponownie."
    AppError.Timeout -> "Serwer NBP nie odpowiada. Spróbuj ponownie za chwilę."
    AppError.NoRatesForDate -> "NBP nie opublikował kursu dla wybranej daty."
    is AppError.Server -> "Błąd serwera NBP (kod $httpCode). Spróbuj ponownie później."
    AppError.MalformedResponse -> "Nieprawidłowa odpowiedź serwera NBP."
    is AppError.Unknown -> "Wystąpił nieoczekiwany błąd. Spróbuj ponownie."
}

fun AuthError.toUserMessage(): String = when (this) {
    AuthError.INVALID_CREDENTIALS -> "Nieprawidłowy e-mail lub hasło."
    AuthError.INVALID_EMAIL -> "Nieprawidłowy adres e-mail."
    AuthError.EMAIL_TAKEN -> "Konto z tym adresem już istnieje. Zaloguj się."
    AuthError.WEAK_PASSWORD -> "Hasło jest za słabe. Użyj co najmniej 6 znaków."
    AuthError.TOO_MANY_REQUESTS -> "Zbyt wiele prób. Spróbuj ponownie za kilka minut."
    AuthError.NO_INTERNET -> "Brak połączenia z internetem. Logowanie wymaga sieci."
    AuthError.PROVIDER_DISABLED -> "Logowanie nie jest włączone w konsoli Firebase (Authentication → Sign-in method → Email/Password)."
    AuthError.UNKNOWN -> "Nie udało się. Spróbuj ponownie."
}
