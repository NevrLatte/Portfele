package com.kacper.portfele.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/** Zapamiętane kursy: bieżące (do listy portfeli) i historyczne (kurs z dnia wpisu). */
@Dao
interface RateDao {

    @Query("SELECT * FROM current_rates")
    fun observeCurrent(): Flow<List<CurrentRateEntity>>

    @Upsert
    suspend fun upsertCurrent(rates: List<CurrentRateEntity>)

    @Query("SELECT * FROM historical_rates WHERE currency = :currency AND requestedDate = :requestedDate")
    suspend fun getHistorical(currency: String, requestedDate: LocalDate): HistoricalRateEntity?

    @Upsert
    suspend fun upsertHistorical(rate: HistoricalRateEntity)
}
