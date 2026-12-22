package dev.ralva.shared

/** A queued whole-document write. [kind] and [key] are app-defined routing metadata. */
public data class OutboxRecord(
    public val id: String,
    public val kind: String,
    public val key: String,
    public val payload: String,
    public val createdAt: Long,
    public val attempts: Int = 0,
    public val lastError: String? = null,
    public val rejected: Boolean = false,
)

/** Persistence port for queued offline writes. */
public interface OutboxStore {
    public suspend fun enqueue(operation: OutboxRecord)

    public suspend fun pending(): List<OutboxRecord>

    public suspend fun update(operation: OutboxRecord)

    public suspend fun remove(id: String)

    public suspend fun count(): Int

    public suspend fun clearAll()
}

/** Outcome of pushing one queued record. */
public sealed interface OutboxPushOutcome {
    public data object Done : OutboxPushOutcome

    public data class Rejected(
        public val error: AppError,
    ) : OutboxPushOutcome

    public data class Retry(
        public val error: AppError,
    ) : OutboxPushOutcome
}

/** Pushes one record to the remote; implementations map transport/domain errors to [OutboxPushOutcome]. */
public fun interface OutboxPusher {
    public suspend fun push(operation: OutboxRecord): OutboxPushOutcome
}

public data class OutboxSyncReport(
    public val synced: Int,
    public val rejected: Int,
    public val retryableFailure: AppError? = null,
)

/**
 * Drains queued writes oldest-first. A retryable failure stops the pass so the scheduler retries
 * with backoff; a rejection marks the row rejected so it never auto-retries.
 */
public class OutboxSyncer(
    private val store: OutboxStore,
    private val pusher: OutboxPusher,
) {
    public suspend fun syncOnce(): OutboxSyncReport {
        var synced = 0
        var rejected = 0
        val operations = store.pending().filterNot { it.rejected }
        for (operation in operations) {
            when (val outcome = pusher.push(operation)) {
                OutboxPushOutcome.Done -> {
                    store.remove(operation.id)
                    synced++
                }

                is OutboxPushOutcome.Rejected -> {
                    store.update(
                        operation.copy(
                            attempts = operation.attempts + 1,
                            lastError = outcome.error.toMessage(),
                            rejected = true,
                        ),
                    )
                    rejected++
                }

                is OutboxPushOutcome.Retry -> {
                    store.update(
                        operation.copy(
                            attempts = operation.attempts + 1,
                            lastError = outcome.error.toMessage(),
                        ),
                    )
                    return OutboxSyncReport(synced = synced, rejected = rejected, retryableFailure = outcome.error)
                }
            }
        }
        return OutboxSyncReport(synced = synced, rejected = rejected)
    }
}
