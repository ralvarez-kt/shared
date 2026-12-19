package dev.ralva.shared

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

internal class CacheEntryTest {
    @Test
    fun stalenessFollowsSixtySecondThreshold() {
        val entry = CachedEntry(payloadJson = "{}", fetchedAtEpochMs = 1_000L)
        assertFalse(entry.isStale(nowEpochMs = CachedEntry.DEFAULT_STALE_MS))
        assertFalse(entry.isStale(nowEpochMs = 1_000L + CachedEntry.DEFAULT_STALE_MS))
        assertTrue(entry.isStale(nowEpochMs = 1_000L + CachedEntry.DEFAULT_STALE_MS + 1L))
    }
}
