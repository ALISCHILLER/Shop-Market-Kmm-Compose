package com.msa.eshop.data.remote

import com.msa.eshop.data.local.SessionStore
import com.msa.eshop.data.remote.dto.*
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpRequestRetry
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.URLBuilder
import io.ktor.http.contentType
import io.ktor.client.request.header
import io.ktor.http.encodedPath
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json

@OptIn(ExperimentalSerializationApi::class)
fun createHttpClient(config: AppConfig, sessionStore: SessionStore): HttpClient = HttpClient {
    expectSuccess = true
    install(ContentNegotiation) {
        json(Json {
            ignoreUnknownKeys = true
            explicitNulls = false
            isLenient = true
            encodeDefaults = true
        })
    }
    install(HttpTimeout) {
        requestTimeoutMillis = 60_000
        connectTimeoutMillis = 30_000
        socketTimeoutMillis = 60_000
    }
    install(HttpRequestRetry) {
        retryOnServerErrors(maxRetries = 2)
        exponentialDelay()
    }
    install(Logging) {
        level = if (config.enableNetworkLogs) LogLevel.INFO else LogLevel.NONE
    }
    install(Auth) {
        bearer {
            loadTokens {
                sessionStore.token.value?.let { BearerTokens(it, refreshToken = "") }
            }
            sendWithoutRequest { sessionStore.token.value != null }
        }
    }
    defaultRequest {
        url(config.baseUrl)
        header(HttpHeaders.Accept, ContentType.Application.Json)
        header(HttpHeaders.UserAgent, "ZarMarket-KMM/4.0")
    }
}

