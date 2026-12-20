package com.gepetto.funhouse.network

import com.funhouse.shared.common.models.DEFAULT_GAME_PORT
import com.funhouse.shared.common.network.WebConnectionParser
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class WebConnectionParserTest {

    @Test
    fun testParseIpAndPort() {
        val result = WebConnectionParser.parseQueryString("?ip=192.168.1.50&port=8082")
        assertEquals("192.168.1.50", result.ip)
        assertEquals(8082, result.port)
        assertTrue(result.hasAddress)
        assertEquals(8082, result.effectivePort())
    }

    @Test
    fun testParseIpWithoutPortUsesDefaultEffectivePort() {
        val result = WebConnectionParser.parseQueryString("?ip=192.168.1.50")
        assertEquals("192.168.1.50", result.ip)
        assertNull(result.port)
        assertTrue(result.hasAddress)
        assertEquals(DEFAULT_GAME_PORT, result.effectivePort())
    }

    @Test
    fun testParseHostWithPort() {
        val result = WebConnectionParser.parseQueryString("?host=192.168.1.50:9000")
        assertEquals("192.168.1.50", result.ip)
        assertEquals(9000, result.port)
    }

    @Test
    fun testParseLocalMdnsHostnameAndLowercaseNormalization() {
        val r1 = WebConnectionParser.parseQueryString("?server=myhost.local&port=8085")
        assertEquals("myhost.local", r1.ip)
        assertEquals(8085, r1.port)

        val r2 = WebConnectionParser.parseQueryString("?server=MyHost.LOCAL")
        assertEquals("myhost.local", r2.ip)
        assertNull(r2.port)
    }

    @Test
    fun testParseShorthandLocalhostWithPort() {
        val result = WebConnectionParser.parseQueryString("?localhost:8082")
        assertEquals("localhost", result.ip)
        assertEquals(8082, result.port)
    }

    @Test
    fun testParseHashFragments() {
        val r1 = WebConnectionParser.parseLinkParameters(null, "#ip=192.168.1.50&port=8082")
        assertEquals("192.168.1.50", r1.ip)
        assertEquals(8082, r1.port)

        val r2 = WebConnectionParser.parseLinkParameters(null, "#?ip=192.168.1.50&port=8082")
        assertEquals("192.168.1.50", r2.ip)
        assertEquals(8082, r2.port)
    }

    @Test
    fun testSearchWinsOverHashForSameKey() {
        val result = WebConnectionParser.parseLinkParameters(
            search = "?ip=10.0.0.1&port=7000",
            hash = "#ip=10.0.0.2&port=9000"
        )
        assertEquals("10.0.0.1", result.ip)
        assertEquals(7000, result.port)
    }

    @Test
    fun testKeyPriorityAndDiscardedCandidatePortDoesNotLeak() {
        val r1 = WebConnectionParser.parseQueryString("?server=10.0.0.1&host=10.0.0.2&ip=10.0.0.3")
        assertEquals("10.0.0.3", r1.ip)
        assertNull(r1.port)

        val r2 = WebConnectionParser.parseQueryString("?server=10.0.0.3:9000&host=10.0.0.2")
        assertEquals("10.0.0.2", r2.ip)
        assertNull(r2.port)
    }

    @Test
    fun testExplicitPortOverridesAttachedPort() {
        val result = WebConnectionParser.parseQueryString("?ip=10.0.0.1:9000&port=8085")
        assertEquals("10.0.0.1", result.ip)
        assertEquals(8085, result.port)
    }

    @Test
    fun testPortOnlyParam() {
        val result = WebConnectionParser.parseQueryString("?port=9000")
        assertNull(result.ip)
        assertEquals(9000, result.port)
        assertFalse(result.hasAddress)
    }

    @Test
    fun testPercentEncodedValue() {
        val result = WebConnectionParser.parseQueryString("?ip=192.168.1.50%3A9000")
        assertEquals("192.168.1.50", result.ip)
        assertEquals(9000, result.port)
    }

    @Test
    fun testIpv4LeadingZeroNormalization() {
        val result = WebConnectionParser.parseQueryString("?ip=192.168.001.005")
        assertEquals("192.168.1.5", result.ip)
    }

    @Test
    fun testPlainHostNamesRejected() {
        assertNull(WebConnectionParser.parseQueryString("?ip=mypc").ip)
        assertNull(WebConnectionParser.parseQueryString("?ip=mypc.lan").ip)
    }

    @Test
    fun testInvalidInputsRejected() {
        val invalidHosts = listOf(
            "?ip=0.0.0.0",
            "?ip=999.1.1.1",
            "?ip=http://192.168.1.50",
            "?ip=[::1]",
            "?ip=10.0.0.1:0",
            "?ip=192.168.1.5%ZZ",
            "?ip=192.168.1.5%-1",
            "?ip=192.168.1.5%4",
            "",
            null
        )
        for (input in invalidHosts) {
            val result = WebConnectionParser.parseQueryString(input)
            assertNull(result.ip, "Expected null ip for input: $input")
            assertNull(result.port, "Expected null port for input: $input")
            assertFalse(result.hasAddress)
        }

        val invalidPorts = listOf("0", "70000", "+8082", "-1")
        for (badPort in invalidPorts) {
            val result = WebConnectionParser.parseQueryString("?ip=192.168.1.50&port=$badPort")
            assertEquals("192.168.1.50", result.ip)
            assertNull(result.port, "Expected null port for bad port: $badPort")
        }

        assertNull(WebConnectionParser.percentDecode("192.168.1.5%ZZ"))
        assertNull(WebConnectionParser.percentDecode("192.168.1.5%-1"))
        assertNull(WebConnectionParser.percentDecode("192.168.1.5%+1"))
        assertNull(WebConnectionParser.percentDecode("192.168.1.5%4"))
    }
}
