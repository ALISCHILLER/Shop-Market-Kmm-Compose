# MapLibre Location Completion Report

This version turns the location feature from a decorative map card into a real Compose Multiplatform map workflow powered by MapLibre Compose.

## Implemented

- Added `org.maplibre.compose:maplibre-compose:0.13.0`.
- Added MapLibre desktop JNI runtime selection by host OS/architecture.
- Added iOS MapLibre CocoaPods dependency (`MapLibre` 6.25.1).
- Added MapLibre rendering capability guard:
  - Android/iOS/Desktop: enabled.
  - Wasm: safe fallback, because MapLibre Compose does not yet provide full Web/Wasm rendering parity.
- Added `DeliveryMapPickerCard` with:
  - real `MaplibreMap` composable,
  - OpenFreeMap Liberty/Bright styles,
  - camera state,
  - map click selection,
  - center-pin selection,
  - external map fallback,
  - selected coordinate summary,
  - loading/error states for location.
- Added location domain contracts:
  - `GeoPoint`,
  - `LocationProvider`,
  - `LocationPermissionStatus`,
  - `LocationRequestOptions`,
  - `MapDefaults`,
  - `MapLauncher` abstraction.
- Added platform location providers:
  - Android: `LocationManager` last-known GPS/network/passive location with runtime permission check.
  - iOS: `CLLocationManager` permission/status and last known location.
  - Desktop/Wasm: controlled unsupported fallback.
- Added Android location permissions:
  - `ACCESS_FINE_LOCATION`,
  - `ACCESS_COARSE_LOCATION`.
- Extended address model with:
  - `latitude`,
  - `longitude`,
  - `isDefault`,
  - computed `geoPoint`.
- Extended Room KMP `order_addresses` schema with lat/lng/default fields.
- Added local coordinate persistence with `saveAddressLocation(addressId, point)`.
- Checkout now requires an exact delivery point before submitting an order.
- Admin address form now supports latitude/longitude fields.

## Important backend note

The KMM app can store selected coordinates locally today. For a fully server-authoritative production flow, the backend should add latitude/longitude to address and order snapshot DTOs/tables. Recommended fields:

```sql
ALTER TABLE order_addresses ADD COLUMN latitude DOUBLE PRECISION NULL;
ALTER TABLE order_addresses ADD COLUMN longitude DOUBLE PRECISION NULL;
ALTER TABLE order_addresses ADD COLUMN is_default BOOLEAN NOT NULL DEFAULT FALSE;
```

Recommended order snapshot fields:

```kotlin
data class OrderDeliveryLocationDto(
    val addressTitle: String,
    val fullAddress: String,
    val latitude: Double?,
    val longitude: Double?
)
```

## Web strategy

The project still keeps the existing Wasm target, but MapLibre rendering is guarded with fallback on Wasm. If web map rendering is a hard production requirement, add a JS browser target or replace the Wasm map section with a custom JS MapLibre GL bridge.

## Local verification

Run on a machine with internet/Gradle cache:

```bash
./scripts/verify-local.sh
```

For iOS, make sure the generated Xcode target links the Compose framework before `MapLibre.framework`.
