package com.msa.eshop

import androidx.compose.ui.window.ComposeUIViewController
import com.msa.eshop.app.EShopApp
import com.msa.eshop.di.initKoin
import com.msa.eshop.platform.iosPlatformModule

private var koinStarted = false

fun MainViewController() = ComposeUIViewController {
    if (!koinStarted) {
        initKoin(iosPlatformModule())
        koinStarted = true
    }
    EShopApp()
}
