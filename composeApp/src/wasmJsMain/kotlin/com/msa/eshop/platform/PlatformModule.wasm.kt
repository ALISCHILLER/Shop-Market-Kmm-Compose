package com.msa.eshop.platform

import com.msa.eshop.core.LocationProvider
import com.msa.eshop.core.UnsupportedLocationProvider
import com.msa.eshop.data.local.InMemoryLocalDataSource
import com.msa.eshop.data.local.LocalDataSource
import org.koin.dsl.module

fun wasmPlatformModule() = module {
    single<LocalDataSource> { InMemoryLocalDataSource() }
    single<LocationProvider> { UnsupportedLocationProvider() }
}
