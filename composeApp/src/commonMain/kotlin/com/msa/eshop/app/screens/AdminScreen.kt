package com.msa.eshop.app.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.msa.eshop.app.components.EmptyState
import com.msa.eshop.app.components.ErrorBanner
import com.msa.eshop.core.asRial
import com.msa.eshop.data.remote.dto.*
import com.msa.eshop.domain.model.*
import com.msa.eshop.presentation.admin.AdminUiState

private enum class AdminTab(val title: String) {
    Dashboard("داشبورد"),
    Customers("مشتریان"),
    Products("محصولات"),
    Groups("دسته‌ها"),
    Addresses("آدرس‌ها"),
    Discounts("تخفیف‌ها"),
    Banners("بنرها"),
    Payments("پرداخت")
}

private data class CustomerForm(
    val id: String = "",
    val code: String = "",
    val name: String = "",
    val mobile: String = "",
    val phone: String = "",
    val center: String = "",
    val nationalCode: String = "",
    val password: String = "",
    val role: String = "CUSTOMER",
    val enabled: Boolean = true
)
private data class AddressForm(val id: String = "", val customerId: String = "", val center: String = "", val address: String = "", val mobile: String = "", val phone: String = "", val latitude: String = "", val longitude: String = "")
private data class GroupForm(val code: String = "", val name: String = "", val image: String = "", val unselectedImage: String = "")
private data class ProductForm(
    val id: String = "",
    val name: String = "",
    val code: String = "",
    val fullName1: String = "",
    val unit1: String = "",
    val unitId1: String = "",
    val convert1: String = "1",
    val fullName2: String = "",
    val unit2: String = "",
    val unitId2: String = "",
    val convert2: String = "1",
    val groupCode: String = "",
    val price: String = "",
    val discount: Boolean = false,
    val image: String = ""
)
private data class DiscountForm(val id: String = "", val productId: String = "", val percent: String = "", val from: String = "1", val end: String = "999999")
private data class BannerForm(val id: String = "", val name: String = "", val image: String = "")
private data class PaymentForm(val id: String = "", val name: String = "", val deadLine: String = "0", val immediate: String = "0", val receipt: String = "0", val cheque: String = "0", val active: Boolean = true)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminScreen(
    state: AdminUiState,
    onRefresh: () -> Unit,
    onSaveCustomer: (String?, UpsertCustomerRequestDto) -> Unit,
    onSaveAddress: (String?, UpsertAddressRequestDto) -> Unit,
    onSaveProductGroup: (UpsertProductGroupRequestDto) -> Unit,
    onSaveProduct: (String?, UpsertProductRequestDto) -> Unit,
    onSaveDiscount: (String?, UpsertDiscountRequestDto) -> Unit,
    onSaveBanner: (String?, UpsertBannerRequestDto) -> Unit,
    onSavePaymentTerm: (String?, UpsertPaymentTermRequestDto) -> Unit,
    onDeleteCustomer: (String) -> Unit,
    onDeleteAddress: (String) -> Unit,
    onDeleteProductGroup: (Int) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onDeleteDiscount: (String) -> Unit,
    onDeleteBanner: (String) -> Unit,
    onDeletePaymentTerm: (String) -> Unit
) {
    var tab by remember { mutableStateOf(AdminTab.Dashboard) }
    var customerForm by remember { mutableStateOf(CustomerForm()) }
    var addressForm by remember { mutableStateOf(AddressForm()) }
    var groupForm by remember { mutableStateOf(GroupForm()) }
    var productForm by remember { mutableStateOf(ProductForm()) }
    var discountForm by remember { mutableStateOf(DiscountForm()) }
    var bannerForm by remember { mutableStateOf(BannerForm()) }
    var paymentForm by remember { mutableStateOf(PaymentForm()) }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AdminHeader(state.loading || state.saving, onRefresh)
        ErrorBanner(state.error, onRetry = onRefresh)
        state.message?.let { Text(it, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyMedium) }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AdminTab.entries.forEach { item ->
                FilterChip(selected = tab == item, onClick = { tab = item }, label = { Text(item.title) })
            }
        }
        when (tab) {
            AdminTab.Dashboard -> DashboardSection(state.snapshot)
            AdminTab.Customers -> CustomersSection(
                form = customerForm,
                onForm = { customerForm = it },
                state = state,
                onSave = { form ->
                    onSaveCustomer(
                        form.id.blankToNull(),
                        UpsertCustomerRequestDto(
                            customerCode = form.code.trim(),
                            customerName = form.name.trim(),
                            mobile = form.mobile.blankToNull(),
                            phone = form.phone.blankToNull(),
                            center = form.center.blankToNull(),
                            nationalCode = form.nationalCode.blankToNull(),
                            password = form.password.blankToNull(),
                            role = form.role.ifBlank { "CUSTOMER" }.uppercase(),
                            enabled = form.enabled
                        )
                    )
                },
                onEdit = { user ->
                    customerForm = CustomerForm(user.id, user.customerCode, user.customerName.orEmpty(), user.mobile.orEmpty(), user.phone.orEmpty(), user.center.orEmpty(), user.nationalCode.orEmpty(), "", user.role.name.uppercase(), user.enabled)
                },
                onDelete = { onDeleteCustomer(it.id) }
            )
            AdminTab.Products -> ProductsSection(
                form = productForm,
                onForm = { productForm = it },
                state = state,
                onSave = { form ->
                    onSaveProduct(
                        form.id.blankToNull(),
                        UpsertProductRequestDto(
                            productName = form.name.blankToNull(),
                            productCode = form.code.toIntOrNull() ?: 0,
                            fullNameKala1 = form.fullName1.blankToNull(),
                            unit1 = form.unit1.blankToNull(),
                            unitid1 = form.unitId1.blankToNull(),
                            convertFactor1 = form.convert1.toIntOrNull() ?: 1,
                            fullNameKala2 = form.fullName2.blankToNull(),
                            unit2 = form.unit2.blankToNull(),
                            convertFactor2 = form.convert2.toIntOrNull() ?: 1,
                            unitid2 = form.unitId2.blankToNull(),
                            productGroupCode = form.groupCode.toIntOrNull() ?: 0,
                            price = form.price.toIntOrNull() ?: 0,
                            isDiscounts = form.discount,
                            productImage = form.image.blankToNull()
                        )
                    )
                },
                onEdit = { product ->
                    productForm = ProductForm(product.id, product.productName.orEmpty(), product.productCode.toString(), product.fullNameKala1.orEmpty(), product.unit1.orEmpty(), product.unitId1.orEmpty(), product.convertFactor1.toString(), product.fullNameKala2.orEmpty(), product.unit2.orEmpty(), product.unitId2.orEmpty(), product.convertFactor2.toString(), product.productGroupCode.toString(), product.price.toString(), product.isDiscount, product.productImage.orEmpty())
                },
                onDelete = { onDeleteProduct(it.id) }
            )
            AdminTab.Groups -> GroupsSection(
                form = groupForm,
                onForm = { groupForm = it },
                state = state,
                onSave = { form ->
                    onSaveProductGroup(UpsertProductGroupRequestDto(form.code.toIntOrNull() ?: 0, form.name.blankToNull(), form.image.blankToNull(), form.unselectedImage.blankToNull()))
                },
                onEdit = { group -> groupForm = GroupForm(group.productCategoryCode.toString(), group.productCategoryName.orEmpty(), group.productCategoryImage.orEmpty(), group.productCategoryImageUnselect.orEmpty()) },
                onDelete = { onDeleteProductGroup(it.productCategoryCode) }
            )
            AdminTab.Addresses -> AddressesSection(
                form = addressForm,
                onForm = { addressForm = it },
                state = state,
                onSave = { form ->
                    onSaveAddress(form.id.blankToNull(), UpsertAddressRequestDto(form.customerId.trim(), form.center.trim(), form.address.trim(), form.mobile.trim(), form.phone.trim(), form.latitude.toDoubleOrNull(), form.longitude.toDoubleOrNull()))
                },
                onEdit = { address -> addressForm = AddressForm(address.id, address.customerId.orEmpty(), address.centerName.orEmpty(), address.customerAddress.orEmpty(), address.customerMobile.orEmpty(), address.customerPhone.orEmpty(), address.latitude?.toString().orEmpty(), address.longitude?.toString().orEmpty()) },
                onDelete = { onDeleteAddress(it.id) }
            )
            AdminTab.Discounts -> DiscountsSection(
                form = discountForm,
                onForm = { discountForm = it },
                state = state,
                onSave = { form ->
                    onSaveDiscount(form.id.blankToNull(), UpsertDiscountRequestDto(form.productId.trim(), form.percent.toIntOrNull() ?: 0, form.from.toIntOrNull() ?: 1, form.end.toIntOrNull() ?: 999999))
                },
                onEdit = { rule -> discountForm = DiscountForm(rule.id, rule.productId, rule.discountPercent.toString(), rule.fromNumber.toString(), rule.endNumber.toString()) },
                onDelete = { onDeleteDiscount(it.id) }
            )
            AdminTab.Banners -> BannersSection(
                form = bannerForm,
                onForm = { bannerForm = it },
                state = state,
                onSave = { form -> onSaveBanner(form.id.blankToNull(), UpsertBannerRequestDto(form.image.trim(), form.name.trim())) },
                onEdit = { banner -> bannerForm = BannerForm(banner.id, banner.bannerName.orEmpty(), banner.bannerImage.orEmpty()) },
                onDelete = { onDeleteBanner(it.id) }
            )
            AdminTab.Payments -> PaymentsSection(
                form = paymentForm,
                onForm = { paymentForm = it },
                state = state,
                onSave = { form ->
                    onSavePaymentTerm(
                        form.id.blankToNull(),
                        UpsertPaymentTermRequestDto(
                            name = form.name.trim(),
                            deadLine = form.deadLine.toIntOrNull() ?: 0,
                            immediateDiscountPercent = form.immediate.toIntOrNull() ?: 0,
                            receiptDiscountPercent = form.receipt.toIntOrNull() ?: 0,
                            chequeDiscountPercent = form.cheque.toIntOrNull() ?: 0,
                            active = form.active
                        )
                    )
                },
                onEdit = { payment -> paymentForm = PaymentForm(payment.id, payment.name, payment.deadLine.toString(), payment.immediateDiscountPercent.toString(), payment.receiptDiscountPercent.toString(), payment.chequeDiscountPercent.toString(), payment.active) },
                onDelete = { onDeletePaymentTerm(it.id) }
            )
        }
    }
}

