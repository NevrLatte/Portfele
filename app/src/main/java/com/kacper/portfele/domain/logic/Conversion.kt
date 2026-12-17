package com.kacper.portfele.domain.logic

import java.math.BigDecimal
import java.math.RoundingMode

/** Kurs między dwiema walutami liczony przez złotówki, np. EUR→USD = (zł za 1 EUR) / (zł za 1 USD). */
fun crossRate(fromPlnPerUnit: BigDecimal, toPlnPerUnit: BigDecimal): BigDecimal =
    fromPlnPerUnit.divide(toPlnPerUnit, 6, RoundingMode.HALF_UP)

/** Przelicza kwotę w groszach (centach) po kursie i zaokrągla do pełnego grosza. */
fun convertMinor(amountMinor: Long, rate: BigDecimal): Long =
    BigDecimal(amountMinor).multiply(rate).setScale(0, RoundingMode.HALF_UP).toLong()

/** Jaki procent bazy stanowi część (2 miejsca po przecinku). Dla bazy równej 0 zwraca 0. */
fun percentOf(part: Long, base: Long): BigDecimal {
    if (base == 0L) return BigDecimal.ZERO.setScale(2)
    return BigDecimal(part).multiply(BigDecimal(100)).divide(BigDecimal(base), 2, RoundingMode.HALF_UP)
}
