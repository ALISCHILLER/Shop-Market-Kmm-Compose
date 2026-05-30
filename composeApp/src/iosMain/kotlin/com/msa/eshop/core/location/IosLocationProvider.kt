package com.msa.eshop.core.location

import com.msa.eshop.core.AppResult
import com.msa.eshop.core.GeoPoint
import com.msa.eshop.core.LocationPermissionStatus
import com.msa.eshop.core.LocationProvider
import com.msa.eshop.core.LocationRequestOptions
import kotlinx.cinterop.ExperimentalForeignApi
import platform.CoreLocation.CLLocationManager
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedAlways
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedWhenInUse
import platform.CoreLocation.kCLAuthorizationStatusDenied
import platform.CoreLocation.kCLAuthorizationStatusNotDetermined
import platform.CoreLocation.kCLAuthorizationStatusRestricted

class IosLocationProvider : LocationProvider {
    private val manager = CLLocationManager()

    override suspend fun permissionStatus(): LocationPermissionStatus = when (CLLocationManager.authorizationStatus()) {
        kCLAuthorizationStatusAuthorizedAlways,
        kCLAuthorizationStatusAuthorizedWhenInUse -> LocationPermissionStatus.Granted
        kCLAuthorizationStatusDenied -> LocationPermissionStatus.Denied
        kCLAuthorizationStatusRestricted -> LocationPermissionStatus.PermanentlyDenied
        kCLAuthorizationStatusNotDetermined -> LocationPermissionStatus.NotDetermined
        else -> LocationPermissionStatus.Unsupported
    }

    override suspend fun requestPermission(): LocationPermissionStatus {
        manager.requestWhenInUseAuthorization()
        return permissionStatus()
    }

    @OptIn(ExperimentalForeignApi::class)
    override suspend fun currentLocation(options: LocationRequestOptions): AppResult<GeoPoint> {
        if (permissionStatus() != LocationPermissionStatus.Granted) {
            return AppResult.Error("دسترسی مکان روی iOS فعال نیست")
        }
        val coordinate = manager.location?.coordinate
            ?: return AppResult.Error("موقعیت فعلی هنوز آماده نیست. چند ثانیه بعد دوباره تلاش کنید.")
        return AppResult.Success(GeoPoint(coordinate.latitude, coordinate.longitude))
    }
}
