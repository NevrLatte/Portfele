package com.kacper.portfele

import com.kacper.portfele.data.local.CurrentRateEntity
import com.kacper.portfele.data.local.HistoricalRateEntity
import com.kacper.portfele.data.local.RateDao
import com.kacper.portfele.data.remote.nbp.NbpApi
import com.kacper.portfele.data.remote.nbp.NbpRateDto
import com.kacper.portfele.data.remote.nbp.NbpRatesResponseDto
import com.kacper.portfele.data.remote.nbp.safeNbpCall
import com.kacper.portfele.data.repository.NbpExchangeRateRepository
import com.kacper.portfele.domain.model.AppError
import com.kacper.portfele.domain.model.CurrencyCode
import com.kacper.portfele.domain.model.LoadResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.math.BigDecimal
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlin.coroutines.cancellation.CancellationException

class ExchangeRateRepositoryTest {

    private val api = FakeNbpApi()
    private val rateDao = FakeRateDao()
    private val repository = createRepository()

    private fun createRepository() = NbpExchangeRateRepository(
        api = api,
        rateDao = rateDao,
        scope = CoroutineScope(Dispatchers.Unconfined),
        today = { LocalDate.of(2026, 11, 6) },
        clock = { Instant.parse("2026-11-06T11:00:00Z") },
        zone = ZoneOffset.UTC
    )

    @Test
    fun rateForSaturday_isLastWorkingDay() = runBlocking {
        val result = repository.getRateForDate(CurrencyCode.EUR, LocalDate.of(2026, 10, 31))
        val rate = (result as LoadResult.Success).data
        assertEquals(LocalDate.of(2026, 10, 30), rate.effectiveDate)
        assertEquals(BigDecimal("4.3955"), rate.plnPerUnit)
        assertEquals("2026-10-21", api.lastStartDate)
        assertEquals("2026-10-31", api.lastEndDate)
    }

    @Test
    fun pln_doesNotCallNetwork() = runBlocking {
        val result = repository.getRateForDate(CurrencyCode.PLN, LocalDate.of(2026, 10, 31))
        assertEquals(BigDecimal.ONE, (result as LoadResult.Success).data.plnPerUnit)
        assertEquals(0, api.calls)
    }

    @Test
    fun http404_becomesNoRatesForDate() = runBlocking {
        api.error = httpError(404)
        assertEquals(
            LoadResult.Error(AppError.NoRatesForDate),
            repository.getRateForDate(CurrencyCode.EUR, LocalDate.of(2026, 10, 31))
        )
    }

    @Test
    fun http404ServerErrorPage_becomesServerError() = runBlocking {
        api.error = httpError(404, "<html><h2>404 - File or directory not found.</h2></html>")
        assertEquals(
            LoadResult.Error(AppError.Server(404)),
            repository.getRateForDate(CurrencyCode.EUR, LocalDate.of(2026, 10, 31))
        )
    }

    @Test
    fun http503_becomesServerError() = runBlocking {
        api.error = httpError(503)
        assertEquals(
            LoadResult.Error(AppError.Server(503)),
            repository.getRateForDate(CurrencyCode.EUR, LocalDate.of(2026, 10, 31))
        )
    }

    @Test
    fun unknownHost_becomesNoInternet() = runBlocking {
        api.error = UnknownHostException("api.nbp.pl")
        assertEquals(
            LoadResult.Error(AppError.NoInternet),
            repository.getRateForDate(CurrencyCode.EUR, LocalDate.of(2026, 10, 31))
        )
    }

    @Test
    fun socketTimeout_becomesTimeout() = runBlocking {
        api.error = SocketTimeoutException("timeout")
        assertEquals(
            LoadResult.Error(AppError.Timeout),
            repository.getRateForDate(CurrencyCode.EUR, LocalDate.of(2026, 10, 31))
        )
    }

    @Test
    fun unexpectedCurrencyInResponse_becomesMalformedResponse() = runBlocking {
        api.codeOverride = "JPY"
        assertEquals(
            LoadResult.Error(AppError.MalformedResponse),
            repository.getRateForDate(CurrencyCode.EUR, LocalDate.of(2026, 10, 31))
        )
    }

    @Test
    fun crossRateEurToUsd_isCalculatedThroughPln() = runBlocking {
        val result = repository.getCrossRateForDate(CurrencyCode.EUR, CurrencyCode.USD, LocalDate.of(2026, 10, 31))
        val info = (result as LoadResult.Success).data
        assertEquals(BigDecimal("1.156711"), info.rate)
        assertEquals(LocalDate.of(2026, 10, 30), info.effectiveDate)
    }

    @Test
    fun sameRateTwice_usesCache() = runBlocking {
        repository.getRateForDate(CurrencyCode.EUR, LocalDate.of(2026, 10, 31))
        repository.getRateForDate(CurrencyCode.EUR, LocalDate.of(2026, 10, 31))
        assertEquals(1, api.calls)
    }

