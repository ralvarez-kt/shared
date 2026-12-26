package dev.ralva.shared.ktor

import dev.ralva.shared.AppError
import dev.ralva.shared.AppResult
import dev.ralva.shared.HttpStatus
import dev.ralva.shared.ProblemParser
import io.ktor.client.call.NoTransformationFoundException
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import io.ktor.serialization.ContentConvertException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException

/**
 * Executes Ktor HTTP calls on [ioDispatcher], rethrows [CancellationException],
 * and maps non-2xx or transport errors into [AppResult.Failure] via [ProblemParser].
 */
public class ApiRunner(
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    /**
     * Runs [block] on [ioDispatcher] for any response wrapper [R] (plain Ktor [HttpResponse]
     * or a generated OpenAPI wrapper), mapping non-success responses and transport errors.
     */
    @Suppress("LongParameterList", "TooGenericExceptionCaught")
    public suspend fun <R, T : Any> execute(
        block: suspend () -> R,
        isSuccess: (R) -> Boolean,
        decode: suspend (R) -> T,
        statusCode: (R) -> Int,
        rawBody: suspend (R) -> String,
        retryAfter: (R) -> String?,
    ): AppResult<T> =
        withContext(ioDispatcher) {
            try {
                val response = block()
                if (isSuccess(response)) {
                    AppResult.Success(decode(response))
                } else {
                    AppResult.Failure(
                        ProblemParser.parse(
                            statusCode = statusCode(response),
                            rawBody = rawBody(response),
                            retryAfterHeader = retryAfter(response),
                        ),
                    )
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (unexpected: NoTransformationFoundException) {
                AppResult.Failure(
                    AppError.Server(
                        statusCode = HttpStatus.INTERNAL_SERVER_ERROR,
                        referenceId = unexpected.message.lineSequence().firstOrNull(),
                    ),
                )
            } catch (conversion: ContentConvertException) {
                AppResult.Failure(
                    AppError.Server(
                        statusCode = HttpStatus.INTERNAL_SERVER_ERROR,
                        referenceId = conversion.message,
                    ),
                )
            } catch (serialization: SerializationException) {
                AppResult.Failure(
                    AppError.Server(
                        statusCode = HttpStatus.INTERNAL_SERVER_ERROR,
                        referenceId = serialization.message,
                    ),
                )
            } catch (io: IOException) {
                AppResult.Failure(AppError.Network(io))
            } catch (error: Throwable) {
                mapPlatformError(error)?.let { AppResult.Failure(it) } ?: throw error
            }
        }

    /** Runs [block] on [ioDispatcher], decodes successful responses with [decode], and wraps failures. */
    public suspend fun <T : Any> call(
        block: suspend () -> HttpResponse,
        decode: suspend (HttpResponse) -> T,
    ): AppResult<T> =
        execute(
            block = block,
            isSuccess = { it.status.isSuccess() },
            decode = decode,
            statusCode = { it.status.value },
            rawBody = { it.bodyAsText() },
            retryAfter = { it.headers["Retry-After"] },
        )

    /** Convenience overload for endpoints where only success/failure matters. */
    public suspend fun callUnit(block: suspend () -> HttpResponse): AppResult<Unit> = call(block = block, decode = { })
}
