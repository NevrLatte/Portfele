package com.kacper.portfele.domain.logic

import java.math.BigDecimal
import java.math.RoundingMode

fun crossRate(fromPlnPerUnit: BigDecimal, toPlnPerUnit: BigDecimal): BigDecimal =
    fromPlnPerUnit.divide(toPlnPerUnit, 6, RoundingMode.HALF_UP)

fun convertMinor(amountMinor: Long, rate: BigDecimal): Long =
    BigDecimal(amountMinor).multiply(rate).setScale(0, RoundingMode.HALF_UP).toLong()

fun percentOf(part: Long, base: Long): BigDecimal {
    if (base == 0L) return BigDecimal.ZERO.setScale(2)
    return BigDecimal(part).multiply(BigDecimal(100)).divide(BigDecimal(base), 2, RoundingMode.HALF_UP)
}
