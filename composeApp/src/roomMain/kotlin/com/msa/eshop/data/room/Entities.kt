package com.msa.eshop.data.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity("auth_session")
data class AuthSessionEntity(
    @PrimaryKey val id: String = "default",
    val token: String,
    val updatedAtEpochMillis: Long,
    val biometricEnabled: Boolean = false
)


@Entity("users")
data class UserEntity(
    @PrimaryKey val id: String,
    val customerCode: String,
    val customerName: String?,
    val mobile: String?,
    val phone: String?,
    val center: String?,
    val nationalCode: String?,
    val role: String,
    val enabled: Boolean
)

@Entity("products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val productName: String?,
    val productCode: Int,
    val fullNameKala1: String?,
    val unit1: String?,
    val unitId1: String?,
    val convertFactor1: Int,
    val fullNameKala2: String?,
    val unit2: String?,
    val convertFactor2: Int,
    val unitId2: String?,
    val productGroupCode: Int,
    val price: Int,
    val isDiscount: Boolean,
    val productImage: String?
)

@Entity("product_groups")
data class ProductGroupEntity(
    @PrimaryKey val productCategoryCode: Int,
    val productCategoryName: String?,
    val productCategoryImage: String?,
    val productCategoryImageUnselect: String?
)

@Entity("banners")
data class BannerEntity(@PrimaryKey val id: String, val bannerImage: String?, val bannerName: String?)

@Entity("cart_lines")
data class CartLineEntity(
    @PrimaryKey val id: String,
    val productId: String,
    val quantity: Int,
    val selectedUnitId: String?,
    val selectedUnitTitle: String?
)

@Entity("simulate_lines")
data class SimulateLineEntity(
    @PrimaryKey val id: String,
    val productCode: Int,
    val productName: String,
    val quantity: Int,
    val price: Int,
    val discountPercent: Int,
    val finalPrice: Int,
    val finalPriceDiscount: Int,
    val priceDiscount: Int,
    val taxIncludedPrice: Int,
    val receiptTotal: Int,
    val chequeTotal: Int,
    val immediateTotal: Int,
    val productImage: String?,
    val unit1: String?,
    val unit2: String?
)

@Entity("order_addresses")
data class OrderAddressEntity(
    @PrimaryKey val id: String,
    val centerName: String?,
    val customerAddress: String?,
    val customerMobile: String?,
    val customerPhone: String?,
    val customerId: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val isDefault: Boolean = false
)

@Entity("payment_methods")
data class PaymentMethodEntity(
    @PrimaryKey val id: String,
    val name: String,
    val deadLine: Int,
    val immediateDiscountPercent: Int = 0,
    val receiptDiscountPercent: Int = 0,
    val chequeDiscountPercent: Int = 0,
    val active: Boolean = true
)

@Entity("order_history")
data class OrderHistoryEntity(
    @PrimaryKey val id: String,
    val customerCode: String,
    val customerName: String,
    val date: String,
    val address: String,
    val status: String,
    val color: String,
    val cartCode: Int
)

@Entity("order_details", primaryKeys = ["id", "cartCode"])
data class OrderDetailEntity(
    val id: String,
    val cartCode: Int,
    val customerAddress: String,
    val customerName: String,
    val discount: Int,
    val price: Int,
    val productCode: String,
    val productImageUrl: String,
    val productName: String,
    val quantity: Int,
    val salesDate: String,
    val statusName: String,
    val tax: Int,
    val total: Int
)
