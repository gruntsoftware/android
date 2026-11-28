package com.brainwallet.data.model

import com.brainwallet.data.source.response.GetLitecoinNodesResponse
import kotlinx.serialization.Serializable

/**
 * A peer from the nodes API, handed to core's `BRPeerManagerSetApiPeers`.
 *
 * @property host IPv4 or IPv6 literal, without brackets
 * @property port 0 means core's standard port
 * @property services the node's advertised service flags
 */
@Serializable
data class ApiPeer(
    val host: String,
    val port: Int,
    val services: Long,
) {
    companion object {
        private const val MAX_PORT = 65_535

        fun parse(key: String, services: Long?): ApiPeer? {
            if (services == null || services < 0) return null
            val trimmed = key.trim()
            if (trimmed.isEmpty()) return null

            val host: String
            val portPart: String?
            when {
                trimmed.startsWith("[") -> {
                    val end = trimmed.indexOf(']')
                    if (end <= 1) return null
                    host = trimmed.substring(1, end)
                    val rest = trimmed.substring(end + 1)
                    portPart = when {
                        rest.isEmpty() -> null
                        rest.startsWith(":") -> rest.substring(1)
                        else -> return null
                    }
                }
                // a bare IPv6 literal has several colons and no port
                trimmed.count { it == ':' } > 1 -> {
                    host = trimmed
                    portPart = null
                }
                else -> {
                    host = trimmed.substringBefore(':')
                    portPart = if (trimmed.contains(':')) trimmed.substringAfter(':') else null
                }
            }

            if (host.isEmpty()) return null
            val port = when (portPart) {
                null -> 0
                else -> portPart.toIntOrNull()?.takeIf { it in 0..MAX_PORT } ?: return null
            }
            return ApiPeer(host = host, port = port, services = services)
        }

        fun fromResponse(response: GetLitecoinNodesResponse): List<ApiPeer> =
            response.nodes.mapNotNull { (key, node) -> parse(key, node.flags) }.distinct()
    }
}
