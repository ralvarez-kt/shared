package dev.ralva.shared

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse

internal class OutboxSyncWorkTest {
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
        OutboxRecord(id = id, kind = "save", key = "2027-01-02", payload = "{}", createdAt = 1L)

    @Test
    fun configUsesSharedDefaultsAndValidatesInputs() {
        val config = OutboxWorkConfig(uniqueWorkName = "app_outbox_sync")
        assertEquals("app_outbox_sync", config.uniqueWorkName)
        assertEquals(OutboxSyncDefaults.INITIAL_BACKOFF_SECONDS, config.initialBackoffSeconds)
        assertEquals(OutboxWorkConflictPolicy.KEEP, config.existingWorkPolicy)
        assertFalse(config.requiresUnmeteredNetwork)

        assertFailsWith<IllegalArgumentException> { OutboxWorkConfig(uniqueWorkName = "   ") }
        assertFailsWith<IllegalArgumentException> {
            OutboxWorkConfig(uniqueWorkName = "app_outbox_sync", initialBackoffSeconds = 0L)
        }
        assertFailsWith<IllegalArgumentException> {
            OutboxWorkConfig(uniqueWorkName = "app_outbox_sync", initialBackoffSeconds = -5L)
        }
    }

    @Test
    fun reportMapsRetryableFailureToRetryAndOtherPassesToSuccess() {
        assertEquals(OutboxWorkOutcome.SUCCESS, OutboxSyncReport(synced = 2, rejected = 0).toOutboxWorkOutcome())
        assertEquals(OutboxWorkOutcome.SUCCESS, OutboxSyncReport(synced = 0, rejected = 1).toOutboxWorkOutcome())
        assertEquals(
            OutboxWorkOutcome.RETRY,
            OutboxSyncReport(synced = 0, rejected = 0, retryableFailure = AppError.Network()).toOutboxWorkOutcome(),
        )
    }

    @Test
    fun syncerAsWorkHandlerDelegatesToSyncOnce() =
        runBlocking {
            val doneStore = MemoryOutbox()
            doneStore.enqueue(record("done"))
            assertEquals(
                OutboxWorkOutcome.SUCCESS,
                OutboxSyncer(doneStore) { OutboxPushOutcome.Done }.asWorkHandler().run(),
            )
            assertEquals(0, doneStore.count())

            val rejectedStore = MemoryOutbox()
            rejectedStore.enqueue(record("rejected"))
            assertEquals(
                OutboxWorkOutcome.SUCCESS,
                OutboxSyncer(rejectedStore) {
                    OutboxPushOutcome.Rejected(AppError.NotFound("missing"))
                }.asWorkHandler().run(),
            )
            assertEquals(1, rejectedStore.count())

            val retryStore = MemoryOutbox()
            retryStore.enqueue(record("retry"))
            assertEquals(
                OutboxWorkOutcome.RETRY,
                OutboxSyncer(retryStore) {
                    OutboxPushOutcome.Retry(AppError.Network())
                }.asWorkHandler().run(),
            )
            assertEquals(1, retryStore.count())
        }

    @Test
    fun bridgeReturnsSuccessWhenUnsetRunsHandlerAndClears() =
        runBlocking {
            OutboxWorkBridge.clear()
            try {
                assertEquals(OutboxWorkOutcome.SUCCESS, OutboxWorkBridge.runOnce())
                OutboxWorkBridge.handler = OutboxWorkHandler { OutboxWorkOutcome.RETRY }
                assertEquals(OutboxWorkOutcome.RETRY, OutboxWorkBridge.runOnce())
                OutboxWorkBridge.clear()
                assertEquals(OutboxWorkOutcome.SUCCESS, OutboxWorkBridge.runOnce())
            } finally {
                OutboxWorkBridge.clear()
            }
        }

    @Test
    fun bridgePropagatesCancellationException() =
        runBlocking {
            OutboxWorkBridge.clear()
            try {
                OutboxWorkBridge.handler = OutboxWorkHandler { throw CancellationException("cancelled") }
                assertFailsWith<CancellationException> {
                    OutboxWorkBridge.runOnce()
                }
            } finally {
                OutboxWorkBridge.clear()
            }
        }

    @Test
    fun bridgeCapturesHandlerBeforeSuspendingOrClearing() =
        runBlocking {
            OutboxWorkBridge.clear()
            try {
                OutboxWorkBridge.handler =
                    OutboxWorkHandler {
                        OutboxWorkBridge.clear()
                        OutboxWorkOutcome.RETRY
                    }
                assertEquals(OutboxWorkOutcome.RETRY, OutboxWorkBridge.runOnce())
                assertEquals(OutboxWorkOutcome.SUCCESS, OutboxWorkBridge.runOnce())
            } finally {
                OutboxWorkBridge.clear()
            }
        }
}
