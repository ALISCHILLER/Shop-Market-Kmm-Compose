package com.msa.eshop.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class BaseResponseDto<T>(
    @SerialName("data") val data: T? = null,
    @SerialName("hasError") val hasError: Boolean? = null,
    @SerialName("message") val message: String? = null
)

@Serializable
data class TokenRequestDto(
    @SerialName("customerCode") val customerCode: String? = null,
    @SerialName("password") val password: String? = null
)

@Serializable
data class TokenResponseDto(
    @SerialName("token") val token: String? = null,
    @SerialName("data") val data: String? = null,
    @SerialName("hasError") val hasError: Boolean? = null,
    @SerialName("message") val message: String? = null
) {
    val resolvedToken: String? get() = token ?: data
}

@Serializable
data class UserResponseDto(
    @SerialName("user") val user: List<UserDto> = emptyList(),
    @SerialName("data") val data: List<UserDto>? = null,
    @SerialName("hasError") val hasError: Boolean? = null,
    @SerialName("message") val message: String? = null
) {
    val items: List<UserDto> get() = if (user.isNotEmpty()) user else data.orEmpty()
}

@Serializable
data class UserDto(
    val id: String? = null,
    val customerCode: String? = null,
    val customerName: String? = null,
    val mobile: String? = null,
    val phone: String? = null,
    val center: String? = null,
    val nationalCode: String? = null,
    val password: String? = null,
    val salt: String? = null,
    val role: String? = null,
    val enabled: Boolean? = null
)

@Serializable
data class ProductResponseDto(
    @SerialName("products") val products: List<ProductDto> = emptyList(),
    @SerialName("data") val data: List<ProductDto>? = null,
    @SerialName("hasError") val hasError: Boolean? = null,
    @SerialName("message") val message: String? = null
) { val items: List<ProductDto> get() = if (products.isNotEmpty()) products else data.orEmpty() }

@Serializable
data class ProductDto(
    val id: String? = null,
    val productName: String? = null,
    val productCode: Int? = null,
    val fullNameKala1: String? = null,
    val unit1: String? = null,
    val unitid1: String? = null,
    val unitId1: String? = null,
    val convertFactor1: Int? = null,
    val fullNameKala2: String? = null,
    val unit2: String? = null,
    val convertFactor2: Int? = null,
    val unitid2: String? = null,
    val unitId2: String? = null,
    val productGroupCode: Int? = null,
    val price: Int? = null,
    val isDiscounts: Boolean? = null,
    val isDiscount: Boolean? = null,
    val productImage: String? = null
)

@Serializable
data class ProductGroupResponseDto(
    @SerialName("productGroups") val productGroups: List<ProductGroupDto> = emptyList(),
    @SerialName("data") val data: List<ProductGroupDto>? = null,
    @SerialName("hasError") val hasError: Boolean? = null,
    @SerialName("message") val message: String? = null
) { val items: List<ProductGroupDto> get() = if (productGroups.isNotEmpty()) productGroups else data.orEmpty() }

@Serializable
data class ProductGroupDto(
    val productCategoryCode: Int? = null,
    val productCategoryName: String? = null,
    val productCategoryImage: String? = null,
    val productCategoryImageUnselect: String? = null
)

@Serializable
data class BannerResponseDto(
    @SerialName("banners") val banners: List<BannerDto> = emptyList(),
    @SerialName("data") val data: List<BannerDto>? = null,
    @SerialName("hasError") val hasError: Boolean? = null,
    @SerialName("message") val message: String? = null
) { val items: List<BannerDto> get() = if (banners.isNotEmpty()) banners else data.orEmpty() }

@Serializable
data class BannerDto(
    val bannerImage: String? = null,
    val bannerName: String? = null,
    val id: String? = null
)

@Serializable
data class DiscountResponseDto(
    @SerialName("discountResultModel") val discountResultModel: List<DiscountDto> = emptyList(),
    @SerialName("data") val data: List<DiscountDto>? = null,
    @SerialName("hasError") val hasError: Boolean? = null,
    @SerialName("message") val message: String? = null
) { val items: List<DiscountDto> get() = if (discountResultModel.isNotEmpty()) discountResultModel else data.orEmpty() }

@Serializable
data class DiscountDto(
    val discountPercent: Int? = null,
    val endNumber: Int? = null,
    val fromNumber: Int? = null,
    val id: String? = null,
    val productId: String? = null
)

