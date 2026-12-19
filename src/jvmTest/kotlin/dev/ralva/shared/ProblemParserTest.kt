package dev.ralva.shared

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

internal class ProblemParserTest {
    @Test
    fun mapsStatusCodesAndFieldErrors() {
        assertIs<AppError.Unauthorized>(ProblemParser.parse(401, null))
        assertIs<AppError.Forbidden>(ProblemParser.parse(403, null))
        assertIs<AppError.Conflict>(ProblemParser.parse(409, """{"detail":"stale version"}"""))

        val limited = assertIs<AppError.RateLimited>(ProblemParser.parse(429, null, retryAfterHeader = "30"))
        assertEquals(30L, limited.retryAfterSeconds)

        val validation =
            assertIs<AppError.Validation>(
                ProblemParser.parse(400, """{"detail":"bad input","errors":{"amount":"must be positive"}}"""),
            )
        assertEquals("must be positive", validation.fields["amount"])

        val server = assertIs<AppError.Server>(ProblemParser.parse(503, """{"reference":"req-123"}"""))
        assertEquals("req-123", server.referenceId)
    }
}
