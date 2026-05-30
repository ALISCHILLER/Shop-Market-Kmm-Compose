package com.msa.eshop.data.local

import com.msa.eshop.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class InMemoryLocalDataSource : LocalDataSource {
    private val token = MutableStateFlow<String?>(null)
    private val biometricEnabled = MutableStateFlow(false)
    private val user = MutableStateFlow<User?>(null)
    private val products = MutableStateFlow<List<Product>>(emptyList())
    private val groups = MutableStateFlow<List<ProductGroup>>(emptyList())
    private val banners = MutableStateFlow<List<Banner>>(emptyList())
    private val cart = MutableStateFlow<List<CartLine>>(emptyList())
    private val simulate = MutableStateFlow<List<SimulateLine>>(emptyList())
    private val addresses = MutableStateFlow<List<OrderAddress>>(emptyList())
    private val payments = MutableStateFlow<List<PaymentMethod>>(emptyList())
    private val history = MutableStateFlow<List<OrderHistory>>(emptyList())
    private val details = MutableStateFlow<List<OrderDetail>>(emptyList())

    override fun observeAuthToken(): Flow<String?> = token
    override fun observeBiometricEnabled(): Flow<Boolean> = biometricEnabled
    override suspend fun saveAuthToken(token: String) { this.token.value = token.takeIf { it.isNotBlank() } }
    override suspend fun setBiometricEnabled(enabled: Boolean) { biometricEnabled.value = enabled && token.value != null }
    override suspend fun clearAuthToken() { token.value = null; biometricEnabled.value = false }

    override fun observeUser(): Flow<User?> = user
    override suspend fun saveUser(user: User) { this.user.value = user }
    override suspend fun clearUser() { user.value = null }

    override fun observeProducts(groupCode: Int?, query: String): Flow<List<Product>> = products.map { list ->
        list.filter { product ->
            val groupOk = groupCode == null || groupCode == 99 || product.productGroupCode == groupCode
            val q = query.trim()
            val queryOk = q.isBlank() || product.productName.orEmpty().contains(q, ignoreCase = true) ||
                product.fullNameKala1.orEmpty().contains(q, ignoreCase = true) ||
                product.productCode.toString().contains(q)
            groupOk && queryOk
        }.sortedBy { it.productName.orEmpty() }
    }
    override fun observeGroups(): Flow<List<ProductGroup>> = groups
    override fun observeBanners(): Flow<List<Banner>> = banners
    override suspend fun replaceProducts(products: List<Product>) { this.products.value = products }
    override suspend fun replaceGroups(groups: List<ProductGroup>) { this.groups.value = groups }
    override suspend fun replaceBanners(banners: List<Banner>) { this.banners.value = banners }

    override fun observeCart(): Flow<List<CartLine>> = cart
    override suspend fun upsertCartLine(line: CartLine) {
        val existing = cart.value.filterNot { it.id == line.id }
        cart.value = existing + line
    }
    override suspend fun deleteCartLine(lineId: String) { cart.value = cart.value.filterNot { it.id == lineId } }
    override suspend fun clearCart() { cart.value = emptyList() }

    override fun observeSimulateLines(): Flow<List<SimulateLine>> = simulate
    override suspend fun replaceSimulateLines(lines: List<SimulateLine>) { simulate.value = lines }
    override suspend fun clearSimulateLines() { simulate.value = emptyList() }

    override fun observeAddresses(): Flow<List<OrderAddress>> = addresses
    override fun observePaymentMethods(): Flow<List<PaymentMethod>> = payments
    override suspend fun saveAddressLocation(addressId: String, point: com.msa.eshop.core.GeoPoint) {
        addresses.value = addresses.value.map { address ->
            if (address.id == addressId) address.copy(latitude = point.latitude, longitude = point.longitude) else address
        }
    }
    override suspend fun replaceAddresses(addresses: List<OrderAddress>) {
        val previous = this.addresses.value.associateBy { it.id }
        this.addresses.value = addresses.map { incoming ->
            val old = previous[incoming.id]
            if (incoming.latitude == null && incoming.longitude == null && old?.geoPoint != null) {
                incoming.copy(latitude = old.latitude, longitude = old.longitude)
            } else incoming
        }
    }
    override suspend fun replacePaymentMethods(paymentMethods: List<PaymentMethod>) { payments.value = paymentMethods }

    override fun observeOrderHistory(): Flow<List<OrderHistory>> = history
    override fun observeOrderDetails(cartCode: Int): Flow<List<OrderDetail>> = details.map { list -> list.filter { it.cartCode == cartCode } }
    override suspend fun replaceOrderHistory(items: List<OrderHistory>) { history.value = items }
    override suspend fun replaceOrderDetails(cartCode: Int, items: List<OrderDetail>) {
        details.value = details.value.filterNot { it.cartCode == cartCode } + items
    }
}
