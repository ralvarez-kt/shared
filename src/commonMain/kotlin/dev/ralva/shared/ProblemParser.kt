package dev.ralva.shared

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * Maps HTTP error codes and RFC 9457 Problem+JSON payloads into typed [AppError] values.
 */
private val ProblemJson = Json { ignoreUnknownKeys = true }

public object ProblemParser {
    private const val HTTP_BAD_REQUEST = 400
    private const val HTTP_UNAUTHORIZED = 401
    private const val HTTP_FORBIDDEN = 403
    private const val HTTP_CONFLICT = 409
    private const val HTTP_TOO_MANY_REQUESTS = 429

    /** Converts a non-2xx HTTP response body and headers into a domain [AppError]. */
    public fun parse(
        statusCode: Int,
        rawBody: String?,
        retryAfterHeader: String? = null,
    ): AppError {
        val obj = parseObjectOrNull(rawBody)
        val detail = obj?.get("detail")?.jsonPrimitive?.contentOrNull
        val referenceId =
            obj?.get("reference")?.jsonPrimitive?.contentOrNull
                ?: obj?.get("request_id")?.jsonPrimitive?.contentOrNull

        return when (statusCode) {
            HTTP_UNAUTHORIZED -> AppError.Unauthorized
            HTTP_FORBIDDEN -> AppError.Forbidden
            HTTP_BAD_REQUEST -> AppError.Validation(extractFieldErrors(obj, detail))
            HTTP_CONFLICT -> AppError.Conflict(detail = detail)
            HTTP_TOO_MANY_REQUESTS -> AppError.RateLimited(retryAfterHeader?.toLongOrNull())
            else -> AppError.Server(statusCode = statusCode, referenceId = referenceId)
        }
    }

    private fun parseObjectOrNull(rawBody: String?): JsonObject? {
        if (rawBody.isNullOrBlank()) return null
        return try {
            ProblemJson.parseToJsonElement(rawBody).jsonObject
        } catch (_: IllegalArgumentException) {
            null
        } catch (_: Exception) {
            null
        }
    }

    private fun extractFieldErrors(
        obj: JsonObject?,
        detail: String?,
    ): Map<String, String> {
        val fields = mutableMapOf<String, String>()
        val errorsObj = runCatching { obj?.get("errors")?.jsonObject }.getOrNull()
        errorsObj?.forEach { (key, value) ->
            fields[key] = runCatching { value.jsonPrimitive.content }.getOrElse { value.toString() }
        }
        if (fields.isEmpty() && !detail.isNullOrBlank()) {
            fields["_"] = detail
        }
        return fields
    }
}
