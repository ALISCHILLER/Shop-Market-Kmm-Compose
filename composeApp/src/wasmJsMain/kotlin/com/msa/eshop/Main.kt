package com.msa.eshop

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.CanvasBasedWindow
import com.msa.eshop.app.EShopApp
import com.msa.eshop.di.initKoin
import com.msa.eshop.platform.wasmPlatformModule

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    initKoin(wasmPlatformModule())
    CanvasBasedWindow(canvasElementId = "ComposeTarget") {
        EShopApp()
    }
}