@Composable
private fun AdminHeader(loading: Boolean, onRefresh: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Column(Modifier.weight(1f)) {
            Text("پنل مدیریت", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("متصل به /api/v1/admin/** با نقش ADMIN", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Button(onClick = onRefresh, enabled = !loading) { Text(if (loading) "در حال پردازش" else "به‌روزرسانی") }
    }
}

@Composable
private fun DashboardSection(snapshot: AdminSnapshot) {
    val dashboard = snapshot.dashboard
    if (dashboard == null) {
        EmptyState("داشبورد هنوز دریافت نشده", "روی به‌روزرسانی بزنید یا با حساب admin وارد شوید.")
        return
    }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { DashboardCard("مشتریان", dashboard.customers.toString(), "customers") }
        item { DashboardCard("محصولات", dashboard.products.toString(), "products") }
        item { DashboardCard("دسته‌بندی‌ها", dashboard.categories.toString(), "categories") }
        item { DashboardCard("سفارش‌ها", dashboard.carts.toString(), "carts") }
        item { DashboardCard("درآمد", dashboard.revenue.asRial(), "revenue") }
    }
}

@Composable
private fun DashboardCard(title: String, value: String, tag: String) {
    ElevatedCard(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(18.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f)) {
                Text(title, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
            }
            AssistChip(onClick = {}, label = { Text(tag) })
        }
    }
}

