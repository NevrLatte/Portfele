package com.kacper.portfele

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.kacper.portfele.data.local.CurrentRateEntity
import com.kacper.portfele.data.local.EntryEntity
import com.kacper.portfele.data.local.HistoricalRateEntity
import com.kacper.portfele.data.local.PortfeleDatabase
import com.kacper.portfele.data.local.WalletEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.math.BigDecimal
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class PortfeleDatabaseTest {

    private lateinit var database: PortfeleDatabase

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, PortfeleDatabase::class.java).build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun wallet_isSavedAndRead() = runBlocking {
        val wallet = wallet("w1")
        database.walletDao().upsert(wallet)
        assertEquals(listOf(wallet), database.walletDao().observeAll().first())
        assertEquals(wallet, database.walletDao().observeById("w1").first())
    }

    @Test
    fun upsert_updatesExistingWallet() = runBlocking {
        database.walletDao().upsert(wallet("w1"))
        database.walletDao().upsert(wallet("w1").copy(name = "Nowa nazwa"))
        val wallets = database.walletDao().observeAll().first()
        assertEquals(1, wallets.size)
        assertEquals("Nowa nazwa", wallets.single().name)
    }

    @Test
    fun entries_areSortedNewestFirstWithTieBreak() = runBlocking {
        database.walletDao().upsert(wallet("w1"))
        database.entryDao().upsert(entry("e1", "w1", occurredAt = 1_000, createdAt = 1))
        database.entryDao().upsert(entry("e2", "w1", occurredAt = 2_000, createdAt = 2))
        database.entryDao().upsert(entry("e3", "w1", occurredAt = 2_000, createdAt = 3))
        val ids = database.entryDao().observeForWallet("w1").first().map { it.id }
        assertEquals(listOf("e3", "e2", "e1"), ids)
    }

    @Test
    fun deletingWallet_deletesItsEntries() = runBlocking {
        database.walletDao().upsert(wallet("w1"))
        database.walletDao().upsert(wallet("w2"))
        database.entryDao().upsert(entry("e1", "w1"))
        database.entryDao().upsert(entry("e2", "w2"))
        database.walletDao().deleteById("w1")
        assertEquals(listOf("e2"), database.entryDao().observeAll().first().map { it.id })
    }

    @Test
    fun updatingWallet_keepsItsEntries() = runBlocking {
        database.walletDao().upsert(wallet("w1"))
        database.entryDao().upsert(entry("e1", "w1"))
        database.walletDao().upsert(wallet("w1").copy(name = "Zmieniona"))
        assertEquals(1, database.entryDao().countForWallet("w1"))
    }

    @Test
    fun rate_keepsTrailingZero() = runBlocking {
        database.walletDao().upsert(wallet("w1"))
        database.entryDao().upsert(
            entry("e1", "w1").copy(rate = BigDecimal("4.2480"), rateDate = LocalDate.of(2026, 10, 30))
        )
        val saved = database.entryDao().getById("e1")
        assertEquals(BigDecimal("4.2480"), saved?.rate)
        assertEquals(LocalDate.of(2026, 10, 30), saved?.rateDate)
    }

    @Test
    fun countForWallet_countsOnlyThatWallet() = runBlocking {
        database.walletDao().upsert(wallet("w1"))
        database.walletDao().upsert(wallet("w2"))
        database.entryDao().upsert(entry("e1", "w1"))
        database.entryDao().upsert(entry("e2", "w1"))
        database.entryDao().upsert(entry("e3", "w2"))
        assertEquals(2, database.entryDao().countForWallet("w1"))
        assertEquals(0, database.entryDao().countForWallet("brak"))
    }

    @Test
    fun currentRates_areReplacedPerCurrency() = runBlocking {
        database.rateDao().upsertCurrent(listOf(currentRate("EUR", "4.3925", fetchedAt = 1)))
        database.rateDao().upsertCurrent(listOf(currentRate("EUR", "4.4000", fetchedAt = 2)))
        val rates = database.rateDao().observeCurrent().first()
        assertEquals(1, rates.size)
        assertEquals(BigDecimal("4.4000"), rates.single().plnPerUnit)
        assertEquals(2L, rates.single().fetchedAt)
    }

    @Test
    fun historicalRate_isFoundByRequestedDate() = runBlocking {
        database.rateDao().upsertHistorical(
            HistoricalRateEntity(
                currency = "EUR",
                requestedDate = LocalDate.of(2026, 10, 31),
                plnPerUnit = BigDecimal("4.3955"),
                effectiveDate = LocalDate.of(2026, 10, 30),
                tableNo = "212/A/NBP/2026"
            )
        )
        val found = database.rateDao().getHistorical("EUR", LocalDate.of(2026, 10, 31))
        assertEquals(LocalDate.of(2026, 10, 30), found?.effectiveDate)
        assertNull(database.rateDao().getHistorical("EUR", LocalDate.of(2026, 11, 1)))
    }

    private fun wallet(id: String) = WalletEntity(
        id = id,
        name = "Portfel $id",
        currency = "PLN",
        targetMinor = null,
        createdAt = 0
    )

    private fun entry(
        id: String,
        walletId: String,
        occurredAt: Long = 0,
        createdAt: Long = 0
    ) = EntryEntity(
        id = id,
        walletId = walletId,
        type = "DEPOSIT",
        amountMinor = 10_000,
        currency = "PLN",
        rate = null,
        rateDate = null,
        amountInWalletMinor = 10_000,
        occurredAt = occurredAt,
        createdAt = createdAt,
        note = ""
    )

    private fun currentRate(currency: String, rate: String, fetchedAt: Long) = CurrentRateEntity(
        currency = currency,
        plnPerUnit = BigDecimal(rate),
        effectiveDate = LocalDate.of(2026, 11, 6),
        tableNo = "217/A/NBP/2026",
        fetchedAt = fetchedAt
    )
}
