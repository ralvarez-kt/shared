package dev.ralva.shared

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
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
    private const val HTTP_NOT_FOUND = 404
    private const val HTTP_CONFLICT = 409
    private const val HTTP_UNPROCESSABLE_ENTITY = 422
    private const val HTTP_TOO_MANY_REQUESTS = 429

    /** Converts a non-2xx HTTP response body and headers into a domain [AppError]. */
    public fun parse(
        statusCode: Int,
        rawBody: String?,
        retryAfterHeader: String? = null,
    ): AppError {
        val obj = parseObjectOrNull(rawBody)
        val detail = obj?.string("detail")
        val referenceId = obj?.string("reference") ?: obj?.string("request_id")

        return when (statusCode) {
            HTTP_UNAUTHORIZED -> AppError.Unauthorized
            HTTP_FORBIDDEN -> AppError.Forbidden
            HTTP_NOT_FOUND -> AppError.NotFound(detail = detail)
            HTTP_BAD_REQUEST, HTTP_UNPROCESSABLE_ENTITY -> AppError.Validation(extractFieldErrors(obj, detail))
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

    private fun JsonObject.string(key: String): String? =
        (get(key) as? JsonPrimitive)?.contentOrNull?.takeIf { it.isNotBlank() && it != "null" }

    private fun extractFieldErrors(
        obj: JsonObject?,
        detail: String?,
    ): Map<String, String> {
        val fields = mutableMapOf<String, String>()
        when (val errors = obj?.get("errors")) {
            is JsonObject -> {
                errors.forEach { (key, value) ->
                    fields[key] = runCatching { value.jsonPrimitive.content }.getOrElse { value.toString() }
                }
            }

            is JsonArray -> {
                errors.forEach { element ->
                    val item = element as? JsonObject ?: return@forEach
                    val pointer = item.string("pointer")?.takeIf { it.isNotBlank() } ?: "request"
                    val message = item.string("detail") ?: item.string("title")
                    if (!message.isNullOrBlank()) fields.putIfAbsent(pointer, message)
                }
            }

            else -> {}
        }
        if (fields.isEmpty() && !detail.isNullOrBlank()) {
            fields["request"] = detail
        }
        return fields
    }
}