@Serializable
data class OrderAddressResponseDto(
    @SerialName("orderaddress") val orderAddress: List<OrderAddressDto> = emptyList(),
    @SerialName("data") val data: List<OrderAddressDto>? = null,
    @SerialName("hasError") val hasError: Boolean? = null,
    @SerialName("message") val message: String? = null
) { val items: List<OrderAddressDto> get() = if (orderAddress.isNotEmpty()) orderAddress else data.orEmpty() }

@Serializable
data class OrderAddressDto(
    val centerName: String? = null,
    val customerAddress: String? = null,
    val customerMobile: String? = null,
    val customerPhone: String? = null,
    val id: String? = null,
    val customerId: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val lat: Double? = null,
    val lng: Double? = null,
    val isDefault: Boolean? = null
)

@Serializable
data class PaymentTermResponseDto(
    @SerialName("paymentTerm") val paymentTerm: List<PaymentTermDto> = emptyList(),
    @SerialName("data") val data: List<PaymentTermDto>? = null,
    @SerialName("hasError") val hasError: Boolean? = null,
    @SerialName("message") val message: String? = null
) { val items: List<PaymentTermDto> get() = if (paymentTerm.isNotEmpty()) paymentTerm else data.orEmpty() }

@Serializable
data class PaymentTermDto(
    val deadLine: Int? = null,
    val id: String? = null,
    val name: String? = null,
    val immediateDiscountPercent: Int? = null,
    val receiptDiscountPercent: Int? = null,
    val chequeDiscountPercent: Int? = null,
    val active: Boolean? = null
)

@Serializable
data class SimulateRequestDto(val productCode: Int, val quantity: Int)

@Serializable
data class SimulateResponseDto(
    @SerialName("simulateModel") val simulateModel: List<SimulateDto> = emptyList(),
    @SerialName("data") val data: List<SimulateDto>? = null,
    @SerialName("hasError") val hasError: Boolean? = null,
    @SerialName("message") val message: String? = null
) { val items: List<SimulateDto> get() = if (simulateModel.isNotEmpty()) simulateModel else data.orEmpty() }

@Serializable
data class SimulateDto(
    val convertFactor1: Int? = null,
    val convertFactor2: Int? = null,
    val discountPercent: Int? = null,
    @SerialName("discount_Percent_PaymentTerm_Receipt") val discountPercentReceipt: Int? = null,
    @SerialName("discount_Percent_PaymentTerm_Receipt_Tax") val discountPercentReceiptTax: Int? = null,
    @SerialName("discount_Percent_PaymentTerm_cheque") val discountPercentCheque: Int? = null,
    @SerialName("discount_Percent_PaymentTerm_cheque_Tax") val discountPercentChequeTax: Int? = null,
    @SerialName("discount_Percent_PaymentTerm_immediate") val discountPercentImmediate: Int? = null,
    @SerialName("discount_Percent_PaymentTerm_immediate_Tax") val discountPercentImmediateTax: Int? = null,
    val finalPrice: Int? = null,
    val finalPriceDiscount: Int? = null,
    val fullNameKala1: String? = null,
    val fullNameKala2: String? = null,
    val id: String? = null,
    val isTax: Boolean? = null,
    val paymentTermId: JsonElement? = null,
    val price: Int? = null,
    val priceByDiscountPercent: Int? = null,
    val priceByDiscountPercentAndTax: Int? = null,
    @SerialName("priceByDiscountPercentAndTax_Receipt") val priceByDiscountPercentAndTaxReceipt: Int? = null,
    @SerialName("priceByDiscountPercentAndTax_cheque") val priceByDiscountPercentAndTaxCheque: Int? = null,
    @SerialName("priceByDiscountPercentAndTax_immediate") val priceByDiscountPercentAndTaxImmediate: Int? = null,
    val priceDiscount: Int? = null,
    val productCode: Int? = null,
    val productGroupCode: Int? = null,
    val productImage: String? = null,
    val productName: String? = null,
    val quantity: Int? = null,
    val unit1: String? = null,
    val unit2: String? = null,
    val unitid1: String? = null,
    val unitid2: String? = null
)

@Serializable
data class InsertCartRequestDto(
    val customerAddressId: String,
    val paymentTermId: String,
    val productCode: Int,
    val quantity: Int
)

@Serializable
data class InsertCartResponseDto(
    val insertCart: Boolean? = null,
    @SerialName("data") val data: Boolean? = null,
    @SerialName("hasError") val hasError: Boolean? = null,
    @SerialName("message") val message: String? = null
) { val success: Boolean get() = insertCart ?: data ?: false }

@Serializable
data class ChangePasswordRequestDto(val oldPassword: String, val newPassword: String)

