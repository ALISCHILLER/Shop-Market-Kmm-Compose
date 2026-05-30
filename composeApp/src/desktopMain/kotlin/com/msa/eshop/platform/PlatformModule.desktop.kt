package com.msa.eshop.platform

import androidx.room.Room
import androidx.room.RoomDatabase
import com.msa.eshop.core.LocationProvider
import com.msa.eshop.core.UnsupportedLocationProvider
import com.msa.eshop.data.local.LocalDataSource
import com.msa.eshop.data.room.EShopDatabase
import com.msa.eshop.data.room.RoomLocalDataSource
import com.msa.eshop.data.room.buildRoomDatabase
import org.koin.dsl.module
import java.io.File

fun desktopPlatformModule() = module {
    single<RoomDatabase.Builder<EShopDatabase>> {
        val appDir = File(System.getProperty("user.home"), ".zar-market")
        appDir.mkdirs()
        Room.databaseBuilder<EShopDatabase>(name = File(appDir, "eshop_kmm.db").absolutePath)
    }
    single { buildRoomDatabase(get()) }
    single<LocalDataSource> { RoomLocalDataSource(get()) }
    single<LocationProvider> { UnsupportedLocationProvider() }
}
