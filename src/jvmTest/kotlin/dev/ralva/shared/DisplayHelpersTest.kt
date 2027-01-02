package dev.ralva.shared

import kotlin.test.Test
import kotlin.test.assertEquals

internal class DisplayHelpersTest {
    @Test
    fun displayCurrencyAndSymbolNormalizeCodes() {
        assertEquals("USD", DisplayHelpers.displayCurrency(" usd "))
        assertEquals("$", DisplayHelpers.currencySymbol("usd"))
        assertEquals("Bs.", DisplayHelpers.currencySymbol("VES"))
        assertEquals("XYZ", DisplayHelpers.currencySymbol(" xyz "))
    }

    @Test
    fun formatAvatarInitialsHandlesBlankAndMultiChar() {
        assertEquals("?", DisplayHelpers.formatAvatarInitials(null))
        assertEquals("?", DisplayHelpers.formatAvatarInitials("   "))
        assertEquals("R", DisplayHelpers.formatAvatarInitials("ramón"))
        assertEquals("RA", DisplayHelpers.formatAvatarInitials(" ramón ", count = 2))
    }

    @Test
    fun humanizeLabelFormatsWireIdentifiers() {
        assertEquals("Active income", DisplayHelpers.humanizeLabel("active_income"))
        assertEquals("Bank transfer", DisplayHelpers.humanizeLabel("BANK-TRANSFER"))
        assertEquals("", DisplayHelpers.humanizeLabel("   "))
    }

    @Test
    fun countLabelHandlesSingularPluralAndCustomPlural() {
        assertEquals("0 sales", DisplayHelpers.countLabel(0, "sale"))
        assertEquals("1 sale", DisplayHelpers.countLabel(1, "sale"))
        assertEquals("2 sales", DisplayHelpers.countLabel(2, "sale"))
        assertEquals("3 cajas", DisplayHelpers.countLabel(3, "caja", "cajas"))
    }
}
