package com.kacper.portfele

import com.kacper.portfele.data.remote.nbp.NbpMappingException
import com.kacper.portfele.data.remote.nbp.NbpRatesResponseDto
import com.kacper.portfele.data.remote.nbp.latestRate
import com.kacper.portfele.data.remote.nbp.toDomain
import com.kacper.portfele.domain.model.CurrencyCode
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDate

class NbpMappersTest {

    private val json = Json { ignoreUnknownKeys = true }

    private val singleRateJson = """
        {"table":"A","currency":"euro","code":"EUR","rates":[{"no":"217/A/NBP/2026","effectiveDate":"2026-11-06","mid":4.3925}]}
    """.trimIndent()

    private val rangeJson = """
        {"table":"A","currency":"euro","code":"EUR","rates":[{"no":"208/A/NBP/2026","effectiveDate":"2026-10-26","mid":4.4026},{"no":"209/A/NBP/2026","effectiveDate":"2026-10-27","mid":4.4056},{"no":"210/A/NBP/2026","effectiveDate":"2026-10-28","mid":4.4090},{"no":"211/A/NBP/2026","effectiveDate":"2026-10-29","mid":4.3951},{"no":"212/A/NBP/2026","effectiveDate":"2026-10-30","mid":4.3955}]}
    """.trimIndent()

    @Test
    fun singleRate_isMappedExactly() {
        val dto = json.decodeFromString<NbpRatesResponseDto>(singleRateJson)
        val rate = dto.latestRate()
        assertEquals(CurrencyCode.EUR, rate.currency)
        assertEquals(BigDecimal("4.3925"), rate.plnPerUnit)
        assertEquals(LocalDate.of(2026, 11, 6), rate.effectiveDate)
        assertEquals("217/A/NBP/2026", rate.tableNo)
    }

    @Test
    fun range_latestRateIsLastWorkingDay() {
        val dto = json.decodeFromString<NbpRatesResponseDto>(rangeJson)
        assertEquals(5, dto.toDomain().size)
        val latest = dto.latestRate()
        assertEquals(LocalDate.of(2026, 10, 30), latest.effectiveDate)
        assertEquals(BigDecimal("4.3955"), latest.plnPerUnit)
    }

    @Test
    fun midWithoutTrailingZero_keepsPrecision() {
        val dto = json.decodeFromString<NbpRatesResponseDto>(
            """{"table":"A","currency":"euro","code":"EUR","rates":[{"no":"1/A/NBP/2026","effectiveDate":"2026-01-02","mid":4.248}]}"""
        )
        assertEquals(0, BigDecimal("4.2480").compareTo(dto.latestRate().plnPerUnit))
    }

    @Test(expected = NbpMappingException::class)
    fun unknownCurrency_throws() {
        val dto = json.decodeFromString<NbpRatesResponseDto>(
            """{"table":"A","currency":"jen","code":"JPY","rates":[{"no":"1/A/NBP/2026","effectiveDate":"2026-01-02","mid":0.0251}]}"""
        )
        dto.toDomain()
    }

    @Test(expected = NbpMappingException::class)
    fun emptyRates_throws() {
        val dto = json.decodeFromString<NbpRatesResponseDto>(
            """{"table":"A","currency":"euro","code":"EUR","rates":[]}"""
        )
        dto.toDomain()
    }
}