package dev.ralva.shared

import kotlin.test.Test
import kotlin.test.assertEquals

internal class RalvaFormatTest {
    private val nnbsp = "\u202F"

    @Test
    fun numberUsesDecimalCommaAndDropsTrailingZeros() {
        assertEquals("81,4", RalvaFormat.number(81.4))
        assertEquals("80", RalvaFormat.number(80.0))
        assertEquals("80", RalvaFormat.number(80.04))
        assertEquals("0,5", RalvaFormat.number(0.5))
        assertEquals("1,25", RalvaFormat.number(1.25, 2))
        assertEquals("-2,5", RalvaFormat.number(-2.5))
        assertEquals("0", RalvaFormat.number(-0.01))
    }

    @Test
    fun thousandsGroupsWithNarrowNoBreakSpaceFromFiveDigits() {
        assertEquals("18${nnbsp}420", RalvaFormat.thousands(18420.0))
        assertEquals("1${nnbsp}234${nnbsp}567", RalvaFormat.thousands(1234567.0))
        assertEquals("1234", RalvaFormat.thousands(1234.0))
        assertEquals("950", RalvaFormat.thousands(950.4))
    }

    @Test
    fun durationHmPadsMinutes() {
        assertEquals("1 h 05 min", RalvaFormat.durationHm(65))
        assertEquals("45 min", RalvaFormat.durationHm(45))
        assertEquals("7 h 20 min", RalvaFormat.durationHm(440))
        assertEquals("2 h", RalvaFormat.durationHm(120))
        assertEquals("0 min", RalvaFormat.durationHm(0))
    }

    @Test
    fun agoPicksTheCoarsestUnit() {
        val now = 1_000_000_000L
        assertEquals("hace un momento", RalvaFormat.ago(now - 30_000, now))
        assertEquals("hace un momento", RalvaFormat.ago(now + 5_000, now))
        assertEquals("hace 5 min", RalvaFormat.ago(now - 5 * 60_000, now))
        assertEquals("hace 59 min", RalvaFormat.ago(now - 59 * 60_000, now))
        assertEquals("hace 2 h", RalvaFormat.ago(now - 2 * 3_600_000 - 1_000, now))
        assertEquals("hace 3 d", RalvaFormat.ago(now - 3 * 86_400_000L, now))
    }
}
