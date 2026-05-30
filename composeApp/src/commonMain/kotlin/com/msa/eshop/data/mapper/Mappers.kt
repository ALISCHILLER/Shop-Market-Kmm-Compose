package com.msa.eshop.data.mapper

import com.msa.eshop.data.remote.dto.*
import com.msa.eshop.domain.model.*

fun UserDto.toDomain(fallbackRole: UserRole? = null): User = User(
    id = id ?: customerCode.orEmpty(),
    customerCode = customerCode.orEmpty(),
    customerName = customerName,
    mobile = mobile,
    phone = phone,
    center = center,
    nationalCode = nationalCode,
    role = fallbackRole ?: UserRole.fromBackend(role),
    enabled = enabled ?: true
)

fun ProductDto.toDomain(): Product = Product(
    id = id ?: productCode?.toString().orEmpty(),
    productName = productName,
    productCode = productCode ?: 0,
    fullNameKala1 = fullNameKala1,
    unit1 = unit1,
    unitId1 = unitId1 ?: unitid1,
    convertFactor1 = convertFactor1 ?: 1,
    fullNameKala2 = fullNameKala2,
    unit2 = unit2,
    convertFactor2 = convertFactor2 ?: 1,
    unitId2 = unitId2 ?: unitid2,
    productGroupCode = productGroupCode ?: 0,
    price = price ?: 0,
    isDiscount = isDiscount ?: isDiscounts ?: false,
    productImage = productImage
)

fun ProductGroupDto.toDomain(): ProductGroup = ProductGroup(
    productCategoryCode = productCategoryCode ?: 0,
    productCategoryName = productCategoryName,
    productCategoryImage = productCategoryImage,
    productCategoryImageUnselect = productCategoryImageUnselect
)

fun BannerDto.toDomain(): Banner = Banner(
    id = id.orEmpty(),
    bannerImage = bannerImage,
    bannerName = bannerName
)

fun DiscountDto.toDomain(): DiscountRule = DiscountRule(
    id = id.orEmpty(),
    productId = productId.orEmpty(),
    discountPercent = discountPercent ?: 0,
    fromNumber = fromNumber ?: 0,
    endNumber = endNumber ?: 0
)

fun OrderAddressDto.toDomain(): OrderAddress = OrderAddress(
    id = id.orEmpty(),
    centerName = centerName,
    customerAddress = customerAddress,
    customerMobile = customerMobile,
    customerPhone = customerPhone,
    customerId = customerId,
    latitude = latitude ?: lat,
    longitude = longitude ?: lng,
    isDefault = isDefault ?: false
)

fun PaymentTermDto.toDomain(): PaymentMethod = PaymentMethod(
    id = id.orEmpty(),
    name = name.orEmpty(),
    deadLine = deadLine ?: 0,
    immediateDiscountPercent = immediateDiscountPercent ?: 0,
    receiptDiscountPercent = receiptDiscountPercent ?: 0,
    chequeDiscountPercent = chequeDiscountPercent ?: 0,
    active = active ?: true
)

fun SimulateDto.toDomain(): SimulateLine = SimulateLine(
    id = id ?: productCode?.toString().orEmpty(),
    productCode = productCode ?: 0,
    productName = productName.orEmpty(),
    quantity = quantity ?: 0,
    price = price ?: 0,
    discountPercent = discountPercent ?: 0,
    finalPrice = finalPrice ?: 0,
    finalPriceDiscount = finalPriceDiscount ?: priceByDiscountPercent ?: 0,
    priceDiscount = priceDiscount ?: 0,
    taxIncludedPrice = priceByDiscountPercentAndTax ?: finalPrice ?: 0,
    receiptTotal = priceByDiscountPercentAndTaxReceipt ?: 0,
    chequeTotal = priceByDiscountPercentAndTaxCheque ?: 0,
    immediateTotal = priceByDiscountPercentAndTaxImmediate ?: 0,
    productImage = productImage,
    unit1 = unit1,
    unit2 = unit2
)

fun DiscountDto.toSimulateLine(): SimulateLine = SimulateLine(
    id = id.orEmpty(),
    productCode = productId?.toIntOrNull() ?: 0,
    productName = "تخفیف محصول",
    quantity = fromNumber ?: 0,
    price = 0,
    discountPercent = discountPercent ?: 0,
    finalPrice = 0,
    finalPriceDiscount = 0,
    priceDiscount = 0,
    taxIncludedPrice = 0,
    receiptTotal = 0,
    chequeTotal = 0,
    immediateTotal = 0,
    productImage = null,
    unit1 = null,
    unit2 = null
)

fun OrderHistoryDto.toDomain(): OrderHistory = OrderHistory(
    id = id.orEmpty(),
    customerCode = customerCode.orEmpty(),
    customerName = customerName.orEmpty(),
    date = date.orEmpty(),
    address = address.orEmpty(),
    status = status.orEmpty(),
    color = color.orEmpty(),
    cartCode = cartCode ?: 0
)

fun OrderDetailDto.toDomain(): OrderDetail = OrderDetail(
    id = id.orEmpty(),
    cartCode = cartCode ?: 0,
    customerAddress = customerAddress.orEmpty(),
    customerName = customerName.orEmpty(),
    discount = discount ?: 0,
    price = price ?: 0,
    productCode = productCode.orEmpty(),
    productImageUrl = productImageUrl.orEmpty(),
    productName = productName.orEmpty(),
    quantity = quantity ?: 0,
    salesDate = salesDate.orEmpty(),
    statusName = statusName.orEmpty(),
    tax = tax ?: 0,
    total = total ?: 0
)

fun DashboardDto.toDomain(): Dashboard = Dashboard(
    customers = customers ?: 0,
    products = products ?: 0,
    categories = categories ?: 0,
    carts = carts ?: 0,
    revenue = revenue ?: 0
)
