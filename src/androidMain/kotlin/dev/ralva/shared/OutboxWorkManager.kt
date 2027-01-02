package dev.ralva.shared

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.ListenableWorker
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit

/** Maps a platform-free [OutboxWorkOutcome] to a WorkManager [ListenableWorker.Result]. */
public fun OutboxWorkOutcome.toWorkResult(): ListenableWorker.Result =
    when (this) {
        OutboxWorkOutcome.SUCCESS -> ListenableWorker.Result.success()
        OutboxWorkOutcome.RETRY -> ListenableWorker.Result.retry()
    }

/** Maps a platform-free [OutboxWorkConflictPolicy] to WorkManager's [ExistingWorkPolicy]. */
public fun OutboxWorkConflictPolicy.toExistingWorkPolicy(): ExistingWorkPolicy =
    when (this) {
        OutboxWorkConflictPolicy.KEEP -> ExistingWorkPolicy.KEEP
        OutboxWorkConflictPolicy.REPLACE -> ExistingWorkPolicy.REPLACE
        OutboxWorkConflictPolicy.APPEND_OR_REPLACE -> ExistingWorkPolicy.APPEND_OR_REPLACE
    }

/** Connected WorkManager worker that delegates execution to [OutboxWorkBridge.runOnce]. */
public open class OutboxSyncWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result = OutboxWorkBridge.runOnce().toWorkResult()
}

/** WorkManager-backed [OutboxWorkScheduler] configured by [OutboxWorkConfig]. */
public class WorkManagerOutboxScheduler(
    context: Context,
    public val config: OutboxWorkConfig,
) : OutboxWorkScheduler {
    private val appContext: Context = context.applicationContext

    override fun enqueue() {
        val networkType =
            if (config.requiresUnmeteredNetwork) NetworkType.UNMETERED else NetworkType.CONNECTED
        val constraints =
            Constraints
                .Builder()
                .setRequiredNetworkType(networkType)
                .build()
        val request =
            OneTimeWorkRequestBuilder<OutboxSyncWorker>()
                .setConstraints(constraints)
                .setBackoffCriteria(
                    BackoffPolicy.EXPONENTIAL,
                    config.initialBackoffSeconds,
                    TimeUnit.SECONDS,
                ).build()
        WorkManager.getInstance(appContext).enqueueUniqueWork(
            config.uniqueWorkName,
            config.existingWorkPolicy.toExistingWorkPolicy(),
            request,
        )
    }

    override fun cancel() {
        WorkManager.getInstance(appContext).cancelUniqueWork(config.uniqueWorkName)
    }
}