    @Test
    fun futureDate_isClampedToToday() = runBlocking {
        repository.getRateForDate(CurrencyCode.EUR, LocalDate.of(2026, 12, 24))
        assertEquals("2026-11-06", api.lastEndDate)
    }

    @Test
    fun refreshCurrentRates_storesAllCurrencies() = runBlocking {
        val result = repository.refreshCurrentRates()
        val current = (result as LoadResult.Success).data
        assertEquals(CurrencyCode.entries.toSet(), current.rates.keys)
        assertEquals(BigDecimal.ONE, current.plnPerUnit(CurrencyCode.PLN))
        assertEquals(BigDecimal("4.3955"), current.plnPerUnit(CurrencyCode.EUR))
        assertEquals(LocalDate.of(2026, 11, 6), current.effectiveDate)
        assertEquals(4, api.calls)
        assertEquals(current, repository.currentRates.value)
    }

    @Test
    fun refreshCurrentRatesOffline_keepsNoRates() = runBlocking {
        api.error = UnknownHostException("api.nbp.pl")
        assertEquals(LoadResult.Error(AppError.NoInternet), repository.refreshCurrentRates())
        assertNull(repository.currentRates.value)
    }

    @Test
    fun savedRates_areAvailableAfterRestartWithoutNetwork() = runBlocking {
        repository.refreshCurrentRates()
        api.error = UnknownHostException("api.nbp.pl")
        val restarted = createRepository()
        val rates = restarted.currentRates.value
        assertNotNull(rates)
        assertEquals(BigDecimal("4.3955"), rates?.plnPerUnit(CurrencyCode.EUR))
        assertEquals(4, api.calls)
    }

    @Test
    fun historicalRate_isReadFromDatabase() = runBlocking {
        rateDao.upsertHistorical(
            HistoricalRateEntity(
                currency = "EUR",
                requestedDate = LocalDate.of(2026, 10, 31),
                plnPerUnit = BigDecimal("4.3955"),
                effectiveDate = LocalDate.of(2026, 10, 30),
                tableNo = "212/A/NBP/2026"
            )
        )
        val result = repository.getRateForDate(CurrencyCode.EUR, LocalDate.of(2026, 10, 31))
        assertEquals(BigDecimal("4.3955"), (result as LoadResult.Success).data.plnPerUnit)
        assertEquals(0, api.calls)
    }

    @Test
    fun cancellation_isNotTurnedIntoError() {
        assertThrows(CancellationException::class.java) {
            runBlocking {
                safeNbpCall<Unit> { throw CancellationException("anulowano") }
            }
        }
    }

    private fun httpError(code: Int, body: String = "404 NotFound - Brak danych"): HttpException =
        HttpException(Response.error<Any>(code, body.toResponseBody(null)))

    private class FakeRateDao : RateDao {
        private val current = MutableStateFlow<List<CurrentRateEntity>>(emptyList())
        private val historical = mutableMapOf<Pair<String, LocalDate>, HistoricalRateEntity>()

        override fun observeCurrent(): Flow<List<CurrentRateEntity>> = current

        override suspend fun upsertCurrent(rates: List<CurrentRateEntity>) {
            val byCurrency = current.value.associateBy { it.currency }.toMutableMap()
            rates.forEach { byCurrency[it.currency] = it }
            current.value = byCurrency.values.toList()
        }

        override suspend fun getHistorical(currency: String, requestedDate: LocalDate): HistoricalRateEntity? =
            historical[currency to requestedDate]

        override suspend fun upsertHistorical(rate: HistoricalRateEntity) {
            historical[rate.currency to rate.requestedDate] = rate
        }
    }

    private class FakeNbpApi : NbpApi {
        var calls = 0
        var error: Exception? = null
        var codeOverride: String? = null
        var lastStartDate: String? = null
        var lastEndDate: String? = null

        private val mids = mapOf(
            "eur" to "4.3955",
            "usd" to "3.8000",
            "gbp" to "5.0000",
            "chf" to "4.6000"
        )

        override suspend fun getCurrentRate(code: String): NbpRatesResponseDto {
            calls++
            error?.let { throw it }
            return response(code, listOf("2026-11-06" to mids.getValue(code)))
        }

        override suspend fun getRatesInRange(code: String, startDate: String, endDate: String): NbpRatesResponseDto {
            calls++
            lastStartDate = startDate
            lastEndDate = endDate
            error?.let { throw it }
            return response(code, listOf("2026-10-29" to "4.0000", "2026-10-30" to mids.getValue(code)))
        }

        private fun response(code: String, rates: List<Pair<String, String>>): NbpRatesResponseDto =
            NbpRatesResponseDto(
                table = "A",
                currency = "waluta",
                code = codeOverride ?: code.uppercase(),
                rates = rates.mapIndexed { index, (date, mid) ->
                    NbpRateDto(no = "${index + 1}/A/NBP/2026", effectiveDate = date, mid = BigDecimal(mid))
                }
            )
    }
}
