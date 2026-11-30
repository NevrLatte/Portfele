package com.kacper.portfele

import com.kacper.portfele.domain.logic.summarizeWallet
import com.kacper.portfele.domain.model.CurrencyCode
import com.kacper.portfele.domain.model.Entry
import com.kacper.portfele.domain.model.EntryType
import com.kacper.portfele.domain.model.ExchangeRateInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

class WalletCalculatorTest {

    private val january = Instant.parse("2026-01-10T10:00:00Z")
    private val february = Instant.parse("2026-02-10T10:00:00Z")
    private val march = Instant.parse("2026-03-10T10:00:00Z")
    private val april = Instant.parse("2026-04-10T10:00:00Z")

    @Test
    fun userExample_afterValuation() {
        val summary = summarizeWallet(
            listOf(
                deposit("e1", 100_000, january),
                deposit("e2", 50_000, february),
                valuation("e3", 155_697, march)
            ),
            targetMinor = null
        )
        assertEquals(150_000L, summary.netDepositedMinor)
        assertEquals(155_697L, summary.valueMinor)
        assertEquals(5_697L, summary.profitMinor)
        assertEquals(BigDecimal("3.80"), summary.profitPercent)
        assertEquals(march, summary.lastValuationAt)
    }

    @Test
    fun userExample_afterWithdrawal() {
        val summary = summarizeWallet(userExampleEntries(), targetMinor = null)
        assertEquals(140_000L, summary.netDepositedMinor)
        assertEquals(145_697L, summary.valueMinor)
        assertEquals(5_697L, summary.profitMinor)
        assertEquals(BigDecimal("4.07"), summary.profitPercent)
    }

    @Test
    fun withoutValuation_valueEqualsNetDeposited() {
        val summary = summarizeWallet(
            listOf(
                deposit("e1", 100_000, january),
                withdrawal("e2", 30_000, february)
            ),
            targetMinor = null
        )
        assertEquals(70_000L, summary.valueMinor)
        assertEquals(0L, summary.profitMinor)
        assertEquals(BigDecimal("0.00"), summary.profitPercent)
        assertNull(summary.lastValuationAt)
    }

    @Test
    fun onlyLastValuationCounts_andLossIsNegative() {
        val summary = summarizeWallet(
            listOf(
                deposit("e1", 100_000, january),
                valuation("e2", 120_000, february),
                valuation("e3", 90_000, march)
            ),
            targetMinor = null
        )
        assertEquals(90_000L, summary.valueMinor)
        assertEquals(-10_000L, summary.profitMinor)
        assertEquals(BigDecimal("-10.00"), summary.profitPercent)
        assertEquals(march, summary.lastValuationAt)
    }

    @Test
    fun sameTime_laterAddedEntryCountsAfterValuation() {
        val depositAddedLater = summarizeWallet(
            listOf(
                deposit("e1", 100_000, january),
                valuation("e2", 150_000, march, createdAt = Instant.ofEpochMilli(1)),
                deposit("e3", 20_000, march, createdAt = Instant.ofEpochMilli(2))
            ),
            targetMinor = null
        )
        assertEquals(170_000L, depositAddedLater.valueMinor)

        val depositAddedEarlier = summarizeWallet(
            listOf(
                deposit("e1", 100_000, january),
                valuation("e2", 150_000, march, createdAt = Instant.ofEpochMilli(2)),
                deposit("e3", 20_000, march, createdAt = Instant.ofEpochMilli(1))
            ),
            targetMinor = null
        )
        assertEquals(150_000L, depositAddedEarlier.valueMinor)
    }

    @Test
    fun inputOrder_doesNotMatter() {
        val sorted = summarizeWallet(userExampleEntries(), targetMinor = null)
        val shuffled = summarizeWallet(userExampleEntries().reversed(), targetMinor = null)
        assertEquals(sorted, shuffled)
    }

