package com.msa.eshop.data.room

import com.msa.eshop.domain.model.*

fun User.toEntity() = UserEntity(id, customerCode, customerName, mobile, phone, center, nationalCode, role.name, enabled)
fun UserEntity.toDomain() = User(id, customerCode, customerName, mobile, phone, center, nationalCode, UserRole.fromBackend(role), enabled)

fun Product.toEntity() = ProductEntity(id, productName, productCode, fullNameKala1, unit1, unitId1, convertFactor1, fullNameKala2, unit2, convertFactor2, unitId2, productGroupCode, price, isDiscount, productImage)
fun ProductEntity.toDomain() = Product(id, productName, productCode, fullNameKala1, unit1, unitId1, convertFactor1, fullNameKala2, unit2, convertFactor2, unitId2, productGroupCode, price, isDiscount, productImage)

fun ProductGroup.toEntity() = ProductGroupEntity(productCategoryCode, productCategoryName, productCategoryImage, productCategoryImageUnselect)
fun ProductGroupEntity.toDomain() = ProductGroup(productCategoryCode, productCategoryName, productCategoryImage, productCategoryImageUnselect)

fun Banner.toEntity() = BannerEntity(id, bannerImage, bannerName)
fun BannerEntity.toDomain() = Banner(id, bannerImage, bannerName)

fun CartLine.toEntity() = CartLineEntity(id, product.id, quantity, selectedUnitId, selectedUnitTitle)
fun CartLineEntity.toDomain(product: Product) = CartLine(id, product, quantity, selectedUnitId, selectedUnitTitle)

fun SimulateLine.toEntity() = SimulateLineEntity(id, productCode, productName, quantity, price, discountPercent, finalPrice, finalPriceDiscount, priceDiscount, taxIncludedPrice, receiptTotal, chequeTotal, immediateTotal, productImage, unit1, unit2)
fun SimulateLineEntity.toDomain() = SimulateLine(id, productCode, productName, quantity, price, discountPercent, finalPrice, finalPriceDiscount, priceDiscount, taxIncludedPrice, receiptTotal, chequeTotal, immediateTotal, productImage, unit1, unit2)

fun OrderAddress.toEntity() = OrderAddressEntity(id, centerName, customerAddress, customerMobile, customerPhone, customerId, latitude, longitude, isDefault)
fun OrderAddressEntity.toDomain() = OrderAddress(id, centerName, customerAddress, customerMobile, customerPhone, customerId, latitude, longitude, isDefault)

fun PaymentMethod.toEntity() = PaymentMethodEntity(id, name, deadLine, immediateDiscountPercent, receiptDiscountPercent, chequeDiscountPercent, active)
fun PaymentMethodEntity.toDomain() = PaymentMethod(id, name, deadLine, immediateDiscountPercent, receiptDiscountPercent, chequeDiscountPercent, active)

fun OrderHistory.toEntity() = OrderHistoryEntity(id, customerCode, customerName, date, address, status, color, cartCode)
fun OrderHistoryEntity.toDomain() = OrderHistory(id, customerCode, customerName, date, address, status, color, cartCode)

fun OrderDetail.toEntity() = OrderDetailEntity(id, cartCode, customerAddress, customerName, discount, price, productCode, productImageUrl, productName, quantity, salesDate, statusName, tax, total)
fun OrderDetailEntity.toDomain() = OrderDetail(id, cartCode, customerAddress, customerName, discount, price, productCode, productImageUrl, productName, quantity, salesDate, statusName, tax, total)
