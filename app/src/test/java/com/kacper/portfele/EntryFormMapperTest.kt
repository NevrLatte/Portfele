package com.kacper.portfele

import com.kacper.portfele.domain.model.CurrencyCode
import com.kacper.portfele.domain.model.Entry
import com.kacper.portfele.domain.model.EntryType
import com.kacper.portfele.domain.model.ExchangeRateInfo
import com.kacper.portfele.domain.model.Wallet
import com.kacper.portfele.ui.entryform.EntryFormUiState
import com.kacper.portfele.ui.entryform.RateStatus
import com.kacper.portfele.ui.entryform.entryFormStateFor
import com.kacper.portfele.ui.entryform.toEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

class EntryFormMapperTest {

    private val zone = ZoneOffset.UTC
    private val createdAt = Instant.parse("2026-11-23T08:00:00Z")
    private val plnWallet = Wallet("w1", "Emerytura", CurrencyCode.PLN, 5_000_000, createdAt)

    @Test
    fun plnDeposit_becomesEntryWithoutRate() {
        val entry = baseState().copy(amountText = "1000", note = "  Pensja  ").toEntry("e1", "w1", createdAt, zone)
        assertEquals(100_000L, entry?.amountMinor)
        assertEquals(100_000L, entry?.amountInWalletMinor)
        assertNull(entry?.rateToWalletCurrency)
        assertEquals(Instant.parse("2026-11-23T10:15:00Z"), entry?.occurredAt)
        assertEquals("Pensja", entry?.note)
    }

    @Test
    fun euroDeposit_keepsRateAndConvertedAmount() {
        val entry = baseState().copy(
            amountText = "100",
            currency = CurrencyCode.EUR,
            rateText = "4,4559",
            rateStatus = RateStatus.LOADED,
            rateDate = LocalDate.of(2026, 11, 20)
        ).toEntry("e1", "w1", createdAt, zone)
        assertEquals(CurrencyCode.EUR, entry?.currency)
        assertEquals(10_000L, entry?.amountMinor)
        assertEquals(44_559L, entry?.amountInWalletMinor)
        assertEquals(ExchangeRateInfo(BigDecimal("4.4559"), LocalDate.of(2026, 11, 20)), entry?.rateToWalletCurrency)
    }

    @Test
    fun manualRate_usesEntryDateAsRateDate() {
        val entry = baseState().copy(
            amountText = "100",
            currency = CurrencyCode.EUR,
            rateText = "4,40",
            rateStatus = RateStatus.ERROR,
            rateDate = null
        ).toEntry("e1", "w1", createdAt, zone)
        assertEquals(LocalDate.of(2026, 11, 23), entry?.rateToWalletCurrency?.effectiveDate)
        assertEquals(44_000L, entry?.amountInWalletMinor)
    }

    @Test
    fun valuation_isAlwaysInWalletCurrencyWithoutRate() {
        val entry = baseState().copy(type = EntryType.VALUATION, amountText = "1556,97")
            .toEntry("e1", "w1", createdAt, zone)
        assertEquals(EntryType.VALUATION, entry?.type)
        assertEquals(CurrencyCode.PLN, entry?.currency)
        assertEquals(155_697L, entry?.amountInWalletMinor)
        assertNull(entry?.rateToWalletCurrency)
    }

    @Test
    fun invalidAmount_givesNoEntry() {
        assertNull(baseState().copy(amountText = "abc").toEntry("e1", "w1", createdAt, zone))
        assertNull(baseState().copy(amountText = "0").toEntry("e1", "w1", createdAt, zone))
    }

    @Test
    fun editedEntry_roundTripsThroughForm() {
        val original = Entry(
            id = "e1",
            walletId = "w1",
            type = EntryType.DEPOSIT,
            amountMinor = 10_000,
            currency = CurrencyCode.EUR,
            rateToWalletCurrency = ExchangeRateInfo(BigDecimal("4.2480"), LocalDate.of(2026, 10, 30)),
            amountInWalletMinor = 42_480,
            occurredAt = Instant.parse("2026-10-31T09:30:00Z"),
            createdAt = Instant.parse("2026-10-31T09:31:12.345Z"),
            note = "Premia"
        )
        val form = entryFormStateFor(plnWallet, 1_000_000, original, zone, createdAt)
        assertEquals(true, form.isEdit)
        assertEquals("100,00", form.amountText)
        assertEquals(RateStatus.LOADED, form.rateStatus)
        assertEquals(original, form.toEntry(original.id, original.walletId, original.createdAt, zone))
    }

    @Test
    fun newEntry_startsNowInWalletCurrency() {
        val euroWallet = plnWallet.copy(currency = CurrencyCode.EUR)
        val form = entryFormStateFor(euroWallet, 0, null, zone, Instant.parse("2026-11-23T07:58:30Z"))
        assertFalse(form.isEdit)
        assertEquals(CurrencyCode.EUR, form.currency)
        assertEquals(LocalDate.of(2026, 11, 23), form.date)
        assertEquals(LocalTime.of(7, 58), form.time)
        assertEquals("Emerytura", form.walletName)
    }

    private fun baseState() = EntryFormUiState(
        walletName = "Emerytura",
        walletCurrency = CurrencyCode.PLN,
        walletValueMinor = 0,
        type = EntryType.DEPOSIT,
        currency = CurrencyCode.PLN,
        date = LocalDate.of(2026, 11, 23),
        time = LocalTime.of(10, 15)
    )
}
