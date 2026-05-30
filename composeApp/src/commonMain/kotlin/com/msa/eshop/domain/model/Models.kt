package com.msa.eshop.domain.model

data class User(
    val id: String,
    val customerCode: String,
    val customerName: String?,
    val mobile: String?,
    val phone: String?,
    val center: String?,
    val nationalCode: String?,
    val role: UserRole = UserRole.Customer,
    val enabled: Boolean = true
) {
    val isAdmin: Boolean get() = role == UserRole.Admin
}

enum class UserRole { Customer, Admin;
    companion object {
        fun fromBackend(value: String?): UserRole = when (value?.trim()?.uppercase()) {
            "ADMIN", "ROLE_ADMIN" -> Admin
            else -> Customer
        }
    }
}

data class Product(
    val id: String,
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

data class ProductGroup(
    val productCategoryCode: Int,
    val productCategoryName: String?,
    val productCategoryImage: String?,
    val productCategoryImageUnselect: String?
)

data class Banner(
    val id: String,
    val bannerImage: String?,
    val bannerName: String?
)

data class DiscountRule(
    val id: String,
    val productId: String,
    val discountPercent: Int,
    val fromNumber: Int,
    val endNumber: Int
)

data class CartLine(
    val id: String,
    val product: Product,
    val quantity: Int,
    val selectedUnitId: String?,
    val selectedUnitTitle: String?
) {
    val totalPrice: Int get() = product.price * quantity
}

data class SimulateLine(
    val id: String,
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

data class OrderAddress(
    val id: String,
    val centerName: String?,
    val customerAddress: String?,
    val customerMobile: String?,
    val customerPhone: String?,
    /**
     * Backend mobile DTO currently does not return customerId in every endpoint.
     * The field is nullable so admin forms can preserve it when the backend starts returning it.
     */
    val customerId: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val isDefault: Boolean = false
) {
    val geoPoint: com.msa.eshop.core.GeoPoint?
        get() = if (latitude != null && longitude != null) com.msa.eshop.core.GeoPoint(latitude, longitude).takeIf { it.isValid } else null
    val hasExactLocation: Boolean get() = geoPoint != null
}

data class PaymentMethod(
    val id: String,
    val name: String,
    val deadLine: Int,
    val immediateDiscountPercent: Int = 0,
    val receiptDiscountPercent: Int = 0,
    val chequeDiscountPercent: Int = 0,
    val active: Boolean = true
)

data class OrderHistory(
    val id: String,
    val customerCode: String,
    val customerName: String,
    val date: String,
    val address: String,
    val status: String,
    val color: String,
    val cartCode: Int
)

data class OrderDetail(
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

data class Dashboard(
    val customers: Long,
    val products: Long,
    val categories: Long,
    val carts: Long,
    val revenue: Long
)

data class AdminSnapshot(
    val dashboard: Dashboard? = null,
    val customers: List<User> = emptyList(),
    val addresses: List<OrderAddress> = emptyList(),
    val productGroups: List<ProductGroup> = emptyList(),
    val products: List<Product> = emptyList(),
    val discounts: List<DiscountRule> = emptyList(),
    val banners: List<Banner> = emptyList(),
    val paymentMethods: List<PaymentMethod> = emptyList()
)
