package dev.ralva.shared

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

internal class ServerUrlTest {
    private fun ok(
        input: String,
        allowCleartext: Boolean = false,
    ): String {
        val result = ServerUrl.normalize(input, allowCleartext)
        assertTrue(result is ServerUrlResult.Ok, "expected Ok for '$input' but was $result")
        return result.url
    }

    private fun invalid(
        input: String,
        allowCleartext: Boolean = false,
    ): String {
        val result = ServerUrl.normalize(input, allowCleartext)
        assertTrue(result is ServerUrlResult.Invalid, "expected Invalid for '$input' but was $result")
        return result.reason
    }

    @Test
    fun addsHttpsWhenSchemeIsMissing() {
        assertEquals("https://gym.ralva.app", ok("gym.ralva.app"))
        assertEquals("https://gym.ralva.app:8443", ok("gym.ralva.app:8443"))
    }

    @Test
    fun trimsWhitespaceAroundTheInput() {
        assertEquals("https://gym.ralva.app", ok("  https://gym.ralva.app \n"))
    }

    @Test
    fun lowercasesSchemeAndHostButKeepsPathCase() {
        assertEquals("https://gym.ralva.app/Gym", ok("HTTPS://GYM.Ralva.APP/Gym"))
    }

    @Test
    fun stripsTrailingSlashesQueryAndFragment() {
        assertEquals("https://gym.ralva.app", ok("https://gym.ralva.app/"))
        assertEquals("https://gym.ralva.app", ok("https://gym.ralva.app///"))
        assertEquals("https://gym.ralva.app", ok("https://gym.ralva.app/?x=1#top"))
        assertEquals("https://gym.ralva.app", ok("https://gym.ralva.app?x=1"))
        assertEquals("https://gym.ralva.app", ok("https://gym.ralva.app#frag"))
        assertEquals("https://gym.ralva.app/api", ok("https://gym.ralva.app/api/?a=b"))
    }

    @Test
    fun keepsPortAndPathPrefix() {
        assertEquals("https://gym.ralva.app:8443/gym", ok("https://gym.ralva.app:8443/gym/"))
    }

    @Test
    fun rejectsCleartextByDefault() {
        assertEquals(ServerUrl.REASON_CLEARTEXT, invalid("http://gym.ralva.app"))
        assertEquals(ServerUrl.REASON_CLEARTEXT, invalid("HTTP://gym.ralva.app"))
    }

    @Test
    fun allowsCleartextWhenEnabled() {
        assertEquals("http://10.0.2.2:8080", ok("http://10.0.2.2:8080/", allowCleartext = true))
        assertEquals("http://localhost:40041", ok("http://localhost:40041", allowCleartext = true))
        assertEquals("https://gym.ralva.app", ok("https://gym.ralva.app", allowCleartext = true))
    }

    @Test
    fun rejectsBlankAndMalformedInput() {
        assertEquals(ServerUrl.REASON_EMPTY, invalid(""))
        assertEquals(ServerUrl.REASON_EMPTY, invalid("   "))
        assertEquals(ServerUrl.REASON_MISSING_HOST, invalid("https://"))
        assertEquals(ServerUrl.REASON_MISSING_HOST, invalid("https:///path"))
        assertEquals(ServerUrl.REASON_MISSING_HOST, invalid("/only/a/path"))
        assertEquals(ServerUrl.REASON_SCHEME, invalid("ftp://gym.ralva.app"))
        assertEquals(ServerUrl.REASON_SCHEME, invalid("javascript://gym.ralva.app"))
        assertEquals(ServerUrl.REASON_SCHEME, invalid("://gym.ralva.app"))
        assertEquals(ServerUrl.REASON_INVALID, invalid("gym ralva.app"))
        assertEquals(ServerUrl.REASON_INVALID, invalid("https://user:pass@gym.ralva.app"))
    }

    @Test
    fun rejectsMalformedHostsAndPorts() {
        listOf(
            ".gym.ralva.app",
            "gym.ralva.app.",
            "gym..ralva.app",
            "-gym.app",
            "gym.app-",
            "gym_ralva.app",
            "gym!.app",
            "gym.ralva.app:",
            "gym.ralva.app:0",
            "gym.ralva.app:65536",
            "gym.ralva.app:80a",
            "gym.ralva.app:1:2",
        ).forEach { assertEquals(ServerUrl.REASON_INVALID, invalid(it), it) }
    }

    @Test
    fun acceptsPortsAndBracketedIpv6() {
        assertEquals("https://gym.ralva.app:65535", ok("gym.ralva.app:65535"))
        assertEquals("https://[::1]:8443", ok("https://[::1]:8443/"))
        assertEquals("http://[fe80::1]", ok("http://[FE80::1]", allowCleartext = true))
        assertEquals(ServerUrl.REASON_INVALID, invalid("https://[::1"))
        assertEquals(ServerUrl.REASON_INVALID, invalid("https://[gym]"))
        assertEquals(ServerUrl.REASON_INVALID, invalid("https://[::1]x"))
    }

    @Test
    fun normalizeIsIdempotent() {
        val once = ok("  GYM.ralva.app:8443/gym/?x=1 ")
        assertEquals(once, ok(once))
    }
}
