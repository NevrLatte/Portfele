package com.kacper.portfele.data.remote.nbp

import com.kacper.portfele.domain.model.AppError
import com.kacper.portfele.domain.model.LoadResult
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import kotlin.coroutines.cancellation.CancellationException

/**
 * Zamienia wyjątek (brak sieci, timeout, kod HTTP, zły JSON) na nasz AppError.
 * Odpowiedź 404 z treścią „Brak danych” oznacza, że NBP nie ma kursu dla tej daty.
 */
fun Throwable.toAppError(): AppError = when (this) {
    is HttpException -> if (code() == 404 && isNoDataResponse()) AppError.NoRatesForDate else AppError.Server(code())
    is SocketTimeoutException -> AppError.Timeout
    is UnknownHostException, is ConnectException -> AppError.NoInternet
    is SerializationException, is NbpMappingException, is IllegalArgumentException -> AppError.MalformedResponse
    is IOException -> AppError.NoInternet
    else -> AppError.Unknown(message)
}

private fun HttpException.isNoDataResponse(): Boolean {
    val body = try {
        response()?.errorBody()?.string()
    } catch (e: IOException) {
        null
    }
    return body?.contains("Brak danych", ignoreCase = true) == true
}

/** Wykonuje zapytanie do NBP i zamiast rzucać wyjątek zwraca LoadResult.Success albo LoadResult.Error. */
suspend fun <T> safeNbpCall(block: suspend () -> T): LoadResult<T> =
    try {
        LoadResult.Success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        LoadResult.Error(e.toAppError())
    }
