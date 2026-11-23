package com.kacper.portfele

import com.kacper.portfele.domain.logic.compositionPercents
import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

class CompositionTest {

    @Test
    fun sampleWallets_givePercentsSummingTo100() {
        val percents = compositionPercents(listOf(1_245_697L, 526_752L, 1_365_332L))
        assertEquals(listOf(BigDecimal("39.70"), BigDecimal("16.79"), BigDecimal("43.51")), percents)
        assertEquals(BigDecimal("100.00"), percents.fold(BigDecimal.ZERO, BigDecimal::add))
    }

    @Test
    fun singleWallet_is100Percent() {
        assertEquals(listOf(BigDecimal("100.00")), compositionPercents(listOf(50_000L)))
    }

    @Test
    fun zeroAndNegativeValues_countAsZero() {
        assertEquals(
            listOf(BigDecimal("25.00"), BigDecimal("75.00"), BigDecimal("0.00"), BigDecimal("0.00")),
            compositionPercents(listOf(100L, 300L, 0L, -50L))
        )
    }

    @Test
    fun allZero_givesZeros() {
        assertEquals(
            listOf(BigDecimal("0.00"), BigDecimal("0.00")),
            compositionPercents(listOf(0L, 0L))
        )
    }
}
