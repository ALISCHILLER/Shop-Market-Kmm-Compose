package com.msa.eshop.presentation.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.msa.eshop.core.AppResult
import com.msa.eshop.data.remote.dto.*
import com.msa.eshop.domain.model.AdminSnapshot
import com.msa.eshop.domain.repository.AdminRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminUiState(
    val snapshot: AdminSnapshot = AdminSnapshot(),
    val loading: Boolean = false,
    val saving: Boolean = false,
    val error: String? = null,
    val message: String? = null
)

class AdminViewModel(private val adminRepository: AdminRepository) : ViewModel() {
    private val _state = MutableStateFlow(AdminUiState(loading = true))
    val state: StateFlow<AdminUiState> = _state

    init { refresh() }

    fun refresh() = viewModelScope.launch {
        _state.update { it.copy(loading = true, error = null, message = null) }
        when (val result = adminRepository.refreshSnapshot()) {
            is AppResult.Success -> _state.update { it.copy(snapshot = result.data, loading = false, error = null) }
            is AppResult.Error -> _state.update { it.copy(loading = false, error = result.message) }
        }
    }

    fun saveCustomer(id: String?, request: UpsertCustomerRequestDto) = saveAndRefresh("مشتری ذخیره شد") {
        if (id.isNullOrBlank()) adminRepository.createCustomer(request) else adminRepository.updateCustomer(id, request)
    }

    fun saveAddress(id: String?, request: UpsertAddressRequestDto) = saveAndRefresh("آدرس ذخیره شد") {
        if (id.isNullOrBlank()) adminRepository.createAddress(request) else adminRepository.updateAddress(id, request)
    }

    fun saveProductGroup(request: UpsertProductGroupRequestDto) = saveAndRefresh("دسته‌بندی ذخیره شد") {
        adminRepository.upsertProductGroup(request)
    }

    fun saveProduct(id: String?, request: UpsertProductRequestDto) = saveAndRefresh("محصول ذخیره شد") {
        if (id.isNullOrBlank()) adminRepository.createProduct(request) else adminRepository.updateProduct(id, request)
    }

    fun saveDiscount(id: String?, request: UpsertDiscountRequestDto) = saveAndRefresh("تخفیف ذخیره شد") {
        if (id.isNullOrBlank()) adminRepository.createDiscount(request) else adminRepository.updateDiscount(id, request)
    }

    fun saveBanner(id: String?, request: UpsertBannerRequestDto) = saveAndRefresh("بنر ذخیره شد") {
        if (id.isNullOrBlank()) adminRepository.createBanner(request) else adminRepository.updateBanner(id, request)
    }

    fun savePaymentTerm(id: String?, request: UpsertPaymentTermRequestDto) = saveAndRefresh("روش پرداخت ذخیره شد") {
        if (id.isNullOrBlank()) adminRepository.createPaymentTerm(request) else adminRepository.updatePaymentTerm(id, request)
    }

    fun deleteCustomer(id: String) = deleteAndRefresh { adminRepository.deleteCustomer(id) }
    fun deleteAddress(id: String) = deleteAndRefresh { adminRepository.deleteAddress(id) }
    fun deleteProductGroup(code: Int) = deleteAndRefresh { adminRepository.deleteProductGroup(code) }
    fun deleteProduct(id: String) = deleteAndRefresh { adminRepository.deleteProduct(id) }
    fun deleteDiscount(id: String) = deleteAndRefresh { adminRepository.deleteDiscount(id) }
    fun deleteBanner(id: String) = deleteAndRefresh { adminRepository.deleteBanner(id) }
    fun deletePaymentTerm(id: String) = deleteAndRefresh { adminRepository.deletePaymentTerm(id) }

    private fun <T> saveAndRefresh(successMessage: String, block: suspend () -> AppResult<T>) = viewModelScope.launch {
        _state.update { it.copy(saving = true, error = null, message = null) }
        when (val result = block()) {
            is AppResult.Success -> {
                _state.update { it.copy(saving = false, message = successMessage) }
                refresh()
            }
            is AppResult.Error -> _state.update { it.copy(saving = false, error = result.message) }
        }
    }

    private fun deleteAndRefresh(block: suspend () -> AppResult<Unit>) = viewModelScope.launch {
        _state.update { it.copy(loading = true, error = null, message = null) }
        when (val result = block()) {
            is AppResult.Success -> {
                _state.update { it.copy(message = "حذف با موفقیت انجام شد") }
                refresh()
            }
            is AppResult.Error -> _state.update { it.copy(loading = false, error = result.message) }
        }
    }
}
