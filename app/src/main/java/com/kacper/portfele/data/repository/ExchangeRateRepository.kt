package com.kacper.portfele.data.repository

import com.kacper.portfele.domain.model.CurrencyCode
import com.kacper.portfele.domain.model.CurrencyRate
import com.kacper.portfele.domain.model.CurrentRates
import com.kacper.portfele.domain.model.ExchangeRateInfo
import com.kacper.portfele.domain.model.LoadResult
import kotlinx.coroutines.flow.StateFlow
import java.time.LocalDate

interface ExchangeRateRepository {

    val currentRates: StateFlow<CurrentRates?>

    suspend fun refreshCurrentRates(): LoadResult<CurrentRates>

    suspend fun getRateForDate(currency: CurrencyCode, date: LocalDate): LoadResult<CurrencyRate>

    suspend fun getCrossRateForDate(
        from: CurrencyCode,
        to: CurrencyCode,
        date: LocalDate
    ): LoadResult<ExchangeRateInfo>
}
