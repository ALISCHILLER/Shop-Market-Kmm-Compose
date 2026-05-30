package com.msa.eshop.data.repository

import com.msa.eshop.core.AppResult
import com.msa.eshop.core.GeoPoint
import com.msa.eshop.core.JwtReader
import com.msa.eshop.core.safeCall
import com.msa.eshop.core.biometric.BiometricAuthResult
import com.msa.eshop.core.biometric.BiometricAuthenticator
import com.msa.eshop.core.biometric.BiometricPromptConfig
import com.msa.eshop.core.biometric.isUsable
import com.msa.eshop.core.biometric.messageFa
import com.msa.eshop.data.local.LocalDataSource
import com.msa.eshop.data.local.SessionStore
import com.msa.eshop.data.mapper.*
import com.msa.eshop.data.remote.EShopApi
import com.msa.eshop.data.remote.dto.*
import com.msa.eshop.domain.model.*
import com.msa.eshop.domain.repository.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class AuthRepositoryImpl(
    private val api: EShopApi,
    private val local: LocalDataSource,
    private val sessionStore: SessionStore,
    private val biometricAuthenticator: BiometricAuthenticator
) : AuthRepository {
    override val user: Flow<User?> = local.observeUser()
    override val isLoggedIn: Flow<Boolean> = user.map { it != null }
    override val biometricEnabled: Flow<Boolean> = local.observeBiometricEnabled()
    override val hasSavedSession: Flow<Boolean> = local.observeAuthToken().map { !it.isNullOrBlank() }

    override suspend fun restoreSession(forceUnlock: Boolean): AppResult<Unit> = safeCall {
        val persistedToken = local.observeAuthToken().first()
        if (persistedToken.isNullOrBlank()) {
            sessionStore.clear()
            local.clearAuthToken()
            local.clearUser()
            return@safeCall
        }

        val biometricGateEnabled = local.observeBiometricEnabled().first()
        if (biometricGateEnabled && !forceUnlock) {
            sessionStore.clear()
            local.clearUser()
            return@safeCall
        }

        unlockWithToken(persistedToken)
    }

    override suspend fun authenticateWithBiometric(): AppResult<Unit> = safeCall {
        val token = local.observeAuthToken().first() ?: error("نشست ذخیره‌شده‌ای برای ورود بیومتریک وجود ندارد")
        val availability = biometricAuthenticator.availability()
        if (!availability.isUsable()) error(availability.messageFa())
        when (val result = biometricAuthenticator.authenticate()) {
            BiometricAuthResult.Success -> unlockWithToken(token)
            BiometricAuthResult.Cancelled -> error("ورود بیومتریک لغو شد")
            is BiometricAuthResult.Failed -> error(result.message)
        }
    }

    override suspend fun setBiometricEnabled(enabled: Boolean): AppResult<Unit> = safeCall {
        val token = local.observeAuthToken().first()
        if (enabled && token.isNullOrBlank()) error("برای فعال‌سازی ورود بیومتریک، ابتدا با رمز عبور وارد شوید")
        if (enabled) {
            val availability = biometricAuthenticator.availability()
            if (!availability.isUsable()) error(availability.messageFa())
            when (val result = biometricAuthenticator.authenticate(
                BiometricPromptConfig(
                    title = "فعال‌سازی ورود امن",
                    subtitle = "برای تایید فعال‌سازی، احراز هویت دستگاه را انجام دهید"
                )
            )) {
                BiometricAuthResult.Success -> Unit
                BiometricAuthResult.Cancelled -> error("فعال‌سازی ورود بیومتریک لغو شد")
                is BiometricAuthResult.Failed -> error(result.message)
            }
        }
        local.setBiometricEnabled(enabled)
    }

    override suspend fun login(customerCode: String, password: String): AppResult<Unit> = safeCall {
        val tokenResponse = api.login(TokenRequestDto(customerCode = customerCode, password = password))
        if (tokenResponse.hasError == true) error(tokenResponse.message ?: "ورود ناموفق بود")
        val token = tokenResponse.resolvedToken ?: error("توکن از سرور دریافت نشد")
        sessionStore.saveToken(token)
        local.saveAuthToken(token)
        fetchAndPersistProfile(token, fallbackCustomerCode = customerCode)
    }

    override suspend fun logout() {
        sessionStore.clear()
        local.clearAuthToken()
        local.clearUser()
        local.clearCart()
        local.clearSimulateLines()
    }

    override suspend fun changePassword(old: String, new: String): AppResult<Unit> = safeCall {
        val response = api.changePassword(ChangePasswordRequestDto(oldPassword = old, newPassword = new))
        if (response.hasError == true || !response.success) error(response.message ?: "تغییر رمز عبور انجام نشد")
        // Password change invalidates the convenience gate intentionally.
        local.setBiometricEnabled(false)
    }

    private suspend fun unlockWithToken(token: String) {
        sessionStore.saveToken(token)
        fetchAndPersistProfile(token, fallbackCustomerCode = JwtReader.readClaims(token)?.sub)
    }

    private suspend fun fetchAndPersistProfile(token: String, fallbackCustomerCode: String?) {
        val claims = JwtReader.readClaims(token)
        val profile = api.profile()
        if (profile.hasError == true) error(profile.message ?: "دریافت پروفایل ناموفق بود")
        val profileUser = profile.items.firstOrNull() ?: UserDto(
            id = claims?.uid,
            customerCode = fallbackCustomerCode ?: claims?.sub,
            role = claims?.role
        )
        local.saveUser(profileUser.toDomain(fallbackRole = UserRole.fromBackend(claims?.role)))
    }
}

