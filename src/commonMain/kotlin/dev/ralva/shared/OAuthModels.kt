package dev.ralva.shared

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Pending RFC 8252 + PKCE S256 authorization session persisted across Custom Tab handoff. */
public data class PkceSession(
    public val state: String,
    public val codeVerifier: String,
    public val codeChallenge: String,
    public val issuerUrl: String,
    public val resourceUrl: String,
    public val redirectUri: String,
)

/** OAuth 2.1 token pair returned by `/oauth/token`. */
@Serializable
public data class OAuthTokenResponse(
    @SerialName("access_token")
    public val accessToken: String,
    @SerialName("token_type")
    public val tokenType: String = "Bearer",
    @SerialName("expires_in")
    public val expiresIn: Long = 0L,
    @SerialName("refresh_token")
    public val refreshToken: String? = null,
    @SerialName("scope")
    public val scope: String? = null,
)