    @Test
    fun emptyWallet_givesZerosWithoutPercent() {
        val summary = summarizeWallet(emptyList(), targetMinor = 100_000)
        assertEquals(0L, summary.netDepositedMinor)
        assertEquals(0L, summary.valueMinor)
        assertEquals(0L, summary.profitMinor)
        assertNull(summary.profitPercent)
        assertEquals(0, summary.goalPercent)
        assertNull(summary.lastValuationAt)
    }

    @Test
    fun withdrawnMoreThanDeposited_hasNoProfitPercent() {
        val summary = summarizeWallet(
            listOf(
                deposit("e1", 10_000, january),
                valuation("e2", 50_000, february),
                withdrawal("e3", 30_000, march)
            ),
            targetMinor = null
        )
        assertEquals(-20_000L, summary.netDepositedMinor)
        assertEquals(20_000L, summary.valueMinor)
        assertEquals(40_000L, summary.profitMinor)
        assertNull(summary.profitPercent)
    }

    @Test
    fun goalPercent_isRoundedAndCanExceed100() {
        val quarter = summarizeWallet(listOf(deposit("e1", 1_245_697, january)), targetMinor = 5_000_000)
        assertEquals(25, quarter.goalPercent)

        val exceeded = summarizeWallet(listOf(deposit("e1", 112_000, january)), targetMinor = 100_000)
        assertEquals(112, exceeded.goalPercent)

        val noGoal = summarizeWallet(listOf(deposit("e1", 112_000, january)), targetMinor = null)
        assertNull(noGoal.goalPercent)
    }

    @Test
    fun foreignDeposit_usesAmountInWalletCurrency() {
        val foreign = Entry(
            id = "e1",
            walletId = "w1",
            type = EntryType.DEPOSIT,
            amountMinor = 10_000,
            currency = CurrencyCode.EUR,
            rateToWalletCurrency = ExchangeRateInfo(BigDecimal("4.2480"), LocalDate.of(2026, 1, 9)),
            amountInWalletMinor = 42_480,
            occurredAt = january,
            createdAt = january,
            note = ""
        )
        val summary = summarizeWallet(listOf(foreign), targetMinor = null)
        assertEquals(42_480L, summary.netDepositedMinor)
        assertEquals(42_480L, summary.valueMinor)
    }

    @Test
    fun initialValueAsDeposit_countsOnlyRealGain() {
        val summary = summarizeWallet(
            listOf(
                deposit("e1", 4_700_000, january),
                deposit("e2", 89_346, february),
                valuation("e3", 5_800_000, march)
            ),
            targetMinor = null
        )
        assertEquals(4_789_346L, summary.netDepositedMinor)
        assertEquals(1_010_654L, summary.profitMinor)
        assertEquals(BigDecimal("21.10"), summary.profitPercent)
    }

    private fun userExampleEntries(): List<Entry> = listOf(
        deposit("e1", 100_000, january),
        deposit("e2", 50_000, february),
        valuation("e3", 155_697, march),
        withdrawal("e4", 10_000, april)
    )

    private fun deposit(id: String, amount: Long, at: Instant, createdAt: Instant = at) =
        entry(id, EntryType.DEPOSIT, amount, at, createdAt)

    private fun withdrawal(id: String, amount: Long, at: Instant, createdAt: Instant = at) =
        entry(id, EntryType.WITHDRAWAL, amount, at, createdAt)

    private fun valuation(id: String, amount: Long, at: Instant, createdAt: Instant = at) =
        entry(id, EntryType.VALUATION, amount, at, createdAt)

    private fun entry(id: String, type: EntryType, amount: Long, at: Instant, createdAt: Instant) = Entry(
        id = id,
        walletId = "w1",
        type = type,
        amountMinor = amount,
        currency = CurrencyCode.PLN,
        rateToWalletCurrency = null,
        amountInWalletMinor = amount,
        occurredAt = at,
        createdAt = createdAt,
        note = ""
    )
}
