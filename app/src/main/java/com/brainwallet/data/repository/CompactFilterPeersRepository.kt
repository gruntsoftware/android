package com.brainwallet.data.repository

import com.brainwallet.data.model.ApiPeer
import kotlinx.coroutines.runBlocking

interface CompactFilterPeersRepository {
    suspend fun fetchCompactFilterPeers(): List<ApiPeer>
}

fun CompactFilterPeersRepository.fetchCompactFilterPeersBlocking(): List<ApiPeer> =
    runBlocking { fetchCompactFilterPeers() }
