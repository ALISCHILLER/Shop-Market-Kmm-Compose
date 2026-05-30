# Map, Location, Component UI and Remote Screen Completion

## What changed

This iteration focuses on product-level UI quality and operational screens:

- Added cross-platform map/location UI components in commonMain.
- Added reusable responsive/adaptive layout primitives.
- Added a Remote Status screen backed by the Spring Boot Actuator health/info endpoints already available in the backend.
- Improved checkout with professional delivery location cards and map preview.
- Improved order history address actions with map deep links.
- Improved catalog metrics with weighted responsive cards.
- Added Koin registration for the remote status ViewModel.

## New common UI components

- `MapPreviewCard`
- `LocationCard`
- `AddressLocationCard`
- `AdaptivePage`
- `AdaptiveTwoPane`
- `WeightedMetricCard`
- UI token objects: `UiSpacing`, `UiShapeSize`

The map component is intentionally implemented in shared Compose UI and opens Google Maps using a URL/deep link. This keeps Android, iOS, desktop and web on one shared UI code path. It does not force an Android-only Google Maps API key into commonMain.

## Remote screen

A new `AppRoute.Remote` route was added. It checks:

- `/actuator/health`
- `/actuator/info`

The backend already exposes `health`, `info`, `metrics`, and `prometheus` through Actuator, with health permitted publicly in security configuration.

## Files added

- `composeApp/src/commonMain/kotlin/com/msa/eshop/core/Location.kt`
- `composeApp/src/commonMain/kotlin/com/msa/eshop/app/components/Responsive.kt`
- `composeApp/src/commonMain/kotlin/com/msa/eshop/app/components/MapComponents.kt`
- `composeApp/src/commonMain/kotlin/com/msa/eshop/app/screens/RemoteScreen.kt`
- `composeApp/src/commonMain/kotlin/com/msa/eshop/presentation/remote/RemoteStatusViewModel.kt`

## Files updated

- `EShopApp.kt`
- `AppRoute.kt`
- `AppModule.kt`
- `EShopApi.kt`
- `Dto.kt`
- `CheckoutScreen.kt`
- `CatalogScreen.kt`
- `Components.kt`

## Build note

The Gradle wrapper still cannot be executed in this environment because the sandbox cannot download Gradle from `services.gradle.org`. The project includes `scripts/verify-local.sh` for local verification.
