package com.brainwallet.data.repository

import com.brainwallet.data.model.ApiPeer
import kotlinx.coroutines.runBlocking

interface SelectedPeersRepository {
    suspend fun fetchSelectedPeers(): List<ApiPeer>
}

fun SelectedPeersRepository.fetchSelectedPeersBlocking(): List<ApiPeer> =
    runBlocking { fetchSelectedPeers() }
