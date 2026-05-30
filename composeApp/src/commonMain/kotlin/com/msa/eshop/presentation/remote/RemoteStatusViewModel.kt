package com.msa.eshop.presentation.remote

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.msa.eshop.data.remote.AppConfig
import com.msa.eshop.data.remote.EShopApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.time.TimeSource

data class RemoteUiState(
    val baseUrl: String = "",
    val apiVersion: String = "v1",
    val status: String = "نامشخص",
    val appName: String = "eshop-backend",
    val appVersion: String = "-",
    val stack: String = "Spring Boot Kotlin",
    val latencyMs: Long? = null,
    val loading: Boolean = false,
    val error: String? = null,
    val endpoints: List<RemoteEndpoint> = emptyList()
) {
    val healthy: Boolean get() = status.equals("UP", ignoreCase = true)
}

data class RemoteEndpoint(
    val title: String,
    val path: String,
    val method: String,
    val secure: Boolean = true
)

class RemoteStatusViewModel(
    private val api: EShopApi,
    config: AppConfig
) : ViewModel() {
    private val defaultEndpoints = listOf(
        RemoteEndpoint("ورود", "/api/${config.apiVersion}/User/loginUser", "POST", secure = false),
        RemoteEndpoint("پروفایل", "/api/${config.apiVersion}/User/CustomerProfile", "GET"),
        RemoteEndpoint("کالاها", "/api/${config.apiVersion}/Product/GetListKala", "GET"),
        RemoteEndpoint("گروه کالا", "/api/${config.apiVersion}/Product/GetProductCategory", "GET"),
        RemoteEndpoint("بنرها", "/api/${config.apiVersion}/Banner/GetBanner", "GET"),
        RemoteEndpoint("محاسبه سبد", "/api/${config.apiVersion}/Cart/GetCartSimulateRsult", "POST"),
        RemoteEndpoint("ثبت سفارش", "/api/${config.apiVersion}/Cart/InsertCart", "POST"),
        RemoteEndpoint("مدیریت", "/api/${config.apiVersion}/admin/**", "CRUD")
    )

    private val _state = MutableStateFlow(
        RemoteUiState(
            baseUrl = config.baseUrl,
            apiVersion = config.apiVersion,
            endpoints = defaultEndpoints
        )
    )
    val state: StateFlow<RemoteUiState> = _state.asStateFlow()

    init { refresh() }

    fun refresh() = viewModelScope.launch {
        val startedAt = TimeSource.Monotonic.markNow()
        _state.value = _state.value.copy(loading = true, error = null)
        runCatching {
            val health = api.remoteHealth()
            val info = runCatching { api.remoteInfo() }.getOrNull()
            val latency = startedAt.elapsedNow().inWholeMilliseconds
            _state.value = _state.value.copy(
                status = health.status ?: "UNKNOWN",
                appName = info?.app?.name ?: _state.value.appName,
                appVersion = info?.app?.version ?: _state.value.appVersion,
                stack = info?.app?.stack ?: _state.value.stack,
                latencyMs = latency,
                loading = false,
                error = null
            )
        }.onFailure { throwable ->
            _state.value = _state.value.copy(
                loading = false,
                error = throwable.message ?: "ارتباط با سرور برقرار نشد",
                status = "DOWN"
            )
        }
    }
}
