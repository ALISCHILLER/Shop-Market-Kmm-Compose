package com.msa.eshop.data.room

import com.msa.eshop.data.local.LocalDataSource
import com.msa.eshop.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first

class RoomLocalDataSource(private val db: EShopDatabase) : LocalDataSource {
    private val authSessionDao = db.authSessionDao()
    private val userDao = db.userDao()
    private val catalogDao = db.catalogDao()
    private val cartDao = db.cartDao()
    private val simulateDao = db.simulateDao()
    private val checkoutDao = db.checkoutDao()
    private val orderDao = db.orderDao()

    override fun observeAuthToken(): Flow<String?> = authSessionDao.observeToken()
    override fun observeBiometricEnabled(): Flow<Boolean> = authSessionDao.observeBiometricEnabled()
    override suspend fun saveAuthToken(token: String) {
        val previousBiometric = authSessionDao.observeBiometricEnabled().first()
        authSessionDao.upsert(AuthSessionEntity(token = token, updatedAtEpochMillis = 0L, biometricEnabled = previousBiometric))
    }
    override suspend fun setBiometricEnabled(enabled: Boolean) = authSessionDao.setBiometricEnabled(enabled)
    override suspend fun clearAuthToken() = authSessionDao.clear()

    override fun observeUser(): Flow<User?> = userDao.observeUser().map { it?.toDomain() }
    override suspend fun saveUser(user: User) = userDao.upsert(user.toEntity())
    override suspend fun clearUser() = userDao.clear()

    override fun observeProducts(groupCode: Int?, query: String): Flow<List<Product>> =
        catalogDao.observeProducts(groupCode, query).map { list -> list.map { it.toDomain() } }

    override fun observeGroups(): Flow<List<ProductGroup>> =
        catalogDao.observeGroups().map { list -> list.map { it.toDomain() } }

    override fun observeBanners(): Flow<List<Banner>> =
        catalogDao.observeBanners().map { list -> list.map { it.toDomain() } }

    override suspend fun replaceProducts(products: List<Product>) {
        catalogDao.clearProducts()
        catalogDao.upsertProducts(products.map { it.toEntity() })
    }

    override suspend fun replaceGroups(groups: List<ProductGroup>) {
        catalogDao.clearGroups()
        catalogDao.upsertGroups(groups.map { it.toEntity() })
    }

    override suspend fun replaceBanners(banners: List<Banner>) {
        catalogDao.clearBanners()
        catalogDao.upsertBanners(banners.map { it.toEntity() })
    }

    override fun observeCart(): Flow<List<CartLine>> =
        combine(cartDao.observeCartLines(), catalogDao.observeProducts(null, "")) { lines, products ->
            val productById = products.map { it.toDomain() }.associateBy { it.id }
            lines.mapNotNull { line -> productById[line.productId]?.let { line.toDomain(it) } }
        }

    override suspend fun upsertCartLine(line: CartLine) = cartDao.upsert(line.toEntity())
    override suspend fun deleteCartLine(lineId: String) = cartDao.deleteById(lineId)
    override suspend fun clearCart() = cartDao.clear()

    override fun observeSimulateLines(): Flow<List<SimulateLine>> =
        simulateDao.observeLines().map { list -> list.map { it.toDomain() } }

    override suspend fun replaceSimulateLines(lines: List<SimulateLine>) {
        simulateDao.clear()
        simulateDao.upsertAll(lines.map { it.toEntity() })
    }

    override suspend fun clearSimulateLines() = simulateDao.clear()

    override fun observeAddresses(): Flow<List<OrderAddress>> =
        checkoutDao.observeAddresses().map { list -> list.map { it.toDomain() } }

    override fun observePaymentMethods(): Flow<List<PaymentMethod>> =
        checkoutDao.observePaymentMethods().map { list -> list.map { it.toDomain() } }

    override suspend fun saveAddressLocation(addressId: String, point: com.msa.eshop.core.GeoPoint) =
        checkoutDao.updateAddressLocation(addressId, point.latitude, point.longitude)

    override suspend fun replaceAddresses(addresses: List<OrderAddress>) {
        val previous = checkoutDao.getAddressesOnce().associateBy { it.id }
        val merged = addresses.map { incoming ->
            val old = previous[incoming.id]
            if (incoming.latitude == null && incoming.longitude == null && old?.latitude != null && old.longitude != null) {
                incoming.copy(latitude = old.latitude, longitude = old.longitude)
            } else incoming
        }
        checkoutDao.clearAddresses()
        checkoutDao.upsertAddresses(merged.map { it.toEntity() })
    }

    override suspend fun replacePaymentMethods(paymentMethods: List<PaymentMethod>) {
        checkoutDao.clearPaymentMethods()
        checkoutDao.upsertPaymentMethods(paymentMethods.map { it.toEntity() })
    }

    override fun observeOrderHistory(): Flow<List<OrderHistory>> =
        orderDao.observeHistory().map { list -> list.map { it.toDomain() } }

    override fun observeOrderDetails(cartCode: Int): Flow<List<OrderDetail>> =
        orderDao.observeDetails(cartCode).map { list -> list.map { it.toDomain() } }

    override suspend fun replaceOrderHistory(items: List<OrderHistory>) {
        orderDao.clearHistory()
        orderDao.upsertHistory(items.map { it.toEntity() })
    }

    override suspend fun replaceOrderDetails(cartCode: Int, items: List<OrderDetail>) {
        orderDao.clearDetails(cartCode)
        orderDao.upsertDetails(items.map { it.toEntity() })
    }
}
