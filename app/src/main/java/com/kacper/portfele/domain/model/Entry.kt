package com.kacper.portfele.domain.model

import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

/** Rodzaj wpisu: wpłata, wypłata albo wycena (faktyczny stan portfela w danej chwili). */
enum class EntryType {
    DEPOSIT,
    WITHDRAWAL,
    VALUATION
}

/** Kurs użyty przy wpisie w obcej walucie oraz dzień tabeli NBP, z której pochodzi. */
data class ExchangeRateInfo(
    val rate: BigDecimal,
    val effectiveDate: LocalDate
) {
    init {
        require(rate > BigDecimal.ZERO) { "Kurs musi być większy od zera" }
    }
}

/**
 * Pojedynczy wpis w portfelu. amountMinor jest w walucie wpisu,
 * a amountInWalletMinor to ta sama kwota przeliczona na walutę portfela.
 */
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