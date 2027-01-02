package dev.ralva.shared

/** Locale-generic display helpers shared across Ralva KMP apps (`ralvafi#v3batr`). */
public object DisplayHelpers {
    private val CURRENCY_SYMBOLS =
        mapOf(
            "USD" to "$",
            "EUR" to "€",
            "GBP" to "£",
            "JPY" to "¥",
            "CHF" to "Fr",
            "CAD" to "CA$",
            "AUD" to "A$",
            "NZD" to "NZ$",
            "HKD" to "HK$",
            "SGD" to "S$",
            "KRW" to "₩",
            "CNY" to "¥",
            "INR" to "₹",
            "NOK" to "kr",
            "SEK" to "kr",
            "DKK" to "kr",
            "PLN" to "zł",
            "ZAR" to "R",
            "TRY" to "₺",
            "RUB" to "₽",
            "MXN" to "MX$",
            "COP" to "COP",
            "ARS" to "AR$",
            "BRL" to "R$",
            "CLP" to "CLP",
            "PEN" to "S/",
            "VES" to "Bs.",
            "CRC" to "₡",
            "DOP" to "RD$",
            "GTQ" to "Q",
            "HNL" to "L",
            "NIO" to "C$",
            "PAB" to "B/.",
            "PYG" to "₲",
            "UYU" to "\$U",
            "BOB" to "Bs.",
        )

    /** Normalizes a wire ISO currency code for display (`"usd "` → `"USD"`). */
    public fun displayCurrency(raw: String): String = raw.trim().uppercase()

    /** Currency symbol for [raw], falling back to the normalized uppercase code. */
    public fun currencySymbol(raw: String): String {
        val code = displayCurrency(raw)
        return CURRENCY_SYMBOLS[code] ?: code
    }

    /** Trims, takes up to [count] leading characters, and uppercases for avatar badges. */
    public fun formatAvatarInitials(
        label: String?,
        count: Int = 1,
        fallback: String = "?",
    ): String =
        label
            ?.trim()
            ?.take(count.coerceAtLeast(1))
            ?.uppercase()
            ?.ifEmpty { fallback }
            ?: fallback

    /** Sentence-case display label for a wire identifier (`"active_income"` → `"Active income"`). */
    public fun humanizeLabel(raw: String): String {
        val words =
            raw
                .trim()
                .split('_', '-', ' ')
                .filter(String::isNotEmpty)
                .map(String::lowercase)
        if (words.isEmpty()) return raw.trim()
        return words.joinToString(" ").replaceFirstChar(Char::uppercase)
    }

    /** Simple count label (`0 sales`, `1 sale`, `2 sales`). */
    public fun countLabel(
        count: Int,
        singular: String,
        plural: String = "${singular}s",
    ): String = "$count ${if (count == 1) singular else plural}"
}
