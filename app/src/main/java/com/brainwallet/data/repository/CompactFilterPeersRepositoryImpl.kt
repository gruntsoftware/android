package com.brainwallet.data.repository

import android.content.SharedPreferences
import com.brainwallet.data.model.ApiPeer
import com.brainwallet.data.source.RemoteApiSource
import com.brainwallet.data.source.response.GetLitecoinNodesResponse
import com.brainwallet.util.TimeProvider
import kotlinx.serialization.json.Json
import org.koin.core.annotation.Single

// Compact filter (BIP157/158) peers from v1/litecoin/compact-filter-nodes, cached apart from bloom peers.
@Single(binds = [CompactFilterPeersRepository::class])
class CompactFilterPeersRepositoryImpl(
    private val remoteApiSource: RemoteApiSource,
    sharedPreferences: SharedPreferences,
    json: Json,
    timeProvider: TimeProvider,
) : ApiPeersCacheRepository(
    sharedPreferences = sharedPreferences,
    json = json,
    timeProvider = timeProvider,
    peersKey = PREF_KEY_COMPACT_FILTER_API_PEERS,
    cachedAtKey = PREF_KEY_COMPACT_FILTER_API_PEERS_CACHED_AT,
),
    CompactFilterPeersRepository {

    internal companion object {
        const val PREF_KEY_COMPACT_FILTER_API_PEERS = "compact_filter_api_peers"
        const val PREF_KEY_COMPACT_FILTER_API_PEERS_CACHED_AT = "${PREF_KEY_COMPACT_FILTER_API_PEERS}_cached_at"
    }

    override suspend fun fetchNodes(): GetLitecoinNodesResponse =
        remoteApiSource.getLitecoinCompactFilterNodes()

    override suspend fun fetchCompactFilterPeers(): List<ApiPeer> = fetchPeers()
}
