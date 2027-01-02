package dev.ralva.shared

/**
 * Pure Kotlin port for profile-scoped offline snapshot caching (Room implements this in `:core:database`).
 */
public interface CacheStore {
    /** Reads a cached JSON snapshot for [profileId]/[bucket]/[key], or `null` if absent. */
    public suspend fun read(
        profileId: String,
        bucket: String,
        key: String,
    ): CachedEntry?

    /** Writes or replaces a cached JSON snapshot with [fetchedAtEpochMs]. */
    public suspend fun write(
        profileId: String,
        bucket: String,
        key: String,
        payloadJson: String,
        fetchedAtEpochMs: Long,
    )

    /** Removes all cached data belonging to [profileId]. */
    public suspend fun clearProfile(profileId: String)

    /** Wipes every cached record (called on sign-out). */
    public suspend fun clearAll()
}

/** A raw cached payload plus the timestamp when it was fetched from the backend. */
public data class CachedEntry(
    public val payloadJson: String,
    public val fetchedAtEpochMs: Long,
) {
    /** Returns `true` when older than [maxAgeMs] relative to [nowEpochMs]. */
    public fun isStale(
        nowEpochMs: Long,
        maxAgeMs: Long = DEFAULT_STALE_MS,
    ): Boolean = (nowEpochMs - fetchedAtEpochMs) > maxAgeMs

    public companion object {
        public const val DEFAULT_STALE_MS: Long = 60_000L
    }
}

/** Snapshot payload paired with its optional HTTP ETag validator. */
public data class EtagCachedEntry(
    public val payloadJson: String,
    public val fetchedAtEpochMs: Long,
    public val etag: String? = null,
) {
    /** Returns `true` when older than [maxAgeMs] relative to [nowEpochMs]. */
    public fun isStale(
        nowEpochMs: Long,
        maxAgeMs: Long = CachedEntry.DEFAULT_STALE_MS,
    ): Boolean = (nowEpochMs - fetchedAtEpochMs) > maxAgeMs
}

/** Optional [CacheStore] extension enabling conditional GET (`If-None-Match` / `304 Not Modified`). */
public interface EtagCacheStore : CacheStore {
    /** Reads a cached JSON snapshot and optional ETag validator, or `null` if absent. */
    public suspend fun readEtagEntry(
        profileId: String,
        bucket: String,
        key: String,
    ): EtagCachedEntry?

    /** Writes or replaces a cached JSON snapshot with [fetchedAtEpochMs] and optional [etag]. */
    public suspend fun writeEtagEntry(
        profileId: String,
        bucket: String,
        key: String,
        payloadJson: String,
        fetchedAtEpochMs: Long,
        etag: String?,
    )
}
