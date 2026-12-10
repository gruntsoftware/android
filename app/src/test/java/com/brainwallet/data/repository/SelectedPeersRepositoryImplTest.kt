package com.brainwallet.data.repository

import com.brainwallet.data.model.ApiPeer
import com.brainwallet.data.repository.ApiPeersCacheRepository.Companion.CACHE_TTL_MILLIS
import com.brainwallet.data.repository.ApiPeersCacheRepository.Companion.FETCH_TIMEOUT_MILLIS
import com.brainwallet.data.repository.CompactFilterPeersRepositoryImpl.Companion.PREF_KEY_COMPACT_FILTER_API_PEERS
import com.brainwallet.data.repository.CompactFilterPeersRepositoryImpl.Companion.PREF_KEY_COMPACT_FILTER_API_PEERS_CACHED_AT
import com.brainwallet.data.repository.SelectedPeersRepositoryImpl.Companion.LEGACY_PREF_KEY_SELECTED_PEERS
import com.brainwallet.data.repository.SelectedPeersRepositoryImpl.Companion.PREF_KEY_API_PEERS
import com.brainwallet.data.repository.SelectedPeersRepositoryImpl.Companion.PREF_KEY_API_PEERS_CACHED_AT
import com.brainwallet.data.source.RemoteApiSource
import com.brainwallet.data.source.response.GetLitecoinNodesResponse
import com.brainwallet.data.source.response.GetLitecoinNodesResponse.LitecoinNode
import com.brainwallet.util.FakeSharedPreferences
import com.brainwallet.util.TimeProvider
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

