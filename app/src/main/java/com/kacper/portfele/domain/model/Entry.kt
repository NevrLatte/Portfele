package com.kacper.portfele.domain.model

import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

enum class EntryType {
    DEPOSIT,
    WITHDRAWAL,
    VALUATION
}

data class ExchangeRateInfo(
    val rate: BigDecimal,
    val effectiveDate: LocalDate
) {
    init {
        require(rate > BigDecimal.ZERO) { "Kurs musi być większy od zera" }
    }
}

data class Entry(
    val id: String,
    val walletId: String,
    val type: EntryType,
    val amountMinor: Long,
    val currency: CurrencyCode,
    val rateToWalletCurrency: ExchangeRateInfo?,
    val amountInWalletMinor: Long,
    val occurredAt: Instant,
    val createdAt: Instant,
    val note: String
) {
    init {
        require(amountMinor >= 0) { "Kwota nie może być ujemna" }
        require(amountInWalletMinor >= 0) { "Kwota w walucie portfela nie może być ujemna" }
        if (type != EntryType.VALUATION) {
            require(amountMinor > 0) { "Wpłata i wypłata muszą być większe od zera" }
        }
        if (type == EntryType.VALUATION) {
            require(rateToWalletCurrency == null) { "Wycena jest zawsze w walucie portfela" }
        }
    }
}