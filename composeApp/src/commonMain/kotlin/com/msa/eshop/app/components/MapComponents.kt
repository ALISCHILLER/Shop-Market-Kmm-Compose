package com.msa.eshop.app.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.msa.eshop.core.GeoPoint
import com.msa.eshop.core.LocationPresentation
import com.msa.eshop.core.LocationUtils
import com.msa.eshop.domain.model.OrderAddress

@Composable
fun MapPreviewCard(
    title: String,
    address: String,
    modifier: Modifier = Modifier,
    geoPoint: GeoPoint? = null,
    compact: Boolean = false
) {
    val uriHandler = LocalUriHandler.current
    val mapUrl = LocationUtils.buildMapUrl(address, geoPoint)
    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (compact) 112.dp else 150.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.primaryContainer,
                                MaterialTheme.colorScheme.tertiaryContainer,
                                MaterialTheme.colorScheme.surfaceVariant
                            )
                        )
                    )
            ) {
                DecorativeMapLines()
                Box(
                    Modifier
                        .align(Alignment.Center)
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Text("⌖", color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                }
                Text(
                    if (geoPoint?.isValid == true) geoPoint.label else "موقعیت تقریبی بر اساس آدرس",
                    modifier = Modifier.align(Alignment.BottomStart).padding(12.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(title, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(address, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                FilledTonalButton(
                    onClick = { uriHandler.openUri(mapUrl) },
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = ButtonDefaults.ContentPadding
                ) { Text("نقشه") }
            }
        }
    }
}

@Composable
fun LocationCard(
    location: LocationPresentation,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showMap: Boolean = true
) {
    ElevatedCard(
        modifier = modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
        )
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    Modifier.size(42.dp).clip(CircleShape).background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) { Text("⌖", color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Black) }
                Column(Modifier.weight(1f)) {
                    Text(location.title, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(location.address, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                if (selected) StatusPill("انتخاب شده", selected = true)
            }
            if (location.contactLine.isNotBlank()) {
                Text(location.contactLine, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
            }
            if (showMap) {
                MapPreviewCard(
                    title = location.title,
                    address = location.address,
                    geoPoint = location.geoPoint,
                    compact = true
                )
            }
        }
    }
}

@Composable
fun AddressLocationCard(
    address: OrderAddress,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showMap: Boolean = true
) {
    LocationCard(
        location = LocationPresentation(
            title = address.centerName ?: "آدرس تحویل",
            address = LocationUtils.normalizeAddress(address.customerAddress),
            phone = address.customerPhone,
            mobile = address.customerMobile,
            geoPoint = address.geoPoint
        ),
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        showMap = showMap
    )
}

@Composable
private fun DecorativeMapLines() {
    val primary = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.22f)
    val secondary = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
    Canvas(Modifier.fillMaxWidth().height(150.dp)) {
        val stroke = 4.dp.toPx()
        drawLine(primary, Offset(0f, size.height * 0.25f), Offset(size.width, size.height * 0.08f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(primary, Offset(0f, size.height * 0.72f), Offset(size.width, size.height * 0.56f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(secondary, Offset(size.width * 0.15f, 0f), Offset(size.width * 0.72f, size.height), strokeWidth = stroke, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f)))
        drawLine(secondary, Offset(size.width * 0.82f, 0f), Offset(size.width * 0.30f, size.height), strokeWidth = stroke, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)))
    }
}
