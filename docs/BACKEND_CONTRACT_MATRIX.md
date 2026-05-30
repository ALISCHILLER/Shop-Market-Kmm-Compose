# Backend Contract Matrix

| Feature | Backend endpoint | KMM API method | Auth |
|---|---|---|---|
| Login | `POST /api/v1/User/loginUser` | `EShopApi.login` | No |
| Profile | `GET /api/v1/User/CustomerProfile` | `EShopApi.profile` | Bearer |
| Change password | `POST /api/v1/User/changepassword` | `EShopApi.changePassword` | Bearer |
| Products | `GET /api/v1/Product/GetListKala` | `EShopApi.products` | Public |
| Product groups | `GET /api/v1/Product/GetProductCategory` | `EShopApi.productGroups` | Public |
| Discounts | `GET /api/v1/Product/GetListDiscounts?ProductID=...` | `EShopApi.discounts` | Public |
| Banners | `GET /api/v1/Banner/GetBanner` | `EShopApi.banners` | Public |
| Simulate cart | `POST /api/v1/Cart/GetCartSimulateRsult` | `EShopApi.simulate` | Bearer |
| Addresses | `GET /api/v1/User/GetCustomerAddress` | `EShopApi.addresses` | Bearer |
| Payment terms | `GET /api/v1/Cart/GetPaymentTerm` | `EShopApi.paymentTerms` | Bearer |
| Insert cart | `POST /api/v1/Cart/InsertCart` | `EShopApi.insertCart` | Bearer |
| Order history | `POST /api/v1/Cart/ReportHistoryCustomer` | `EShopApi.reportHistory` | Bearer |
| Order details | `GET /api/v1/Cart/ReportCartDetails?CartCode=...` | `EShopApi.cartDetails` | Bearer |
| Admin dashboard | `GET /api/v1/admin/dashboard` | `EShopApi.adminDashboard` | ADMIN |
| Admin customers | `/api/v1/admin/customers` | `adminCustomers/create/update/delete` | ADMIN |
| Admin addresses | `/api/v1/admin/addresses` | `adminAddresses/create/update/delete` | ADMIN |
| Admin groups | `/api/v1/admin/product-groups` | `adminProductGroups/upsert/delete` | ADMIN |
| Admin products | `/api/v1/admin/products` | `adminProducts/create/update/delete` | ADMIN |
| Admin discounts | `/api/v1/admin/discounts` | `adminDiscounts/create/update/delete` | ADMIN |
| Admin banners | `/api/v1/admin/banners` | `adminBanners/create/update/delete` | ADMIN |
| Admin payment terms | `/api/v1/admin/payment-terms` | `adminPaymentTerms/create/update/delete` | ADMIN |
