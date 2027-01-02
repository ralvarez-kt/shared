package dev.ralva.shared

import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

internal class OutboxSyncerTest {
    private class MemoryOutbox : OutboxStore {
        val items = linkedMapOf<String, OutboxRecord>()

        override suspend fun enqueue(operation: OutboxRecord) {
            items[operation.id] = operation
        }

        override suspend fun pending(): List<OutboxRecord> = items.values.toList()

        override suspend fun update(operation: OutboxRecord) {
            items[operation.id] = operation
        }

        override suspend fun remove(id: String) {
            items.remove(id)
        }

        override suspend fun count(): Int = items.size

        override suspend fun clearAll() {
            items.clear()
        }
    }

    private fun record(id: String = "op-1") =
        OutboxRecord(id = id, kind = "save", key = "2026-12-22", payload = "{}", createdAt = 1L)

    @Test
    fun doneRemovesRecord() =
        runBlocking {
            val store = MemoryOutbox()
            store.enqueue(record())
            val report = OutboxSyncer(store) { OutboxPushOutcome.Done }.syncOnce()
            assertEquals(1, report.synced)
            assertNull(report.retryableFailure)
            assertEquals(0, store.count())
        }

    @Test
    fun rejectionStopsRetrying() =
        runBlocking {
            val store = MemoryOutbox()
            store.enqueue(record())
            val syncer =
                OutboxSyncer(store) {
                    OutboxPushOutcome.Rejected(AppError.Validation(mapOf("reps" to "faltan reps")))
                }
            val first = syncer.syncOnce()
            assertEquals(1, first.rejected)
            assertTrue(store.items.getValue("op-1").rejected)
            assertEquals(1, store.items.getValue("op-1").attempts)
            assertEquals(0, syncer.syncOnce().rejected)
        }

    @Test
    fun retryStopsPassAndKeepsRecord() =
        runBlocking {
            val store = MemoryOutbox()
            store.enqueue(record("a"))
            store.enqueue(record("b"))
            val report = OutboxSyncer(store) { OutboxPushOutcome.Retry(AppError.Network()) }.syncOnce()
            assertEquals(0, report.synced)
            assertEquals(2, store.count())
            assertEquals(1, store.items.getValue("a").attempts)
            assertTrue(report.retryableFailure is AppError.Network)
        }

    @Test
    fun defaultBackoffMatchesApps() {
        assertEquals(30L, OutboxSyncDefaults.INITIAL_BACKOFF_SECONDS)
    }

    @Test
    fun toOutboxPushOutcomeClassifiesAllErrors() {
        val permanent =
            listOf(
                AppError.Validation(mapOf("field" to "invalid")),
                AppError.Conflict("stale"),
                AppError.Forbidden,
                AppError.NotFound("missing"),
            )
        permanent.forEach { error ->
            assertEquals(OutboxPushOutcome.Rejected(error), error.toOutboxPushOutcome())
        }

        val retryable =
            listOf(
                AppError.Network(),
                AppError.RateLimited(retryAfterSeconds = 10L),
                AppError.Server(statusCode = HttpStatus.INTERNAL_SERVER_ERROR),
                AppError.Unauthorized,
            )
        retryable.forEach { error ->
            assertEquals(OutboxPushOutcome.Retry(error), error.toOutboxPushOutcome())
        }
    }
}