class SelectedPeersRepositoryImplTest {

    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }
    private val remoteApiSource: RemoteApiSource = mockk()
    private lateinit var prefs: FakeSharedPreferences
    private var now = 1_000_000_000L
    private lateinit var repository: SelectedPeersRepositoryImpl

    private val freshResponse = GetLitecoinNodesResponse(
        nodes = mapOf("1.2.3.4:9333" to LitecoinNode(flags = 1037))
    )
    private val freshPeers = listOf(ApiPeer("1.2.3.4", 9333, 1037))
    private val cachedPeers = listOf(ApiPeer("9.9.9.9", 9333, 1101))

    @Before
    fun setUp() {
        prefs = FakeSharedPreferences()
        repository = SelectedPeersRepositoryImpl(remoteApiSource, prefs, json, TimeProvider { now })
    }

    private fun seedCache(peers: List<ApiPeer>, cachedAt: Long) {
        prefs.edit()
            .putString(PREF_KEY_API_PEERS, json.encodeToString(peers))
            .putLong(PREF_KEY_API_PEERS_CACHED_AT, cachedAt)
            .apply()
    }

    @Test
    fun `fresh cache is returned without calling the api`() = runTest {
        seedCache(cachedPeers, cachedAt = now - CACHE_TTL_MILLIS + 1)

        assertEquals(cachedPeers, repository.fetchSelectedPeers())
        coVerify(exactly = 0) { remoteApiSource.getLitecoinNodes() }
    }

    @Test
    fun `stale cache is refreshed from the api and rewritten`() = runTest {
        seedCache(cachedPeers, cachedAt = now - CACHE_TTL_MILLIS)
        prefs.edit().putStringSet(LEGACY_PREF_KEY_SELECTED_PEERS, mutableSetOf("1.1.1.1")).apply()
        coEvery { remoteApiSource.getLitecoinNodes() } returns freshResponse

        assertEquals(freshPeers, repository.fetchSelectedPeers())
        assertEquals(now, prefs.getLong(PREF_KEY_API_PEERS_CACHED_AT, 0))
        assertFalse(prefs.contains(LEGACY_PREF_KEY_SELECTED_PEERS))

        // the rewritten cache is now served without another request
        assertEquals(freshPeers, repository.fetchSelectedPeers())
        coVerify(exactly = 1) { remoteApiSource.getLitecoinNodes() }
    }

    @Test
    fun `cache timestamp in the future is treated as stale`() = runTest {
        seedCache(cachedPeers, cachedAt = now + 60_000)
        coEvery { remoteApiSource.getLitecoinNodes() } returns freshResponse

        assertEquals(freshPeers, repository.fetchSelectedPeers())
    }

    @Test
    fun `network failure falls back to the stale cache`() = runTest {
        seedCache(cachedPeers, cachedAt = 0)
        coEvery { remoteApiSource.getLitecoinNodes() } throws IOException("offline")

        assertEquals(cachedPeers, repository.fetchSelectedPeers())
        assertEquals(0L, prefs.getLong(PREF_KEY_API_PEERS_CACHED_AT, -1))
    }

    @Test
    fun `malformed response falls back to the stale cache`() = runTest {
        seedCache(cachedPeers, cachedAt = 0)
        coEvery { remoteApiSource.getLitecoinNodes() } throws SerializationException("bad json")

        assertEquals(cachedPeers, repository.fetchSelectedPeers())
    }

    @Test
    fun `empty response keeps the stale cache instead of wiping it`() = runTest {
        seedCache(cachedPeers, cachedAt = 0)
        coEvery { remoteApiSource.getLitecoinNodes() } returns GetLitecoinNodesResponse()

        assertEquals(cachedPeers, repository.fetchSelectedPeers())
        assertEquals(0L, prefs.getLong(PREF_KEY_API_PEERS_CACHED_AT, -1))
    }

    @Test
    fun `slow api times out to the stale cache`() = runTest {
        seedCache(cachedPeers, cachedAt = 0)
        coEvery { remoteApiSource.getLitecoinNodes() } coAnswers {
            delay(FETCH_TIMEOUT_MILLIS + 1)
            freshResponse
        }

        assertEquals(cachedPeers, repository.fetchSelectedPeers())
    }

    @Test
    fun `no cache and no network returns an empty list`() = runTest {
        coEvery { remoteApiSource.getLitecoinNodes() } throws IOException("offline")

        assertTrue(repository.fetchSelectedPeers().isEmpty())
    }

    @Test
    fun `unreadable cache is ignored`() = runTest {
        prefs.edit()
            .putString(PREF_KEY_API_PEERS, "not json")
            .putLong(PREF_KEY_API_PEERS_CACHED_AT, now)
            .apply()
        coEvery { remoteApiSource.getLitecoinNodes() } returns freshResponse

        assertEquals(freshPeers, repository.fetchSelectedPeers())
    }

    @Test
    fun `concurrent callers share one request`() = runTest {
        coEvery { remoteApiSource.getLitecoinNodes() } coAnswers {
            delay(100)
            freshResponse
        }

        val results = List(3) { async { repository.fetchSelectedPeers() } }.awaitAll()

        results.forEach { assertEquals(freshPeers, it) }
        coVerify(exactly = 1) { remoteApiSource.getLitecoinNodes() }
    }

    @Test
    fun `compact filter peers come from their own endpoint and are cached apart from bloom peers`() = runTest {
        val compactRepository = CompactFilterPeersRepositoryImpl(remoteApiSource, prefs, json, TimeProvider { now })
        val compactResponse = GetLitecoinNodesResponse(
            nodes = mapOf("5.6.7.8:9333" to LitecoinNode(flags = 1097))
        )
        val compactPeers = listOf(ApiPeer("5.6.7.8", 9333, 1097))
        coEvery { remoteApiSource.getLitecoinNodes() } returns freshResponse
        coEvery { remoteApiSource.getLitecoinCompactFilterNodes() } returns compactResponse

        assertEquals(freshPeers, repository.fetchSelectedPeers())
        assertEquals(compactPeers, compactRepository.fetchCompactFilterPeers())
        assertTrue(prefs.contains(PREF_KEY_COMPACT_FILTER_API_PEERS))
        assertEquals(now, prefs.getLong(PREF_KEY_COMPACT_FILTER_API_PEERS_CACHED_AT, 0))

        // each is now served from its own cache
        assertEquals(freshPeers, repository.fetchSelectedPeers())
        assertEquals(compactPeers, compactRepository.fetchCompactFilterPeers())
        coVerify(exactly = 1) { remoteApiSource.getLitecoinNodes() }
        coVerify(exactly = 1) { remoteApiSource.getLitecoinCompactFilterNodes() }
    }

    @Test
    fun `compact filter refresh leaves the bloom cache and legacy keys alone`() = runTest {
        val compactRepository = CompactFilterPeersRepositoryImpl(remoteApiSource, prefs, json, TimeProvider { now })
        seedCache(cachedPeers, cachedAt = now)
        prefs.edit().putStringSet(LEGACY_PREF_KEY_SELECTED_PEERS, mutableSetOf("1.1.1.1")).apply()
        coEvery { remoteApiSource.getLitecoinCompactFilterNodes() } returns freshResponse

        assertEquals(freshPeers, compactRepository.fetchCompactFilterPeers())
        assertEquals(cachedPeers, repository.fetchSelectedPeers())
        assertTrue(prefs.contains(LEGACY_PREF_KEY_SELECTED_PEERS))
        coVerify(exactly = 0) { remoteApiSource.getLitecoinNodes() }
    }
}
