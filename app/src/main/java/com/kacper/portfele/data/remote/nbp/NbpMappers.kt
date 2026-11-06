package com.kacper.portfele.data.remote.nbp

import com.kacper.portfele.domain.model.CurrencyCode
import com.kacper.portfele.domain.model.CurrencyRate
import java.math.BigDecimal
import java.time.LocalDate
import java.time.format.DateTimeParseException

class NbpMappingException(message: String) : Exception(message)

fun NbpRatesResponseDto.toDomain(): List<CurrencyRate> {
    val currencyCode = CurrencyCode.fromCode(code)
        ?: throw NbpMappingException("Nieobsługiwana waluta: $code")
    if (rates.isEmpty()) throw NbpMappingException("Brak kursów w odpowiedzi dla $code")
    return rates.map { it.toDomain(currencyCode) }
}

fun NbpRatesResponseDto.latestRate(): CurrencyRate =
    toDomain().maxBy { it.effectiveDate }

fun NbpRateDto.toDomain(currency: CurrencyCode): CurrencyRate {
    val date = try {
        LocalDate.parse(effectiveDate)
    } catch (e: DateTimeParseException) {
        throw NbpMappingException("Nieprawidłowa data kursu: $effectiveDate")
    }
    if (mid <= BigDecimal.ZERO) throw NbpMappingException("Nieprawidłowy kurs: $mid")
    return CurrencyRate(
        currency = currency,
        plnPerUnit = mid,
        effectiveDate = date,
        tableNo = no
    )
}