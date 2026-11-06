package com.kacper.portfele.data.remote.nbp

import kotlinx.serialization.Serializable
import java.math.BigDecimal

@Serializable
data class NbpRatesResponseDto(
    val table: String,
    val currency: String,
    val code: String,
    val rates: List<NbpRateDto>
)

@Serializable
data class NbpRateDto(
    val no: String,
    val effectiveDate: String,
    @Serializable(with = BigDecimalSerializer::class)
    val mid: BigDecimal
)