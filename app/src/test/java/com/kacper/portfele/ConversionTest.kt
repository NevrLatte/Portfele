package com.kacper.portfele

import com.kacper.portfele.domain.logic.convertMinor
import com.kacper.portfele.domain.logic.crossRate
import com.kacper.portfele.domain.logic.percentOf
import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

class ConversionTest {

    @Test
    fun crossRate_dividesWithSixDecimals() {
        assertEquals(BigDecimal("1.156711"), crossRate(BigDecimal("4.3955"), BigDecimal("3.8000")))
        assertEquals(BigDecimal("4.392500"), crossRate(BigDecimal("4.3925"), BigDecimal.ONE))
    }

    @Test
    fun convertMinor_roundsHalfUp() {
        assertEquals(544_670L, convertMinor(124_000L, BigDecimal("4.3925")))
        assertEquals(-73_005L, convertMinor(-18_760L, BigDecimal("3.8915")))
    }

    @Test
    fun percentOf_handlesZeroBase() {
        assertEquals(BigDecimal("0.41"), percentOf(12_721L, 3_125_060L))
        assertEquals(BigDecimal("0.00"), percentOf(100L, 0L))
    }
}
