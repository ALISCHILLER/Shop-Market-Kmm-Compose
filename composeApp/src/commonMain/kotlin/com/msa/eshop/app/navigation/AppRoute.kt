package com.msa.eshop.app.navigation

sealed interface AppRoute {
    data object Login : AppRoute
    data object Catalog : AppRoute
    data object Cart : AppRoute
    data object Checkout : AppRoute
    data object Orders : AppRoute
    data class OrderDetails(val cartCode: Int) : AppRoute
    data object Profile : AppRoute
    data object Remote : AppRoute
    data object ChangePassword : AppRoute
    data object Admin : AppRoute
}
