package com.kacper.portfele.domain.model

import java.math.BigDecimal
import java.time.LocalDate

/** Kurs średni NBP: ile złotych kosztuje jedna jednostka waluty. */
data class CurrencyRate(
    val currency: CurrencyCode,
    val plnPerUnit: BigDecimal,
    val effectiveDate: LocalDate,
    val tableNo: String
) {
    init {
        require(plnPerUnit > BigDecimal.ZERO) { "Kurs musi być większy od zera" }
    }
}