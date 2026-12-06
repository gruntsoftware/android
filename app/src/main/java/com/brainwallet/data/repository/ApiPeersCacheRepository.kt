package com.brainwallet.data.repository

import android.content.SharedPreferences
import androidx.core.content.edit
import com.brainwallet.data.model.ApiPeer
import com.brainwallet.data.source.response.GetLitecoinNodesResponse
import com.brainwallet.util.TimeProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.KSerializer
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import timber.log.Timber

/**
 * Peers from one nodes API endpoint, cached for 6 hours under [peersKey] and [cachedAtKey].
 * Falls back to the stale cache, then to no peers (core then uses its own). Concurrent callers
 * share one request. [legacyKeys] are removed whenever a fresh list is saved.
 */
abstract class ApiPeersCacheRepository(
    private val sharedPreferences: SharedPreferences,
    private val json: Json,
    private val timeProvider: TimeProvider,
    private val peersKey: String,
    private val cachedAtKey: String,
    private val legacyKeys: List<String> = emptyList(),
) {

    internal companion object {
        const val CACHE_TTL_MILLIS = 6 * 60 * 60 * 1000L
        const val FETCH_TIMEOUT_MILLIS = 8_000L

        private val peersSerializer: KSerializer<List<ApiPeer>> = ListSerializer(ApiPeer.serializer())
    }

    private val fetchMutex = Mutex()

    protected abstract suspend fun fetchNodes(): GetLitecoinNodesResponse

    protected suspend fun fetchPeers(): List<ApiPeer> = fetchMutex.withLock { fetchLocked() }

    private suspend fun fetchLocked(): List<ApiPeer> {
        val cachedAt = sharedPreferences.getLong(cachedAtKey, 0L)
        val cachedPeers = readCache()
        val age = timeProvider.now() - cachedAt

        if (cachedPeers.isNotEmpty() && age in 0 until CACHE_TTL_MILLIS) return cachedPeers

        val fetched = try {
            withTimeoutOrNull(FETCH_TIMEOUT_MILLIS) { ApiPeer.fromResponse(fetchNodes()) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Timber.w(e, "timber: fetchPeers(%s): nodes api request failed", peersKey)
            null
        }

        if (fetched.isNullOrEmpty()) {
            Timber.d("timber: fetchPeers(%s): no fresh peers, using %d cached", peersKey, cachedPeers.size)
            return cachedPeers
        }

        sharedPreferences.edit {
            putString(peersKey, json.encodeToString(peersSerializer, fetched))
            putLong(cachedAtKey, timeProvider.now())
            legacyKeys.forEach { remove(it) }
        }
        Timber.d("timber: fetchPeers(%s): %d peers from the nodes api", peersKey, fetched.size)
        return fetched
    }

    private fun readCache(): List<ApiPeer> {
        val raw = sharedPreferences.getString(peersKey, null) ?: return emptyList()
        return runCatching { json.decodeFromString(peersSerializer, raw) }
            .onFailure { Timber.w(it, "timber: fetchPeers(%s): unreadable peer cache", peersKey) }
            .getOrDefault(emptyList())
    }
}
