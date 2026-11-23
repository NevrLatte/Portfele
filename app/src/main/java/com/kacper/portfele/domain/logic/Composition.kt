package com.kacper.portfele.domain.logic

import java.math.BigDecimal
import java.math.RoundingMode

fun compositionPercents(values: List<Long>): List<BigDecimal> {
    val positives = values.map { it.coerceAtLeast(0L) }
    val total = positives.sum()
    if (total == 0L) return values.map { BigDecimal.ZERO.setScale(2) }
    val totalDecimal = BigDecimal(total)
    val hundred = BigDecimal(100)
    return positives.map { value ->
        BigDecimal(value).multiply(hundred).divide(totalDecimal, 2, RoundingMode.HALF_UP)
    }
}
