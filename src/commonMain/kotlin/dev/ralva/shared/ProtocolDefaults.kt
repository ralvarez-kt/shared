package dev.ralva.shared

/** Protocol-level OAuth 2.1 constants reusable across RalvaPass client apps. */
public object OAuthProtocol {
    public const val BEARER_PREFIX: String = "Bearer "
    public const val AUTHORIZE_PATH: String = "/oauth/authorize"
    public const val TOKEN_PATH: String = "/oauth/token"
    public const val REVOKE_PATH: String = "/oauth/revoke"
    public const val CODE_CHALLENGE_METHOD: String = "S256"
    public const val RESPONSE_TYPE_CODE: String = "code"
    public const val GRANT_AUTHORIZATION_CODE: String = "authorization_code"
    public const val GRANT_REFRESH_TOKEN: String = "refresh_token"
}

/** Shared HTTP client timeout defaults. */
public object NetworkDefaults {
    public const val TIMEOUT_MILLIS: Long = 20_000L
}

/** Shared HTTP status code constants across network clients and parsers. */
public object HttpStatus {
    public const val OK_RANGE_START: Int = 200
    public const val OK_RANGE_END: Int = 299
    public const val BAD_REQUEST: Int = 400
    public const val UNAUTHORIZED: Int = 401
    public const val FORBIDDEN: Int = 403
    public const val NOT_FOUND: Int = 404
    public const val CONFLICT: Int = 409
    public const val PRECONDITION_FAILED: Int = 412
    public const val UNPROCESSABLE_ENTITY: Int = 422
    public const val TOO_MANY_REQUESTS: Int = 429
    public const val INTERNAL_SERVER_ERROR: Int = 500
}

/** RFC 9457 Problem+JSON field names recognized by [ProblemParser]. */
public object ProblemFields {
    public const val DETAIL: String = "detail"
    public const val REFERENCE: String = "reference"
    public const val REQUEST_ID: String = "request_id"
    public const val CORRELATION_ID: String = "correlation_id"
    public const val ERRORS: String = "errors"
    public const val POINTER: String = "pointer"
    public const val TITLE: String = "title"
    public const val FALLBACK_FIELD: String = "request"
}
