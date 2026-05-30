package com.msa.eshop.domain.repository

import com.msa.eshop.core.AppResult
import com.msa.eshop.core.GeoPoint
import com.msa.eshop.data.remote.dto.*
import com.msa.eshop.domain.model.*
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val user: Flow<User?>
    val isLoggedIn: Flow<Boolean>
    val biometricEnabled: Flow<Boolean>
    val hasSavedSession: Flow<Boolean>
    suspend fun restoreSession(forceUnlock: Boolean = false): AppResult<Unit>
    suspend fun login(customerCode: String, password: String): AppResult<Unit>
    suspend fun authenticateWithBiometric(): AppResult<Unit>
    suspend fun setBiometricEnabled(enabled: Boolean): AppResult<Unit>
    suspend fun logout()
    suspend fun changePassword(old: String, new: String): AppResult<Unit>
}

interface CatalogRepository {
    fun observeProducts(groupCode: Int?, query: String): Flow<List<Product>>
    fun observeGroups(): Flow<List<ProductGroup>>
    fun observeBanners(): Flow<List<Banner>>
    suspend fun refreshCatalog(): AppResult<Unit>
    suspend fun refreshDiscounts(productId: String): AppResult<List<SimulateLine>>
}

interface CartRepository {
    fun observeCart(): Flow<List<CartLine>>
    fun observeSimulateLines(): Flow<List<SimulateLine>>
    suspend fun add(product: Product, quantity: Int = 1)
    suspend fun updateQuantity(lineId: String, quantity: Int)
    suspend fun remove(lineId: String)
    suspend fun clear()
    suspend fun simulate(): AppResult<Unit>
    suspend fun checkout(addressId: String, paymentTermId: String): AppResult<Unit>
}

interface CheckoutRepository {
    fun observeAddresses(): Flow<List<OrderAddress>>
    fun observePaymentMethods(): Flow<List<PaymentMethod>>
    suspend fun refreshCheckoutData(): AppResult<Unit>
    suspend fun saveAddressLocation(addressId: String, point: GeoPoint): AppResult<Unit>
}

interface OrderRepository {
    fun observeOrderHistory(): Flow<List<OrderHistory>>
    fun observeOrderDetails(cartCode: Int): Flow<List<OrderDetail>>
    suspend fun refreshHistory(customerId: String, fromDate: String, endDate: String): AppResult<Unit>
    suspend fun refreshDetails(cartCode: Int): AppResult<Unit>
}

interface AdminRepository {
    suspend fun refreshSnapshot(): AppResult<AdminSnapshot>
    suspend fun deleteCustomer(id: String): AppResult<Unit>
    suspend fun deleteAddress(id: String): AppResult<Unit>
    suspend fun deleteProductGroup(code: Int): AppResult<Unit>
    suspend fun deleteProduct(id: String): AppResult<Unit>
    suspend fun deleteDiscount(id: String): AppResult<Unit>
    suspend fun deleteBanner(id: String): AppResult<Unit>
    suspend fun deletePaymentTerm(id: String): AppResult<Unit>

    suspend fun createCustomer(request: UpsertCustomerRequestDto): AppResult<User>
    suspend fun updateCustomer(id: String, request: UpsertCustomerRequestDto): AppResult<User>
    suspend fun createAddress(request: UpsertAddressRequestDto): AppResult<OrderAddress>
    suspend fun updateAddress(id: String, request: UpsertAddressRequestDto): AppResult<OrderAddress>
    suspend fun upsertProductGroup(request: UpsertProductGroupRequestDto): AppResult<ProductGroup>
    suspend fun createProduct(request: UpsertProductRequestDto): AppResult<Product>
    suspend fun updateProduct(id: String, request: UpsertProductRequestDto): AppResult<Product>
    suspend fun createDiscount(request: UpsertDiscountRequestDto): AppResult<DiscountRule>
    suspend fun updateDiscount(id: String, request: UpsertDiscountRequestDto): AppResult<DiscountRule>
    suspend fun createBanner(request: UpsertBannerRequestDto): AppResult<Banner>
    suspend fun updateBanner(id: String, request: UpsertBannerRequestDto): AppResult<Banner>
    suspend fun createPaymentTerm(request: UpsertPaymentTermRequestDto): AppResult<PaymentMethod>
    suspend fun updatePaymentTerm(id: String, request: UpsertPaymentTermRequestDto): AppResult<PaymentMethod>
}
