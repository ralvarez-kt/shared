package dev.ralva.shared

/**
 * Typed error surface mapped from RFC 9457 Problem+JSON responses and transport failures.
 */
public sealed interface AppError {
    /** Connectivity, timeout, or DNS failure reaching the backend. */
    public data class Network(
        public val cause: Throwable? = null,
    ) : AppError

    /** Session is missing, expired, or rejected with HTTP 401. */
    public data object Unauthorized : AppError

    /** Caller lacks permission for the requested action (HTTP 403). */
    public data object Forbidden : AppError

    /** Requested resource does not exist (HTTP 404). */
    public data class NotFound(
        public val detail: String? = null,
    ) : AppError

    /** Server rejected input with field-level validation messages (HTTP 400). */
    public data class Validation(
        public val fields: Map<String, String>,
    ) : AppError

    /** Resource state conflicted with the request (HTTP 409). */
    public data class Conflict(
        public val detail: String? = null,
    ) : AppError

    /** Server throttled the caller (HTTP 429), optionally reporting `Retry-After` in seconds. */
    public data class RateLimited(
        public val retryAfterSeconds: Long? = null,
    ) : AppError

    /** Unexpected server failure (HTTP 5xx), carrying an optional correlation reference id. */
    public data class Server(
        public val statusCode: Int,
        public val referenceId: String? = null,
    ) : AppError
}

/**
 * Outcome wrapper for expected domain and transport failures.
 */
public sealed interface AppResult<out T> {
    /** Successful operation carrying [value]. */
    public data class Success<out T>(
        public val value: T,
    ) : AppResult<T>

    /** Expected failure carrying a typed [AppError]. */
    public data class Failure(
        public val error: AppError,
    ) : AppResult<Nothing>
}
