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
import com.msa.eshop.app.components.CartLineTile
import com.msa.eshop.app.components.EmptyState
import com.msa.eshop.app.components.ErrorBanner
import com.msa.eshop.app.components.SectionCard
import com.msa.eshop.app.components.SectionTitle
import com.msa.eshop.app.components.SummaryRow
import com.msa.eshop.core.asRial
import com.msa.eshop.presentation.cart.CartUiState

@Composable
fun CartScreen(
    state: CartUiState,
    onMinus: (String) -> Unit,
    onPlus: (String) -> Unit,
    onRemove: (String) -> Unit,
    onClear: () -> Unit,
    onSimulate: () -> Unit,
    onCheckout: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionTitle("سبد خرید", "${state.count} عدد کالا")
        ErrorBanner(state.error)
        if (state.lines.isEmpty()) {
            EmptyState("سبد خرید خالی است", "از صفحه محصولات، کالا به سبد اضافه کنید.")
            return@Column
        }
        if (state.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(state.lines, key = { it.id }) { line ->
                CartLineTile(line, onMinus = { onMinus(line.id) }, onPlus = { onPlus(line.id) }, onRemove = { onRemove(line.id) })
            }
            if (state.simulateLines.isNotEmpty()) {
                item {
                    SectionCard {
                        SectionTitle("نتیجه محاسبه قیمت", "تخفیف، مالیات و مبلغ نهایی")
                        state.simulateLines.forEach { line ->
                            SummaryRow(line.productName.ifBlank { line.productCode.toString() }, line.finalPrice.asRial(), emphasis = true)
                            if (line.discountPercent > 0) SummaryRow("تخفیف ${line.discountPercent}٪", line.priceDiscount.asRial())
                        }
                    }
                }
            }
        }

        SectionCard {
            SummaryRow("تعداد کل", state.count.toString())
            SummaryRow("جمع سبد", state.total.asRial(), emphasis = true)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onClear, modifier = Modifier.weight(1f), shape = RoundedCornerShape(16.dp)) { Text("خالی کردن") }
                FilledTonalButton(onClick = onSimulate, enabled = !state.loading, modifier = Modifier.weight(1f), shape = RoundedCornerShape(16.dp)) { Text("محاسبه") }
                Button(onClick = onCheckout, enabled = state.simulated || state.simulateLines.isNotEmpty(), modifier = Modifier.weight(1f), shape = RoundedCornerShape(16.dp)) { Text("ادامه") }
            }
        }
    }
}
