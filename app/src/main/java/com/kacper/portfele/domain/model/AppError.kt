package com.kacper.portfele.domain.model

sealed interface AppError {
    data object NoInternet : AppError
    data object Timeout : AppError
    data object NoRatesForDate : AppError
    data class Server(val httpCode: Int) : AppError
    data object MalformedResponse : AppError
    data class Unknown(val details: String?) : AppError
}
