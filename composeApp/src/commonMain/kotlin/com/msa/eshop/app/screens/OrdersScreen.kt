package com.msa.eshop.app.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.msa.eshop.app.components.EmptyState
import com.msa.eshop.app.components.ErrorBanner
import com.msa.eshop.app.components.OrderTile
import com.msa.eshop.core.asRial
import com.msa.eshop.presentation.order.OrderDetailsUiState
import com.msa.eshop.presentation.order.OrdersUiState

@Composable
fun OrdersScreen(
    state: OrdersUiState,
    onCustomerId: (String) -> Unit,
    onFromDate: (String) -> Unit,
    onEndDate: (String) -> Unit,
    onRefresh: () -> Unit,
    onOpen: (Int) -> Unit
) {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(state.customerId, onCustomerId, label = { Text("شناسه مشتری") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(state.fromDate, onFromDate, label = { Text("از تاریخ میلادی") }, modifier = Modifier.weight(1f), singleLine = true)
            OutlinedTextField(state.endDate, onEndDate, label = { Text("تا تاریخ میلادی") }, modifier = Modifier.weight(1f), singleLine = true)
        }
        Button(onClick = onRefresh, enabled = !state.loading, modifier = Modifier.fillMaxWidth()) { Text("دریافت گزارش") }
        if (state.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        ErrorBanner(state.error, onRetry = onRefresh)
        if (state.items.isEmpty() && !state.loading) EmptyState("گزارشی وجود ندارد", "بازه تاریخ را تغییر دهید یا دوباره دریافت کنید.")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 96.dp)) {
            items(state.items, key = { it.id }) { order ->
                OrderTile(order, onClick = { onOpen(order.cartCode) })
            }
        }
    }
}

@Composable
fun OrderDetailsScreen(state: OrderDetailsUiState, onRefresh: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("جزئیات سفارش ${state.cartCode}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        if (state.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        ErrorBanner(state.error, onRetry = onRefresh)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(state.items, key = { it.id }) { item ->
                ElevatedCard(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(item.productName, fontWeight = FontWeight.Bold)
                        Text("تعداد: ${item.quantity}")
                        Text("قیمت: ${item.price.asRial()}")
                        Text("مالیات: ${item.tax.asRial()}")
                        Text("جمع: ${item.total.asRial()}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
