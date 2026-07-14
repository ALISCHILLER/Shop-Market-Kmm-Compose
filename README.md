<div align="center">

# Shop Market KMP Client

### Cross-platform commerce client built with Kotlin and Compose Multiplatform

A shared e-commerce application for Android, iOS, Desktop JVM and WebAssembly,  
with customer shopping flows, administrative tools, local persistence, biometric  
session gating and MapLibre-powered delivery-location selection.

[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.21-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Compose Multiplatform](https://img.shields.io/badge/Compose%20Multiplatform-1.10.0-4285F4?logo=jetpackcompose&logoColor=white)](https://www.jetbrains.com/compose-multiplatform/)
[![Ktor](https://img.shields.io/badge/Ktor-3.2.3-7F52FF?logo=ktor&logoColor=white)](https://ktor.io/)
[![Room KMP](https://img.shields.io/badge/Room%20KMP-2.8.4-3DDC84?logo=android&logoColor=white)](https://developer.android.com/kotlin/multiplatform/room)
[![MapLibre](https://img.shields.io/badge/MapLibre%20Compose-0.13.0-396CB2?logo=openstreetmap&logoColor=white)](https://maplibre.org/)
[![Verification](https://img.shields.io/badge/Verification-Local%20build%20required-yellow)](#verification-status)
[![License](https://img.shields.io/badge/License-Not%20specified-lightgrey)](#license)

[Features](#features) •
[Platforms](#platform-support) •
[Architecture](#architecture) •
[Backend](#backend-compatibility-status) •
[Getting Started](#getting-started) •
[Security](#security-and-release-hardening) •
[Verification](#verification-status)

</div>

---

## Overview

**Shop Market KMP Client** is a Kotlin Multiplatform and Compose Multiplatform commerce application that shares UI, domain logic, networking and most persistence behavior across multiple targets.

The project includes:

- Customer authentication and account flows
- Product catalog and filtering
- Local cart management
- Server-side cart simulation
- Address and payment-term checkout
- Order history and details
- Administrative CRUD screens
- Room KMP persistence
- Biometric session gating
- MapLibre delivery-location selection
- Remote backend health monitoring
- Responsive Material 3 UI

The project is technically substantial, but it should not be presented as fully production-verified until the backend contract, token security, release configuration, tests and continuous integration items documented below are completed.

---

## Features

### Customer experience

- Login and logout
- Persisted session restoration
- Optional biometric session gate
- Profile display
- Password change
- Product catalog
- Product search
- Product-group filtering
- Promotional banners
- Product discounts
- Local cart
- Quantity update
- Cart-line removal
- Cart clearing
- Server-side cart simulation
- Address selection
- Payment-term selection
- Order submission
- Order history
- Order details

### Administration

- Administrative dashboard
- Customer listing and CRUD repository operations
- Address listing and CRUD repository operations
- Product-group management
- Product management
- Discount management
- Banner management
- Payment-term management
- Role-aware administration navigation

### Networking

- Shared Ktor client
- Kotlin serialization
- JSON content negotiation
- Bearer-token injection
- Configurable base URL
- Configurable API version
- Request timeout
- Connection timeout
- Socket timeout
- Retry on server-side failures
- Backend error-envelope parsing
- Cancellation-safe request wrapper
- Optional network logging
- Remote health and information requests

### Local data

- Room KMP on Android
- Room KMP on iOS
- Room KMP on Desktop JVM
- Bundled SQLite driver
- In-memory implementation on Wasm
- Persisted authentication token
- Persisted biometric preference
- Persisted user profile
- Cached products, groups and banners
- Persisted cart
- Persisted simulation results
- Cached addresses and payment terms
- Cached order history and details
- Locally persisted delivery coordinates
- Exported Room schema directory

### Maps and delivery location

- MapLibre Compose on Android, iOS and Desktop
- MapLibre CocoaPods integration on iOS
- Host-specific native MapLibre runtime on Desktop
- OpenFreeMap Liberty and Bright styles
- Map-click coordinate selection
- Center-pin coordinate selection
- Current-location hooks
- Selected-coordinate summary
- Loading and error states
- External-map fallback
- Checkout delivery-point requirement
- Administrative latitude and longitude fields
- Safe fallback on Wasm

### User interface

- Shared Compose Multiplatform UI
- Material 3
- Light and dark color schemes
- Responsive layouts
- Reusable section cards
- Metric cards
- Summary rows
- Status pills
- Loading blocks
- Success banners
- Customer and administrator navigation
- Dashboard metrics
- Backend health screen

---

## Platform Support

| Capability | Android | iOS | Desktop JVM | Wasm |
|---|:---:|:---:|:---:|:---:|
| Shared Compose UI | ✅ | ✅ | ✅ | ✅ |
| Ktor API client | OkHttp | Darwin | Java client | JS client |
| Room KMP | ✅ | ✅ | ✅ | In-memory fallback |
| Biometric gate | AndroidX Biometric | LocalAuthentication | Unsupported fallback | Unsupported fallback |
| MapLibre rendering | ✅ | ✅ | ✅ | Controlled fallback |
| Native package | APK/AAB | iOS framework/app | MSI/DMG/DEB | Browser bundle |
| Local session restore | ✅ | ✅ | ✅ | Process-memory only |
| Delivery coordinate persistence | Room | Room | Room | In-memory |

### Target details

Configured targets:

```text
Android
Desktop JVM
iOS Arm64
iOS Simulator Arm64
WebAssembly Browser
```

An `iosX64` target is not currently enabled, so Intel-based iOS Simulator builds are not part of the active target matrix.

The project has a Wasm browser target, not a Kotlin/JS browser target.

---

## Tech Stack

| Area | Technology |
|---|---|
| Language | Kotlin `2.2.21` |
| UI | Compose Multiplatform `1.10.0` |
| Material 3 | `1.10.0-alpha05` |
| Android Gradle Plugin | `8.7.3` |
| Dependency injection | Koin `4.1.1` |
| Networking | Ktor `3.2.3` |
| Persistence | Room KMP `2.8.4` |
| SQLite | Bundled SQLite `2.6.2` |
| Coroutines | `1.10.2` |
| Serialization | `1.9.0` |
| Logging | Napier `2.7.1` |
| Maps | MapLibre Compose `0.13.0` |
| iOS MapLibre | CocoaPods MapLibre `6.25.1` |
| Code generation | KSP `2.2.21-2.0.5` |
| Android min SDK | `26` |
| Android compile/target SDK | `35` |
| Gradle Wrapper | `8.14.3` |

---

## Architecture

The project uses shared application, presentation, domain and data boundaries with platform-specific implementations where required.

```mermaid
flowchart TD
    ANDROID[Android App]
    IOS[iOS App]
    DESKTOP[Desktop App]
    WASM[Wasm Browser]

    UI[Shared Compose UI]
    PRESENTATION[Presentation and ViewModels]
    DOMAIN[Domain Models and Repository Contracts]
    DATA[Repository Implementations]
    REMOTE[Ktor API Client]
    LOCAL[LocalDataSource Contract]
    ROOM[Room KMP]
    MEMORY[Wasm In-Memory Source]
    BIOMETRIC[BiometricAuthenticator]
    MAP[Map and Location Abstractions]

    ANDROID --> UI
    IOS --> UI
    DESKTOP --> UI
    WASM --> UI

    UI --> PRESENTATION
    PRESENTATION --> DOMAIN
    DOMAIN --> DATA
    DATA --> REMOTE
    DATA --> LOCAL

    LOCAL --> ROOM
    LOCAL --> MEMORY

    PRESENTATION --> BIOMETRIC
    PRESENTATION --> MAP
```

### Shared layers

```text
composeApp/src/commonMain/kotlin/com/msa/eshop
├── app/             # Application composition and top-level navigation
├── presentation/    # Screens, ViewModels and UI state
├── domain/          # Models and repository contracts
├── data/
│   ├── remote/      # Ktor client, DTOs and API methods
│   └── local/       # Shared local-data contracts and mappings
├── di/              # Koin dependency graph
└── core/            # Common utilities, biometric and location contracts
```

### Platform responsibilities

- **Android** provides OkHttp, AndroidX Biometric, Android location and Room configuration.
- **iOS** provides Darwin networking, LocalAuthentication, Core Location, CocoaPods MapLibre and Room configuration.
- **Desktop** provides Java HTTP, Room and host-specific MapLibre native bindings.
- **Wasm** provides JS networking and safe in-memory or unsupported implementations where native capabilities are unavailable.

---

## Backend Compatibility Status

The client currently uses a **mixed API contract**.

### Customer-facing API currently used by the client

```text
POST /api/v1/User/loginUser
GET  /api/v1/User/CustomerProfile
POST /api/v1/User/changepassword

GET  /api/v1/Product/GetListKala
GET  /api/v1/Product/GetProductCategory
GET  /api/v1/Product/GetListDiscounts

GET  /api/v1/Banner/GetBanner

GET  /api/v1/User/GetCustomerAddress
GET  /api/v1/Cart/GetPaymentTerm
POST /api/v1/Cart/GetCartSimulateRsult
POST /api/v1/Cart/InsertCart
POST /api/v1/Cart/ReportHistoryCustomer
GET  /api/v1/Cart/ReportCartDetails
```

### Administrative API currently used by the client

```text
/api/v1/admin/dashboard
/api/v1/admin/customers
/api/v1/admin/addresses
/api/v1/admin/product-groups
/api/v1/admin/products
/api/v1/admin/discounts
/api/v1/admin/banners
/api/v1/admin/payment-terms
```

### Compatibility warning

The current `Shop-Market-backend` repository uses the newer customer contract:

```text
/api/v1/auth/**
/api/v1/products
/api/v1/product-categories
/api/v1/banners
/api/v1/cart/**
```

Therefore, the current client is **not fully compatible with the latest clean backend contract** for authentication, catalog and cart flows.

Before treating the pair as an integrated release, choose one of these approaches:

1. Migrate the KMM client to the clean backend endpoints and DTOs.
2. Add a compatibility adapter in the backend.
3. Maintain an explicit backend version that still serves the legacy mobile contract.

The preferred approach is migrating the client to the clean REST contract so customer and administrator APIs use one consistent versioned design.

---

## API Client Configuration

```kotlin
data class AppConfig(
    val baseUrl: String = defaultApiBaseUrl(),
    val apiVersion: String = "v1",
    val enableNetworkLogs: Boolean = true,
)
```

Local defaults:

```text
Android Emulator: http://10.0.2.2:8282
iOS Simulator:    http://localhost:8282
Desktop:          http://localhost:8282
Wasm:             http://localhost:8282
```

For physical devices, use the development machine’s LAN address.

For staging and production:

- Use HTTPS.
- Inject the base URL through platform or build configuration.
- Disable network logs.
- Do not hardcode production addresses.
- Keep environment identity outside shared source files.

---

## Getting Started

### Requirements

- JDK compatible with Gradle `8.14.3`
- Android Studio or IntelliJ IDEA with Kotlin Multiplatform support
- Android SDK `35`
- macOS and Xcode for iOS builds
- CocoaPods for the iOS MapLibre dependency
- A compatible Shop Market backend
- Internet access for the first Gradle dependency sync

### Clone

```bash
git clone https://github.com/ALISCHILLER/Shop-Market-Kmm-Compose.git
cd Shop-Market-Kmm-Compose
```

The Gradle Wrapper is included.

### Compile shared metadata

```bash
./gradlew :composeApp:compileKotlinMetadata
```

### Build Android debug

```bash
./gradlew :composeApp:assembleDebug
```

On Windows:

```powershell
.\gradlew.bat :composeApp:assembleDebug
```

### Run Desktop

```bash
./gradlew :composeApp:desktopRun
```

### Run Wasm

```bash
./gradlew :composeApp:wasmJsBrowserDevelopmentRun
```

### Verify current local tasks

```bash
./scripts/verify-local.sh
```

The current helper performs:

- Shared metadata compilation
- Android debug build
- Desktop task dry run
- Wasm task dry run

A dry run validates task configuration; it does not prove that the Desktop or Wasm application compiles, packages or starts successfully.

---

## iOS Setup

The iOS target uses CocoaPods and requires:

```text
Deployment target: iOS 16.0
Pod: MapLibre 6.25.1
Framework: ComposeApp
```

On macOS:

1. Open the project in an IDE with KMP support.
2. Resolve Gradle dependencies.
3. Install/update CocoaPods dependencies.
4. Open the generated Xcode workspace or host project.
5. Ensure the Compose framework is linked before `MapLibre.framework`.
6. Build for an Arm64 device or Apple Silicon simulator.

Before release, replace the placeholder CocoaPods homepage:

```text
https://zargroup.example/eshop
```

with a real project or product URL.

---

## Delivery Location

The checkout location flow provides:

```text
Map click
Center-pin selection
Current-location request
Coordinate summary
Local coordinate persistence
External-map fallback
```

The local address model includes:

```text
latitude
longitude
isDefault
geoPoint
```

### Server-authoritative limitation

Coordinates are currently persisted locally by the client. For a complete production delivery flow, latitude and longitude must also be supported by backend address DTOs, database tables and order snapshots.

Without backend persistence:

- A coordinate selected on one device may not appear on another.
- Reinstalling the application can lose location data.
- Administrators and delivery systems do not have a server-authoritative coordinate.
- Order history cannot guarantee the exact delivery point used at checkout.

---

## Biometric Session Gate

The shared biometric contract supports:

```text
Available
Not enrolled
Not supported
Hardware unavailable
Temporarily locked
Unknown
```

Platform behavior:

- Android uses AndroidX `BiometricPrompt`.
- iOS uses `LocalAuthentication`.
- Desktop and Wasm return controlled unsupported results.

### Important distinction

Biometric authentication currently acts as a **session unlock gate**.

It should not be described as encrypted credential storage. The authentication token is persisted through the application’s local-data layer, while the runtime `SessionStore` exposes the active token through a `StateFlow`.

For stronger security:

- Store tokens using Android Keystore-backed encrypted storage.
- Store iOS tokens in Keychain.
- Use protected platform storage on Desktop.
- Avoid long-lived access tokens.
- Implement refresh-token rotation with the backend.
- Keep biometric preference separate from cryptographic token protection.

---

## Customer Workflow

```mermaid
sequenceDiagram
    participant User
    participant UI as Shared UI
    participant Repo as Repository
    participant API as Ktor API
    participant Local as LocalDataSource
    participant Backend

    User->>UI: Sign in
    UI->>Repo: Login request
    Repo->>API: POST login
    API->>Backend: Credentials
    Backend-->>API: Access token and user data
    Repo->>Local: Persist session
    Repo-->>UI: Authenticated state

    User->>UI: Browse and update cart
    UI->>Local: Persist cart locally

    User->>UI: Simulate checkout
    UI->>Repo: Pricing request
    Repo->>API: Server-side simulation
    API->>Backend: Cart lines
    Backend-->>UI: Totals and discounts

    User->>UI: Submit order
    UI->>Repo: Checkout request
    Repo->>API: Insert cart/order
```

---

## Security and Release Hardening

### Current protections

- Bearer token injection
- Session clearing on logout
- Optional biometric session gate
- Platform-specific biometric capability abstraction
- Ktor timeouts
- Server-error retries
- Cancellation-safe request handling
- Backend error-message extraction
- Role-aware administration UI
- Local-data abstraction
- Restricted native capabilities behind platform interfaces

### Release blockers

#### 1. Token storage is not platform-secure

Authentication tokens are persisted through Room/local storage rather than Android Keystore, iOS Keychain or an equivalent secure vault.

#### 2. Android backup is enabled

The Android manifest currently uses:

```xml
android:allowBackup="true"
```

This should be reviewed immediately because locally persisted session information may be included in backups unless explicitly excluded.

#### 3. No refresh-token flow

The Ktor Bearer configuration loads the current access token and supplies an empty refresh-token value. No automatic refresh operation is implemented.

#### 4. Network logging defaults to enabled

`AppConfig.enableNetworkLogs` defaults to `true`. Production configuration should default to `false`.

#### 5. Local URLs use HTTP

HTTP is acceptable for emulator/local development. Production traffic must use HTTPS.

#### 6. Android release shrinking is disabled

The Android release build currently has:

```kotlin
isMinifyEnabled = false
```

Enable and test R8/resource shrinking before a production release where appropriate.

#### 7. Backend contract is inconsistent

Customer endpoints use legacy route names while admin endpoints use the new REST contract.

#### 8. No explicit security policy

The repository does not currently contain `SECURITY.md`.

#### 9. No repository license

The repository does not currently contain `LICENSE` or `LICENSE.md`.

#### 10. Third-party license packaging needs review

The Android packaging configuration excludes some `META-INF` license resources. Confirm all MapLibre, Compose, Ktor, Room and other distribution obligations before shipping binaries.

---

## Version and Identity Alignment

Current metadata is inconsistent:

| Surface | Current value |
|---|---|
| Android version name | `6.0-maplibre-location` |
| Android version code | `6` |
| Desktop package version | `6.0.0` |
| CocoaPods version | `1.0.0` |
| Ktor User-Agent | `ZarMarket-KMM/4.0` |
| Root project name | `EShopKmmCompose` |
| Android application label | `Zar Market KMM` |
| GitHub repository | `Shop-Market-Kmm-Compose` |

Before release, define one product identity and one semantic version source of truth.

Recommended direction:

```text
Product: Shop Market
Repository: Shop-Market-Kmm-Compose
Package: com.msa.eshop
Version: one shared semantic version
User-Agent: ShopMarket-KMP/<version>
```

Generate Android, Desktop and CocoaPods versions from the same Gradle property or version catalog entry.

---

## Verification Status

The repository contains a local verification script, but the current evidence does not establish a fully passing multi-platform release.

### Current script coverage

```text
compileKotlinMetadata       real task execution
assembleDebug               real Android build
desktopRun                  dry run only
wasm development run        dry run only
```

### Not currently demonstrated by the verification script

- Shared unit tests
- Android instrumentation tests
- Room migration tests
- Desktop compilation and startup
- Desktop package generation
- Wasm distribution build
- Browser smoke tests
- iOS framework compilation
- iOS application launch
- Backend contract tests
- End-to-end checkout tests
- Map interaction tests
- Biometric tests
- Accessibility tests
- Release build
- R8 verification

No workflow run or combined status was available for the latest commit through the connected GitHub integration.

---

## Recommended Quality Gate

Add a CI workflow with Linux and macOS jobs.

### Linux job

```bash
./gradlew clean \
  :composeApp:compileKotlinMetadata \
  :composeApp:assembleDebug \
  :composeApp:compileKotlinDesktop \
  :composeApp:wasmJsBrowserDistribution
```

Also add the project’s actual unit-test tasks after configuring shared tests.

### macOS job

```bash
./gradlew \
  :composeApp:compileKotlinIosSimulatorArm64
```

### Additional checks

- Android Lint
- Detekt or equivalent static analysis
- Room schema and migration tests
- Dependency vulnerability scanning
- Secret scanning
- License compliance
- Desktop packaging
- Browser smoke tests
- Backend contract tests
- Release APK/AAB verification

---

## Development Seed Accounts

The companion backend may provide local development accounts.

<details>
<summary>Show local development credentials</summary>

```text
Customer
customerCode: 1001
password:     123456

Administrator
customerCode: admin
password:     admin123
```

These values are for local development only.

</details>

Do not reuse sample credentials in staging or production.

---

## Documentation

- [Backend contract matrix](docs/BACKEND_CONTRACT_MATRIX.md)
- [Backend alignment report](docs/BACKEND_ALIGNMENT_REPORT.md)
- [Final completion report](docs/FINAL_PRODUCTION_COMPLETION_REPORT.md)
- [Ultimate completion report](docs/ULTIMATE_COMPLETION_REPORT.md)
- [MapLibre and location report](docs/MAPLIBRE_LOCATION_COMPLETION_REPORT.md)

Some reports currently describe the legacy mobile backend contract. Update or archive them after the client migrates to the clean API.

---

## Current Limitations

- Customer APIs still use legacy backend routes.
- The latest clean backend is not fully compatible with the client.
- Tokens are not stored in platform-secure storage.
- Android Auto Backup is enabled.
- Refresh-token rotation is not implemented.
- Network logging defaults to enabled.
- Android release minification is disabled.
- Wasm uses an in-memory local source.
- Wasm does not render the full MapLibre workflow.
- Delivery coordinates are not server-authoritative.
- iOS x64 is not enabled.
- Version and product identity metadata are inconsistent.
- CocoaPods metadata contains a placeholder homepage.
- No explicit CI workflow/status was found for the latest commit.
- The current verification helper dry-runs Desktop and Wasm.
- No explicit repository license is present.
- No security policy is present.

---

## Roadmap

### Backend alignment

- [ ] Migrate authentication to `/api/v1/auth/**`
- [ ] Migrate catalog to `/api/v1/products` and related clean endpoints
- [ ] Migrate cart flows to `/api/v1/cart/**`
- [ ] Align request and response DTOs with the current backend
- [ ] Add backend contract tests
- [ ] Add refresh-token rotation

### Security

- [ ] Store Android tokens with Keystore-backed encryption
- [ ] Store iOS tokens in Keychain
- [ ] Add protected Desktop credential storage
- [ ] Disable or restrict Android backup
- [ ] Disable network logs by default outside debug
- [ ] Require HTTPS outside local profiles
- [ ] Add `SECURITY.md`
- [ ] Add secret scanning

### Release engineering

- [ ] Introduce one shared semantic version
- [ ] Align Android, Desktop, CocoaPods and User-Agent versions
- [ ] Replace placeholder project URLs
- [ ] Enable and test R8/resource shrinking
- [ ] Add GitHub Actions
- [ ] Add Android, Desktop, Wasm and iOS build matrix
- [ ] Add signed Android and Desktop releases
- [ ] Add dependency and license scanning

### Testing

- [ ] Add common domain tests
- [ ] Add repository and ViewModel tests
- [ ] Add Room migration tests
- [ ] Add Ktor MockEngine contract tests
- [ ] Add Android UI tests
- [ ] Add Desktop UI smoke tests
- [ ] Add browser smoke tests
- [ ] Add iOS smoke tests
- [ ] Add checkout end-to-end tests
- [ ] Add map and biometric tests

### Product

- [ ] Persist delivery coordinates in the backend
- [ ] Add server-side address synchronization
- [ ] Add Wasm map integration or a JS MapLibre bridge
- [ ] Add screenshots and demonstration video
- [ ] Add release notes and changelog
- [ ] Add contribution and issue templates
- [ ] Add an explicit license

---

## License

No explicit `LICENSE` or `LICENSE.md` file is currently included in this repository.

Until a license is added, external reuse, modification and redistribution permissions are not defined. Add an explicit open-source or proprietary license before distributing the application or accepting third-party contributions.

---

## Author

Developed and maintained by
[Ali Soleimani](https://github.com/ALISCHILLER).

Issues, backend-alignment proposals and pull requests are welcome through GitHub.
