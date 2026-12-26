package dev.ralva.shared.ktor

import dev.ralva.shared.AppError

/** Maps platform-specific unchecked transport exceptions (such as JVM DNS failures) to [AppError]. */
internal expect fun mapPlatformError(error: Throwable): AppError?
