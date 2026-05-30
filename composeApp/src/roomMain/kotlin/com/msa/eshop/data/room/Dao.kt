package com.msa.eshop.data.room

import androidx.room.*
import kotlinx.coroutines.flow.Flow


@Dao
interface AuthSessionDao {
    @Query("SELECT token FROM auth_session WHERE id = 'default' LIMIT 1")
    fun observeToken(): Flow<String?>

    @Query("SELECT EXISTS(SELECT 1 FROM auth_session WHERE id = 'default' AND biometricEnabled = 1)")
    fun observeBiometricEnabled(): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(session: AuthSessionEntity)

    @Query("UPDATE auth_session SET biometricEnabled = :enabled WHERE id = 'default'")
    suspend fun setBiometricEnabled(enabled: Boolean)

    @Query("DELETE FROM auth_session")
    suspend fun clear()
}

@Dao
interface UserDao {
    @Query("SELECT * FROM users LIMIT 1")
    fun observeUser(): Flow<UserEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(user: UserEntity)

    @Query("DELETE FROM users")
    suspend fun clear()
}

@Dao
interface CatalogDao {
    @Query(
        """
        SELECT * FROM products
        WHERE (:groupCode IS NULL OR :groupCode = 99 OR productGroupCode = :groupCode)
          AND (:query = '' OR productName LIKE '%' || :query || '%' OR fullNameKala1 LIKE '%' || :query || '%' OR CAST(productCode AS TEXT) LIKE '%' || :query || '%')
        ORDER BY productName ASC
        """
    )
    fun observeProducts(groupCode: Int?, query: String): Flow<List<ProductEntity>>

    @Query("SELECT * FROM product_groups ORDER BY productCategoryCode ASC")
    fun observeGroups(): Flow<List<ProductGroupEntity>>

    @Query("SELECT * FROM banners")
    fun observeBanners(): Flow<List<BannerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProducts(products: List<ProductEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGroups(groups: List<ProductGroupEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBanners(banners: List<BannerEntity>)

    @Query("DELETE FROM products")
    suspend fun clearProducts()

    @Query("DELETE FROM product_groups")
    suspend fun clearGroups()

    @Query("DELETE FROM banners")
    suspend fun clearBanners()
}

@Dao
interface CartDao {
    @Query("SELECT * FROM cart_lines")
    fun observeCartLines(): Flow<List<CartLineEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(line: CartLineEntity)

    @Query("DELETE FROM cart_lines WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM cart_lines")
    suspend fun clear()
}

@Dao
interface SimulateDao {
    @Query("SELECT * FROM simulate_lines")
    fun observeLines(): Flow<List<SimulateLineEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(lines: List<SimulateLineEntity>)

    @Query("DELETE FROM simulate_lines")
    suspend fun clear()
}

@Dao
interface CheckoutDao {
    @Query("SELECT * FROM order_addresses")
    fun observeAddresses(): Flow<List<OrderAddressEntity>>

    @Query("SELECT * FROM order_addresses")
    suspend fun getAddressesOnce(): List<OrderAddressEntity>

    @Query("UPDATE order_addresses SET latitude = :latitude, longitude = :longitude WHERE id = :addressId")
    suspend fun updateAddressLocation(addressId: String, latitude: Double, longitude: Double)

    @Query("SELECT * FROM payment_methods")
    fun observePaymentMethods(): Flow<List<PaymentMethodEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAddresses(items: List<OrderAddressEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPaymentMethods(items: List<PaymentMethodEntity>)

    @Query("DELETE FROM order_addresses")
    suspend fun clearAddresses()

    @Query("DELETE FROM payment_methods")
    suspend fun clearPaymentMethods()
}

@Dao
interface OrderDao {
    @Query("SELECT * FROM order_history ORDER BY cartCode DESC")
    fun observeHistory(): Flow<List<OrderHistoryEntity>>

    @Query("SELECT * FROM order_details WHERE cartCode = :cartCode")
    fun observeDetails(cartCode: Int): Flow<List<OrderDetailEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHistory(items: List<OrderHistoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDetails(items: List<OrderDetailEntity>)

    @Query("DELETE FROM order_history")
    suspend fun clearHistory()

    @Query("DELETE FROM order_details WHERE cartCode = :cartCode")
    suspend fun clearDetails(cartCode: Int)
}
