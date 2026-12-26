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
private val ProblemJson =
    Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        encodeDefaults = false
        explicitNulls = false
    }

public object ProblemParser {
    /** Converts a non-2xx HTTP response body and headers into a domain [AppError]. */
    public fun parse(
        statusCode: Int,
        rawBody: String?,
        retryAfterHeader: String? = null,
    ): AppError {
        val obj = parseObjectOrNull(rawBody)
        val detail = obj?.string(ProblemFields.DETAIL)
        val referenceId =
            obj?.string(ProblemFields.REFERENCE)
                ?: obj?.string(ProblemFields.REQUEST_ID)
                ?: obj?.string(ProblemFields.CORRELATION_ID)

        return when (statusCode) {
            HttpStatus.UNAUTHORIZED -> AppError.Unauthorized

            HttpStatus.FORBIDDEN -> AppError.Forbidden

            HttpStatus.NOT_FOUND -> AppError.NotFound(detail = detail)

            HttpStatus.BAD_REQUEST,
            HttpStatus.UNPROCESSABLE_ENTITY,
            -> AppError.Validation(extractFieldErrors(obj, detail))

            HttpStatus.CONFLICT -> AppError.Conflict(detail = detail)

            HttpStatus.TOO_MANY_REQUESTS -> AppError.RateLimited(retryAfterHeader?.toLongOrNull())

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
        when (val errors = obj?.get(ProblemFields.ERRORS)) {
            is JsonObject -> {
                errors.forEach { (key, value) ->
                    fields[key] = runCatching { value.jsonPrimitive.content }.getOrElse { value.toString() }
                }
            }

            is JsonArray -> {
                errors.forEach { element ->
                    val item = element as? JsonObject ?: return@forEach
                    val pointer =
                        item.string(ProblemFields.POINTER)?.takeIf { it.isNotBlank() }
                            ?: ProblemFields.FALLBACK_FIELD
                    val message = item.string(ProblemFields.DETAIL) ?: item.string(ProblemFields.TITLE)
                    if (!message.isNullOrBlank()) fields.putIfAbsent(pointer, message)
                }
            }

            else -> {}
        }
        if (fields.isEmpty() && !detail.isNullOrBlank()) {
            fields[ProblemFields.FALLBACK_FIELD] = detail
        }
        return fields
    }
}