class CatalogRepositoryImpl(
    private val api: EShopApi,
    private val local: LocalDataSource
) : CatalogRepository {
    override fun observeProducts(groupCode: Int?, query: String): Flow<List<Product>> = local.observeProducts(groupCode, query)
    override fun observeGroups(): Flow<List<ProductGroup>> = local.observeGroups()
    override fun observeBanners(): Flow<List<Banner>> = local.observeBanners()

    override suspend fun refreshCatalog(): AppResult<Unit> = safeCall {
        val productsResponse = api.products()
        val groupsResponse = api.productGroups()
        val bannersResponse = api.banners()
        if (productsResponse.hasError == true) error(productsResponse.message ?: "دریافت محصولات ناموفق بود")
        if (groupsResponse.hasError == true) error(groupsResponse.message ?: "دریافت گروه‌ها ناموفق بود")
        if (bannersResponse.hasError == true) error(bannersResponse.message ?: "دریافت بنرها ناموفق بود")

        val products = productsResponse.items.map { it.toDomain() }
        val groups = groupsResponse.items.map { it.toDomain() }.filter { it.productCategoryCode != 0 }
        val withAll = listOf(ProductGroup(99, "همه", null, null)) + groups
        val banners = bannersResponse.items.map { it.toDomain() }

        local.replaceProducts(products)
        local.replaceGroups(withAll)
        local.replaceBanners(banners)
    }

    override suspend fun refreshDiscounts(productId: String): AppResult<List<SimulateLine>> = safeCall {
        val response = api.discounts(productId)
        if (response.hasError == true) error(response.message ?: "دریافت تخفیف‌ها ناموفق بود")
        response.items.map { it.toSimulateLine() }
    }
}

class CartRepositoryImpl(
    private val api: EShopApi,
    private val local: LocalDataSource
) : CartRepository {
    override fun observeCart(): Flow<List<CartLine>> = local.observeCart()
    override fun observeSimulateLines(): Flow<List<SimulateLine>> = local.observeSimulateLines()

    override suspend fun add(product: Product, quantity: Int) {
        val current = local.observeCart().first().firstOrNull { it.product.id == product.id }
        val updatedQuantity = (current?.quantity ?: 0) + quantity.coerceAtLeast(1)
        local.upsertCartLine(CartLine(product.id, product, updatedQuantity, product.unitId1, product.unit1))
    }

    override suspend fun updateQuantity(lineId: String, quantity: Int) {
        val line = local.observeCart().first().firstOrNull { it.id == lineId } ?: return
        if (quantity <= 0) local.deleteCartLine(lineId) else local.upsertCartLine(line.copy(quantity = quantity))
    }

    override suspend fun remove(lineId: String) = local.deleteCartLine(lineId)
    override suspend fun clear() { local.clearCart(); local.clearSimulateLines() }

    override suspend fun simulate(): AppResult<Unit> = safeCall {
        val request = local.observeCart().first().map { SimulateRequestDto(it.product.productCode, it.quantity) }
        if (request.isEmpty()) error("سبد خرید خالی است")
        val response = api.simulate(request)
        if (response.hasError == true) error(response.message ?: "محاسبه سفارش ناموفق بود")
        local.replaceSimulateLines(response.items.map { it.toDomain() })
    }

    override suspend fun checkout(addressId: String, paymentTermId: String): AppResult<Unit> = safeCall {
        val lines = local.observeCart().first()
        if (lines.isEmpty()) error("سبد خرید خالی است")
        val request = lines.map { InsertCartRequestDto(addressId, paymentTermId, it.product.productCode, it.quantity) }
        val response = api.insertCart(request)
        if (response.hasError == true || !response.success) error(response.message ?: "ثبت سفارش ناموفق بود")
        clear()
    }
}

