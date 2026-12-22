package dev.ralva.shared

/** Outcome of [ServerUrl.normalize]: a canonical base URL or a user-facing reason. */
public sealed interface ServerUrlResult {
    public data class Ok(
        public val url: String,
    ) : ServerUrlResult

    public data class Invalid(
        public val reason: String,
    ) : ServerUrlResult
}

/**
 * Pure normaliser for the server (host) field shared by self-hosted Ralva apps.
 *
 * Trims, adds `https://` when the scheme is missing, rejects `http://` unless cleartext is allowed (debug builds),
 * requires a host, lowercases scheme and host, and drops the query, the fragment and trailing slashes. A path
 * prefix (a reverse proxy mounting the API under a sub-path) and an explicit port are kept.
 */
public object ServerUrl {
    public const val REASON_EMPTY: String = "Escribe la dirección de tu servidor"
    public const val REASON_MISSING_HOST: String = "Falta el host del servidor"
    public const val REASON_INVALID: String = "La dirección del servidor no es válida"
    public const val REASON_SCHEME: String = "Solo se admiten direcciones https://"
    public const val REASON_CLEARTEXT: String = "Usa https:// para conectar con tu servidor"

    private const val HTTPS: String = "https"
    private const val HTTP: String = "http"
    private const val SCHEME_SEPARATOR: String = "://"
    private const val MAX_PORT: Int = 65_535
    private const val MAX_PORT_DIGITS: Int = 5
    private const val MIN_IPV6_COLONS: Int = 2

    public fun normalize(
        input: String,
        allowCleartext: Boolean = false,
    ): ServerUrlResult {
        val trimmed = input.trim()
        return when {
            trimmed.isEmpty() -> {
                ServerUrlResult.Invalid(REASON_EMPTY)
            }

            trimmed.any { it.isWhitespace() } -> {
                ServerUrlResult.Invalid(REASON_INVALID)
            }

            else -> {
                splitScheme(trimmed)?.let { (scheme, rest) -> build(scheme, rest, allowCleartext) }
                    ?: ServerUrlResult.Invalid(REASON_SCHEME)
            }
        }
    }

    private fun build(
        scheme: String,
        rest: String,
        allowCleartext: Boolean,
    ): ServerUrlResult {
        val withoutQuery = rest.substringBefore('#').substringBefore('?')
        val slash = withoutQuery.indexOf('/')
        val authorityText = if (slash < 0) withoutQuery else withoutQuery.substring(0, slash)
        val path = if (slash < 0) "" else withoutQuery.substring(slash).trimEnd('/')
        return when {
            authorityText.isEmpty() -> {
                ServerUrlResult.Invalid(REASON_MISSING_HOST)
            }

            else -> {
                parseAuthority(authorityText)?.let { authority ->
                    when {
                        scheme == HTTP && !allowCleartext -> {
                            ServerUrlResult.Invalid(REASON_CLEARTEXT)
                        }

                        else -> {
                            val port = authority.port?.let { ":$it" }.orEmpty()
                            ServerUrlResult.Ok("$scheme$SCHEME_SEPARATOR${authority.host}$port$path")
                        }
                    }
                } ?: ServerUrlResult.Invalid(REASON_INVALID)
            }
        }
    }

    /** `(scheme, remainder)`, defaulting to https; null when an explicit scheme is not http(s). */
    private fun splitScheme(text: String): Pair<String, String>? {
        val index = text.indexOf(SCHEME_SEPARATOR)
        return if (index < 0) {
            HTTPS to text
        } else {
            val scheme = text.substring(0, index).lowercase()
            if (scheme == HTTP || scheme == HTTPS) {
                scheme to text.substring(index + SCHEME_SEPARATOR.length)
            } else {
                null
            }
        }
    }

    private class Authority(
        val host: String,
        val port: String?,
    )

    private fun parseAuthority(text: String): Authority? {
        val bracketed = text.startsWith('[')
        val parts =
            if (text.contains('@')) {
                null
            } else if (bracketed) {
                splitBracketed(text)
            } else {
                splitPlain(text)
            }
        val host = parts?.first?.lowercase()
        val port = parts?.second
        val hostOk = host != null && if (bracketed) isIpv6(host) else isHostname(host)
        val portOk = port == null || isPort(port)
        return when {
            parts == null -> null
            host == null -> null
            else -> if (hostOk && portOk) Authority(host, port) else null
        }
    }

    private fun splitBracketed(text: String): Pair<String, String?>? {
        val end = text.indexOf(']')
        val tail = if (end < 0) null else text.substring(end + 1)
        return when {
            tail == null -> null
            tail.isEmpty() -> text to null
            tail.startsWith(':') -> text.substring(0, end + 1) to tail.substring(1)
            else -> null
        }
    }

    private fun splitPlain(text: String): Pair<String, String?>? =
        when (text.count { it == ':' }) {
            0 -> text to null
            1 -> text.substringBefore(':') to text.substringAfter(':')
            else -> null
        }

    private fun isHostname(host: String): Boolean =
        host.isNotEmpty() &&
            host.all { it in 'a'..'z' || it in '0'..'9' || it == '-' || it == '.' } &&
            !host.contains("..") &&
            host.first() != '.' &&
            host.last() != '.' &&
            host.first() != '-' &&
            host.last() != '-'

    private fun isIpv6(host: String): Boolean {
        val inner = host.removePrefix("[").removeSuffix("]")
        val allowed = inner.all { it in 'a'..'f' || it in '0'..'9' || it == ':' || it == '.' }
        return allowed && inner.count { it == ':' } >= MIN_IPV6_COLONS
    }

    private fun isPort(text: String): Boolean {
        if (text.isEmpty() || !text.all { it in '0'..'9' } || text.length > MAX_PORT_DIGITS) return false
        return text.toInt() in 1..MAX_PORT
    }
}
