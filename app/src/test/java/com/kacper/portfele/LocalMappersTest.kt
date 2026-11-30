package com.kacper.portfele

import com.kacper.portfele.data.local.toCurrentEntity
import com.kacper.portfele.data.local.toDomain
import com.kacper.portfele.data.local.toEntity
import com.kacper.portfele.data.local.toHistoricalEntity
import com.kacper.portfele.domain.model.CurrencyCode
import com.kacper.portfele.domain.model.CurrencyRate
import com.kacper.portfele.domain.model.Entry
import com.kacper.portfele.domain.model.EntryType
import com.kacper.portfele.domain.model.ExchangeRateInfo
import com.kacper.portfele.domain.model.Wallet
import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

class LocalMappersTest {

    private val createdAt = Instant.ofEpochMilli(1_793_000_000_000)

    @Test
    fun wallet_roundTrip() {
        val wallet = Wallet("w1", "Emerytura", CurrencyCode.PLN, 5_000_000, createdAt)
        assertEquals(wallet, wallet.toEntity().toDomain())
    }

    @Test
    fun walletWithoutGoal_roundTrip() {
        val wallet = Wallet("w2", "Wakacje", CurrencyCode.EUR, null, createdAt)
        assertEquals(wallet, wallet.toEntity().toDomain())
    }

    @Test
    fun foreignDeposit_keepsRateWithTrailingZero() {
        val entry = Entry(
            id = "e1",
            walletId = "w1",
            type = EntryType.DEPOSIT,
            amountMinor = 10_000,
            currency = CurrencyCode.EUR,
            rateToWalletCurrency = ExchangeRateInfo(BigDecimal("4.2480"), LocalDate.of(2026, 10, 30)),
            amountInWalletMinor = 42_480,
            occurredAt = createdAt,
            createdAt = createdAt,
            note = "Premia"
        )
        val restored = entry.toEntity().toDomain()
        assertEquals(entry, restored)
        assertEquals("4.2480", restored.rateToWalletCurrency?.rate?.toPlainString())
    }

    @Test
    fun valuation_hasNoRate() {
        val entry = Entry(
            id = "e2",
            walletId = "w1",
            type = EntryType.VALUATION,
            amountMinor = 155_697,
            currency = CurrencyCode.PLN,
            rateToWalletCurrency = null,
            amountInWalletMinor = 155_697,
            occurredAt = createdAt,
            createdAt = createdAt,
            note = ""
        )
        assertEquals(entry, entry.toEntity().toDomain())
    }

    @Test
    fun rates_roundTrip() {
        val rate = CurrencyRate(CurrencyCode.EUR, BigDecimal("4.3955"), LocalDate.of(2026, 10, 30), "212/A/NBP/2026")
        assertEquals(rate, rate.toCurrentEntity(createdAt).toDomain())
        assertEquals(rate, rate.toHistoricalEntity(LocalDate.of(2026, 10, 31)).toDomain())
    }
}
