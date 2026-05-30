package com.msa.eshop.app.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.msa.eshop.app.components.AdaptivePage
import com.msa.eshop.app.components.AdaptiveTwoPane
import com.msa.eshop.app.components.ErrorBanner
import com.msa.eshop.app.components.SectionCard
import com.msa.eshop.app.components.SectionTitle
import com.msa.eshop.app.components.StatusPill
import com.msa.eshop.app.components.SummaryRow
import com.msa.eshop.app.components.WeightedMetricCard
import com.msa.eshop.presentation.remote.RemoteEndpoint
import com.msa.eshop.presentation.remote.RemoteUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RemoteScreen(
    state: RemoteUiState,
    onRefresh: () -> Unit
) {
    AdaptivePage(Modifier.fillMaxSize()) { _ ->
        SectionTitle(
            title = "وضعیت سرور و Remote",
            subtitle = "مانیتورینگ سلامت backend، endpointها و نسخه API",
            action = { Button(onClick = onRefresh, enabled = !state.loading, shape = RoundedCornerShape(16.dp)) { Text("بررسی") } }
        )
        if (state.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        ErrorBanner(state.error, onRetry = onRefresh)

        AdaptiveTwoPane(
            first = {
                ServerHealthCard(state)
            },
            second = {
                SectionCard {
                    SectionTitle("مشخصات سرویس", state.stack)
                    SummaryRow("Base URL", state.baseUrl)
                    SummaryRow("API Version", state.apiVersion)
                    SummaryRow("App", state.appName)
                    SummaryRow("Version", state.appVersion)
                }
            },
            firstWeight = 1.05f,
            secondWeight = 1f
        )

        SectionCard {
            SectionTitle("قابلیت‌های Remote Screen", "این صفحه برای تست اتصال، QA و تحویل محصول ساخته شده")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = true, onClick = {}, label = { Text("Health Check") })
                FilterChip(selected = true, onClick = {}, label = { Text("API Matrix") })
                FilterChip(selected = true, onClick = {}, label = { Text("JWT-aware") })
                FilterChip(selected = true, onClick = {}, label = { Text("Ktor Client") })
                FilterChip(selected = true, onClick = {}, label = { Text("Koin DI") })
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
            item { SectionTitle("Endpointهای اصلی", "قراردادهای هماهنگ با بک‌اند") }
            items(state.endpoints, key = { it.path }) { endpoint ->
                EndpointTile(endpoint)
            }
        }
    }
}

@Composable
private fun ServerHealthCard(state: RemoteUiState) {
    val color = if (state.healthy) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = color)
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatusPill(if (state.healthy) "UP" else state.status, selected = state.healthy)
                state.latencyMs?.let { AssistChip(onClick = {}, label = { Text("${it}ms") }) }
            }
            Text(
                if (state.healthy) "سرور آماده سرویس‌دهی است" else "ارتباط یا سلامت سرور نیاز به بررسی دارد",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black
            )
            Text(
                "این وضعیت از actuator backend خوانده می‌شود و برای تست سریع Android/iOS/Desktop/Web کاربرد دارد.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                WeightedMetricCard("Status", state.status, modifier = Modifier.weight(1f))
                WeightedMetricCard("Latency", state.latencyMs?.let { "${it}ms" } ?: "-", modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun EndpointTile(endpoint: RemoteEndpoint) {
    ElevatedCard(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatusPill(endpoint.method, selected = endpoint.method == "GET")
            Column(Modifier.weight(1f)) {
                Text(endpoint.title, fontWeight = FontWeight.Black)
                Text(endpoint.path, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Text(if (endpoint.secure) "JWT" else "Public", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
    }
}
