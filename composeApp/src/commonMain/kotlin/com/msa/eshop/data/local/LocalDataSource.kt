package com.msa.eshop.data.local

import com.msa.eshop.domain.model.*
import kotlinx.coroutines.flow.Flow

/**
 * Single local-data contract used by the whole app.
 *
 * Android/iOS/Desktop implement this with Room KMP. Web/Wasm uses the same contract
 * with an in-memory implementation so the shared UI and domain layers stay identical.
 */
interface LocalDataSource {
    fun observeAuthToken(): Flow<String?>
    fun observeBiometricEnabled(): Flow<Boolean>
    suspend fun saveAuthToken(token: String)
    suspend fun setBiometricEnabled(enabled: Boolean)
    suspend fun clearAuthToken()

    fun observeUser(): Flow<User?>
    suspend fun saveUser(user: User)
    suspend fun clearUser()

    fun observeProducts(groupCode: Int?, query: String): Flow<List<Product>>
    fun observeGroups(): Flow<List<ProductGroup>>
    fun observeBanners(): Flow<List<Banner>>
    suspend fun replaceProducts(products: List<Product>)
    suspend fun replaceGroups(groups: List<ProductGroup>)
    suspend fun replaceBanners(banners: List<Banner>)

    fun observeCart(): Flow<List<CartLine>>
    suspend fun upsertCartLine(line: CartLine)
    suspend fun deleteCartLine(lineId: String)
    suspend fun clearCart()

    fun observeSimulateLines(): Flow<List<SimulateLine>>
    suspend fun replaceSimulateLines(lines: List<SimulateLine>)
    suspend fun clearSimulateLines()

    fun observeAddresses(): Flow<List<OrderAddress>>
    fun observePaymentMethods(): Flow<List<PaymentMethod>>
    suspend fun saveAddressLocation(addressId: String, point: com.msa.eshop.core.GeoPoint)
    suspend fun replaceAddresses(addresses: List<OrderAddress>)
    suspend fun replacePaymentMethods(paymentMethods: List<PaymentMethod>)

    fun observeOrderHistory(): Flow<List<OrderHistory>>
    fun observeOrderDetails(cartCode: Int): Flow<List<OrderDetail>>
    suspend fun replaceOrderHistory(items: List<OrderHistory>)
    suspend fun replaceOrderDetails(cartCode: Int, items: List<OrderDetail>)
}
