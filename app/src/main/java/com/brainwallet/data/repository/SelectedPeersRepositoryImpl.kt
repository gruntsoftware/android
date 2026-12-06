package com.brainwallet.data.repository

import android.content.SharedPreferences
import com.brainwallet.data.model.ApiPeer
import com.brainwallet.data.source.RemoteApiSource
import com.brainwallet.data.source.response.GetLitecoinNodesResponse
import com.brainwallet.util.TimeProvider
import kotlinx.serialization.json.Json
import org.koin.core.annotation.Single

// Bloom filter (BIP37) peers from v1/litecoin/nodes.
@Single(binds = [SelectedPeersRepository::class])
class SelectedPeersRepositoryImpl(
    private val remoteApiSource: RemoteApiSource,
    sharedPreferences: SharedPreferences,
    json: Json,
    timeProvider: TimeProvider,
) : ApiPeersCacheRepository(
    sharedPreferences = sharedPreferences,
    json = json,
    timeProvider = timeProvider,
    peersKey = PREF_KEY_API_PEERS,
    cachedAtKey = PREF_KEY_API_PEERS_CACHED_AT,
    legacyKeys = listOf(LEGACY_PREF_KEY_SELECTED_PEERS, LEGACY_PREF_KEY_SELECTED_PEERS_CACHED_AT),
),
    SelectedPeersRepository {

    internal companion object {
        const val PREF_KEY_API_PEERS = "api_peers"
        const val PREF_KEY_API_PEERS_CACHED_AT = "${PREF_KEY_API_PEERS}_cached_at"
        const val LEGACY_PREF_KEY_SELECTED_PEERS = "selected_peers"
        const val LEGACY_PREF_KEY_SELECTED_PEERS_CACHED_AT = "${LEGACY_PREF_KEY_SELECTED_PEERS}_cached_at"
    }

    override suspend fun fetchNodes(): GetLitecoinNodesResponse = remoteApiSource.getLitecoinNodes()

    override suspend fun fetchSelectedPeers(): List<ApiPeer> = fetchPeers()
}
