package com.msa.eshop.app.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.msa.eshop.app.components.AddressLocationCard
import com.msa.eshop.app.components.AdaptiveTwoPane
import com.msa.eshop.app.components.DeliveryMapPickerCard
import com.msa.eshop.app.components.EmptyState
import com.msa.eshop.app.components.ErrorBanner
import com.msa.eshop.app.components.SectionCard
import com.msa.eshop.app.components.SectionTitle
import com.msa.eshop.app.components.StatusPill
import com.msa.eshop.core.GeoPoint
import com.msa.eshop.core.LocationUtils
import com.msa.eshop.presentation.checkout.CheckoutUiState

@Composable
fun CheckoutScreen(
    state: CheckoutUiState,
    onAddress: (String) -> Unit,
    onPayment: (String) -> Unit,
    onAddressLocation: (GeoPoint) -> Unit,
    onUseCurrentLocation: () -> Unit,
    onRefresh: () -> Unit,
    onSubmit: () -> Unit,
    onDone: () -> Unit
) {
    if (state.done) {
        Box(Modifier.fillMaxSize().padding(24.dp)) {
            SectionCard {
                Text("سفارش با موفقیت ثبت شد", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                Text("سبد خرید پاک شد و سفارش برای پردازش ارسال شد.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button(onClick = onDone, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) { Text("بازگشت به محصولات") }
            }
        }
        return
    }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionTitle("تسویه حساب", "آدرس، موقعیت تحویل روی MapLibre و روش پرداخت را انتخاب کنید") {
            FilledTonalButton(onClick = onRefresh, enabled = !state.loading, shape = RoundedCornerShape(16.dp)) { Text("بروزرسانی") }
        }
        if (state.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        ErrorBanner(state.error, onRetry = onRefresh)
        if (state.addresses.isEmpty() && state.paymentMethods.isEmpty() && !state.loading) {
            EmptyState("اطلاعات تسویه موجود نیست", "آدرس‌ها و روش‌های پرداخت را از سرور دریافت کنید.") {
                Button(onClick = onRefresh, shape = RoundedCornerShape(16.dp)) { Text("دریافت اطلاعات") }
            }
        }
        AdaptiveTwoPane(
            first = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionCard {
                        SectionTitle("آدرس تحویل", "کارت آدرس + موقعیت دقیق")
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.height(330.dp)) {
                            items(state.addresses, key = { it.id }) { address ->
                                AddressLocationCard(
                                    address = address,
                                    selected = address.id == state.selectedAddressId,
                                    onClick = { onAddress(address.id) },
                                    showMap = address.id == state.selectedAddressId
                                )
                            }
                        }
                    }

                    state.selectedAddress?.let { address ->
                        DeliveryMapPickerCard(
                            title = address.centerName ?: "موقعیت تحویل",
                            address = LocationUtils.normalizeAddress(address.customerAddress),
                            selectedPoint = address.geoPoint,
                            loadingLocation = state.locationLoading,
                            locationError = state.locationError,
                            onPointChanged = onAddressLocation,
                            onUseCurrentLocation = onUseCurrentLocation
                        )
                    }
                }
            },
            second = {
                SectionCard {
                    SectionTitle("روش پرداخت", "مهلت تسویه و نوع پرداخت")
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        state.paymentMethods.forEach { payment ->
                            ElevatedCard(
                                modifier = Modifier.fillMaxWidth().clickable { onPayment(payment.id) },
                                shape = RoundedCornerShape(22.dp),
                                colors = CardDefaults.elevatedCardColors(
                                    containerColor = if (payment.id == state.selectedPaymentId) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                                )
                            ) {
                                Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Column(Modifier.weight(1f)) {
                                        Text(payment.name, fontWeight = FontWeight.Bold)
                                        Text("مهلت ${payment.deadLine} روز", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        if (payment.immediateDiscountPercent > 0 || payment.receiptDiscountPercent > 0 || payment.chequeDiscountPercent > 0) {
                                            Text(
                                                "تخفیف نقدی ${payment.immediateDiscountPercent}٪ / رسید ${payment.receiptDiscountPercent}٪ / چک ${payment.chequeDiscountPercent}٪",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                    if (payment.active) StatusPill("فعال", selected = payment.id == state.selectedPaymentId)
                                }
                            }
                        }
                    }
                }
            },
            modifier = Modifier.weight(1f),
            firstWeight = 1.25f,
            secondWeight = 0.75f
        )
        Button(onClick = onSubmit, enabled = !state.loading && !state.locationLoading, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(20.dp)) { Text("ثبت نهایی سفارش") }
    }
}