@Composable
private fun CustomersSection(form: CustomerForm, onForm: (CustomerForm) -> Unit, state: AdminUiState, onSave: (CustomerForm) -> Unit, onEdit: (User) -> Unit, onDelete: (User) -> Unit) {
    AdminFormCard(title = if (form.id.isBlank()) "مشتری جدید" else "ویرایش مشتری") {
        Field("شناسه برای ویرایش", form.id) { onForm(form.copy(id = it)) }
        Field("کد مشتری", form.code) { onForm(form.copy(code = it)) }
        Field("نام مشتری", form.name) { onForm(form.copy(name = it)) }
        Field("موبایل", form.mobile) { onForm(form.copy(mobile = it)) }
        Field("تلفن", form.phone) { onForm(form.copy(phone = it)) }
        Field("مرکز", form.center) { onForm(form.copy(center = it)) }
        Field("کد ملی", form.nationalCode) { onForm(form.copy(nationalCode = it)) }
        Field("رمز عبور؛ برای ویرایش اگر خالی باشد تغییر نمی‌کند", form.password) { onForm(form.copy(password = it)) }
        RoleSelector(form.role, form.enabled, onRole = { onForm(form.copy(role = it)) }, onEnabled = { onForm(form.copy(enabled = it)) })
        SaveRow(state.saving, onSave = { onSave(form) }, onClear = { onForm(CustomerForm()) })
    }
    SimpleList("مشتری‌ای وجود ندارد", state.snapshot.customers.size, state.snapshot.customers, { it.id }, { it.customerName ?: it.customerCode }, { "id: ${it.id} | کد: ${it.customerCode} | نقش تقریبی: ${it.role.name}" }, onEdit, onDelete)
}