@Serializable
data class ChangePasswordResponseDto(
    val insertCart: Boolean? = null,
    @SerialName("data") val data: Boolean? = null,
    @SerialName("hasError") val hasError: Boolean? = null,
    @SerialName("message") val message: String? = null
) { val success: Boolean get() = insertCart ?: data ?: false }

@Serializable
data class ReportHistoryRequestDto(val customerId: String, val fromDate: String, val endDate: String)

@Serializable
data class ReportHistoryResponseDto(
    @SerialName("reportHistoryCustomer") val reportHistoryCustomer: List<OrderHistoryDto> = emptyList(),
    @SerialName("data") val data: List<OrderHistoryDto>? = null,
    @SerialName("hasError") val hasError: Boolean? = null,
    @SerialName("message") val message: String? = null
) { val items: List<OrderHistoryDto> get() = if (reportHistoryCustomer.isNotEmpty()) reportHistoryCustomer else data.orEmpty() }

@Serializable
data class OrderHistoryDto(
    val id: String? = null,
    val customerCode: String? = null,
    val customerName: String? = null,
    val date: String? = null,
    val address: String? = null,
    val status: String? = null,
    val color: String? = null,
    val cartCode: Int? = null
)

@Serializable
data class ReportCartDetailsResponseDto(
    @SerialName("reportCartDetails") val reportCartDetails: List<OrderDetailDto> = emptyList(),
    @SerialName("data") val data: List<OrderDetailDto>? = null,
    @SerialName("hasError") val hasError: Boolean? = null,
    @SerialName("message") val message: String? = null
) { val items: List<OrderDetailDto> get() = if (reportCartDetails.isNotEmpty()) reportCartDetails else data.orEmpty() }

@Serializable
data class OrderDetailDto(
    val cartCode: Int? = null,
    val customerAddress: String? = null,
    val customerName: String? = null,
    val discount: Int? = null,
    val id: String? = null,
    val price: Int? = null,
    val productCode: String? = null,
    val productImageUrl: String? = null,
    val productName: String? = null,
    val quantity: Int? = null,
    val salesDate: String? = null,
    val statusName: String? = null,
    val tax: Int? = null,
    val total: Int? = null
)

@Serializable
data class DashboardDto(
    val customers: Long? = null,
    val products: Long? = null,
    val categories: Long? = null,
    val carts: Long? = null,
    val revenue: Long? = null
)

@Serializable
data class UpsertCustomerRequestDto(
    val customerCode: String,
    val customerName: String,
    val mobile: String? = null,
    val phone: String? = null,
    val center: String? = null,
    val nationalCode: String? = null,
    val password: String? = null,
    val role: String = "CUSTOMER",
    val enabled: Boolean = true
)

@Serializable
data class UpsertAddressRequestDto(
    val customerId: String,
    val centerName: String,
    val customerAddress: String,
    val customerMobile: String,
    val customerPhone: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val isDefault: Boolean? = null
)

@Serializable
data class UpsertProductGroupRequestDto(
    val productCategoryCode: Int,
    val productCategoryName: String? = null,
    val productCategoryImage: String? = null,
    val productCategoryImageUnselect: String? = null
)

@Serializable
data class UpsertProductRequestDto(
    val productName: String? = null,
    val productCode: Int,
    val fullNameKala1: String? = null,
    val unit1: String? = null,
    val unitid1: String? = null,
    val convertFactor1: Int = 1,
    val fullNameKala2: String? = null,
    val unit2: String? = null,
    val convertFactor2: Int = 1,
    val unitid2: String? = null,
    val productGroupCode: Int,
    val price: Int,
    val isDiscounts: Boolean = false,
    val productImage: String? = null
)

@Serializable
data class UpsertDiscountRequestDto(
    val productId: String,
    val discountPercent: Int,
    val fromNumber: Int,
    val endNumber: Int
)

@Serializable
data class UpsertBannerRequestDto(val bannerImage: String, val bannerName: String)

@Serializable
data class UpsertPaymentTermRequestDto(
    val name: String,
    val deadLine: Int,
    val immediateDiscountPercent: Int = 0,
    val receiptDiscountPercent: Int = 0,
    val chequeDiscountPercent: Int = 0,
    val active: Boolean = true
)

@Serializable
data class RemoteHealthDto(
    val status: String? = null,
    val groups: JsonElement? = null,
    val components: JsonElement? = null
)

@Serializable
data class RemoteInfoDto(
    val app: RemoteAppInfoDto? = null
)

@Serializable
data class RemoteAppInfoDto(
    val name: String? = null,
    val version: String? = null,
    val stack: String? = null
)
