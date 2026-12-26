package dev.ralva.shared.ktor

import dev.ralva.shared.AppError
import java.nio.channels.UnresolvedAddressException

internal actual fun mapPlatformError(error: Throwable): AppError? =
    if (error is UnresolvedAddressException) AppError.Network(error) else null