@Composable
private fun ProductsSection(form: ProductForm, onForm: (ProductForm) -> Unit, state: AdminUiState, onSave: (ProductForm) -> Unit, onEdit: (Product) -> Unit, onDelete: (Product) -> Unit) {
    AdminFormCard(title = if (form.id.isBlank()) "محصول جدید" else "ویرایش محصول") {
        Field("شناسه برای ویرایش", form.id) { onForm(form.copy(id = it)) }
        Field("نام محصول", form.name) { onForm(form.copy(name = it)) }
        Field("کد کالا", form.code) { onForm(form.copy(code = it)) }
        Field("نام واحد ۱", form.fullName1) { onForm(form.copy(fullName1 = it)) }
        Field("واحد ۱", form.unit1) { onForm(form.copy(unit1 = it)) }
        Field("unitid1", form.unitId1) { onForm(form.copy(unitId1 = it)) }
        Field("ضریب تبدیل ۱", form.convert1) { onForm(form.copy(convert1 = it)) }
        Field("نام واحد ۲", form.fullName2) { onForm(form.copy(fullName2 = it)) }
        Field("واحد ۲", form.unit2) { onForm(form.copy(unit2 = it)) }
        Field("unitid2", form.unitId2) { onForm(form.copy(unitId2 = it)) }
        Field("ضریب تبدیل ۲", form.convert2) { onForm(form.copy(convert2 = it)) }
        Field("کد دسته", form.groupCode) { onForm(form.copy(groupCode = it)) }
        Field("قیمت", form.price) { onForm(form.copy(price = it)) }
        BooleanChip("دارای تخفیف", form.discount) { onForm(form.copy(discount = it)) }
        Field("آدرس تصویر", form.image) { onForm(form.copy(image = it)) }
        SaveRow(state.saving, onSave = { onSave(form) }, onClear = { onForm(ProductForm()) })
    }
    SimpleList("محصولی وجود ندارد", state.snapshot.products.size, state.snapshot.products, { it.id }, { it.productName ?: it.productCode.toString() }, { "id: ${it.id} | کد: ${it.productCode} | گروه: ${it.productGroupCode} | ${it.price.asRial()}" }, onEdit, onDelete)
}

