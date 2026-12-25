package dev.ralva.shared

/**
 * Exact, arbitrary-precision decimal number backed by normalized base-10 digits.
 * Kotlin Multiplatform-safe (no `java.math.BigDecimal`, never uses floating point) for values
 * such as `NUMERIC(20,8)` exchange rates, unit costs, and frozen USD amounts.
 */
public class Decimal private constructor(
    private val negative: Boolean,
    private val digits: String,
    public val scale: Int,
) : Comparable<Decimal> {
    /** Returns `true` when the value is zero. */
    public val isZero: Boolean get() = digits == "0"

    /** Returns `true` when the value is strictly positive. */
    public val isPositive: Boolean get() = !negative && !isZero

    /** Returns `true` when the value is strictly negative. */
    public val isNegative: Boolean get() = negative && !isZero

    /** Returns the negated decimal value (`-0` normalizes to [ZERO]). */
    public operator fun unaryMinus(): Decimal = if (isZero) ZERO else Decimal(!negative, digits, scale)

    /** Returns the absolute decimal value. */
    public fun abs(): Decimal = if (negative) Decimal(false, digits, scale) else this

    /** Adds [other] exactly with no loss of precision. */
    public operator fun plus(other: Decimal): Decimal {
        val targetScale = maxOf(scale, other.scale)
        val left = scaledDigits(digits, scale, targetScale)
        val right = scaledDigits(other.digits, other.scale, targetScale)
        return when {
            negative == other.negative -> {
                normalize(negative, addUnsigned(left, right), targetScale)
            }

            compareUnsigned(left, right) >= 0 -> {
                normalize(negative, subtractUnsigned(left, right), targetScale)
            }

            else -> {
                normalize(other.negative, subtractUnsigned(right, left), targetScale)
            }
        }
    }

    /** Subtracts [other] exactly with no loss of precision. */
    public operator fun minus(other: Decimal): Decimal = plus(-other)

    /** Multiplies [other] exactly with no loss of precision. */
    public operator fun times(other: Decimal): Decimal {
        if (isZero || other.isZero) return ZERO
        val product = multiplyUnsigned(digits, other.digits)
        return normalize(negative != other.negative, product, scale + other.scale)
    }

    override fun compareTo(other: Decimal): Int {
        val result: Int
        if (isZero && other.isZero) {
            result = 0
        } else if (negative != other.negative) {
            result = if (negative) -1 else 1
        } else {
            val targetScale = maxOf(scale, other.scale)
            val mag =
                compareUnsigned(
                    scaledDigits(digits, scale, targetScale),
                    scaledDigits(other.digits, other.scale, targetScale),
                )
            result = if (negative) -mag else mag
        }
        return result
    }

    /** Formats as a normalized plain decimal string without scientific notation. */
    public fun toPlainString(): String {
        if (isZero) return "0"
        val unsigned =
            if (scale == 0) {
                digits
            } else if (digits.length <= scale) {
                "0.${"0".repeat(scale - digits.length)}$digits"
            } else {
                val split = digits.length - scale
                "${digits.substring(0, split)}.${digits.substring(split)}"
            }
        return if (negative) "-$unsigned" else unsigned
    }

    override fun equals(other: Any?): Boolean =
        this === other ||
            (other is Decimal && negative == other.negative && digits == other.digits && scale == other.scale)

    override fun hashCode(): Int {
        var result = negative.hashCode()
        result = HASH_MULTIPLIER * result + digits.hashCode()
        result = HASH_MULTIPLIER * result + scale
        return result
    }

    override fun toString(): String = toPlainString()

    public companion object {
        private const val DECIMAL_BASE = 10
        private const val HASH_MULTIPLIER = 31

        /** Exact zero. */
        public val ZERO: Decimal = Decimal(negative = false, digits = "0", scale = 0)

        /** Exact one. */
        public val ONE: Decimal = Decimal(negative = false, digits = "1", scale = 0)

        /** Creates a [Decimal] from a [Long]. */
        public fun of(value: Long): Decimal = parse(value.toString())

        /** Parses a plain decimal string (optional leading `+`/`-`, optional fractional part). */
        public fun parse(raw: String): Decimal {
            val text = raw.trim()
            require(text.isNotEmpty()) { "Decimal value must not be empty" }
            val negative = text.startsWith('-')
            val unsigned = if (negative || text.startsWith('+')) text.substring(1) else text
            require(unsigned.isNotEmpty()) { "Decimal value must not be empty" }
            val parts = unsigned.split('.')
            require(parts.size <= 2) { "Invalid decimal value: '$raw'" }
            val integerPart = parts[0]
            val fractionPart = parts.getOrNull(1).orEmpty()
            require(integerPart.isNotEmpty() || fractionPart.isNotEmpty()) {
                "Invalid decimal value: '$raw'"
            }
            require(integerPart.all { it in '0'..'9' } && fractionPart.all { it in '0'..'9' }) {
                "Invalid decimal value: '$raw'"
            }
            return normalize(negative, integerPart + fractionPart, fractionPart.length)
        }

        /** Parses a plain decimal string, returning `null` instead of throwing on invalid input. */
        public fun parseOrNull(raw: String?): Decimal? = raw?.let { runCatching { parse(it) }.getOrNull() }

        private fun normalize(
            negative: Boolean,
            rawDigits: String,
            rawScale: Int,
        ): Decimal {
            var scale = rawScale
            var end = rawDigits.length
            while (scale > 0 && end > 0 && rawDigits[end - 1] == '0') {
                end--
                scale--
            }
            val stripped = rawDigits.substring(0, end).trimStart('0')
            if (stripped.isEmpty()) return ZERO
            return Decimal(negative = negative, digits = stripped, scale = scale)
        }

        private fun scaledDigits(
            digits: String,
            fromScale: Int,
            toScale: Int,
        ): String = if (toScale == fromScale) digits else digits + "0".repeat(toScale - fromScale)

        private fun compareUnsigned(
            left: String,
            right: String,
        ): Int {
            val a = left.trimStart('0').ifEmpty { "0" }
            val b = right.trimStart('0').ifEmpty { "0" }
            if (a.length != b.length) return a.length.compareTo(b.length)
            return a.compareTo(b)
        }

        private fun addUnsigned(
            left: String,
            right: String,
        ): String {
            var i = left.length - 1
            var j = right.length - 1
            var carry = 0
            val out = StringBuilder(maxOf(left.length, right.length) + 1)
            while (i >= 0 || j >= 0 || carry > 0) {
                val sum =
                    (if (i >= 0) left[i--] - '0' else 0) +
                        (if (j >= 0) right[j--] - '0' else 0) +
                        carry
                out.append((sum % DECIMAL_BASE).digitToChar())
                carry = sum / DECIMAL_BASE
            }
            return out.reverse().toString()
        }

        private fun subtractUnsigned(
            left: String,
            right: String,
        ): String {
            var i = left.length - 1
            var j = right.length - 1
            var borrow = 0
            val out = StringBuilder(left.length)
            while (i >= 0) {
                var diff = (left[i--] - '0') - (if (j >= 0) right[j--] - '0' else 0) - borrow
                if (diff < 0) {
                    diff += DECIMAL_BASE
                    borrow = 1
                } else {
                    borrow = 0
                }
                out.append(diff.digitToChar())
            }
            return out.reverse().toString()
        }

        private fun multiplyUnsigned(
            left: String,
            right: String,
        ): String {
            val result = IntArray(left.length + right.length)
            for (i in left.length - 1 downTo 0) {
                val a = left[i] - '0'
                for (j in right.length - 1 downTo 0) {
                    val b = right[j] - '0'
                    val pos = i + j + 1
                    val sum = a * b + result[pos]
                    result[pos] = sum % DECIMAL_BASE
                    result[pos - 1] += sum / DECIMAL_BASE
                }
            }
            return result.joinToString(separator = "") { it.digitToChar().toString() }
        }
    }
}
