package dev.ralva.shared

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

internal class DecimalTest {
    @Test
    fun parsesAndNormalizesNumeric20Scale8() {
        val rate = Decimal.parse("36.54321000")
        assertEquals("36.54321", rate.toPlainString())
        assertEquals(5, rate.scale)
        assertEquals(Decimal.parse("36.54321"), rate)
        assertEquals(Decimal.ZERO, Decimal.parse("-0.00000000"))
        assertEquals("0", Decimal.parse("0.00").toPlainString())
        assertEquals("123456789012.12345678", Decimal.parse("123456789012.12345678").toPlainString())
    }

    @Test
    fun supportsExactAdditionSubtractionAndMultiplication() {
        assertEquals(
            Decimal.parse("0.3"),
            Decimal.parse("0.1") + Decimal.parse("0.2"),
        )
        assertEquals(
            Decimal.parse("-1.5"),
            Decimal.parse("1.25") - Decimal.parse("2.75"),
        )
        assertEquals(
            Decimal.parse("365.4321"),
            Decimal.parse("10.00") * Decimal.parse("36.54321"),
        )
        assertEquals(
            Decimal.parse("0.00000001"),
            Decimal.parse("0.0001") * Decimal.parse("0.0001"),
        )
        assertEquals(
            Decimal.parse("100000000000000000000.00000001"),
            Decimal.parse("99999999999999999999.99999999") + Decimal.parse("0.00000002"),
        )
    }

    @Test
    fun comparesAcrossScalesAndSigns() {
        assertTrue(Decimal.parse("-2.5") < Decimal.parse("-1.25"))
        assertTrue(Decimal.parse("-0.0001") < Decimal.ZERO)
        assertTrue(Decimal.parse("1.20") == Decimal.parse("1.2"))
        assertTrue(Decimal.parse("10.0") > Decimal.parse("9.99999999"))
        assertEquals(0, Decimal.parse("-0").compareTo(Decimal.ZERO))
    }

    @Test
    fun rejectsMalformedStrings() {
        assertFailsWith<IllegalArgumentException> { Decimal.parse("") }
        assertFailsWith<IllegalArgumentException> { Decimal.parse("abc") }
        assertFailsWith<IllegalArgumentException> { Decimal.parse("1.2.3") }
        assertFailsWith<IllegalArgumentException> { Decimal.parse(".") }
        assertNull(Decimal.parseOrNull("not-a-number"))
    }
}
