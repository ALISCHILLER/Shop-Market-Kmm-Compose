package com.msa.eshop

import android.app.Application
import com.msa.eshop.di.initKoin
import com.msa.eshop.platform.androidPlatformModule

class EShopAndroidApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin(androidPlatformModule(this))
    }
}
