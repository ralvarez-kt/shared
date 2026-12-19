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
