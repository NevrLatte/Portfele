package com.kacper.portfele

import com.kacper.portfele.domain.model.CurrencyCode
import com.kacper.portfele.ui.common.formatAmountInput
import com.kacper.portfele.ui.common.formatMoney
import com.kacper.portfele.ui.common.formatPercent
import com.kacper.portfele.ui.common.formatRate
import com.kacper.portfele.ui.common.maskedMoney
import com.kacper.portfele.ui.common.parseAmountToMinor
import com.kacper.portfele.ui.common.parseRate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.math.BigDecimal

class MoneyTest {

    @Test
    fun formatMoney_formatsLikeMockups() {
        assertEquals("0,05\u00A0zł", formatMoney(5, CurrencyCode.PLN))
        assertEquals("1\u00A0234,56\u00A0zł", formatMoney(123456, CurrencyCode.PLN))
        assertEquals("1\u00A0240,00\u00A0€", formatMoney(124000, CurrencyCode.EUR))
        assertEquals("\u2212187,60\u00A0$", formatMoney(-18760, CurrencyCode.USD))
        assertEquals("+500,00\u00A0zł", formatMoney(50000, CurrencyCode.PLN, showPlus = true))
        assertEquals("0,00\u00A0zł", formatMoney(0, CurrencyCode.PLN, showPlus = true))
    }

    @Test
    fun formatAmountInput_isReadableBackByParser() {
        assertEquals("47000,00", formatAmountInput(4_700_000))
        assertEquals("0,05", formatAmountInput(5))
        assertEquals(4_700_000L, parseAmountToMinor(formatAmountInput(4_700_000)))
    }

    @Test
    fun maskedMoney_hidesAmount() {
        assertEquals("•••••\u00A0zł", maskedMoney(CurrencyCode.PLN))
    }

    @Test
    fun formatPercent_roundsAndAddsSign() {
        assertEquals("+7,39%", formatPercent(BigDecimal("7.3877")))
        assertEquals("\u22125,07%", formatPercent(BigDecimal("-5.07")))
        assertEquals("0,00%", formatPercent(BigDecimal.ZERO))
    }

    @Test
    fun formatRate_showsFourDecimals() {
        assertEquals("4,2512", formatRate(BigDecimal("4.2512")))
        assertEquals("4,2480", formatRate(BigDecimal("4.248")))
    }

    @Test
    fun parseAmountToMinor_acceptsUserInput() {
        assertEquals(1250L, parseAmountToMinor("12,5"))
        assertEquals(1250L, parseAmountToMinor("12.50"))
        assertEquals(123456L, parseAmountToMinor("1 234,56"))
        assertEquals(10000L, parseAmountToMinor("100"))
    }

    @Test
    fun parseAmountToMinor_rejectsInvalidInput() {
        assertNull(parseAmountToMinor("abc"))
        assertNull(parseAmountToMinor("1,234"))
        assertNull(parseAmountToMinor("-5"))
        assertNull(parseAmountToMinor(""))
    }

    @Test
    fun parseRate_acceptsCommaAndRejectsZero() {
        assertEquals(BigDecimal("4.2512"), parseRate("4,2512"))
        assertNull(parseRate("0"))
        assertNull(parseRate("abc"))
    }
}