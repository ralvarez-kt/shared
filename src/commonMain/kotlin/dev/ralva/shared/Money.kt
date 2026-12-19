package dev.ralva.shared

/**
 * Validated three-letter uppercase ISO 4217 currency code.
 */
@JvmInline
public value class CurrencyCode private constructor(
    public val value: String,
) {
    /** ISO 4217 minor-unit scale for this currency (0, 2 or 3 decimal places). */
    public val minorUnitScale: Int
        get() =
            when (value) {
                "BIF", "CLP", "DJF", "GNF", "ISK", "JPY", "KMF", "KRW", "PYG", "RWF",
                "UGX", "UYI", "VND", "VUV", "XAF", "XOF", "XPF",
                -> 0

                "BHD", "IQD", "JOD", "KWD", "LYD", "OMR", "TND" -> 3

                else -> 2
            }

    public companion object {
        private const val ISO_CURRENCY_LENGTH = 3

        /** Parses and validates a 3-letter uppercase ISO currency code. */
        public fun of(raw: String): CurrencyCode {
            require(raw.length == ISO_CURRENCY_LENGTH && raw.all { it in 'A'..'Z' }) {
                "Currency code must be 3 uppercase ISO letters, got '$raw'"
            }
            return CurrencyCode(raw)
        }
    }
}

/**
 * Exact monetary amount stored as integer minor units (for example cents for USD, yen for JPY).
 * Kotlin Multiplatform-safe; never use floating-point types for money.
 */
public data class Money(
    public val minorUnits: Long,
    public val currency: CurrencyCode,
) {
    /** Number of decimal places this amount is stored at. */
    public val scale: Int get() = currency.minorUnitScale

    /** Adds two monetary amounts sharing the same [currency]. */
    public operator fun plus(other: Money): Money {
        require(currency == other.currency) {
            "Cannot add ${currency.value} and ${other.currency.value}"
        }
        return Money(minorUnits = safeAdd(minorUnits, other.minorUnits), currency = currency)
    }

    /** Subtracts [other] from this monetary amount when currencies match. */
    public operator fun minus(other: Money): Money {
        require(currency == other.currency) {
            "Cannot subtract ${other.currency.value} from ${currency.value}"
        }
        require(other.minorUnits != Long.MIN_VALUE) { "Money subtraction overflow" }
        return Money(minorUnits = safeAdd(minorUnits, -other.minorUnits), currency = currency)
    }

    /** Returns `true` when [minorUnits] is strictly negative. */
    public val isNegative: Boolean get() = minorUnits < 0L

    /** Returns `true` when [minorUnits] is strictly positive. */
    public val isPositive: Boolean get() = minorUnits > 0L

    /** Returns `true` when the amount is zero. */
    public val isZero: Boolean get() = minorUnits == 0L

    /** Formats the amount as a plain decimal string with the currency's minor-unit scale. */
    public fun toDecimalString(): String {
        val raw = minorUnits.toString()
        val negative = raw.startsWith("-")
        val digits = if (negative) raw.substring(1) else raw
        if (scale == 0) return raw
        val formatted =
            if (digits.length <= scale) {
                "0.${"0".repeat(scale - digits.length)}$digits"
            } else {
                val split = digits.length - scale
                "${digits.substring(0, split)}.${digits.substring(split)}"
            }
        return if (negative) "-$formatted" else formatted
    }

    public companion object {
        /** Creates an amount from minor units (for example cents). */
        public fun ofMinor(
            minorUnits: Long,
            currency: CurrencyCode,
        ): Money = Money(minorUnits = minorUnits, currency = currency)

        /** Parses a decimal string into exact minor units for [currency]. */
        public fun parse(
            raw: String,
            currency: CurrencyCode,
        ): Money {
            val text = raw.trim()
            require(text.isNotEmpty()) { "Money amount must not be empty" }
            val negative = text.startsWith("-")
            val unsigned = if (negative || text.startsWith("+")) text.substring(1) else text
            require(unsigned.isNotEmpty()) { "Money amount must not be empty" }
            val parts = unsigned.split('.')
            require(parts.size <= 2) { "Invalid money amount: '$raw'" }
            val major = parts[0]
            val fraction = parts.getOrNull(1).orEmpty()
            require(major.isNotEmpty() || fraction.isNotEmpty()) { "Invalid money amount: '$raw'" }
            require(major.all { it in '0'..'9' } && fraction.all { it in '0'..'9' }) {
                "Invalid money amount: '$raw'"
            }
            require(fraction.length <= currency.minorUnitScale) {
                "Money amount '$raw' has more than ${currency.minorUnitScale} decimal places for ${currency.value}"
            }
            val digits =
                (major.ifEmpty { "0" } + fraction.padEnd(currency.minorUnitScale, '0'))
                    .trimStart('0')
                    .ifEmpty { "0" }
            val magnitude =
                digits.toLongOrNull()
                    ?: throw IllegalArgumentException("Money amount out of range: '$raw'")
            val signed = if (negative) -magnitude else magnitude
            return Money(minorUnits = signed, currency = currency)
        }

        private fun safeAdd(
            left: Long,
            right: Long,
        ): Long {
            val result = left + right
            require(((left xor result) and (right xor result)) >= 0L) { "Money arithmetic overflow" }
            return result
        }
    }
}
