package com.msa.eshop

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.msa.eshop.app.EShopApp
import com.msa.eshop.di.initKoin
import com.msa.eshop.platform.desktopPlatformModule

fun main() = application {
    initKoin(desktopPlatformModule())
    Window(onCloseRequest = ::exitApplication, title = "Zar Market KMM") {
        EShopApp()
    }
}
