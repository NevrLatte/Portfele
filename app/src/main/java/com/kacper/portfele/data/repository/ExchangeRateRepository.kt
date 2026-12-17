package com.kacper.portfele.data.repository

import com.kacper.portfele.domain.model.CurrencyCode
import com.kacper.portfele.domain.model.CurrencyRate
import com.kacper.portfele.domain.model.CurrentRates
import com.kacper.portfele.domain.model.ExchangeRateInfo
import com.kacper.portfele.domain.model.LoadResult
import kotlinx.coroutines.flow.StateFlow
import java.time.LocalDate

/** Dostęp do kursów walut. Reszta aplikacji nie wie, że pod spodem jest API NBP i baza Room. */
interface ExchangeRateRepository {

    /** Bieżące kursy z bazy. Null, dopóki nic nie zostało pobrane. */
    val currentRates: StateFlow<CurrentRates?>

    /** Pobiera najnowsze kursy z NBP i zapisuje je w bazie. */
    suspend fun refreshCurrentRates(): LoadResult<CurrentRates>

    /** Kurs waluty z danego dnia: najpierw z bazy, a jeśli go tam nie ma, z NBP. */
    suspend fun getRateForDate(currency: CurrencyCode, date: LocalDate): LoadResult<CurrencyRate>

    /** Kurs między dwiema walutami z danego dnia, np. EUR→PLN dla wpłaty w euro do portfela w złotówkach. */
    suspend fun getCrossRateForDate(
        from: CurrencyCode,
        to: CurrencyCode,
        date: LocalDate
    ): LoadResult<ExchangeRateInfo>
}
