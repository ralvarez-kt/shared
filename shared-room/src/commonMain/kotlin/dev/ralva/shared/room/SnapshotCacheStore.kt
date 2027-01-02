package dev.ralva.shared.room

import dev.ralva.shared.CachedEntry
import dev.ralva.shared.EtagCacheStore
import dev.ralva.shared.EtagCachedEntry

/**
 * Persistence row model for profile-scoped JSON snapshots with optional HTTP ETag validators.
 * Apps map their own Room `@Entity` to and from this model so each keeps its schema and migrations.
 */
public data class SnapshotCacheRecord(
    public val profileId: String,
    public val bucket: String,
    public val cacheKey: String,
    public val payloadJson: String,
    public val fetchedAtEpochMs: Long,
    public val etag: String? = null,
)

/**
 * Minimal persistence port backed by a Room `@Dao` for [SnapshotCacheStore].
 */
public interface SnapshotCacheDao {
    public suspend fun read(
        profileId: String,
        bucket: String,
        key: String,
    ): SnapshotCacheRecord?

    public suspend fun upsert(record: SnapshotCacheRecord)

    public suspend fun clearProfile(profileId: String)

    public suspend fun clearAll()
}

/**
 * Reusable [EtagCacheStore] adapter over a [SnapshotCacheDao].
 * Accepts a lazy [daoProvider] so constructing the store never opens SQLCipher on the main thread.
 */
public class SnapshotCacheStore(
    private val daoProvider: suspend () -> SnapshotCacheDao,
) : EtagCacheStore {
    public constructor(dao: SnapshotCacheDao) : this(daoProvider = { dao })

    override suspend fun read(
        profileId: String,
        bucket: String,
        key: String,
    ): CachedEntry? =
        daoProvider().read(profileId, bucket, key)?.let {
            CachedEntry(payloadJson = it.payloadJson, fetchedAtEpochMs = it.fetchedAtEpochMs)
        }

    override suspend fun readEtagEntry(
        profileId: String,
        bucket: String,
        key: String,
    ): EtagCachedEntry? =
        daoProvider().read(profileId, bucket, key)?.let {
            EtagCachedEntry(
                payloadJson = it.payloadJson,
                fetchedAtEpochMs = it.fetchedAtEpochMs,
                etag = it.etag,
            )
        }

    override suspend fun write(
        profileId: String,
        bucket: String,
        key: String,
        payloadJson: String,
        fetchedAtEpochMs: Long,
    ) {
        writeEtagEntry(
            profileId = profileId,
            bucket = bucket,
            key = key,
            payloadJson = payloadJson,
            fetchedAtEpochMs = fetchedAtEpochMs,
            etag = null,
        )
    }

    override suspend fun writeEtagEntry(
        profileId: String,
        bucket: String,
        key: String,
        payloadJson: String,
        fetchedAtEpochMs: Long,
        etag: String?,
    ) {
        daoProvider().upsert(
            SnapshotCacheRecord(
                profileId = profileId,
                bucket = bucket,
                cacheKey = key,
                payloadJson = payloadJson,
                fetchedAtEpochMs = fetchedAtEpochMs,
                etag = etag,
            ),
        )
    }

    override suspend fun clearProfile(profileId: String) {
        daoProvider().clearProfile(profileId)
    }

    override suspend fun clearAll() {
        daoProvider().clearAll()
    }
}
