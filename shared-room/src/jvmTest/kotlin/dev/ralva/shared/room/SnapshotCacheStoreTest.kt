package dev.ralva.shared.room

import dev.ralva.shared.CachedEntry
import dev.ralva.shared.EtagCachedEntry
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

internal class SnapshotCacheStoreTest {
    private class FakeSnapshotCacheDao : SnapshotCacheDao {
        private val rows = linkedMapOf<Triple<String, String, String>, SnapshotCacheRecord>()
        var readCalls: Int = 0
        var upsertCalls: Int = 0

        override suspend fun read(
            profileId: String,
            bucket: String,
            key: String,
        ): SnapshotCacheRecord? {
            readCalls++
            return rows[Triple(profileId, bucket, key)]
        }

        override suspend fun upsert(record: SnapshotCacheRecord) {
            upsertCalls++
            rows[Triple(record.profileId, record.bucket, record.cacheKey)] = record
        }

        override suspend fun clearProfile(profileId: String) {
            rows.keys.removeAll { it.first == profileId }
        }

        override suspend fun clearAll() {
            rows.clear()
        }
    }

    @Test
    fun daoProviderIsInvokedLazilyOnFirstAccess() =
        runTest {
            val dao = FakeSnapshotCacheDao()
            var providerCalls = 0
            val store =
                SnapshotCacheStore {
                    providerCalls++
                    dao
                }

            assertEquals(0, providerCalls)
            assertNull(store.read("p1", "sales", "list"))
            assertEquals(1, providerCalls)
            store.write("p1", "sales", "list", """{"ok":true}""", 1_000L)
            assertEquals(2, providerCalls)
        }

    @Test
    fun writeAndReadRoundTripWithNullEtag() =
        runTest {
            val dao = FakeSnapshotCacheDao()
            val store = SnapshotCacheStore(dao)

            store.write("p1", "catalog", "page-1", """{"items":[]}""", 10_000L)

            assertEquals(CachedEntry("""{"items":[]}""", 10_000L), store.read("p1", "catalog", "page-1"))
            assertEquals(
                EtagCachedEntry("""{"items":[]}""", 10_000L, etag = null),
                store.readEtagEntry("p1", "catalog", "page-1"),
            )
            assertNull(store.read("p1", "catalog", "missing"))
        }

    @Test
    fun writeEtagEntryPreservesAndReplacesEtag() =
        runTest {
            val dao = FakeSnapshotCacheDao()
            val store = SnapshotCacheStore(dao)

            store.writeEtagEntry("p1", "overview", "summary", """{"v":1}""", 100L, "\"etag-1\"")
            assertEquals(
                EtagCachedEntry("""{"v":1}""", 100L, "\"etag-1\""),
                store.readEtagEntry("p1", "overview", "summary"),
            )

            store.write("p1", "overview", "summary", """{"v":2}""", 200L)
            assertEquals(
                EtagCachedEntry("""{"v":2}""", 200L, etag = null),
                store.readEtagEntry("p1", "overview", "summary"),
            )
        }

    @Test
    fun clearProfileRemovesOnlyTargetProfileAndClearAllWipesEverything() =
        runTest {
            val dao = FakeSnapshotCacheDao()
            val store = SnapshotCacheStore(dao)

            store.writeEtagEntry("p1", "sales", "k1", "1", 10L, "e1")
            store.writeEtagEntry("p1", "stock", "k2", "2", 20L, "e2")
            store.writeEtagEntry("p2", "sales", "k1", "3", 30L, "e3")

            store.clearProfile("p1")
            assertNull(store.read("p1", "sales", "k1"))
            assertNull(store.read("p1", "stock", "k2"))
            assertEquals(EtagCachedEntry("3", 30L, "e3"), store.readEtagEntry("p2", "sales", "k1"))

            store.clearAll()
            assertNull(store.read("p2", "sales", "k1"))
        }
}
