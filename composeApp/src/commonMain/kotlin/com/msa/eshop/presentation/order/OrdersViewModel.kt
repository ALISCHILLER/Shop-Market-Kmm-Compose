package com.msa.eshop.presentation.order

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.msa.eshop.core.AppResult
import com.msa.eshop.domain.model.OrderDetail
import com.msa.eshop.domain.model.OrderHistory
import com.msa.eshop.domain.repository.AuthRepository
import com.msa.eshop.domain.repository.OrderRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class OrdersUiState(
    val customerId: String = "",
    val fromDate: String = "2024-01-01",
    val endDate: String = "2026-12-31",
    val items: List<OrderHistory> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null
)

private data class OrderFilterState(
    val customerId: String,
    val fromDate: String,
    val endDate: String,
    val loading: Boolean,
    val error: String?
)

class OrdersViewModel(
    private val orderRepository: OrderRepository,
    authRepository: AuthRepository
) : ViewModel() {
    private val customerId = MutableStateFlow("")
    private val fromDate = MutableStateFlow("2024-01-01")
    private val endDate = MutableStateFlow("2026-12-31")
    private val loading = MutableStateFlow(false)
    private val error = MutableStateFlow<String?>(null)

    private val filters = combine(customerId, fromDate, endDate, loading, error) { cid, from, end, loading, error ->
        OrderFilterState(cid, from, end, loading, error)
    }

    val state: StateFlow<OrdersUiState> = combine(
        orderRepository.observeOrderHistory(),
        filters
    ) { items, filters ->
        OrdersUiState(
            customerId = filters.customerId,
            fromDate = filters.fromDate,
            endDate = filters.endDate,
            items = items,
            loading = filters.loading,
            error = filters.error
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), OrdersUiState())

    init {
        viewModelScope.launch {
            authRepository.user.filterNotNull().firstOrNull()?.let { user ->
                customerId.value = user.id.ifBlank { user.customerCode }
                refresh()
            }
        }
    }

    fun onCustomerIdChanged(value: String) { customerId.value = value }
    fun onFromDateChanged(value: String) { fromDate.value = value }
    fun onEndDateChanged(value: String) { endDate.value = value }

    fun refresh() = viewModelScope.launch {
        val cid = customerId.value
        if (cid.isBlank()) return@launch
        loading.value = true
        when (val result = orderRepository.refreshHistory(cid, fromDate.value, endDate.value)) {
            is AppResult.Success -> error.value = null
            is AppResult.Error -> error.value = result.message
        }
        loading.value = false
    }
}

data class OrderDetailsUiState(
    val cartCode: Int,
    val items: List<OrderDetail> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null
)

class OrderDetailsViewModel(
    private val cartCode: Int,
    private val orderRepository: OrderRepository
) : ViewModel() {
    private val loading = MutableStateFlow(false)
    private val error = MutableStateFlow<String?>(null)

    val state: StateFlow<OrderDetailsUiState> = combine(
        orderRepository.observeOrderDetails(cartCode),
        loading,
        error
    ) { items, loading, error ->
        OrderDetailsUiState(cartCode, items, loading, error)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), OrderDetailsUiState(cartCode))

    init { refresh() }

    fun refresh() = viewModelScope.launch {
        loading.value = true
        when (val result = orderRepository.refreshDetails(cartCode)) {
            is AppResult.Success -> error.value = null
            is AppResult.Error -> error.value = result.message
        }
        loading.value = false
    }
}
