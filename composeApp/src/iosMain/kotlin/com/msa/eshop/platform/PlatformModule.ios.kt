package com.msa.eshop.platform

import androidx.room.Room
import androidx.room.RoomDatabase
import com.msa.eshop.core.LocationProvider
import com.msa.eshop.core.location.IosLocationProvider
import com.msa.eshop.data.local.LocalDataSource
import com.msa.eshop.data.room.EShopDatabase
import com.msa.eshop.data.room.RoomLocalDataSource
import com.msa.eshop.data.room.buildRoomDatabase
import org.koin.dsl.module
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

fun iosPlatformModule() = module {
    single<RoomDatabase.Builder<EShopDatabase>> {
        Room.databaseBuilder<EShopDatabase>(name = documentDirectory() + "/eshop_kmm.db")
    }
    single { buildRoomDatabase(get()) }
    single<LocalDataSource> { RoomLocalDataSource(get()) }
    single<LocationProvider> { IosLocationProvider() }
}

private fun documentDirectory(): String {
    val documentDirectory = NSFileManager.defaultManager.URLForDirectory(
        directory = NSDocumentDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = false,
        error = null
    )
    return requireNotNull(documentDirectory?.path)
}
