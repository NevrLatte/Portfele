package com.kacper.portfele.data.repository

import com.kacper.portfele.domain.model.Entry
import com.kacper.portfele.domain.model.Wallet
import kotlinx.coroutines.flow.Flow

/** Rzucany przy próbie zmiany waluty portfela, który ma już wpisy. */
class WalletCurrencyLockedException :
    IllegalStateException("Nie można zmienić waluty portfela z wpisami")

/** Dostęp do portfeli i wpisów. Funkcje observe… zwracają Flow, który sam się aktualizuje po każdej zmianie. */
interface WalletRepository {

    fun observeWallets(): Flow<List<Wallet>>

    fun observeWallet(id: String): Flow<Wallet?>

    fun observeEntries(walletId: String): Flow<List<Entry>>

    fun observeAllEntries(): Flow<List<Entry>>

    suspend fun getWallet(id: String): Wallet?

    suspend fun getEntry(id: String): Entry?

    suspend fun hasEntries(walletId: String): Boolean

    suspend fun saveWallet(wallet: Wallet)

    suspend fun deleteWallet(id: String)

    suspend fun saveEntry(entry: Entry)

    suspend fun deleteEntry(id: String)
}
