package com.kacper.portfele

import com.kacper.portfele.domain.logic.summarizeWallet
import com.kacper.portfele.domain.model.CurrencyCode
import com.kacper.portfele.domain.model.Entry
import com.kacper.portfele.domain.model.EntryType
import com.kacper.portfele.domain.model.Wallet
import com.kacper.portfele.ui.walletform.WalletFormUiState
import com.kacper.portfele.ui.walletform.initialValueEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class InitialValueTest {

    private val wallet = Wallet("w1", "Testowy", CurrencyCode.PLN, null, Instant.parse("2026-11-30T07:30:00Z"))

    @Test
    fun positiveInitialValue_becomesDepositAtWalletCreation() {
        val entry = initialValueEntry(wallet, 4_700_000, "e1")
        assertEquals(EntryType.DEPOSIT, entry?.type)
        assertEquals(4_700_000L, entry?.amountInWalletMinor)
        assertEquals(CurrencyCode.PLN, entry?.currency)
        assertEquals(wallet.createdAt, entry?.occurredAt)
        assertEquals("Stan początkowy", entry?.note)
    }

    @Test
    fun valuationInSameMinute_countsAfterInitialValue() {
        val createdWithSeconds = wallet.copy(createdAt = Instant.parse("2026-11-30T07:48:31.123Z"))
        val initial = initialValueEntry(createdWithSeconds, 99_900, "e1")!!
        assertEquals(Instant.parse("2026-11-30T07:48:00Z"), initial.occurredAt)
        val valuation = Entry(
            id = "e2",
            walletId = "w1",
            type = EntryType.VALUATION,
            amountMinor = 100_100,
            currency = CurrencyCode.PLN,
            rateToWalletCurrency = null,
            amountInWalletMinor = 100_100,
            occurredAt = Instant.parse("2026-11-30T07:48:00Z"),
            createdAt = Instant.parse("2026-11-30T07:48:50Z"),
            note = ""
        )
        val summary = summarizeWallet(listOf(initial, valuation), targetMinor = null)
        assertEquals(100_100L, summary.valueMinor)
        assertEquals(200L, summary.profitMinor)
    }

    @Test
    fun zeroInitialValue_createsNoEntry() {
        assertNull(initialValueEntry(wallet, 0, "e1"))
    }

    @Test
    fun formState_blankMeansZeroAndInvalidBlocksSave() {
        val blank = WalletFormUiState(name = "Testowy")
        assertEquals(0L, blank.initialValueMinor)
        assertTrue(blank.canSave)

        val invalid = blank.copy(initialValueText = "abc")
        assertTrue(invalid.initialValueError)
        assertFalse(invalid.canSave)

        val valid = blank.copy(initialValueText = "47 000")
        assertEquals(4_700_000L, valid.initialValueMinor)
    }
}
