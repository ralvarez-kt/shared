package dev.ralva.shared

import kotlin.math.abs
import kotlin.math.roundToLong

/** Pure es-ES display formatting shared by Ralva apps (decimal comma, narrow no-break thousands). */
public object RalvaFormat {
    private const val MAX_DECIMALS = 6
    private const val GROUPING_MIN_DIGITS = 5
    private const val GROUP_SIZE = 3
    private const val DECIMAL_BASE = 10L
    private const val NARROW_NBSP = '\u202F'
    private const val MINUTES_PER_HOUR = 60
    private const val MINUTES_PER_DAY = 1440
    private const val MILLIS_PER_MINUTE = 60_000L

    /** es-ES number: decimal comma, no trailing zeros (`81,4`, `80`); no digit grouping unless [group]. */
    public fun number(
        value: Double,
        maxDecimals: Int = 1,
        group: Boolean = false,
    ): String {
        var factor = 1L
        repeat(maxDecimals.coerceIn(0, MAX_DECIMALS)) { factor *= DECIMAL_BASE }
        val scaled = (abs(value) * factor).roundToLong()
        val whole = scaled / factor
        val fraction = (scaled % factor).toString().padStart(factor.toString().length - 1, '0').trimEnd('0')
        val sign = if (scaled > 0 && value < 0) "-" else ""
        val wholeText = if (group) groupThousands(whole.toString()) else whole.toString()
        return sign + wholeText + if (fraction.isEmpty()) "" else ",$fraction"
    }

    /** es-ES integer with a narrow no-break space (U+202F) every three digits from five digits up (`18 420`). */
    public fun thousands(value: Double): String = number(value, maxDecimals = 0, group = true)

    private fun groupThousands(digits: String): String {
        if (digits.length < GROUPING_MIN_DIGITS) return digits
        return digits
            .reversed()
            .chunked(GROUP_SIZE)
            .joinToString(NARROW_NBSP.toString())
            .reversed()
    }

    /** `65 -> "1 h 05 min"`, `45 -> "45 min"`, `120 -> "2 h"`. */
    public fun durationHm(minutes: Int): String {
        val total = minutes.coerceAtLeast(0)
        val hours = total / MINUTES_PER_HOUR
        val rest = total % MINUTES_PER_HOUR
        return when {
            hours == 0 -> "$rest min"
            rest == 0 -> "$hours h"
            else -> "$hours h ${rest.toString().padStart(2, '0')} min"
        }
    }

    /** Relative time in Spanish: "hace un momento", "hace 5 min", "hace 2 h", "hace 3 d". */
    public fun ago(
        epochMs: Long,
        nowMs: Long,
    ): String {
        val minutes = (nowMs - epochMs) / MILLIS_PER_MINUTE
        return when {
            minutes < 1 -> "hace un momento"
            minutes < MINUTES_PER_HOUR -> "hace $minutes min"
            minutes < MINUTES_PER_DAY -> "hace ${minutes / MINUTES_PER_HOUR} h"
            else -> "hace ${minutes / MINUTES_PER_DAY} d"
        }
    }
}