@Composable
private fun GroupsSection(form: GroupForm, onForm: (GroupForm) -> Unit, state: AdminUiState, onSave: (GroupForm) -> Unit, onEdit: (ProductGroup) -> Unit, onDelete: (ProductGroup) -> Unit) {
    AdminFormCard("ایجاد/ویرایش دسته‌بندی") {
        Field("کد دسته", form.code) { onForm(form.copy(code = it)) }
        Field("نام دسته", form.name) { onForm(form.copy(name = it)) }
        Field("تصویر انتخاب‌شده", form.image) { onForm(form.copy(image = it)) }
        Field("تصویر انتخاب‌نشده", form.unselectedImage) { onForm(form.copy(unselectedImage = it)) }
        SaveRow(state.saving, onSave = { onSave(form) }, onClear = { onForm(GroupForm()) })
    }
    SimpleList("دسته‌بندی وجود ندارد", state.snapshot.productGroups.size, state.snapshot.productGroups, { it.productCategoryCode.toString() }, { it.productCategoryName ?: it.productCategoryCode.toString() }, { "کد دسته: ${it.productCategoryCode}" }, onEdit, onDelete)
}

@Composable
private fun AddressesSection(form: AddressForm, onForm: (AddressForm) -> Unit, state: AdminUiState, onSave: (AddressForm) -> Unit, onEdit: (OrderAddress) -> Unit, onDelete: (OrderAddress) -> Unit) {
    AdminFormCard(if (form.id.isBlank()) "آدرس جدید" else "ویرایش آدرس") {
        Field("شناسه برای ویرایش", form.id) { onForm(form.copy(id = it)) }
        Field("شناسه مشتری", form.customerId) { onForm(form.copy(customerId = it)) }
        Field("نام مرکز", form.center) { onForm(form.copy(center = it)) }
        Field("آدرس", form.address) { onForm(form.copy(address = it)) }
        Field("موبایل", form.mobile) { onForm(form.copy(mobile = it)) }
        Field("تلفن", form.phone) { onForm(form.copy(phone = it)) }
        Field("Latitude", form.latitude) { onForm(form.copy(latitude = it)) }
        Field("Longitude", form.longitude) { onForm(form.copy(longitude = it)) }
        SaveRow(state.saving, onSave = { onSave(form) }, onClear = { onForm(AddressForm()) })
    }
    SimpleList("آدرسی وجود ندارد", state.snapshot.addresses.size, state.snapshot.addresses, { it.id }, { it.centerName ?: "آدرس" }, { "id: ${it.id} | ${it.customerAddress.orEmpty()} | ${it.geoPoint?.label ?: "بدون مختصات"}" }, onEdit, onDelete)
}

@Composable
private fun DiscountsSection(form: DiscountForm, onForm: (DiscountForm) -> Unit, state: AdminUiState, onSave: (DiscountForm) -> Unit, onEdit: (DiscountRule) -> Unit, onDelete: (DiscountRule) -> Unit) {
    AdminFormCard(if (form.id.isBlank()) "تخفیف جدید" else "ویرایش تخفیف") {
        Field("شناسه برای ویرایش", form.id) { onForm(form.copy(id = it)) }
        Field("شناسه یا کد محصول", form.productId) { onForm(form.copy(productId = it)) }
        Field("درصد تخفیف", form.percent) { onForm(form.copy(percent = it)) }
        Field("از تعداد", form.from) { onForm(form.copy(from = it)) }
        Field("تا تعداد", form.end) { onForm(form.copy(end = it)) }
        SaveRow(state.saving, onSave = { onSave(form) }, onClear = { onForm(DiscountForm()) })
    }
    SimpleList("تخفیفی وجود ندارد", state.snapshot.discounts.size, state.snapshot.discounts, { it.id }, { "${it.discountPercent}%" }, { "id: ${it.id} | محصول: ${it.productId} | از ${it.fromNumber} تا ${it.endNumber}" }, onEdit, onDelete)
}

@Composable
private fun BannersSection(form: BannerForm, onForm: (BannerForm) -> Unit, state: AdminUiState, onSave: (BannerForm) -> Unit, onEdit: (Banner) -> Unit, onDelete: (Banner) -> Unit) {
    AdminFormCard(if (form.id.isBlank()) "بنر جدید" else "ویرایش بنر") {
        Field("شناسه برای ویرایش", form.id) { onForm(form.copy(id = it)) }
        Field("نام بنر", form.name) { onForm(form.copy(name = it)) }
        Field("آدرس تصویر", form.image) { onForm(form.copy(image = it)) }
        SaveRow(state.saving, onSave = { onSave(form) }, onClear = { onForm(BannerForm()) })
    }
    SimpleList("بنری وجود ندارد", state.snapshot.banners.size, state.snapshot.banners, { it.id }, { it.bannerName ?: "بنر" }, { "id: ${it.id} | ${it.bannerImage.orEmpty()}" }, onEdit, onDelete)
}

