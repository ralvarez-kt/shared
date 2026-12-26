package dev.ralva.shared.ktor

import dev.ralva.shared.AppError
import dev.ralva.shared.AppResult
import dev.ralva.shared.HttpStatus
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.io.IOException
import java.nio.channels.UnresolvedAddressException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs

class ApiRunnerTest {
    private val runner = ApiRunner(Dispatchers.Unconfined)

    @Test
    fun returnsSuccessBodyOn2xx() =
        runBlocking {
            val client =
                HttpClient(
                    MockEngine {
                        respond(
                            content = "ok",
                            status = HttpStatusCode.OK,
                        )
                    },
                )
            val result = runner.call({ client.get("https://example.test/ok") }) { it.bodyAsText() }
            assertEquals(AppResult.Success("ok"), result)
            client.close()
        }

    @Test
    fun forwardsRetryAfterOn429() =
        runBlocking {
            val client =
                HttpClient(
                    MockEngine {
                        respond(
                            content = "slow down",
                            status = HttpStatusCode.TooManyRequests,
                            headers = headersOf(HttpHeaders.RetryAfter, "15"),
                        )
                    },
                )
            val result = runner.callUnit { client.get("https://example.test/limit") }
            val failure = assertIs<AppResult.Failure>(result)
            val error = assertIs<AppError.RateLimited>(failure.error)
            assertEquals(15L, error.retryAfterSeconds)
            client.close()
        }

    @Test
    fun mapsProblemJsonValidationErrorsOn422() =
        runBlocking {
            val client =
                HttpClient(
                    MockEngine {
                        respond(
                            content = """{"detail":"invalid email","errors":{"email":"bad format"}}""",
                            status = HttpStatusCode.UnprocessableEntity,
                            headers = headersOf(HttpHeaders.ContentType, "application/problem+json"),
                        )
                    },
                )
            val result = runner.callUnit { client.get("https://example.test/bad") }
            val failure = assertIs<AppResult.Failure>(result)
            val error = assertIs<AppError.Validation>(failure.error)
            assertEquals("bad format", error.fields["email"])
            client.close()
        }

    @Test
    fun rethrowsCancellationException() {
        assertFailsWith<CancellationException> {
            runBlocking {
                runner.callUnit { throw CancellationException("cancelled") }
            }
        }
    }

    @Test
    fun mapsIoExceptionToNetworkError() =
        runBlocking {
            val result = runner.callUnit { throw IOException("offline") }
            val failure = assertIs<AppResult.Failure>(result)
            assertIs<AppError.Network>(failure.error)
        }

    @Test
    fun mapsUnresolvedAddressExceptionToNetworkError() =
        runBlocking {
            val result = runner.callUnit { throw UnresolvedAddressException() }
            val failure = assertIs<AppResult.Failure>(result)
            assertIs<AppError.Network>(failure.error)
        }

    @Test
    fun executesCustomResponseWrapperAndExposesPreconditionFailedStatus() =
        runBlocking {
            assertEquals(412, HttpStatus.PRECONDITION_FAILED)
            val result =
                runner.execute(
                    block = { Pair(HttpStatus.PRECONDITION_FAILED, """{"detail":"stale"}""") },
                    isSuccess = { it.first in HttpStatus.OK_RANGE_START..HttpStatus.OK_RANGE_END },
                    decode = { it.second },
                    statusCode = { it.first },
                    rawBody = { it.second },
                    retryAfter = { null },
                )
            val failure = assertIs<AppResult.Failure>(result)
            val server = assertIs<AppError.Server>(failure.error)
            assertEquals(HttpStatus.PRECONDITION_FAILED, server.statusCode)
        }
}
