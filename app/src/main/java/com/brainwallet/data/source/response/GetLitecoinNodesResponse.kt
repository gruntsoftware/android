package com.brainwallet.data.source.response

import kotlinx.serialization.Serializable

/**
 * Response of `GET v1/litecoin/nodes`, keyed by `"host:port"` (IPv6 hosts in brackets).
 */
@Serializable
data class GetLitecoinNodesResponse(
    val count: Int? = null,
    val lastUpdated: String? = null,
    val nodes: Map<String, LitecoinNode> = emptyMap(),
) {
    @Serializable
    data class LitecoinNode(
        val version: String? = null,
        val country: String? = null,
        val height: Long? = null,
        val flags: Long? = null,
    )
}
