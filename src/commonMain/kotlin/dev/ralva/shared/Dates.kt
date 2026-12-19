package dev.ralva.shared

import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

/** Returns the current local calendar date as ISO `YYYY-MM-DD`, without `java.time`. */
public fun currentLocalDateIso(): String =
    Clock.System
        .now()
        .toLocalDateTime(TimeZoneContext.System.currentTimeZone())
        .date
        .toString()
