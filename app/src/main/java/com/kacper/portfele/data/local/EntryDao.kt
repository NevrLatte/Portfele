package com.kacper.portfele.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

/** Zapytania SQL do tabeli wpisów. */
@Dao
interface EntryDao {

    @Query("SELECT * FROM entries WHERE walletId = :walletId ORDER BY occurredAt DESC, createdAt DESC")
    fun observeForWallet(walletId: String): Flow<List<EntryEntity>>

    @Query("SELECT * FROM entries ORDER BY occurredAt DESC, createdAt DESC")
    fun observeAll(): Flow<List<EntryEntity>>

    @Query("SELECT * FROM entries WHERE id = :id")
    suspend fun getById(id: String): EntryEntity?

    @Query("SELECT COUNT(*) FROM entries WHERE walletId = :walletId")
    suspend fun countForWallet(walletId: String): Int

    @Upsert
    suspend fun upsert(entry: EntryEntity)

    @Query("DELETE FROM entries WHERE id = :id")
    suspend fun deleteById(id: String)
}
