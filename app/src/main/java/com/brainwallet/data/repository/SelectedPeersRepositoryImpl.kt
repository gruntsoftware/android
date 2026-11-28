package com.brainwallet.data.repository

import android.content.SharedPreferences
import androidx.core.content.edit
import com.brainwallet.data.model.ApiPeer
import com.brainwallet.data.source.RemoteApiSource
import com.brainwallet.util.TimeProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.KSerializer
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import org.koin.core.annotation.Single
import timber.log.Timber

@Single(binds = [SelectedPeersRepository::class])
class SelectedPeersRepositoryImpl(
    private val remoteApiSource: RemoteApiSource,
    private val sharedPreferences: SharedPreferences,
    private val json: Json,
    private val timeProvider: TimeProvider,
) : SelectedPeersRepository {

    internal companion object {
        const val PREF_KEY_API_PEERS = "api_peers"
        const val PREF_KEY_API_PEERS_CACHED_AT = "${PREF_KEY_API_PEERS}_cached_at"
        const val CACHE_TTL_MILLIS = 6 * 60 * 60 * 1000L
        const val FETCH_TIMEOUT_MILLIS = 8_000L
        const val LEGACY_PREF_KEY_SELECTED_PEERS = "selected_peers"
        const val LEGACY_PREF_KEY_SELECTED_PEERS_CACHED_AT = "${LEGACY_PREF_KEY_SELECTED_PEERS}_cached_at"

        private val peersSerializer: KSerializer<List<ApiPeer>> = ListSerializer(ApiPeer.serializer())
    }

    private val fetchMutex = Mutex()

    override suspend fun fetchSelectedPeers(): List<ApiPeer> = fetchMutex.withLock { fetchLocked() }

    private suspend fun fetchLocked(): List<ApiPeer> {
        val cachedAt = sharedPreferences.getLong(PREF_KEY_API_PEERS_CACHED_AT, 0L)
        val cachedPeers = readCache()
        val age = timeProvider.now() - cachedAt

        if (cachedPeers.isNotEmpty() && age in 0 until CACHE_TTL_MILLIS) return cachedPeers

        val fetched = try {
            withTimeoutOrNull(FETCH_TIMEOUT_MILLIS) {
                ApiPeer.fromResponse(remoteApiSource.getLitecoinNodes())
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Timber.w(e, "timber: fetchSelectedPeers: nodes api request failed")
            null
        }

        if (fetched.isNullOrEmpty()) {
            Timber.d("timber: fetchSelectedPeers: no fresh peers, using %d cached", cachedPeers.size)
            return cachedPeers
        }

        sharedPreferences.edit {
            putString(PREF_KEY_API_PEERS, json.encodeToString(peersSerializer, fetched))
            putLong(PREF_KEY_API_PEERS_CACHED_AT, timeProvider.now())
            remove(LEGACY_PREF_KEY_SELECTED_PEERS)
            remove(LEGACY_PREF_KEY_SELECTED_PEERS_CACHED_AT)
        }
        Timber.d("timber: fetchSelectedPeers: %d peers from the nodes api", fetched.size)
        return fetched
    }

    private fun readCache(): List<ApiPeer> {
        val raw = sharedPreferences.getString(PREF_KEY_API_PEERS, null) ?: return emptyList()
        return runCatching { json.decodeFromString(peersSerializer, raw) }
            .onFailure { Timber.w(it, "timber: fetchSelectedPeers: unreadable peer cache") }
            .getOrDefault(emptyList())
    }
}
