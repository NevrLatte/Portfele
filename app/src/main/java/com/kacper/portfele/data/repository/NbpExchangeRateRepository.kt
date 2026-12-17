package com.kacper.portfele.data.repository

import com.kacper.portfele.data.local.CurrentRateEntity
import com.kacper.portfele.data.local.RateDao
import com.kacper.portfele.data.local.toCurrentEntity
import com.kacper.portfele.data.local.toDomain
import com.kacper.portfele.data.local.toHistoricalEntity
import com.kacper.portfele.data.remote.nbp.NbpApi
import com.kacper.portfele.data.remote.nbp.latestRate
import com.kacper.portfele.data.remote.nbp.safeNbpCall
import com.kacper.portfele.domain.logic.crossRate
import com.kacper.portfele.domain.model.CurrencyCode
import com.kacper.portfele.domain.model.CurrencyRate
import com.kacper.portfele.domain.model.CurrentRates
import com.kacper.portfele.domain.model.ExchangeRateInfo
import com.kacper.portfele.domain.model.LoadResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/** Kursy z API NBP zapamiętywane w Room. Dzięki temu aplikacja działa bez internetu na ostatnio pobranych kursach. */
class NbpExchangeRateRepository(
    private val api: NbpApi,
    private val rateDao: RateDao,
    scope: CoroutineScope,
    private val today: () -> LocalDate = { LocalDate.now() },
    private val clock: () -> Instant = { Instant.now() },
    private val zone: ZoneId = ZoneId.systemDefault()
) : ExchangeRateRepository {

    override val currentRates: StateFlow<CurrentRates?> = rateDao.observeCurrent()
        .map { entities -> entities.toCurrentRates() }
        .stateIn(scope, SharingStarted.Eagerly, null)

    /**
     * Pobiera kursy wszystkich walut naraz (async), dokłada PLN = 1 i zapisuje je w bazie.
     * currentRates odświeży się sam, bo obserwuje bazę.
     */
    override suspend fun refreshCurrentRates(): LoadResult<CurrentRates> {
        val result = safeNbpCall {
            coroutineScope {
                CurrencyCode.entries
                    .filter { it != CurrencyCode.PLN }
                    .map { currency -> async { api.getCurrentRate(currency.apiCode()).latestRate() } }
                    .awaitAll()
            }
        }
        return when (result) {
            is LoadResult.Success -> {
                val fetched = result.data
                val latestDate = fetched.maxBy { it.effectiveDate }.effectiveDate
                val rates = fetched.associateBy { it.currency } + (CurrencyCode.PLN to plnRate(latestDate))
                val fetchedAt = clock().truncatedTo(ChronoUnit.MILLIS)
                rateDao.upsertCurrent(rates.values.map { it.toCurrentEntity(fetchedAt) })
                LoadResult.Success(CurrentRates(rates = rates, fetchedAt = LocalDateTime.ofInstant(fetchedAt, zone)))
            }
            is LoadResult.Error -> result
            LoadResult.Loading -> LoadResult.Loading
        }
    }

    /**
     * Data z przyszłości jest zamieniana na dziś, a PLN ma zawsze kurs 1.
     * Najpierw szukamy kursu w bazie. Jeśli go nie ma, pytamy NBP o ostatnie 10 dni
     * i bierzemy najnowszy kurs (w weekend lub święto NBP nie publikuje tabeli).
     */
    override suspend fun getRateForDate(currency: CurrencyCode, date: LocalDate): LoadResult<CurrencyRate> {
        val currentDay = today()
        val targetDate = if (date.isAfter(currentDay)) currentDay else date
        if (currency == CurrencyCode.PLN) return LoadResult.Success(plnRate(targetDate))
        rateDao.getHistorical(currency.name, targetDate)?.let { return LoadResult.Success(it.toDomain()) }
        val result = safeNbpCall {
            api.getRatesInRange(
                code = currency.apiCode(),
                startDate = targetDate.minusDays(LOOKBACK_DAYS).toString(),
                endDate = targetDate.toString()
            ).latestRate()
        }
        if (result is LoadResult.Success) {
            rateDao.upsertHistorical(result.data.toHistoricalEntity(targetDate))
        }
        return result
    }

    /** Pobiera kursy obu walut z danego dnia i dzieli je przez siebie (crossRate). */
    override suspend fun getCrossRateForDate(
        from: CurrencyCode,
        to: CurrencyCode,
        date: LocalDate
    ): LoadResult<ExchangeRateInfo> {
        val fromRate = when (val result = getRateForDate(from, date)) {
            is LoadResult.Success -> result.data
            is LoadResult.Error -> return result
            LoadResult.Loading -> return LoadResult.Loading
        }
        val toRate = when (val result = getRateForDate(to, date)) {
            is LoadResult.Success -> result.data
            is LoadResult.Error -> return result
            LoadResult.Loading -> return LoadResult.Loading
        }
        val effectiveDate = listOf(fromRate, toRate)
            .filter { it.currency != CurrencyCode.PLN }
            .maxByOrNull { it.effectiveDate }
            ?.effectiveDate
            ?: fromRate.effectiveDate
        return LoadResult.Success(
            ExchangeRateInfo(
                rate = crossRate(fromRate.plnPerUnit, toRate.plnPerUnit),
                effectiveDate = effectiveDate
            )
        )
    }

    private fun List<CurrentRateEntity>.toCurrentRates(): CurrentRates? {
        if (isEmpty()) return null
        val fetchedAt = Instant.ofEpochMilli(maxOf { it.fetchedAt })
        return CurrentRates(
            rates = map { it.toDomain() }.associateBy { it.currency },
            fetchedAt = LocalDateTime.ofInstant(fetchedAt, zone)
        )
    }

    private fun plnRate(date: LocalDate): CurrencyRate =
        CurrencyRate(
            currency = CurrencyCode.PLN,
            plnPerUnit = BigDecimal.ONE,
            effectiveDate = date,
            tableNo = "PLN"
        )

    private fun CurrencyCode.apiCode(): String = name.lowercase()

    private companion object {
        const val LOOKBACK_DAYS = 10L
    }
}
