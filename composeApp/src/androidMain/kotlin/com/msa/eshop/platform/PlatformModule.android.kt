package com.msa.eshop.platform

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import com.msa.eshop.core.LocationProvider
import com.msa.eshop.core.location.AndroidLocationProvider
import com.msa.eshop.data.local.LocalDataSource
import com.msa.eshop.data.room.EShopDatabase
import com.msa.eshop.data.room.RoomLocalDataSource
import com.msa.eshop.data.room.buildRoomDatabase
import org.koin.dsl.module

fun androidPlatformModule(context: Context) = module {
    single<RoomDatabase.Builder<EShopDatabase>> {
        val appContext = context.applicationContext
        val dbFile = appContext.getDatabasePath("eshop_kmm.db")
        Room.databaseBuilder<EShopDatabase>(context = appContext, name = dbFile.absolutePath)
    }
    single { buildRoomDatabase(get()) }
    single<LocalDataSource> { RoomLocalDataSource(get()) }
    single<LocationProvider> { AndroidLocationProvider(context.applicationContext) }
}
