# Backend Alignment Report

این نسخه بر اساس کد واقعی بک‌اند `eshop-backend-com-msa-eshop-backend-gradle` تنظیم شده است.

## Backend stack خوانده‌شده

- Spring Boot + Kotlin + Gradle
- PostgreSQL + Flyway migrations
- JWT stateless security
- Mobile-compatible API زیر `/api/v1`
- Admin API زیر `/api/v1/admin/**`
- Seed users:
  - customer: `1001 / 123456`
  - admin: `admin / admin123`

## Mobile API coverage در KMM

| Backend endpoint | KMM client |
|---|---|
| `POST /api/v1/User/loginUser` | `EShopApi.login` |
| `GET /api/v1/User/CustomerProfile` | `EShopApi.profile` |
| `GET /api/v1/User/GetCustomerAddress` | `EShopApi.addresses` |
| `POST /api/v1/User/changepassword` | `EShopApi.changePassword` |
| `GET /api/v1/Product/GetListKala` | `EShopApi.products` |
| `GET /api/v1/Product/GetProductCategory` | `EShopApi.productGroups` |
| `GET /api/v1/Product/GetListDiscounts?ProductID=...` | `EShopApi.discounts` |
| `GET /api/v1/Banner/GetBanner` | `EShopApi.banners` |
| `POST /api/v1/Cart/GetCartSimulateRsult` | `EShopApi.simulate` |
| `GET /api/v1/Cart/GetPaymentTerm` | `EShopApi.paymentTerms` |
| `POST /api/v1/Cart/InsertCart` | `EShopApi.insertCart` |
| `POST /api/v1/Cart/ReportHistoryCustomer` | `EShopApi.reportHistory` |
| `GET /api/v1/Cart/ReportCartDetails?CartCode=...` | `EShopApi.cartDetails` |

## Admin API coverage در KMM

`AdminRepository` تمام مسیرهای زیر را پوشش می‌دهد:

- dashboard
- customers create/update/delete/list
- addresses create/update/delete/list
- product-groups upsert/delete/list
- products create/update/delete/list
- discounts create/update/delete/list
- banners create/update/delete/list
- payment-terms create/update/delete/list

UI فعلی admin برای dashboard/list/delete آماده است و create/update از لایه repository آماده مصرف است.

## اصلاحات کلیدی نسبت به نسخه قبلی

- Base URL پلتفرمی شد: Android emulator روی `10.0.2.2:8282` و بقیه روی `localhost:8282`.
- JWT role از payload خوانده می‌شود تا تب مدیریت فقط برای admin نمایش داده شود.
- خطاهای backend از `BaseResponse.message` خوانده می‌شوند.
- قرارداد DTOها با نام‌های واقعی backend مثل `orderaddress`, `paymentTerm`, `simulateModel`, `insertCart` و فیلدهای underscore دار simulate هماهنگ شد.
- تاریخ گزارش سفارش‌ها به Gregorian ISO تغییر کرد چون backend با `LocalDate` میلادی parse می‌کند.
- Room schema برای User role/enabled و simulate totals به‌روز شد.
