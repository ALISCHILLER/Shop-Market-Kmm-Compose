package com.msa.eshop.presentation.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.msa.eshop.core.AppResult
import com.msa.eshop.core.GeoPoint
import com.msa.eshop.core.LocationProvider
import com.msa.eshop.core.LocationUtils
import com.msa.eshop.domain.model.OrderAddress
import com.msa.eshop.domain.model.PaymentMethod
import com.msa.eshop.domain.repository.CartRepository
import com.msa.eshop.domain.repository.CheckoutRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class CheckoutUiState(
    val addresses: List<OrderAddress> = emptyList(),
    val paymentMethods: List<PaymentMethod> = emptyList(),
    val selectedAddressId: String? = null,
    val selectedAddress: OrderAddress? = null,
    val selectedPaymentId: String? = null,
    val loading: Boolean = false,
    val locationLoading: Boolean = false,
    val error: String? = null,
    val locationError: String? = null,
    val done: Boolean = false
)

private data class CheckoutFlags(
    val selectedAddressId: String?,
    val selectedPaymentId: String?,
    val loading: Boolean,
    val locationLoading: Boolean,
    val error: String?,
    val locationError: String?,
    val done: Boolean
)

class CheckoutViewModel(
    private val checkoutRepository: CheckoutRepository,
    private val cartRepository: CartRepository,
    private val locationProvider: LocationProvider
) : ViewModel() {
    private val selectedAddress = MutableStateFlow<String?>(null)
    private val selectedPayment = MutableStateFlow<String?>(null)
    private val loading = MutableStateFlow(false)
    private val locationLoading = MutableStateFlow(false)
    private val error = MutableStateFlow<String?>(null)
    private val locationError = MutableStateFlow<String?>(null)
    private val done = MutableStateFlow(false)

    private val flags = combine(selectedAddress, selectedPayment, loading, locationLoading, error, locationError, done) { values ->
        CheckoutFlags(
            selectedAddressId = values[0] as String?,
            selectedPaymentId = values[1] as String?,
            loading = values[2] as Boolean,
            locationLoading = values[3] as Boolean,
            error = values[4] as String?,
            locationError = values[5] as String?,
            done = values[6] as Boolean
        )
    }

    val state: StateFlow<CheckoutUiState> = combine(
        checkoutRepository.observeAddresses(),
        checkoutRepository.observePaymentMethods(),
        flags
    ) { addresses, payments, flags ->
        val addressId = flags.selectedAddressId ?: addresses.firstOrNull { it.isDefault }?.id ?: addresses.firstOrNull()?.id
        val selected = addresses.firstOrNull { it.id == addressId }
        CheckoutUiState(
            addresses = addresses,
            paymentMethods = payments.filter { it.active },
            selectedAddressId = addressId,
            selectedAddress = selected,
            selectedPaymentId = flags.selectedPaymentId ?: payments.firstOrNull { it.active }?.id ?: payments.firstOrNull()?.id,
            loading = flags.loading,
            locationLoading = flags.locationLoading,
            error = flags.error,
            locationError = flags.locationError,
            done = flags.done
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CheckoutUiState())

    init { refresh() }

    fun selectAddress(id: String) {
        selectedAddress.value = id
        locationError.value = null
    }

    fun selectPayment(id: String) { selectedPayment.value = id }

    fun refresh() = viewModelScope.launch {
        loading.value = true
        when (val result = checkoutRepository.refreshCheckoutData()) {
            is AppResult.Success -> error.value = null
            is AppResult.Error -> error.value = result.message
        }
        loading.value = false
    }

    fun updateSelectedAddressLocation(point: GeoPoint) = viewModelScope.launch {
        val addressId = state.value.selectedAddressId
        if (addressId.isNullOrBlank()) {
            locationError.value = "ابتدا آدرس تحویل را انتخاب کنید"
            return@launch
        }
        when (val result = checkoutRepository.saveAddressLocation(addressId, point)) {
            is AppResult.Success -> locationError.value = null
            is AppResult.Error -> locationError.value = result.message
        }
    }

    fun useCurrentLocation() = viewModelScope.launch {
        val addressId = state.value.selectedAddressId
        if (addressId.isNullOrBlank()) {
            locationError.value = "ابتدا آدرس تحویل را انتخاب کنید"
            return@launch
        }
        locationLoading.value = true
        locationError.value = null
        when (val location = locationProvider.currentLocation()) {
            is AppResult.Success -> when (val save = checkoutRepository.saveAddressLocation(addressId, location.data)) {
                is AppResult.Success -> locationError.value = null
                is AppResult.Error -> locationError.value = save.message
            }
            is AppResult.Error -> locationError.value = location.message
        }
        locationLoading.value = false
    }

    fun submit() = viewModelScope.launch {
        val s = state.value
        val address = s.selectedAddressId
        val payment = s.selectedPaymentId
        if (address.isNullOrBlank() || payment.isNullOrBlank()) {
            error.value = "آدرس و روش پرداخت را انتخاب کنید"
            return@launch
        }
        LocationUtils.validateDeliveryPoint(s.selectedAddress?.geoPoint)?.let {
            error.value = it
            return@launch
        }
        loading.value = true
        when (val result = cartRepository.checkout(address, payment)) {
            is AppResult.Success -> {
                error.value = null
                done.value = true
            }
            is AppResult.Error -> error.value = result.message
        }
        loading.value = false
    }
}
