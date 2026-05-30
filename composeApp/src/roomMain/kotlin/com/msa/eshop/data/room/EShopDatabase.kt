package com.msa.eshop.data.room

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor

@Database(
    entities = [
        AuthSessionEntity::class,
        UserEntity::class,
        ProductEntity::class,
        ProductGroupEntity::class,
        BannerEntity::class,
        CartLineEntity::class,
        SimulateLineEntity::class,
        OrderAddressEntity::class,
        PaymentMethodEntity::class,
        OrderHistoryEntity::class,
        OrderDetailEntity::class
    ],
    version = 8,
    exportSchema = true
)
@ConstructedBy(EShopDatabaseConstructor::class)
abstract class EShopDatabase : RoomDatabase() {
    abstract fun authSessionDao(): AuthSessionDao
    abstract fun userDao(): UserDao
    abstract fun catalogDao(): CatalogDao
    abstract fun cartDao(): CartDao
    abstract fun simulateDao(): SimulateDao
    abstract fun checkoutDao(): CheckoutDao
    abstract fun orderDao(): OrderDao
}

@Suppress("KotlinNoActualForExpect")
expect object EShopDatabaseConstructor : RoomDatabaseConstructor<EShopDatabase> {
    override fun initialize(): EShopDatabase
}
