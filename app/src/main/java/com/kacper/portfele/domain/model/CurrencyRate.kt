package com.kacper.portfele.domain.model

import java.math.BigDecimal
import java.time.LocalDate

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