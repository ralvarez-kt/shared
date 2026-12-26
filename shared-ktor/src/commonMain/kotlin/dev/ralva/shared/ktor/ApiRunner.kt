package dev.ralva.shared.ktor

import dev.ralva.shared.AppError
import dev.ralva.shared.AppResult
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
    /** Runs [block] on [ioDispatcher], decodes successful responses with [decode], and wraps failures. */
    public suspend fun <T : Any> call(
        block: suspend () -> HttpResponse,
        decode: suspend (HttpResponse) -> T,
    ): AppResult<T> =
        withContext(ioDispatcher) {
            try {
                val response = block()
                if (response.status.isSuccess()) {
                    AppResult.Success(decode(response))
                } else {
                    val retryAfter = response.headers["Retry-After"]
                    AppResult.Failure(
                        ProblemParser.parse(
                            statusCode = response.status.value,
                            rawBody = response.bodyAsText(),
                            retryAfterHeader = retryAfter,
                        ),
                    )
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (unexpected: NoTransformationFoundException) {
                AppResult.Failure(
                    AppError.Server(
                        statusCode = HTTP_INTERNAL,
                        referenceId = unexpected.message.lineSequence().firstOrNull(),
                    ),
                )
            } catch (conversion: ContentConvertException) {
                AppResult.Failure(
                    AppError.Server(
                        statusCode = HTTP_INTERNAL,
                        referenceId = conversion.message,
                    ),
                )
            } catch (serialization: SerializationException) {
                AppResult.Failure(
                    AppError.Server(
                        statusCode = HTTP_INTERNAL,
                        referenceId = serialization.message,
                    ),
                )
            } catch (io: IOException) {
                AppResult.Failure(AppError.Network(io))
            }
        }

    /** Convenience overload for endpoints where only success/failure matters. */
    public suspend fun callUnit(block: suspend () -> HttpResponse): AppResult<Unit> = call(block = block, decode = { })

    private companion object {
        const val HTTP_INTERNAL = 500
    }
}