class CheckoutRepositoryImpl(
    private val api: EShopApi,
    private val local: LocalDataSource
) : CheckoutRepository {
    override fun observeAddresses(): Flow<List<OrderAddress>> = local.observeAddresses()
    override fun observePaymentMethods(): Flow<List<PaymentMethod>> = local.observePaymentMethods()

    override suspend fun refreshCheckoutData(): AppResult<Unit> = safeCall {
        val addresses = api.addresses()
        val payments = api.paymentTerms()
        if (addresses.hasError == true) error(addresses.message ?: "دریافت آدرس‌ها ناموفق بود")
        if (payments.hasError == true) error(payments.message ?: "دریافت روش‌های پرداخت ناموفق بود")
        local.replaceAddresses(addresses.items.map { it.toDomain() })
        local.replacePaymentMethods(payments.items.map { it.toDomain() })
    }

    override suspend fun saveAddressLocation(addressId: String, point: GeoPoint): AppResult<Unit> = safeCall {
        require(addressId.isNotBlank()) { "آدرس انتخاب نشده است" }
        require(point.isValid) { "مختصات انتخاب‌شده معتبر نیست" }
        local.saveAddressLocation(addressId, point)
    }
}

class OrderRepositoryImpl(
    private val api: EShopApi,
    private val local: LocalDataSource
) : OrderRepository {
    override fun observeOrderHistory(): Flow<List<OrderHistory>> = local.observeOrderHistory()
    override fun observeOrderDetails(cartCode: Int): Flow<List<OrderDetail>> = local.observeOrderDetails(cartCode)

    override suspend fun refreshHistory(customerId: String, fromDate: String, endDate: String): AppResult<Unit> = safeCall {
        val response = api.reportHistory(ReportHistoryRequestDto(customerId, fromDate, endDate))
        if (response.hasError == true) error(response.message ?: "دریافت گزارش سفارش‌ها ناموفق بود")
        local.replaceOrderHistory(response.items.map { it.toDomain() })
    }

    override suspend fun refreshDetails(cartCode: Int): AppResult<Unit> = safeCall {
        val response = api.cartDetails(cartCode)
        if (response.hasError == true) error(response.message ?: "دریافت جزئیات سفارش ناموفق بود")
        local.replaceOrderDetails(cartCode, response.items.map { it.toDomain() })
    }
}

class AdminRepositoryImpl(private val api: EShopApi) : AdminRepository {
    override suspend fun refreshSnapshot(): AppResult<AdminSnapshot> = safeCall {
        val dashboard = api.adminDashboard().requireData("دریافت داشبورد ناموفق بود").toDomain()
        val customers = api.adminCustomers().requireData("دریافت مشتریان ناموفق بود").map { it.toDomain() }
        val addresses = api.adminAddresses().requireData("دریافت آدرس‌ها ناموفق بود").map { it.toDomain() }
        val groups = api.adminProductGroups().requireData("دریافت دسته‌بندی‌ها ناموفق بود").map { it.toDomain() }
        val products = api.adminProducts().requireData("دریافت محصولات ناموفق بود").map { it.toDomain() }
        val discounts = api.adminDiscounts().requireData("دریافت تخفیف‌ها ناموفق بود").map { it.toDomain() }
        val banners = api.adminBanners().requireData("دریافت بنرها ناموفق بود").map { it.toDomain() }
        val payments = api.adminPaymentTerms().requireData("دریافت روش‌های پرداخت ناموفق بود").map { it.toDomain() }
        AdminSnapshot(dashboard, customers, addresses, groups, products, discounts, banners, payments)
    }

