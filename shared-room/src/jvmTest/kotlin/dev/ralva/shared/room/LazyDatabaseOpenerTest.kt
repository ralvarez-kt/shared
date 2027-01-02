package dev.ralva.shared.room

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotSame
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

internal class LazyDatabaseOpenerTest {
    @Test
    fun concurrentGetCallsOpenDatabaseExactlyOnce() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            val openCount = AtomicInteger(0)
            val opener =
                LazyDatabaseOpener(dispatcher = dispatcher) {
                    delay(10L)
                    "db-${openCount.incrementAndGet()}"
                }

            assertNull(opener.peek())
            val results = (1..8).map { async { opener.get() } }.awaitAll()

            assertEquals(1, openCount.get())
            assertEquals("db-1", opener.peek())
            assertTrue(results.all { it == "db-1" })
            assertSame(opener.get(), results.first())
        }

    @Test
    fun failedOpenIsNotCachedAndSubsequentCallRetries() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            val attempts = AtomicInteger(0)
            val opener =
                LazyDatabaseOpener(dispatcher = dispatcher) {
                    if (attempts.incrementAndGet() == 1) {
                        error("keystore timeout")
                    }
                    "recovered"
                }

            assertFailsWith<IllegalStateException> { opener.get() }
            assertNull(opener.peek())
            assertEquals("recovered", opener.get())
            assertEquals(2, attempts.get())
        }

    @Test
    fun cancellationExceptionPropagatesWithoutCaching() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            val opener =
                LazyDatabaseOpener<String>(dispatcher = dispatcher) {
                    throw CancellationException("cancelled")
                }

            assertFailsWith<CancellationException> { opener.get() }
            assertNull(opener.peek())
        }

    @Test
    fun withZeroedDatabaseKeyCopyLoadsLibraryPassesCopyAndZeroesOriginal() =
        runTest {
            val events = mutableListOf<String>()
            val originalKey = byteArrayOf(1, 2, 3, 4)
            lateinit var passedCopy: ByteArray

            val result =
                withZeroedDatabaseKeyCopy(
                    loadLibrary = { events += "loadLibrary" },
                    loadKey = {
                        events += "loadKey"
                        originalKey
                    },
                    block = { keyCopy ->
                        events += "block"
                        passedCopy = keyCopy
                        "factory"
                    },
                )

            assertEquals("factory", result)
            assertEquals(listOf("loadLibrary", "loadKey", "block"), events)
            assertNotSame(originalKey, passedCopy)
            assertContentEquals(byteArrayOf(1, 2, 3, 4), passedCopy)
            assertContentEquals(byteArrayOf(0, 0, 0, 0), originalKey)
        }

    @Test
    fun withZeroedDatabaseKeyCopyZeroesOriginalWhenBlockThrows() =
        runTest {
            val originalKey = byteArrayOf(9, 8, 7, 6)

            assertFailsWith<IllegalStateException> {
                withZeroedDatabaseKeyCopy(
                    loadLibrary = {},
                    loadKey = { originalKey },
                    block = { error("boom") },
                )
            }

            assertContentEquals(byteArrayOf(0, 0, 0, 0), originalKey)
        }
}
