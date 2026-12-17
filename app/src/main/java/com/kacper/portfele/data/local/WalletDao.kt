package com.kacper.portfele.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

/** Zapytania SQL do tabeli portfeli. Funkcje zwracające Flow same podają nowe dane po każdej zmianie w bazie. */
@Dao
interface WalletDao {

    @Query("SELECT * FROM wallets ORDER BY createdAt ASC")
    fun observeAll(): Flow<List<WalletEntity>>

    @Query("SELECT * FROM wallets WHERE id = :id")
    fun observeById(id: String): Flow<WalletEntity?>

    @Query("SELECT * FROM wallets WHERE id = :id")
    suspend fun getById(id: String): WalletEntity?

    @Upsert
    suspend fun upsert(wallet: WalletEntity)

    @Query("DELETE FROM wallets WHERE id = :id")
    suspend fun deleteById(id: String)
}
