package dev.pitada.shared.units

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AmountFormatTest {

    @Test
    fun usesTheDecimalSeparatorOfTheLanguage() {
        assertEquals("1,5", formatAmount(1.5, Language.PT_BR))
        assertEquals("1.5", formatAmount(1.5, Language.EN))
    }

    @Test
    fun usesFewerDecimalsForLargerAmounts() {
        assertEquals("0,125", formatAmount(0.125, Language.PT_BR))
        assertEquals("2,37", formatAmount(2.3658, Language.PT_BR))
        assertEquals("16,2", formatAmount(16.23, Language.PT_BR))
        assertEquals("237", formatAmount(236.588, Language.PT_BR))
    }

    @Test
    fun dropsTrailingZeros() {
        assertEquals("240", formatAmount(240.0, Language.PT_BR))
        assertEquals("16", formatAmount(16.0, Language.PT_BR))
        assertEquals("0,5", formatAmount(0.5, Language.PT_BR))
        assertEquals("0", formatAmount(0.0, Language.PT_BR))
    }

    @Test
    fun roundsUpAcrossTheDecimalPoint() {
        assertEquals("2", formatAmount(1.999, Language.EN))
        assertEquals("1", formatAmount(0.9999, Language.EN))
    }

    @Test
    fun keepsTheSignOfNegativeAmounts() {
        assertEquals("-40", formatAmount(-40.0, Language.EN))
        assertEquals("0", formatAmount(-0.0001, Language.EN))
    }

    @Test
    fun parsesCommaOrPoint() {
        assertEquals(1.5, parseAmount("1,5"))
        assertEquals(1.5, parseAmount(" 1.5 "))
        assertEquals(240.0, parseAmount("240"))
    }

    @Test
    fun rejectsInvalidAmounts() {
        assertNull(parseAmount(""))
        assertNull(parseAmount("abc"))
        assertNull(parseAmount("-1"))
        assertNull(parseAmount("NaN"))
        assertNull(parseAmount("Infinity"))
    }
}
