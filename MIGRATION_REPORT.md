# Migration Report: Android Shop Market -> KMM Compose Backend-Aligned

## هدف

تبدیل پروژه Android-only فروشگاه به نسخه KMM/Compose Multiplatform و هماهنگی کامل قراردادهای API با بک‌اند Spring Boot/Kotlin ارسالی.

## تغییرات معماری

- Hilt حذف شد و Koin جایگزین شد.
- Retrofit حذف شد و Ktor Client جایگزین شد.
- Room Android-only با Room KMP جایگزین شد.
- UI مشترک در `commonMain` قرار گرفت.
- لایه‌ها به شکل زیر تفکیک شدند:
  - `core`
  - `domain/model`
  - `domain/repository`
  - `data/remote`
  - `data/local`
  - `data/room`
  - `presentation/*ViewModel`
  - `app/screens`

## Backend contract

از روی سورس backend این موارد استخراج و اعمال شد:

- مسیرهای mobile-compatible زیر `/api/v1/User`, `/api/v1/Product`, `/api/v1/Banner`, `/api/v1/Cart`
- مسیرهای admin زیر `/api/v1/admin/**`
- مدل پاسخ‌های wrapper مثل:
  - `TokenResponse`
  - `UserResponse`
  - `ProductResponse`
  - `SimulateResultModel`
  - `InsertCartModelResponse`
  - `BaseResponse<T>`
- نام‌های دقیق JSON مثل `orderaddress`, `paymentTerm`, `reportHistoryCustomer`, `reportCartDetails`
- JWT claims شامل `sub`, `uid`, `role`, `iat`, `exp`

## قابلیت‌های پیاده‌سازی‌شده

- Login با JWT
- تشخیص نقش admin از JWT
- پروفایل مشتری
- تغییر رمز عبور
- لیست محصولات، دسته‌بندی‌ها، بنرها
- جستجو و فیلتر محصول
- سبد خرید local
- شبیه‌سازی قیمت/تخفیف/مالیات از backend
- دریافت آدرس‌ها و شرایط پرداخت
- ثبت سفارش
- گزارش تاریخچه سفارش
- جزئیات سفارش
- پنل admin برای dashboard، لیست‌ها و حذف رکوردها
- API کامل admin برای create/update/delete/list در repository layer

## نکات مهم

- گزارش تاریخ در backend با `LocalDate` میلادی کار می‌کند؛ بنابراین UI پیش‌فرض از ISO Gregorian استفاده می‌کند.
- برای Web/Wasm به دلیل محدودیت Room KMP روی وب، از `InMemoryLocalDataSource` پشت همان abstraction استفاده شده است.
- Gradle build در این محیط اجرا نشد چون wrapper نیاز به دانلود از `services.gradle.org` داشت و اینترنت در sandbox قطع بود.
