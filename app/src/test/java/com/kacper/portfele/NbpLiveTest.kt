package com.kacper.portfele

import com.kacper.portfele.data.remote.nbp.NbpClient
import com.kacper.portfele.data.remote.nbp.latestRate
import com.kacper.portfele.domain.model.CurrencyCode
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Ignore
import org.junit.Test
import retrofit2.HttpException
import java.math.BigDecimal
import java.time.LocalDate

@Ignore("Test na żywo z API NBP: wymaga internetu i działającego serwera NBP, uruchamiaj ręcznie")
class NbpLiveTest {

    private val api = NbpClient.create(enableLogging = true)

    @Test
    fun currentRate_isDownloaded() = runBlocking {
        val rate = api.getCurrentRate("eur").latestRate()
        assertEquals(CurrencyCode.EUR, rate.currency)
        assertTrue(rate.plnPerUnit > BigDecimal.ZERO)
    }

    @Test
    fun weekendRange_returnsLastWorkingDay() = runBlocking {
        val rate = api.getRatesInRange("eur", "2026-10-24", "2026-10-31").latestRate()
        assertEquals(LocalDate.of(2026, 10, 30), rate.effectiveDate)
        assertEquals(BigDecimal("4.3955"), rate.plnPerUnit)
    }

    @Test
    fun weekendOnly_returns404() = runBlocking {
        try {
            api.getRatesInRange("eur", "2026-10-31", "2026-11-01")
            fail("Oczekiwano błędu 404")
        } catch (e: HttpException) {
            assertEquals(404, e.code())
        }
    }
}