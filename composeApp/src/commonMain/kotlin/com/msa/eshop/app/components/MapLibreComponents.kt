package com.msa.eshop.app.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.msa.eshop.core.GeoPoint
import com.msa.eshop.core.LocationUtils
import com.msa.eshop.core.MapDefaults
import com.msa.eshop.core.isMapLibreRenderingSupported

@Composable
fun DeliveryMapPickerCard(
    title: String,
    address: String,
    selectedPoint: GeoPoint?,
    modifier: Modifier = Modifier,
    loadingLocation: Boolean = false,
    locationError: String? = null,
    styleUri: String = MapDefaults.OpenFreeMapLibertyStyle,
    onPointChanged: (GeoPoint) -> Unit,
    onUseCurrentLocation: () -> Unit
) {
    val uriHandler = LocalUriHandler.current
    val initialPoint = selectedPoint?.takeIf { it.isValid } ?: MapDefaults.Tehran

    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionTitle(
                title = title,
                subtitle = "نقشه MapLibre برای انتخاب دقیق محل تحویل"
            )

            if (!isMapLibreRenderingSupported()) {
                MapUnsupportedFallback(
                    address = address,
                    selectedPoint = selectedPoint,
                    onOpenExternalMap = {
                        uriHandler.openUri(
                            LocationUtils.buildMapUrl(address, selectedPoint, title)
                        )
                    }
                )
            } else {
                MapLibrePickerContent(
                    initialPoint = initialPoint,
                    selectedPoint = selectedPoint,
                    loadingLocation = loadingLocation,
                    initialStyleUri = styleUri,
                    onPointChanged = onPointChanged,
                    onUseCurrentLocation = onUseCurrentLocation
                )
            }

            if (loadingLocation) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (locationError != null) {
                Text(
                    text = locationError,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            SelectedPointSummary(
                address = address,
                point = selectedPoint,
                onOpenExternalMap = {
                    uriHandler.openUri(
                        LocationUtils.buildMapUrl(address, selectedPoint, title)
                    )
                }
            )
        }
    }
}

@Composable
private fun MapUnsupportedFallback(
    address: String,
    selectedPoint: GeoPoint?,
    onOpenExternalMap: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        MapPreviewCard(
            title = "پیش‌نمایش نقشه",
            address = address,
            geoPoint = selectedPoint,
            compact = false
        )

        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            shape = RoundedCornerShape(20.dp)
        ) {
            Text(
                text = "رندر MapLibre روی این target فعال نیست. برای Web/Wasm از fallback امن استفاده شده؛ برای نقشه واقعی وب، target JS پیشنهاد می‌شود.",
                modifier = Modifier.padding(14.dp),
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Button(
            onClick = onOpenExternalMap,
            shape = RoundedCornerShape(18.dp)
        ) {
            Text("باز کردن در نقشه خارجی")
        }
    }
}

@Composable
internal fun FilterChipLike(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    if (selected) {
        Button(
            onClick = onClick,
            shape = RoundedCornerShape(18.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Text(text)
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            shape = RoundedCornerShape(18.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Text(text)
        }
    }
}

@Composable
internal fun CenterPin(
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val onPrimary = MaterialTheme.colorScheme.onPrimary

    Box(
        modifier = modifier.size(54.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier.size(54.dp)
        ) {
            val w = size.width
            val h = size.height

            val path = Path().apply {
                moveTo(w / 2f, h)
                cubicTo(
                    w * 0.9f,
                    h * 0.55f,
                    w * 0.82f,
                    h * 0.08f,
                    w / 2f,
                    h * 0.08f
                )
                cubicTo(
                    w * 0.18f,
                    h * 0.08f,
                    w * 0.1f,
                    h * 0.55f,
                    w / 2f,
                    h
                )
                close()
            }

            drawPath(path, primary)

            drawCircle(
                color = onPrimary,
                radius = w * 0.14f,
                center = Offset(w / 2f, h * 0.36f)
            )

            drawCircle(
                color = primary,
                radius = w * 0.14f,
                center = Offset(w / 2f, h * 0.36f),
                style = Stroke(width = 2.dp.toPx())
            )
        }
    }
}

@Composable
private fun SelectedPointSummary(
    address: String,
    point: GeoPoint?,
    onOpenExternalMap: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "⌖",
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Black
                )
            }

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = if (point?.isValid == true) {
                        "موقعیت دقیق ثبت شده"
                    } else {
                        "موقعیت دقیق ثبت نشده"
                    },
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = point?.label ?: LocationUtils.normalizeAddress(address),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            OutlinedButton(
                onClick = onOpenExternalMap,
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text("نقشه")
            }
        }
    }
}

@Composable
internal expect fun MapLibrePickerContent(
    initialPoint: GeoPoint,
    selectedPoint: GeoPoint?,
    loadingLocation: Boolean,
    initialStyleUri: String,
    onPointChanged: (GeoPoint) -> Unit,
    onUseCurrentLocation: () -> Unit
)