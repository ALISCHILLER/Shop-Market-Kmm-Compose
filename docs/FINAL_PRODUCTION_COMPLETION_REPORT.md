# Final KMM Completion Report

This package is the completed Compose Multiplatform client aligned with the supplied Spring Boot/Kotlin backend.

## Completed architecture

- Shared Compose Multiplatform UI in `composeApp/src/commonMain`.
- Clean layering: app, presentation, domain, data, local, remote, DI, platform.
- Koin-based dependency graph with platform modules for Android, iOS, Desktop, and Web/Wasm.
- Ktor Client transport with JSON serialization, auth bearer token injection, timeout handling, and backend error body extraction.
- Room KMP local persistence for Android, iOS, and Desktop.
- In-memory local source for Wasm so the shared UI can run on the web target without pretending Room is available there.

## Backend-aligned mobile endpoints

- `POST /api/v1/User/loginUser`
- `GET /api/v1/User/CustomerProfile`
- `POST /api/v1/User/changepassword`
- `GET /api/v1/Product/GetListKala`
- `GET /api/v1/Product/GetProductCategory`
- `GET /api/v1/Product/GetListDiscounts?ProductID=...`
- `GET /api/v1/Banner/GetBanner`
- `POST /api/v1/Cart/GetCartSimulateRsult`
- `GET /api/v1/Cart/GetPaymentTerm`
- `POST /api/v1/Cart/InsertCart`
- `POST /api/v1/Cart/ReportHistoryCustomer`
- `GET /api/v1/Cart/ReportCartDetails?CartCode=...`
- `GET /api/v1/User/GetCustomerAddress`

## Backend-aligned admin endpoints

- Dashboard
- Customers CRUD
- Addresses CRUD
- Product groups upsert/delete
- Products CRUD
- Discounts CRUD
- Banners CRUD
- Payment terms CRUD

## Important build-readiness fixes in this final pass

- Replaced the Room KMP database builder call with `setQueryCoroutineContext(...)`, matching current Room KMP setup guidance.
- Kept `BundledSQLiteDriver` in common database construction for consistent SQLite behavior across Android/iOS/Desktop.
- Added Android ProGuard keep rule for Room database generated implementations.
- Upgraded local schema version to `6` after adding admin-complete local fields.
- Extended the local/domain model to preserve future backend fields for payment term discounts, active status, and address `customerId`.
- Preserved JWT in Room and restored it on startup so app restart does not create a half-logged-in 401 state.

## Known backend contract limits

The client is ready to consume these fields, but the supplied backend currently does not return them in the response DTOs:

- `UserDto.role`
- `UserDto.enabled`
- `OrderAddressDto.customerId`
- `PaymentTermDto.immediateDiscountPercent`
- `PaymentTermDto.receiptDiscountPercent`
- `PaymentTermDto.chequeDiscountPercent`
- `PaymentTermDto.active`

The client handles this safely with nullable/default values. For perfect admin edit prefill, add these fields to the backend DTO mapping too.

## Recommended local verification

Run these after opening the project with internet access:

```bash
./gradlew :composeApp:compileKotlinMetadata
./gradlew :composeApp:assembleDebug
./gradlew :composeApp:desktopRun
./gradlew :composeApp:wasmJsBrowserDevelopmentRun
```

For iOS, open/import the project on macOS with Xcode installed and run the generated iOS app target.
