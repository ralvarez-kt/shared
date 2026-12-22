package dev.ralva.shared

private const val NETWORK_MESSAGE = "Can't reach the server. Check your connection and address."
private const val UNAUTHORIZED_MESSAGE = "Your session expired. Sign in again."
private const val FORBIDDEN_MESSAGE = "You don't have permission for this action."
private const val NOT_FOUND_MESSAGE = "The requested item was not found."
private const val VALIDATION_MESSAGE = "Check the highlighted fields."

/** User-facing messages for typed [AppError] values. */
public fun AppError.toMessage(): String =
    when (this) {
        is AppError.Network -> NETWORK_MESSAGE
        AppError.Unauthorized -> UNAUTHORIZED_MESSAGE
        AppError.Forbidden -> FORBIDDEN_MESSAGE
        is AppError.NotFound -> detail ?: NOT_FOUND_MESSAGE
        is AppError.Validation -> fields.values.firstOrNull() ?: VALIDATION_MESSAGE
        is AppError.Conflict -> conflictMessage(detail)
        is AppError.RateLimited -> rateLimitedMessage(retryAfterSeconds)
        is AppError.Server -> serverMessage(statusCode, referenceId)
    }

private fun conflictMessage(detail: String?): String = detail ?: "This record changed on the server. Reload and retry."

private fun rateLimitedMessage(retryAfterSeconds: Long?): String =
    retryAfterSeconds?.let { "Too many attempts. Retry in ${it}s." }
        ?: "Too many attempts. Please wait."

private fun serverMessage(
    statusCode: Int,
    referenceId: String?,
): String =
    referenceId?.let { "Server error ($statusCode). Ref: $it" }
        ?: "Server error ($statusCode)."
