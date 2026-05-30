package com.msa.eshop.core

import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class JwtClientClaims(
    val sub: String? = null,
    val uid: String? = null,
    val role: String? = null,
    val exp: Long? = null
)

object JwtReader {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    @OptIn(ExperimentalEncodingApi::class)
    fun readClaims(token: String?): JwtClientClaims? = runCatching {
        val payload = token?.split('.')?.getOrNull(1)?.takeIf { it.isNotBlank() } ?: return null
        val normalized = payload.replace('-', '+').replace('_', '/')
        val padded = normalized + "=".repeat((4 - normalized.length % 4) % 4)
        val decoded = Base64.decode(padded).decodeToString()
        json.decodeFromString<JwtClientClaims>(decoded)
    }.getOrNull()
}
