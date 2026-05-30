package com.msa.eshop.core

import kotlin.math.abs

data class GeoPoint(
    val latitude: Double,
    val longitude: Double
) {
    val isValid: Boolean get() = latitude in -90.0..90.0 && longitude in -180.0..180.0
    val label: String get() = "${latitude.formatCoordinate()}, ${longitude.formatCoordinate()}"
}

data class DeliveryZone(
    val name: String,
    val center: GeoPoint,
    val radiusMeters: Double
)

data class LocationPresentation(
    val title: String,
    val address: String,
    val phone: String? = null,
    val mobile: String? = null,
    val geoPoint: GeoPoint? = null
) {
    val hasExactPoint: Boolean get() = geoPoint?.isValid == true
    val contactLine: String get() = listOfNotNull(mobile?.takeIf { it.isNotBlank() }, phone?.takeIf { it.isNotBlank() }).joinToString(" / ")
}

enum class LocationPermissionStatus {
    Granted,
    Denied,
    PermanentlyDenied,
    NotDetermined,
    Unsupported
}

data class LocationRequestOptions(
    val highAccuracy: Boolean = true,
    val timeoutMillis: Long = 15_000,
    val maximumAgeMillis: Long = 30_000
)

interface LocationProvider {
    suspend fun permissionStatus(): LocationPermissionStatus
    suspend fun requestPermission(): LocationPermissionStatus
    suspend fun currentLocation(options: LocationRequestOptions = LocationRequestOptions()): AppResult<GeoPoint>
}

class UnsupportedLocationProvider : LocationProvider {
    override suspend fun permissionStatus(): LocationPermissionStatus = LocationPermissionStatus.Unsupported
    override suspend fun requestPermission(): LocationPermissionStatus = LocationPermissionStatus.Unsupported
    override suspend fun currentLocation(options: LocationRequestOptions): AppResult<GeoPoint> =
        AppResult.Error("دریافت موقعیت فعلی روی این پلتفرم پشتیبانی نمی‌شود")
}

interface MapLauncher {
    fun open(point: GeoPoint?, address: String?, label: String? = null)
}

class ExternalMapLauncher : MapLauncher {
    override fun open(point: GeoPoint?, address: String?, label: String?) {
        // The Compose LocalUriHandler is UI-scoped, so production UIs call LocationUtils.buildMapUrl directly.
        // This class exists as a domain-safe abstraction for platform-specific launchers if needed later.
    }
}

expect fun isMapLibreRenderingSupported(): Boolean

object MapDefaults {
    val Tehran = GeoPoint(35.6892, 51.3890)
    val IranCenter = GeoPoint(32.4279, 53.6880)
    const val DefaultZoom = 13.5
    const val PickerZoom = 15.0
    const val MinZoom = 3f
    const val MaxZoom = 19f
    const val OpenFreeMapLibertyStyle = "https://tiles.openfreemap.org/styles/liberty"
    const val OpenFreeMapBrightStyle = "https://tiles.openfreemap.org/styles/bright"
}

object LocationUtils {
    fun normalizeAddress(value: String?): String = value?.trim()?.takeIf { it.isNotBlank() } ?: "آدرس ثبت نشده"

    fun buildMapUrl(address: String?, geoPoint: GeoPoint? = null, label: String? = null): String {
        val validPoint = geoPoint?.takeIf { it.isValid }
        return if (validPoint != null) {
            val query = listOfNotNull(label?.takeIf { it.isNotBlank() }, validPoint.label).joinToString(" ")
            "https://www.google.com/maps/search/?api=1&query=${encodeQuery(query)}"
        } else {
            "https://www.google.com/maps/search/?api=1&query=${encodeQuery(normalizeAddress(address))}"
        }
    }

    fun parseGeoPoint(latitude: String?, longitude: String?): GeoPoint? {
        val lat = latitude?.trim()?.toDoubleOrNull()
        val lon = longitude?.trim()?.toDoubleOrNull()
        return if (lat != null && lon != null) GeoPoint(lat, lon).takeIf { it.isValid } else null
    }

    fun distanceLabelMeters(meters: Double?): String = when {
        meters == null -> "نامشخص"
        meters < 1_000 -> "${meters.toInt()} متر"
        else -> "${(meters / 1_000.0).formatOne()} کیلومتر"
    }

    fun validateDeliveryPoint(point: GeoPoint?): String? = when {
        point == null -> "موقعیت تحویل را روی نقشه انتخاب کنید"
        !point.isValid -> "مختصات انتخاب‌شده معتبر نیست"
        else -> null
    }

    private fun encodeQuery(value: String): String = buildString {
        value.forEach { ch ->
            when {
                ch.isLetterOrDigit() -> append(ch)
                ch == ' ' -> append('+')
                ch == '-' || ch == '_' || ch == '.' || ch == '~' || ch == ',' -> append(ch)
                else -> append('%').append(ch.code.toString(16).uppercase().padStart(2, '0'))
            }
        }
    }
}

private fun Double.formatCoordinate(): String {
    val rounded = kotlin.math.round(this * 100000.0) / 100000.0
    return rounded.toString()
}

private fun Double.formatOne(): String {
    val rounded = kotlin.math.round(this * 10.0) / 10.0
    return if (abs(rounded - rounded.toInt()) < 0.01) rounded.toInt().toString() else rounded.toString()
}
