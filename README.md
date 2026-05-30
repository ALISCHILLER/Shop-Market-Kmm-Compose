# EShop KMM Compose - Ultimate Production Client

نسخه‌ی تکمیل‌شده‌ی فروشگاه با **Kotlin Multiplatform + Compose Multiplatform**، هم‌راستا با بک‌اند Spring Boot/Kotlin ارسالی.

## Targets

- Android
- iOS
- Desktop JVM
- Web/Wasm

## Stack

- Kotlin Multiplatform
- Compose Multiplatform shared UI
- Material 3 design system
- Koin DI
- Ktor Client
- Room KMP برای Android/iOS/Desktop
- In-memory local source برای Web/Wasm
- AndroidX Biometric برای Android
- LocalAuthentication برای iOS
- Clean Architecture: `app / presentation / domain / data / di / core`

## Backend default URLs

- Android emulator: `http://10.0.2.2:8282`
- iOS simulator, desktop, web: `http://localhost:8282`

برای موبایل واقعی، مقدار `AppConfig.baseUrl` را در DI با IP سرور LAN یا دامنه staging/prod override کنید.

## Seed users from backend

- Customer: `1001 / 123456`
- Admin: `admin / admin123`

Admin بعد از login، از JWT payload تشخیص داده می‌شود و تب «مدیریت» نمایش داده می‌شود.

## Completed customer features

- Login/logout
- Persistent JWT session restore
- Optional biometric/session gate
- Product catalog
- Category filter
- Product search
- Banners
- Local cart
- Cart quantity update/remove/clear
- Server-side cart simulation
- Address/payment-term checkout
- Order submission
- Order history
- Order details
- Profile
- Change password

## Completed admin features

- Dashboard
- Customer CRUD
- Address CRUD
- Product group upsert/delete
- Product CRUD
- Discount CRUD
- Banner CRUD
- Payment term CRUD

## Production polish added

- Clean Material 3 theme with light/dark color schemes
- Reusable UI components: `SectionCard`, `MetricCard`, `SummaryRow`, `StatusPill`, `LoadingBlock`
- Improved login/profile/catalog/cart/checkout screens
- Better Ktor config: timeout, retry on server errors, JSON accept header, user-agent
- Safer `safeCall` with backend message parsing and cancellation preservation
- Utility improvements for formatting, validation, text normalization and password validation
- Biometric gate for saved sessions:
  - Android: AndroidX `BiometricPrompt`
  - iOS: `LocalAuthentication`
  - Desktop/Web: gracefully unsupported behind the same abstraction

## Run backend

From the backend project:

```bash
./gradlew bootRun
```

Or use Docker/PostgreSQL according to the backend `docs/RUNNING.md`.

## Run clients

```bash
./gradlew :composeApp:compileKotlinMetadata
./gradlew :composeApp:assembleDebug
./gradlew :composeApp:desktopRun
./gradlew :composeApp:wasmJsBrowserDevelopmentRun
```

A helper script is also available:

```bash
./scripts/verify-local.sh
```

> In this generation environment, Gradle could not download its distribution because `services.gradle.org` was unreachable. Run the verification commands on your machine with internet access or a warmed Gradle cache.

## Important docs

- `docs/ULTIMATE_COMPLETION_REPORT.md`
- `docs/BACKEND_CONTRACT_MATRIX.md`
- `docs/BACKEND_ALIGNMENT_REPORT.md`
- `docs/FINAL_PRODUCTION_COMPLETION_REPORT.md`

## Map / Location / Remote UI upgrade

This version includes a professional shared Compose location system:

- delivery address cards with embedded map preview
- order address map action
- responsive weighted cards for dashboard/catalog metrics
- remote backend health screen using `/actuator/health` and `/actuator/info`

Run local checks after opening the project with internet access:

```bash
./scripts/verify-local.sh
```


## MapLibre Compose location layer

This version includes a real MapLibre Compose delivery-location workflow:

- interactive `MaplibreMap` in checkout,
- OpenFreeMap Liberty/Bright style switcher,
- map click and center-pin selection,
- local lat/lng persistence through Room KMP,
- Android/iOS location provider hooks,
- Desktop/Wasm controlled fallback,
- admin address latitude/longitude fields.

MapLibre Compose setup notes:

- Common dependency: `org.maplibre.compose:maplibre-compose:0.13.0`.
- iOS additionally uses CocoaPods `MapLibre` `6.25.1`.
- Desktop adds `maplibre-native-bindings-jni` with the host-specific native capability.
- Wasm keeps the safe fallback because MapLibre Compose Web/Wasm support is not feature-complete.

See `docs/MAPLIBRE_LOCATION_COMPLETION_REPORT.md` for implementation details and backend recommendations.