    override suspend fun deleteCustomer(id: String): AppResult<Unit> = deleteCall { api.adminDeleteCustomer(id) }
    override suspend fun deleteAddress(id: String): AppResult<Unit> = deleteCall { api.adminDeleteAddress(id) }
    override suspend fun deleteProductGroup(code: Int): AppResult<Unit> = deleteCall { api.adminDeleteProductGroup(code) }
    override suspend fun deleteProduct(id: String): AppResult<Unit> = deleteCall { api.adminDeleteProduct(id) }
    override suspend fun deleteDiscount(id: String): AppResult<Unit> = deleteCall { api.adminDeleteDiscount(id) }
    override suspend fun deleteBanner(id: String): AppResult<Unit> = deleteCall { api.adminDeleteBanner(id) }
    override suspend fun deletePaymentTerm(id: String): AppResult<Unit> = deleteCall { api.adminDeletePaymentTerm(id) }

    override suspend fun createCustomer(request: UpsertCustomerRequestDto): AppResult<User> = safeCall { api.adminCreateCustomer(request).requireData("ثبت مشتری ناموفق بود").toDomain() }
    override suspend fun updateCustomer(id: String, request: UpsertCustomerRequestDto): AppResult<User> = safeCall { api.adminUpdateCustomer(id, request).requireData("ویرایش مشتری ناموفق بود").toDomain() }
    override suspend fun createAddress(request: UpsertAddressRequestDto): AppResult<OrderAddress> = safeCall { api.adminCreateAddress(request).requireData("ثبت آدرس ناموفق بود").toDomain() }
    override suspend fun updateAddress(id: String, request: UpsertAddressRequestDto): AppResult<OrderAddress> = safeCall { api.adminUpdateAddress(id, request).requireData("ویرایش آدرس ناموفق بود").toDomain() }
    override suspend fun upsertProductGroup(request: UpsertProductGroupRequestDto): AppResult<ProductGroup> = safeCall { api.adminUpsertProductGroup(request).requireData("ثبت دسته‌بندی ناموفق بود").toDomain() }
    override suspend fun createProduct(request: UpsertProductRequestDto): AppResult<Product> = safeCall { api.adminCreateProduct(request).requireData("ثبت محصول ناموفق بود").toDomain() }
    override suspend fun updateProduct(id: String, request: UpsertProductRequestDto): AppResult<Product> = safeCall { api.adminUpdateProduct(id, request).requireData("ویرایش محصول ناموفق بود").toDomain() }
    override suspend fun createDiscount(request: UpsertDiscountRequestDto): AppResult<DiscountRule> = safeCall { api.adminCreateDiscount(request).requireData("ثبت تخفیف ناموفق بود").toDomain() }
    override suspend fun updateDiscount(id: String, request: UpsertDiscountRequestDto): AppResult<DiscountRule> = safeCall { api.adminUpdateDiscount(id, request).requireData("ویرایش تخفیف ناموفق بود").toDomain() }
    override suspend fun createBanner(request: UpsertBannerRequestDto): AppResult<Banner> = safeCall { api.adminCreateBanner(request).requireData("ثبت بنر ناموفق بود").toDomain() }
    override suspend fun updateBanner(id: String, request: UpsertBannerRequestDto): AppResult<Banner> = safeCall { api.adminUpdateBanner(id, request).requireData("ویرایش بنر ناموفق بود").toDomain() }
    override suspend fun createPaymentTerm(request: UpsertPaymentTermRequestDto): AppResult<PaymentMethod> = safeCall { api.adminCreatePaymentTerm(request).requireData("ثبت روش پرداخت ناموفق بود").toDomain() }
    override suspend fun updatePaymentTerm(id: String, request: UpsertPaymentTermRequestDto): AppResult<PaymentMethod> = safeCall { api.adminUpdatePaymentTerm(id, request).requireData("ویرایش روش پرداخت ناموفق بود").toDomain() }

    private suspend fun deleteCall(block: suspend () -> BaseResponseDto<Boolean>): AppResult<Unit> = safeCall {
        val response = block()
        if (response.hasError == true || response.data != true) error(response.message ?: "حذف رکورد ناموفق بود")
    }

    private fun <T> BaseResponseDto<T>.requireData(defaultMessage: String): T {
        if (hasError == true) error(message ?: defaultMessage)
        return data ?: error(message ?: defaultMessage)
    }
}
