package dev.ralva.shared

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

internal class MoneyTest {
    private val usd = CurrencyCode.of("USD")
    private val eur = CurrencyCode.of("EUR")
    private val jpy = CurrencyCode.of("JPY")
    private val bhd = CurrencyCode.of("BHD")

    @Test
    fun addsAndSubtractsExactDecimals() {
        val a = Money.parse("0.10", usd)
        val b = Money.parse("0.20", usd)
        assertEquals(30L, (a + b).minorUnits)
        assertEquals("0.30", (a + b).toDecimalString())
        assertEquals("0.10", (b - a).toDecimalString())
    }

    @Test
    fun parsesAndFormatsCurrencyScales() {
        assertEquals("1234.56", Money.parse("1234.56", usd).toDecimalString())
        assertEquals("0.05", Money.parse(".05", usd).toDecimalString())
        assertEquals("1500", Money.parse("1500", jpy).toDecimalString())
        assertEquals("0.000", Money.parse("0", bhd).toDecimalString())
        assertEquals("-12.340", Money.parse("-12.34", bhd).toDecimalString())
        assertTrue(Money.parse("-0.10", usd).isNegative)
        assertTrue(Money.parse("0", usd).isZero)
        assertEquals(Money.ofMinor(-10, usd), Money.parse("-0.10", usd))
    }

    @Test
    fun rejectsTooManyDecimalsAndInvalidInput() {
        assertFailsWith<IllegalArgumentException> { Money.parse("1.234", usd) }
        assertFailsWith<IllegalArgumentException> { Money.parse("abc", usd) }
        assertFailsWith<IllegalArgumentException> { Money.parse("", usd) }
        assertFailsWith<IllegalArgumentException> { Money.parse("999999999999999999999", usd) }
    }

    @Test
    fun rejectsMixedCurrencyArithmetic() {
        val a = Money.parse("10.00", usd)
        val b = Money.parse("5.00", eur)
        assertFailsWith<IllegalArgumentException> { a + b }
        assertFailsWith<IllegalArgumentException> { a - b }
    }

    @Test
    fun rejectsOverflow() {
        val max = Money.ofMinor(Long.MAX_VALUE, usd)
        assertFailsWith<IllegalArgumentException> { max + Money.ofMinor(1, usd) }
    }

    @Test
    fun rejectsInvalidCurrencyCodes() {
        assertFailsWith<IllegalArgumentException> { CurrencyCode.of("usd") }
        assertFailsWith<IllegalArgumentException> { CurrencyCode.of("US") }
        assertFailsWith<IllegalArgumentException> { CurrencyCode.of("US1") }
    }
}
