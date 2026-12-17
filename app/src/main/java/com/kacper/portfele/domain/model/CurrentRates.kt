package com.kacper.portfele.domain.model

import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

/** Najnowsze kursy wszystkich walut i moment ich pobrania. */
data class CurrentRates(
    val rates: Map<CurrencyCode, CurrencyRate>,
    val fetchedAt: LocalDateTime
) {
    val effectiveDate: LocalDate
        get() = rates.values.maxBy { it.effectiveDate }.effectiveDate

    fun plnPerUnit(currency: CurrencyCode): BigDecimal? = rates[currency]?.plnPerUnit
}
