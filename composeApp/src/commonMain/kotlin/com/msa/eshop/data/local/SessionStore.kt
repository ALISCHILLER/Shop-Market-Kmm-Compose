package com.msa.eshop.data.local

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class SessionStore {
    private val _token = MutableStateFlow<String?>(null)
    val token: StateFlow<String?> = _token

    suspend fun saveToken(token: String?) {
        _token.value = token?.takeIf { it.isNotBlank() }
    }

    suspend fun clear() {
        _token.value = null
    }
}
