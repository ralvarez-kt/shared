package dev.ralva.shared.room

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlin.concurrent.Volatile

/**
 * Thread-safe, coroutine-friendly lazy initializer for encrypted Room databases so slow OEM
 * Keystores cannot block app startup or trigger ANRs.
 *
 * Failures are never cached; the next [get] call retries [open].
 */
public class LazyDatabaseOpener<T : Any>(
    private val dispatcher: CoroutineDispatcher,
    private val open: suspend () -> T,
) {
    private val mutex = Mutex()

    @Volatile
    private var instance: T? = null

    /** Returns the opened database instance, opening it once on [dispatcher]. */
    public suspend fun get(): T {
        instance?.let { return it }
        return mutex.withLock {
            instance ?: withContext(dispatcher) {
                open().also { instance = it }
            }
        }
    }

    /** Returns the cached database instance if already opened, or `null` otherwise. */
    public fun peek(): T? = instance
}

/**
 * Passes a defensive copy of [key] to [block] and zeroes [key] in a `finally` block regardless
 * of success or failure.
 */
public suspend fun <R> withZeroedDatabaseKeyCopy(
    loadLibrary: () -> Unit,
    loadKey: suspend () -> ByteArray,
    block: (ByteArray) -> R,
): R {
    loadLibrary()
    val key = loadKey()
    return try {
        block(key.copyOf())
    } finally {
        key.fill(0)
    }
}
