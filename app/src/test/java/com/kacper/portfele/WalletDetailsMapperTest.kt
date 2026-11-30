package com.kacper.portfele

import com.kacper.portfele.domain.model.CurrencyCode
import com.kacper.portfele.domain.model.Entry
import com.kacper.portfele.domain.model.EntryType
import com.kacper.portfele.domain.model.ExchangeRateInfo
import com.kacper.portfele.domain.model.Wallet
import com.kacper.portfele.ui.walletdetails.buildWalletDetails
import com.kacper.portfele.ui.walletdetails.monthLabel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneOffset

class WalletDetailsMapperTest {

    private val wallet = Wallet("w1", "Emerytura", CurrencyCode.PLN, 5_000_000, Instant.parse("2026-09-01T00:00:00Z"))

    @Test
    fun entries_areGroupedByMonthNewestFirst() {
        val state = buildWalletDetails(
            wallet,
            listOf(
                entry("e1", EntryType.DEPOSIT, 100_000, "2026-09-05T09:00:00Z"),
                entry("e2", EntryType.DEPOSIT, 50_000, "2026-11-06T12:30:00Z"),
                entry("e3", EntryType.WITHDRAWAL, 30_000, "2026-10-30T12:40:00Z")
            ),
            ZoneOffset.UTC
        )
        assertEquals(listOf("Listopad 2026", "Październik 2026", "Wrzesień 2026"), state.months.map { it.label })
        assertEquals("06.11.2026, 12:30", state.months.first().entries.single().dateTime)
    }

    @Test
    fun summary_isCalculatedFromEntries() {
        val state = buildWalletDetails(
            wallet,
            listOf(
                entry("e1", EntryType.DEPOSIT, 100_000, "2026-09-05T09:00:00Z"),
                entry("e2", EntryType.VALUATION, 110_000, "2026-10-15T15:00:00Z")
            ),
            ZoneOffset.UTC
        )
        assertEquals(110_000L, state.valueMinor)
        assertEquals(100_000L, state.netDepositedMinor)
        assertEquals(10_000L, state.profitMinor)
        assertEquals(BigDecimal("10.00"), state.profitPercent)
        assertEquals("15.10.2026", state.lastValuationDate)
    }

    @Test
    fun foreignEntry_showsOriginalAmountAndRate() {
        val foreign = Entry(
            id = "e1",
            walletId = "w1",
            type = EntryType.DEPOSIT,
            amountMinor = 10_000,
            currency = CurrencyCode.EUR,
            rateToWalletCurrency = ExchangeRateInfo(BigDecimal("4.2480"), LocalDate.of(2026, 10, 30)),
            amountInWalletMinor = 42_480,
            occurredAt = Instant.parse("2026-10-31T10:00:00Z"),
            createdAt = Instant.parse("2026-10-31T10:00:00Z"),
            note = "Premia"
        )
        val row = buildWalletDetails(wallet, listOf(foreign), ZoneOffset.UTC).months.single().entries.single()
        assertEquals("100,00 € × 4,2480", row.foreignText)
        assertEquals(42_480L, row.amountInWalletMinor)
    }

    @Test
    fun emptyWallet_hasNoHistoryAndNoPercent() {
        val state = buildWalletDetails(wallet, emptyList(), ZoneOffset.UTC)
        assertEquals(emptyList<Any>(), state.months)
        assertNull(state.profitPercent)
        assertNull(state.lastValuationDate)
    }

    @Test
    fun monthLabel_usesPolishNames() {
        assertEquals("Styczeń 2027", monthLabel(YearMonth.of(2027, 1)))
        assertEquals("Grudzień 2026", monthLabel(YearMonth.of(2026, 12)))
    }

    private fun entry(id: String, type: EntryType, amount: Long, at: String) = Entry(
        id = id,
        walletId = "w1",
        type = type,
        amountMinor = amount,
        currency = CurrencyCode.PLN,
        rateToWalletCurrency = null,
        amountInWalletMinor = amount,
        occurredAt = Instant.parse(at),
        createdAt = Instant.parse(at),
        note = ""
    )
}
