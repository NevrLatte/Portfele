package com.kacper.portfele

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.kacper.portfele.data.local.PortfeleDatabase
import com.kacper.portfele.data.repository.RoomWalletRepository
import com.kacper.portfele.data.repository.WalletCurrencyLockedException
import com.kacper.portfele.domain.model.CurrencyCode
import com.kacper.portfele.domain.model.Entry
import com.kacper.portfele.domain.model.EntryType
import com.kacper.portfele.domain.model.ExchangeRateInfo
import com.kacper.portfele.domain.model.Wallet
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class RoomWalletRepositoryTest {

    private lateinit var database: PortfeleDatabase
    private lateinit var repository: RoomWalletRepository

    private val createdAt = Instant.ofEpochMilli(1_793_000_000_000)

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, PortfeleDatabase::class.java).build()
        repository = RoomWalletRepository(database.walletDao(), database.entryDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun savedWallet_isObserved() = runBlocking {
        val wallet = wallet()
        repository.saveWallet(wallet)
        assertEquals(listOf(wallet), repository.observeWallets().first())
        assertEquals(wallet, repository.observeWallet("w1").first())
    }

    @Test
    fun foreignEntry_isSavedWithRate() = runBlocking {
        repository.saveWallet(wallet())
        val entry = euroDeposit()
        repository.saveEntry(entry)
        assertEquals(entry, repository.getEntry("e1"))
        assertEquals(listOf(entry), repository.observeEntries("w1").first())
    }

    @Test
    fun deletingWallet_deletesEntries() = runBlocking {
        repository.saveWallet(wallet())
        repository.saveEntry(euroDeposit())
        repository.deleteWallet("w1")
        assertTrue(repository.observeAllEntries().first().isEmpty())
    }

    @Test
    fun hasEntries_reflectsSavedAndDeletedEntries() = runBlocking {
        repository.saveWallet(wallet())
        assertFalse(repository.hasEntries("w1"))
        repository.saveEntry(euroDeposit())
        assertTrue(repository.hasEntries("w1"))
        repository.deleteEntry("e1")
        assertFalse(repository.hasEntries("w1"))
    }

    @Test
    fun changingCurrencyOfWalletWithEntries_isRejected() {
        runBlocking {
            repository.saveWallet(wallet())
            repository.saveEntry(euroDeposit())
        }
        assertThrows(WalletCurrencyLockedException::class.java) {
            runBlocking { repository.saveWallet(wallet().copy(currency = CurrencyCode.EUR)) }
        }
    }

    @Test
    fun renamingWalletWithEntries_isAllowed() = runBlocking {
        repository.saveWallet(wallet())
        repository.saveEntry(euroDeposit())
        repository.saveWallet(wallet().copy(name = "Emerytura IKE"))
        assertEquals("Emerytura IKE", repository.getWallet("w1")?.name)
        assertTrue(repository.hasEntries("w1"))
    }

    @Test
    fun changingCurrencyOfEmptyWallet_isAllowed() = runBlocking {
        repository.saveWallet(wallet())
        repository.saveWallet(wallet().copy(currency = CurrencyCode.EUR))
        assertEquals(CurrencyCode.EUR, repository.getWallet("w1")?.currency)
    }

    private fun wallet() = Wallet(
        id = "w1",
        name = "Emerytura",
        currency = CurrencyCode.PLN,
        targetMinor = 5_000_000,
        createdAt = createdAt
    )

    private fun euroDeposit() = Entry(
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
}
