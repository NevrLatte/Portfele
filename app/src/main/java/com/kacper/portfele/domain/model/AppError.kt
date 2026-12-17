package com.kacper.portfele.domain.model

/** Rodzaje błędów sieci i API NBP. Komunikaty dla użytkownika są w ui/common/ErrorMessages.kt. */
sealed interface AppError {
    data object NoInternet : AppError
    data object Timeout : AppError
    data object NoRatesForDate : AppError
    data class Server(val httpCode: Int) : AppError
    data object MalformedResponse : AppError
    data class Unknown(val details: String?) : AppError
}
