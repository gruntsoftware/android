package com.brainwallet.data.model

import com.brainwallet.data.source.response.GetLitecoinNodesResponse
import com.brainwallet.data.source.response.GetLitecoinNodesResponse.LitecoinNode
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ApiPeerTest {

    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    @Test
    fun `parses ipv4 host and port`() {
        assertEquals(ApiPeer("152.42.139.133", 9333, 1037), ApiPeer.parse("152.42.139.133:9333", 1037))
    }

    @Test
    fun `parses bracketed ipv6 host and port`() {
        assertEquals(ApiPeer("2001:db8::1", 9333, 1037), ApiPeer.parse("[2001:db8::1]:9333", 1037))
    }

    @Test
    fun `bare hosts get port 0 so core uses its standard port`() {
        assertEquals(ApiPeer("1.2.3.4", 0, 1037), ApiPeer.parse("1.2.3.4", 1037))
        assertEquals(ApiPeer("2001:db8::1", 0, 1037), ApiPeer.parse("2001:db8::1", 1037))
        assertEquals(ApiPeer("2001:db8::1", 0, 1037), ApiPeer.parse("[2001:db8::1]", 1037))
    }

    @Test
    fun `keeps flags wider than an int`() {
        assertEquals(25_166_925L, ApiPeer.parse("1.2.3.4:9333", 25_166_925L)?.services)
        assertEquals(1L shl 40, ApiPeer.parse("1.2.3.4:9333", 1L shl 40)?.services)
    }

    @Test
    fun `rejects malformed keys and missing flags`() {
        listOf(
            "", "   ", ":9333", "1.2.3.4:", "1.2.3.4:abc", "1.2.3.4:65536", "1.2.3.4:-1",
            "[]:9333", "[2001:db8::1]9333", "[2001:db8::1",
        ).forEach { assertNull(it, ApiPeer.parse(it, 1037)) }
        assertNull(ApiPeer.parse("1.2.3.4:9333", null))
        assertNull(ApiPeer.parse("1.2.3.4:9333", -1))
    }

    @Test
    fun `fromResponse skips bad entries and duplicates`() {
        val response = GetLitecoinNodesResponse(
            nodes = mapOf(
                "1.2.3.4:9333" to LitecoinNode(flags = 1037),
                " 1.2.3.4:9333" to LitecoinNode(flags = 1037),
                "5.6.7.8:9333" to LitecoinNode(flags = null),
                "garbage:port" to LitecoinNode(flags = 1037),
                "[2001:db8::1]:19333" to LitecoinNode(flags = 1101),
            )
        )

        assertEquals(
            listOf(ApiPeer("1.2.3.4", 9333, 1037), ApiPeer("2001:db8::1", 19333, 1101)),
            ApiPeer.fromResponse(response),
        )
    }

    @Test
    fun `decodes the nodes api response shape`() {
        val body = """
            {"count":2,"lastUpdated":"2026-11-28T15:00:15.776Z","nodes":{
              "152.42.139.133:9333":{"version":"/LitecoinCore:0.18.1/","country":"US","height":3220901,"flags":1037},
              "213.141.198.207:9333":{"version":"/LitecoinCore:0.21.4/","country":"ES","height":3220901,"flags":25166925,"extra":true}
            }}
        """.trimIndent()

        val peers = ApiPeer.fromResponse(json.decodeFromString(GetLitecoinNodesResponse.serializer(), body))

        assertEquals(
            setOf(ApiPeer("152.42.139.133", 9333, 1037), ApiPeer("213.141.198.207", 9333, 25_166_925)),
            peers.toSet(),
        )
    }

    @Test
    fun `decodes an empty response`() {
        val response = json.decodeFromString(GetLitecoinNodesResponse.serializer(), "{}")
        assertTrue(ApiPeer.fromResponse(response).isEmpty())
    }
}