@Composable
private fun PaymentsSection(form: PaymentForm, onForm: (PaymentForm) -> Unit, state: AdminUiState, onSave: (PaymentForm) -> Unit, onEdit: (PaymentMethod) -> Unit, onDelete: (PaymentMethod) -> Unit) {
    AdminFormCard(if (form.id.isBlank()) "روش پرداخت جدید" else "ویرایش روش پرداخت") {
        Field("شناسه برای ویرایش", form.id) { onForm(form.copy(id = it)) }
        Field("نام", form.name) { onForm(form.copy(name = it)) }
        Field("مهلت پرداخت", form.deadLine) { onForm(form.copy(deadLine = it)) }
        Field("درصد تخفیف فوری", form.immediate) { onForm(form.copy(immediate = it)) }
        Field("درصد تخفیف رسید", form.receipt) { onForm(form.copy(receipt = it)) }
        Field("درصد تخفیف چک", form.cheque) { onForm(form.copy(cheque = it)) }
        BooleanChip("فعال", form.active) { onForm(form.copy(active = it)) }
        SaveRow(state.saving, onSave = { onSave(form) }, onClear = { onForm(PaymentForm()) })
    }
    SimpleList("روش پرداختی وجود ندارد", state.snapshot.paymentMethods.size, state.snapshot.paymentMethods, { it.id }, { it.name }, { "id: ${it.id} | مهلت: ${it.deadLine} روز" }, onEdit, onDelete)
}

@Composable
private fun AdminFormCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    ElevatedCard(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            content()
        }
    }
}

@Composable
private fun Field(label: String, value: String, onValue: (String) -> Unit) {
    OutlinedTextField(value = value, onValueChange = onValue, label = { Text(label) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RoleSelector(role: String, enabled: Boolean, onRole: (String) -> Unit, onEnabled: (Boolean) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = role.uppercase() == "CUSTOMER", onClick = { onRole("CUSTOMER") }, label = { Text("CUSTOMER") })
        FilterChip(selected = role.uppercase() == "ADMIN", onClick = { onRole("ADMIN") }, label = { Text("ADMIN") })
        BooleanChip("فعال", enabled, onEnabled)
    }
}

@Composable
private fun BooleanChip(label: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    FilterChip(selected = checked, onClick = { onChecked(!checked) }, label = { Text(if (checked) label else "$label: خیر") })
}

@Composable
private fun SaveRow(saving: Boolean, onSave: () -> Unit, onClear: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        Button(onClick = onSave, enabled = !saving, modifier = Modifier.weight(1f)) { Text(if (saving) "در حال ذخیره" else "ذخیره") }
        OutlinedButton(onClick = onClear, enabled = !saving) { Text("پاک کردن فرم") }
    }
}

@Composable
private fun <T> SimpleList(
    emptyTitle: String,
    count: Int,
    records: List<T>,
    key: (T) -> String,
    title: (T) -> String,
    subtitle: (T) -> String,
    onEdit: (T) -> Unit,
    onDelete: (T) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("تعداد رکورد: $count", color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (records.isEmpty()) {
            EmptyState(emptyTitle, "داده‌ای از سرور دریافت نشده است.")
            return@Column
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(records, key = key) { item ->
                ElevatedCard(
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.elevatedCardColors()
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(title(item), fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(subtitle(item), color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 3, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(2.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { onEdit(item) }) { Text("ویرایش") }
                            OutlinedButton(onClick = { onDelete(item) }) { Text("حذف") }
                        }
                    }
                }
            }
        }
    }
}

private fun String.blankToNull(): String? = trim().takeIf { it.isNotBlank() }
