package com.kacper.portfele.data.repository

import com.kacper.portfele.data.local.EntryDao
import com.kacper.portfele.data.local.WalletDao
import com.kacper.portfele.data.local.toDomain
import com.kacper.portfele.data.local.toEntity
import com.kacper.portfele.domain.model.Entry
import com.kacper.portfele.domain.model.Wallet
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Implementacja WalletRepository oparta na bazie Room. */
class RoomWalletRepository(
    private val walletDao: WalletDao,
    private val entryDao: EntryDao
) : WalletRepository {

    override fun observeWallets(): Flow<List<Wallet>> =
        walletDao.observeAll().map { wallets -> wallets.map { it.toDomain() } }

    override fun observeWallet(id: String): Flow<Wallet?> =
        walletDao.observeById(id).map { it?.toDomain() }

    override fun observeEntries(walletId: String): Flow<List<Entry>> =
        entryDao.observeForWallet(walletId).map { entries -> entries.map { it.toDomain() } }

    override fun observeAllEntries(): Flow<List<Entry>> =
        entryDao.observeAll().map { entries -> entries.map { it.toDomain() } }

    override suspend fun getWallet(id: String): Wallet? = walletDao.getById(id)?.toDomain()

    override suspend fun getEntry(id: String): Entry? = entryDao.getById(id)?.toDomain()

    override suspend fun hasEntries(walletId: String): Boolean = entryDao.countForWallet(walletId) > 0

    /**
     * Zapisuje portfel. Nie pozwala zmienić waluty portfela, który ma już wpisy,
     * bo wtedy zapisane kwoty straciłyby sens.
     */
    override suspend fun saveWallet(wallet: Wallet) {
        val existing = walletDao.getById(wallet.id)
        val currencyChanged = existing != null && existing.currency != wallet.currency.name
        if (currencyChanged && hasEntries(wallet.id)) throw WalletCurrencyLockedException()
        walletDao.upsert(wallet.toEntity())
    }

    override suspend fun deleteWallet(id: String) {
        walletDao.deleteById(id)
    }

    override suspend fun saveEntry(entry: Entry) {
        entryDao.upsert(entry.toEntity())
    }

    override suspend fun deleteEntry(id: String) {
        entryDao.deleteById(id)
    }
}
