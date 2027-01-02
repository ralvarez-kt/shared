package dev.ralva.shared

import kotlin.concurrent.Volatile

/** Worker outcome returned by [OutboxWorkHandler] and [OutboxWorkBridge]. */
public enum class OutboxWorkOutcome {
    SUCCESS,
    RETRY,
}

/** Platform-free conflict policy mirrored to WorkManager's `ExistingWorkPolicy`. */
public enum class OutboxWorkConflictPolicy {
    KEEP,
    REPLACE,
    APPEND_OR_REPLACE,
}

/** Configuration for scheduling a connected background outbox drain worker. */
public data class OutboxWorkConfig(
    public val uniqueWorkName: String,
    public val initialBackoffSeconds: Long = OutboxSyncDefaults.INITIAL_BACKOFF_SECONDS,
    public val existingWorkPolicy: OutboxWorkConflictPolicy = OutboxWorkConflictPolicy.KEEP,
    public val requiresUnmeteredNetwork: Boolean = false,
) {
    init {
        require(uniqueWorkName.isNotBlank()) { "uniqueWorkName must not be blank" }
        require(initialBackoffSeconds > 0L) { "initialBackoffSeconds must be positive" }
    }
}

/** Platform-free scheduler port for enqueueing or cancelling background outbox drains. */
public interface OutboxWorkScheduler {
    public fun enqueue()

    public fun cancel()
}

/** Suspend handler executed by a background outbox worker. */
public fun interface OutboxWorkHandler {
    public suspend fun run(): OutboxWorkOutcome
}

/** Maps an [OutboxSyncReport] to [OutboxWorkOutcome]: retry only when [OutboxSyncReport.retryableFailure] is set. */
public fun OutboxSyncReport.toOutboxWorkOutcome(): OutboxWorkOutcome =
    if (retryableFailure != null) OutboxWorkOutcome.RETRY else OutboxWorkOutcome.SUCCESS

/** Adapts an [OutboxSyncer] into an [OutboxWorkHandler]. */
public fun OutboxSyncer.asWorkHandler(): OutboxWorkHandler = OutboxWorkHandler { syncOnce().toOutboxWorkOutcome() }

/**
 * Process-wide bridge invoked by platform workers (e.g. Android `OutboxSyncWorker`) so worker
 * modules stay decoupled from app DI graphs and persistence implementations.
 */
public object OutboxWorkBridge {
    @Volatile
    public var handler: OutboxWorkHandler? = null

    public suspend fun runOnce(): OutboxWorkOutcome {
        val active = handler ?: return OutboxWorkOutcome.SUCCESS
        return active.run()
    }

    public fun clear() {
        handler = null
    }
}
