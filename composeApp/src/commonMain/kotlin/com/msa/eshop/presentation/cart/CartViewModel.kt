package com.msa.eshop.presentation.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.msa.eshop.core.AppResult
import com.msa.eshop.domain.model.CartLine
import com.msa.eshop.domain.model.SimulateLine
import com.msa.eshop.domain.repository.CartRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class CartUiState(
    val lines: List<CartLine> = emptyList(),
    val simulateLines: List<SimulateLine> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
    val simulated: Boolean = false
) {
    val total: Int get() = lines.sumOf { it.totalPrice }
    val count: Int get() = lines.sumOf { it.quantity }
}

class CartViewModel(private val cartRepository: CartRepository) : ViewModel() {
    private val loading = MutableStateFlow(false)
    private val error = MutableStateFlow<String?>(null)
    private val simulated = MutableStateFlow(false)

    val state: StateFlow<CartUiState> = combine(
        cartRepository.observeCart(),
        cartRepository.observeSimulateLines(),
        loading,
        error,
        simulated
    ) { lines, simulate, loading, error, simulated ->
        CartUiState(lines, simulate, loading, error, simulated)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CartUiState())

    fun increase(lineId: String) = viewModelScope.launch {
        val line = state.value.lines.firstOrNull { it.id == lineId } ?: return@launch
        cartRepository.updateQuantity(lineId, line.quantity + 1)
        simulated.value = false
    }

    fun decrease(lineId: String) = viewModelScope.launch {
        val line = state.value.lines.firstOrNull { it.id == lineId } ?: return@launch
        cartRepository.updateQuantity(lineId, line.quantity - 1)
        simulated.value = false
    }

    fun remove(lineId: String) = viewModelScope.launch {
        cartRepository.remove(lineId)
        simulated.value = false
    }

    fun clear() = viewModelScope.launch {
        cartRepository.clear()
        simulated.value = false
    }

    fun simulate() = viewModelScope.launch {
        loading.value = true
        when (val result = cartRepository.simulate()) {
            is AppResult.Success -> {
                error.value = null
                simulated.value = true
            }
            is AppResult.Error -> error.value = result.message
        }
        loading.value = false
    }
}
