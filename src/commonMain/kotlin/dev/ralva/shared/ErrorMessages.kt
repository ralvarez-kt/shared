package dev.ralva.shared

/** User-facing messages for typed [AppError] values. */
public fun AppError.toMessage(): String =
    when (this) {
        is AppError.Network -> {
            "Can't reach the server. Check your connection and address."
        }

        AppError.Unauthorized -> {
            "Your session expired. Sign in again."
        }

        AppError.Forbidden -> {
            "You don't have permission for this action."
        }

        is AppError.Validation -> {
            fields.values.firstOrNull() ?: "Check the highlighted fields."
        }

        is AppError.Conflict -> {
            detail ?: "This record changed on the server. Reload and retry."
        }

        is AppError.RateLimited -> {
            retryAfterSeconds?.let { "Too many attempts. Retry in ${it}s." }
                ?: "Too many attempts. Please wait."
        }

        is AppError.Server -> {
            referenceId?.let { "Server error ($statusCode). Ref: $it" }
                ?: "Server error ($statusCode)."
        }
    }
