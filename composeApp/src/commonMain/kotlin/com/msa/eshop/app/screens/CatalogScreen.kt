package com.msa.eshop.app.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.msa.eshop.app.components.AdaptiveTwoPane
import com.msa.eshop.app.components.EmptyState
import com.msa.eshop.app.components.ErrorBanner
import com.msa.eshop.app.components.LoadingBlock
import com.msa.eshop.app.components.ProductTile
import com.msa.eshop.app.components.SectionTitle
import com.msa.eshop.app.components.SuccessBanner
import com.msa.eshop.app.components.WeightedMetricCard
import com.msa.eshop.presentation.catalog.CatalogUiState

@Composable
fun CatalogScreen(
    state: CatalogUiState,
    onQuery: (String) -> Unit,
    onGroup: (Int?) -> Unit,
    onRefresh: () -> Unit,
    onAdd: (com.msa.eshop.domain.model.Product) -> Unit
) {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionTitle(
            title = "کاتالوگ کالا",
            subtitle = "${state.products.size} کالا در لیست فعلی",
            action = { FilledTonalButton(onClick = onRefresh, enabled = !state.refreshing, shape = RoundedCornerShape(16.dp)) { Text("بروزرسانی") } }
        )
        OutlinedTextField(
            value = state.query,
            onValueChange = onQuery,
            label = { Text("جستجوی نام کالا یا کد") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp)
        )

        if (state.banners.isNotEmpty()) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(state.banners, key = { it.id }) { banner ->
                    ElevatedCard(shape = RoundedCornerShape(26.dp), modifier = Modifier.width(300.dp)) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(banner.bannerName ?: "پیشنهاد ویژه", fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("کمپین فروش", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                            Text(banner.bannerImage ?: "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.groups, key = { it.productCategoryCode }) { group ->
                FilterChip(
                    selected = state.selectedGroupCode == group.productCategoryCode,
                    onClick = { onGroup(group.productCategoryCode) },
                    label = { Text(group.productCategoryName ?: group.productCategoryCode.toString()) }
                )
            }
        }

        if (state.loading || state.refreshing) LoadingBlock(if (state.refreshing) "در حال بروزرسانی کاتالوگ..." else "در حال بارگذاری کاتالوگ...")
        ErrorBanner(state.error, onRetry = onRefresh)
        SuccessBanner(state.addedMessage)

        if (state.products.isEmpty() && !state.loading && !state.refreshing) {
            EmptyState("محصولی پیدا نشد", "جستجو یا گروه انتخابی را تغییر بدهید یا داده‌ها را بروزرسانی کنید.") {
                Button(onClick = onRefresh, shape = RoundedCornerShape(16.dp)) { Text("دریافت محصولات") }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 96.dp)) {
                item {
                    AdaptiveTwoPane(
                        first = { WeightedMetricCard("تعداد کالا", state.products.size.toString(), "لیست بعد از فیلتر و جستجو") },
                        second = { WeightedMetricCard("گروه‌ها", state.groups.size.toString(), "دسته‌بندی‌های فعال کاتالوگ") }
                    )
                }
                items(state.products, key = { it.id }) { product ->
                    ProductTile(product = product, onAdd = { onAdd(product) })
                }
            }
        }
    }
}