class EShopApi(
    private val client: HttpClient,
    private val config: AppConfig
) {
    private fun endpoint(path: String): String = URLBuilder(config.baseUrl).apply {
        encodedPath = "/api/${config.apiVersion}/$path"
    }.buildString()


    suspend fun remoteHealth(): RemoteHealthDto = client.get("${config.baseUrl}/actuator/health").body()
    suspend fun remoteInfo(): RemoteInfoDto = client.get("${config.baseUrl}/actuator/info").body()

    suspend fun login(request: TokenRequestDto): TokenResponseDto =
        client.post(endpoint("User/loginUser")) { contentType(ContentType.Application.Json); setBody(request) }.body()

    suspend fun profile(): UserResponseDto = client.get(endpoint("User/CustomerProfile")).body()
    suspend fun products(): ProductResponseDto = client.get(endpoint("Product/GetListKala")).body()
    suspend fun productGroups(): ProductGroupResponseDto = client.get(endpoint("Product/GetProductCategory")).body()
    suspend fun banners(): BannerResponseDto = client.get(endpoint("Banner/GetBanner")).body()

    suspend fun discounts(productIdOrCode: String): DiscountResponseDto =
        client.get(endpoint("Product/GetListDiscounts")) { parameter("ProductID", productIdOrCode) }.body()

    suspend fun simulate(request: List<SimulateRequestDto>): SimulateResponseDto =
        client.post(endpoint("Cart/GetCartSimulateRsult")) { contentType(ContentType.Application.Json); setBody(request) }.body()

    suspend fun addresses(): OrderAddressResponseDto = client.get(endpoint("User/GetCustomerAddress")).body()
    suspend fun paymentTerms(): PaymentTermResponseDto = client.get(endpoint("Cart/GetPaymentTerm")).body()

    suspend fun insertCart(request: List<InsertCartRequestDto>): InsertCartResponseDto =
        client.post(endpoint("Cart/InsertCart")) { contentType(ContentType.Application.Json); setBody(request) }.body()

    suspend fun reportHistory(request: ReportHistoryRequestDto): ReportHistoryResponseDto =
        client.post(endpoint("Cart/ReportHistoryCustomer")) { contentType(ContentType.Application.Json); setBody(request) }.body()

    suspend fun cartDetails(cartCode: Int): ReportCartDetailsResponseDto =
        client.get(endpoint("Cart/ReportCartDetails")) { parameter("CartCode", cartCode) }.body()

    suspend fun changePassword(request: ChangePasswordRequestDto): ChangePasswordResponseDto =
        client.post(endpoint("User/changepassword")) { contentType(ContentType.Application.Json); setBody(request) }.body()

    suspend fun adminDashboard(): BaseResponseDto<DashboardDto> = client.get(endpoint("admin/dashboard")).body()
    suspend fun adminCustomers(): BaseResponseDto<List<UserDto>> = client.get(endpoint("admin/customers")).body()
    suspend fun adminCreateCustomer(request: UpsertCustomerRequestDto): BaseResponseDto<UserDto> =
        client.post(endpoint("admin/customers")) { contentType(ContentType.Application.Json); setBody(request) }.body()
    suspend fun adminUpdateCustomer(id: String, request: UpsertCustomerRequestDto): BaseResponseDto<UserDto> =
        client.put(endpoint("admin/customers/$id")) { contentType(ContentType.Application.Json); setBody(request) }.body()
    suspend fun adminDeleteCustomer(id: String): BaseResponseDto<Boolean> = client.delete(endpoint("admin/customers/$id")).body()

    suspend fun adminAddresses(customerId: String? = null): BaseResponseDto<List<OrderAddressDto>> =
        client.get(endpoint("admin/addresses")) { if (!customerId.isNullOrBlank()) parameter("customerId", customerId) }.body()
    suspend fun adminCreateAddress(request: UpsertAddressRequestDto): BaseResponseDto<OrderAddressDto> =
        client.post(endpoint("admin/addresses")) { contentType(ContentType.Application.Json); setBody(request) }.body()
    suspend fun adminUpdateAddress(id: String, request: UpsertAddressRequestDto): BaseResponseDto<OrderAddressDto> =
        client.put(endpoint("admin/addresses/$id")) { contentType(ContentType.Application.Json); setBody(request) }.body()
    suspend fun adminDeleteAddress(id: String): BaseResponseDto<Boolean> = client.delete(endpoint("admin/addresses/$id")).body()

    suspend fun adminProductGroups(): BaseResponseDto<List<ProductGroupDto>> = client.get(endpoint("admin/product-groups")).body()
    suspend fun adminUpsertProductGroup(request: UpsertProductGroupRequestDto): BaseResponseDto<ProductGroupDto> =
        client.post(endpoint("admin/product-groups")) { contentType(ContentType.Application.Json); setBody(request) }.body()
    suspend fun adminDeleteProductGroup(code: Int): BaseResponseDto<Boolean> = client.delete(endpoint("admin/product-groups/$code")).body()

    suspend fun adminProducts(): BaseResponseDto<List<ProductDto>> = client.get(endpoint("admin/products")).body()
    suspend fun adminCreateProduct(request: UpsertProductRequestDto): BaseResponseDto<ProductDto> =
        client.post(endpoint("admin/products")) { contentType(ContentType.Application.Json); setBody(request) }.body()
    suspend fun adminUpdateProduct(id: String, request: UpsertProductRequestDto): BaseResponseDto<ProductDto> =
        client.put(endpoint("admin/products/$id")) { contentType(ContentType.Application.Json); setBody(request) }.body()
    suspend fun adminDeleteProduct(id: String): BaseResponseDto<Boolean> = client.delete(endpoint("admin/products/$id")).body()

    suspend fun adminDiscounts(): BaseResponseDto<List<DiscountDto>> = client.get(endpoint("admin/discounts")).body()
    suspend fun adminCreateDiscount(request: UpsertDiscountRequestDto): BaseResponseDto<DiscountDto> =
        client.post(endpoint("admin/discounts")) { contentType(ContentType.Application.Json); setBody(request) }.body()
    suspend fun adminUpdateDiscount(id: String, request: UpsertDiscountRequestDto): BaseResponseDto<DiscountDto> =
        client.put(endpoint("admin/discounts/$id")) { contentType(ContentType.Application.Json); setBody(request) }.body()
    suspend fun adminDeleteDiscount(id: String): BaseResponseDto<Boolean> = client.delete(endpoint("admin/discounts/$id")).body()

    suspend fun adminBanners(): BaseResponseDto<List<BannerDto>> = client.get(endpoint("admin/banners")).body()
    suspend fun adminCreateBanner(request: UpsertBannerRequestDto): BaseResponseDto<BannerDto> =
        client.post(endpoint("admin/banners")) { contentType(ContentType.Application.Json); setBody(request) }.body()
    suspend fun adminUpdateBanner(id: String, request: UpsertBannerRequestDto): BaseResponseDto<BannerDto> =
        client.put(endpoint("admin/banners/$id")) { contentType(ContentType.Application.Json); setBody(request) }.body()
    suspend fun adminDeleteBanner(id: String): BaseResponseDto<Boolean> = client.delete(endpoint("admin/banners/$id")).body()

    suspend fun adminPaymentTerms(): BaseResponseDto<List<PaymentTermDto>> = client.get(endpoint("admin/payment-terms")).body()
    suspend fun adminCreatePaymentTerm(request: UpsertPaymentTermRequestDto): BaseResponseDto<PaymentTermDto> =
        client.post(endpoint("admin/payment-terms")) { contentType(ContentType.Application.Json); setBody(request) }.body()
    suspend fun adminUpdatePaymentTerm(id: String, request: UpsertPaymentTermRequestDto): BaseResponseDto<PaymentTermDto> =
        client.put(endpoint("admin/payment-terms/$id")) { contentType(ContentType.Application.Json); setBody(request) }.body()
    suspend fun adminDeletePaymentTerm(id: String): BaseResponseDto<Boolean> = client.delete(endpoint("admin/payment-terms/$id")).body()
}
