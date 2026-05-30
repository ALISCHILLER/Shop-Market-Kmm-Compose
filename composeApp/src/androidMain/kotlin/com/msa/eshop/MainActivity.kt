package com.msa.eshop

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.fragment.app.FragmentActivity
import com.msa.eshop.app.EShopApp
import com.msa.eshop.core.biometric.AndroidActivityProvider

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AndroidActivityProvider.currentActivity = this
        setContent { EShopApp() }
    }

    override fun onResume() {
        super.onResume()
        AndroidActivityProvider.currentActivity = this
    }

    override fun onDestroy() {
        if (AndroidActivityProvider.currentActivity === this) {
            AndroidActivityProvider.currentActivity = null
        }
        super.onDestroy()
    }
}
