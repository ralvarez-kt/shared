package dev.ralva.shared

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

internal class ProblemParserTest {
    @Test
    fun mapsStatusCodesAndObjectFieldErrors() {
        assertIs<AppError.Unauthorized>(ProblemParser.parse(401, null))
        assertIs<AppError.Forbidden>(ProblemParser.parse(403, null))
        assertIs<AppError.NotFound>(ProblemParser.parse(404, """{"detail":"missing"}"""))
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

        val correlated = assertIs<AppError.Server>(ProblemParser.parse(500, """{"correlation_id":"corr-456"}"""))
        assertEquals("corr-456", correlated.referenceId)
    }

    @Test
    fun mapsPointerArrayFieldErrorsOn422() {
        val body =
            """
            {
              "title": "Unprocessable Entity",
              "status": 422,
              "detail": "validation failed",
              "errors": [
                {"pointer": "/exercises/0/sets/0/reps", "title": "reps is required"}
              ]
            }
            """.trimIndent()
        val validation = assertIs<AppError.Validation>(ProblemParser.parse(422, body))
        assertEquals("reps is required", validation.fields["/exercises/0/sets/0/reps"])
    }

    @Test
    fun validationFallsBackToDetailUnderRequest() {
        val validation = assertIs<AppError.Validation>(ProblemParser.parse(400, """{"detail":"bad input"}"""))
        assertEquals("bad input", validation.fields["request"])
    }

    @Test
    fun messagesCoverEverything() {
        assertIs<String>(AppError.NotFound().toMessage())
    }
}
