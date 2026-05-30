package com.msa.eshop.app

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.msa.eshop.app.components.AppHeader
import com.msa.eshop.app.navigation.AppRoute
import com.msa.eshop.app.screens.*
import com.msa.eshop.app.theme.EShopTheme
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
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun EShopApp() {
    EShopTheme {
        val loginVm = koinViewModel<LoginViewModel>()
        val loginState by loginVm.state.collectAsState()
        var route by remember { mutableStateOf<AppRoute>(if (loginState.loggedIn) AppRoute.Catalog else AppRoute.Login) }

        LaunchedEffect(loginState.loggedIn) {
            if (loginState.loggedIn) route = AppRoute.Catalog
        }

        AnimatedContent(targetState = route, label = "route") { current ->
            when (current) {
                AppRoute.Login -> LoginScreen(
                    state = loginState,
                    onCustomerCode = loginVm::onCustomerCodeChanged,
                    onPassword = loginVm::onPasswordChanged,
                    onLogin = loginVm::login,
                    onBiometricLogin = loginVm::loginWithBiometric
                )
                else -> MainScaffold(route = current, onRoute = { route = it })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainScaffold(route: AppRoute, onRoute: (AppRoute) -> Unit) {
    val profileVm = koinViewModel<ProfileViewModel>()
    val user by profileVm.user.collectAsState()
    val isAdmin = user?.isAdmin == true

    Scaffold(
        topBar = {
            AppHeader(
                title = when (route) {
                    AppRoute.Catalog -> "محصولات"
                    AppRoute.Cart -> "سبد خرید"
                    AppRoute.Checkout -> "تسویه حساب"
                    AppRoute.Orders -> "گزارش سفارش‌ها"
                    is AppRoute.OrderDetails -> "جزئیات سفارش"
                    AppRoute.Profile -> "پروفایل"
                    AppRoute.Remote -> "وضعیت سرور"
                    AppRoute.ChangePassword -> "تغییر رمز"
                    AppRoute.Admin -> "مدیریت"
                    AppRoute.Login -> "ورود"
                },
                subtitle = "KMM + Compose Multiplatform + MapLibre + Koin + Ktor + Room KMP"
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(route == AppRoute.Catalog, onClick = { onRoute(AppRoute.Catalog) }, icon = {}, label = { Text("محصولات") })
                NavigationBarItem(route == AppRoute.Cart, onClick = { onRoute(AppRoute.Cart) }, icon = {}, label = { Text("سبد") })
                NavigationBarItem(route == AppRoute.Orders, onClick = { onRoute(AppRoute.Orders) }, icon = {}, label = { Text("گزارش") })
                if (isAdmin) NavigationBarItem(route == AppRoute.Admin, onClick = { onRoute(AppRoute.Admin) }, icon = {}, label = { Text("مدیریت") })
                NavigationBarItem(route == AppRoute.Remote, onClick = { onRoute(AppRoute.Remote) }, icon = {}, label = { Text("سرور") })
                NavigationBarItem(route == AppRoute.Profile, onClick = { onRoute(AppRoute.Profile) }, icon = {}, label = { Text("پروفایل") })
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            when (route) {
                AppRoute.Catalog -> {
                    val vm = koinViewModel<CatalogViewModel>()
                    val state by vm.state.collectAsState()
                    CatalogScreen(state, vm::onQueryChanged, vm::onGroupSelected, vm::refresh, vm::addToCart)
                }
                AppRoute.Cart -> {
                    val vm = koinViewModel<CartViewModel>()
                    val state by vm.state.collectAsState()
                    CartScreen(state, vm::decrease, vm::increase, vm::remove, vm::clear, vm::simulate) { onRoute(AppRoute.Checkout) }
                }
                AppRoute.Checkout -> {
                    val vm = koinViewModel<CheckoutViewModel>()
                    val state by vm.state.collectAsState()
                    CheckoutScreen(state, vm::selectAddress, vm::selectPayment, vm::updateSelectedAddressLocation, vm::useCurrentLocation, vm::refresh, vm::submit) { onRoute(AppRoute.Catalog) }
                }
                AppRoute.Orders -> {
                    val vm = koinViewModel<OrdersViewModel>()
                    val state by vm.state.collectAsState()
                    OrdersScreen(state, vm::onCustomerIdChanged, vm::onFromDateChanged, vm::onEndDateChanged, vm::refresh) { cartCode -> onRoute(AppRoute.OrderDetails(cartCode)) }
                }
                is AppRoute.OrderDetails -> {
                    val vm = koinViewModel<OrderDetailsViewModel>(parameters = { parametersOf(route.cartCode) })
                    val state by vm.state.collectAsState()
                    OrderDetailsScreen(state, vm::refresh)
                }
                AppRoute.Profile -> {
                    val biometricEnabled by profileVm.biometricEnabled.collectAsState()
                    val securityMessage by profileVm.securityMessage.collectAsState()
                    ProfileScreen(
                        user = user,
                        biometricEnabled = biometricEnabled,
                        securityMessage = securityMessage,
                        onBiometricChanged = profileVm::setBiometricEnabled,
                        onChangePassword = { onRoute(AppRoute.ChangePassword) },
                        onLogout = {
                            profileVm.logout()
                            onRoute(AppRoute.Login)
                        }
                    )
                }
                AppRoute.Remote -> {
                    val vm = koinViewModel<RemoteStatusViewModel>()
                    val state by vm.state.collectAsState()
                    RemoteScreen(state, vm::refresh)
                }
                AppRoute.ChangePassword -> {
                    val vm = koinViewModel<ChangePasswordViewModel>()
                    val state by vm.state.collectAsState()
                    ChangePasswordScreen(state, vm::onOldChanged, vm::onNewChanged, vm::onConfirmChanged, vm::submit)
                }
                AppRoute.Admin -> {
                    val vm = koinViewModel<AdminViewModel>()
                    val state by vm.state.collectAsState()
                    AdminScreen(
                        state = state,
                        onRefresh = vm::refresh,
                        onSaveCustomer = vm::saveCustomer,
                        onSaveAddress = vm::saveAddress,
                        onSaveProductGroup = vm::saveProductGroup,
                        onSaveProduct = vm::saveProduct,
                        onSaveDiscount = vm::saveDiscount,
                        onSaveBanner = vm::saveBanner,
                        onSavePaymentTerm = vm::savePaymentTerm,
                        onDeleteCustomer = vm::deleteCustomer,
                        onDeleteAddress = vm::deleteAddress,
                        onDeleteProductGroup = vm::deleteProductGroup,
                        onDeleteProduct = vm::deleteProduct,
                        onDeleteDiscount = vm::deleteDiscount,
                        onDeleteBanner = vm::deleteBanner,
                        onDeletePaymentTerm = vm::deletePaymentTerm
                    )
                }
                AppRoute.Login -> Unit
            }
        }
    }
}
