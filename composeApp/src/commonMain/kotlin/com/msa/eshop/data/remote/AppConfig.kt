package com.msa.eshop.data.remote

/**
 * Central API configuration aligned with the Spring Boot backend:
 * - server.port defaults to 8282
 * - all mobile-compatible endpoints are under /api/v1
 *
 * Each platform provides a sane local-development base URL. Android emulator
 * uses 10.0.2.2; desktop/iOS/web use localhost. Replace from DI for staging/prod.
 */
data class AppConfig(
    val baseUrl: String = defaultApiBaseUrl(),
    val apiVersion: String = "v1",
    val enableNetworkLogs: Boolean = true
)

expect fun defaultApiBaseUrl(): String
