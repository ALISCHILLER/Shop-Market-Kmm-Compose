package com.msa.eshop.di

import com.msa.eshop.core.LocationProvider
import com.msa.eshop.core.biometric.BiometricAuthenticator
import com.msa.eshop.core.biometric.PlatformBiometricAuthenticator
import com.msa.eshop.data.local.SessionStore
import com.msa.eshop.data.remote.AppConfig
import com.msa.eshop.data.remote.EShopApi
import com.msa.eshop.data.remote.createHttpClient
import com.msa.eshop.data.repository.*
import com.msa.eshop.domain.repository.*
import com.msa.eshop.presentation.admin.AdminViewModel
import com.msa.eshop.presentation.cart.CartViewModel
import com.msa.eshop.presentation.catalog.CatalogViewModel
import com.msa.eshop.presentation.checkout.CheckoutViewModel
import com.msa.eshop.presentation.login.LoginViewModel
import com.msa.eshop.presentation.order.OrderDetailsViewModel
import com.msa.eshop.presentation.order.OrdersViewModel
import com.msa.eshop.presentation.profile.ChangePasswordViewModel
import com.msa.eshop.presentation.profile.ProfileViewModel
import com.msa.eshop.presentation.remote.RemoteStatusViewModel
import org.koin.compose.viewmodel.dsl.viewModel
import org.koin.core.KoinApplication
import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.module

fun initKoin(vararg platformModules: Module): KoinApplication {
    GlobalContext.getOrNull()?.let { return it }
    return startKoin { modules(listOf(commonModule) + platformModules) }
}

val commonModule = module {
    single { AppConfig() }
    single { SessionStore() }
    single<BiometricAuthenticator> { PlatformBiometricAuthenticator() }
    single { createHttpClient(get(), get()) }
    single { EShopApi(get(), get()) }

    single<AuthRepository> { AuthRepositoryImpl(get(), get(), get(), get()) }
    single<CatalogRepository> { CatalogRepositoryImpl(get(), get()) }
    single<CartRepository> { CartRepositoryImpl(get(), get()) }
    single<CheckoutRepository> { CheckoutRepositoryImpl(get(), get()) }
    single<OrderRepository> { OrderRepositoryImpl(get(), get()) }
    single<AdminRepository> { AdminRepositoryImpl(get()) }

    viewModel { LoginViewModel(get()) }
    viewModel { CatalogViewModel(get(), get()) }
    viewModel { CartViewModel(get()) }
    viewModel { CheckoutViewModel(get(), get(), get()) }
    viewModel { OrdersViewModel(get(), get()) }
    viewModel { parameters -> OrderDetailsViewModel(parameters.get(), get()) }
    viewModel { ProfileViewModel(get()) }
    viewModel { ChangePasswordViewModel(get()) }
    viewModel { AdminViewModel(get()) }
    viewModel { RemoteStatusViewModel(get(), get()) }
}
