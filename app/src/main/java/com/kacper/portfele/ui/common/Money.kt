package com.kacper.portfele.ui.common

import com.kacper.portfele.domain.model.CurrencyCode
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.abs

private const val NBSP = '\u00A0'
private const val MINUS = '\u2212'

fun formatMoney(minor: Long, currency: CurrencyCode, showPlus: Boolean = false): String {
    val sign = when {
        minor < 0 -> MINUS.toString()
        showPlus && minor > 0 -> "+"
        else -> ""
    }
    val absolute = abs(minor)
    val major = absolute / 100
    val cents = absolute % 100
    val majorText = major.toString()
        .reversed()
        .chunked(3)
        .joinToString(NBSP.toString())
        .reversed()
    val centsText = cents.toString().padStart(2, '0')
    return "$sign$majorText,$centsText$NBSP${currency.symbol}"
}

fun maskedMoney(currency: CurrencyCode): String = "•••••$NBSP${currency.symbol}"

fun formatPercent(value: BigDecimal, showPlus: Boolean = true): String {
    val rounded = value.setScale(2, RoundingMode.HALF_UP)
    val sign = when {
        rounded.signum() < 0 -> MINUS.toString()
        showPlus && rounded.signum() > 0 -> "+"
        else -> ""
    }
    val text = rounded.abs().toPlainString().replace('.', ',')
    return "$sign$text%"
}

fun formatRate(rate: BigDecimal): String =
    rate.setScale(4, RoundingMode.HALF_UP).toPlainString().replace('.', ',')

fun parseAmountToMinor(text: String): Long? {
    val cleaned = text.trim()
        .replace(" ", "")
        .replace(NBSP.toString(), "")
        .replace(",", ".")
    val pattern = Regex("^\\d{1,13}(\\.\\d{1,2})?$")
    if (!pattern.matches(cleaned)) return null
    val parts = cleaned.split(".")
    val major = parts[0].toLong()
    val cents = if (parts.size > 1) parts[1].padEnd(2, '0').toLong() else 0L
    return major * 100 + cents
}

fun parseRate(text: String): BigDecimal? {
    val cleaned = text.trim().replace(",", ".")
    val pattern = Regex("^\\d{1,6}(\\.\\d{1,6})?$")
    if (!pattern.matches(cleaned)) return null
    val rate = BigDecimal(cleaned)
    return if (rate.signum() > 0) rate else null
}