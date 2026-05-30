package com.msa.eshop.core.location

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import com.msa.eshop.core.AppResult
import com.msa.eshop.core.GeoPoint
import com.msa.eshop.core.LocationPermissionStatus
import com.msa.eshop.core.LocationProvider
import com.msa.eshop.core.LocationRequestOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AndroidLocationProvider(private val context: Context) : LocationProvider {
    override suspend fun permissionStatus(): LocationPermissionStatus = when {
        context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED -> LocationPermissionStatus.Granted
        context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED -> LocationPermissionStatus.Granted
        else -> LocationPermissionStatus.Denied
    }

    override suspend fun requestPermission(): LocationPermissionStatus = permissionStatus()

    override suspend fun currentLocation(options: LocationRequestOptions): AppResult<GeoPoint> = withContext(Dispatchers.Default) {
        if (permissionStatus() != LocationPermissionStatus.Granted) {
            return@withContext AppResult.Error("دسترسی مکان فعال نیست. از تنظیمات سیستم اجازه Location را بدهید.")
        }
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER)
        val location: Location? = providers
            .filter { runCatching { manager.isProviderEnabled(it) }.getOrDefault(false) }
            .mapNotNull { provider -> runCatching { manager.getLastKnownLocation(provider) }.getOrNull() }
            .maxByOrNull { it.time }
        location?.let { AppResult.Success(GeoPoint(it.latitude, it.longitude)) }
            ?: AppResult.Error("موقعیت فعلی پیدا نشد. GPS/Location را روشن کنید و دوباره تلاش کنید.")
    }
}
