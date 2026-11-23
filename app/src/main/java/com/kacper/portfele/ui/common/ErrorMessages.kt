package com.kacper.portfele.ui.common

import com.kacper.portfele.domain.model.AppError

fun AppError.toUserMessage(): String = when (this) {
    AppError.NoInternet -> "Brak połączenia z internetem. Sprawdź sieć i spróbuj ponownie."
    AppError.Timeout -> "Serwer NBP nie odpowiada. Spróbuj ponownie za chwilę."
    AppError.NoRatesForDate -> "NBP nie opublikował kursu dla wybranej daty."
    is AppError.Server -> "Błąd serwera NBP (kod $httpCode). Spróbuj ponownie później."
    AppError.MalformedResponse -> "Nieprawidłowa odpowiedź serwera NBP."
    is AppError.Unknown -> "Wystąpił nieoczekiwany błąd. Spróbuj ponownie."
}
