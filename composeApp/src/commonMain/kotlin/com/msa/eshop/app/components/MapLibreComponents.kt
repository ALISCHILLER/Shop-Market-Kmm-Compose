package com.msa.eshop.app.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.msa.eshop.core.GeoPoint
import com.msa.eshop.core.LocationUtils
import com.msa.eshop.core.MapDefaults
import com.msa.eshop.core.isMapLibreRenderingSupported
import io.github.dellisd.spatialk.geojson.Position
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.rememberCameraState
import org.maplibre.compose.map.GestureOptions
import org.maplibre.compose.map.MapOptions
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.OrnamentOptions
import org.maplibre.compose.style.BaseStyle
import org.maplibre.compose.util.ClickResult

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
    var selectedStyle by remember { mutableStateOf(styleUri) }

    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionTitle(
                title = title,
                subtitle = "نقشه MapLibre برای انتخاب دقیق محل تحویل"
            )

            if (!isMapLibreRenderingSupported()) {
                MapUnsupportedFallback(
                    address = address,
                    selectedPoint = selectedPoint,
                    onOpenExternalMap = {
                        uriHandler.openUri(LocationUtils.buildMapUrl(address, selectedPoint, title))
                    }
                )
            } else {
                val cameraState = rememberCameraState(
                    firstPosition = CameraPosition(
                        target = initialPoint.toPosition(),
                        zoom = MapDefaults.PickerZoom
                    )
                )

                LaunchedEffect(selectedPoint?.latitude, selectedPoint?.longitude) {
                    val point = selectedPoint?.takeIf { it.isValid } ?: return@LaunchedEffect
                    cameraState.position = cameraState.position.copy(target = point.toPosition(), zoom = MapDefaults.PickerZoom)
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(360.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    MaplibreMap(
                        modifier = Modifier.fillMaxSize(),
                        baseStyle = BaseStyle.Uri(selectedStyle),
                        cameraState = cameraState,
                        zoomRange = MapDefaults.MinZoom..MapDefaults.MaxZoom,
                        onMapClick = { position, _ ->
                            val point = position.toGeoPoint()
                            onPointChanged(point)
                            cameraState.position = cameraState.position.copy(target = position, zoom = cameraState.position.zoom)
                            ClickResult.Consume
                        },
                        onMapLoadFailed = { reason ->
                            // Rendering errors are intentionally surfaced in the visible fallback card below.
                        },
                        options = MapOptions(
                            gestureOptions = GestureOptions.Standard,
                            ornamentOptions = OrnamentOptions.OnlyLogo
                        )
                    )

                    CenterPin(
                        modifier = Modifier.align(Alignment.Center)
                    )

                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(18.dp),
                        tonalElevation = 4.dp
                    ) {
                        Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                            Text("برای انتخاب، روی نقشه بزن یا نقشه را جابه‌جا کن", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            Text("مختصات فعلی مرکز: ${cameraState.position.target.toGeoPoint().label}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    FilterChipLike("Liberty", selectedStyle == MapDefaults.OpenFreeMapLibertyStyle) { selectedStyle = MapDefaults.OpenFreeMapLibertyStyle }
                    FilterChipLike("Bright", selectedStyle == MapDefaults.OpenFreeMapBrightStyle) { selectedStyle = MapDefaults.OpenFreeMapBrightStyle }
                    Spacer(Modifier.weight(1f))
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { onPointChanged(cameraState.position.target.toGeoPoint()) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(18.dp)
                    ) { Text("ثبت مرکز نقشه") }

                    FilledTonalButton(
                        onClick = onUseCurrentLocation,
                        modifier = Modifier.weight(1f),
                        enabled = !loadingLocation,
                        shape = RoundedCornerShape(18.dp)
                    ) { Text(if (loadingLocation) "در حال مکان‌یابی" else "موقعیت فعلی") }
                }
            }

            if (loadingLocation) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (locationError != null) {
                Text(locationError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            SelectedPointSummary(
                address = address,
                point = selectedPoint,
                onOpenExternalMap = {
                    uriHandler.openUri(LocationUtils.buildMapUrl(address, selectedPoint, title))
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
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
        Button(onClick = onOpenExternalMap, shape = RoundedCornerShape(18.dp)) { Text("باز کردن در نقشه خارجی") }
    }
}

@Composable
private fun FilterChipLike(text: String, selected: Boolean, onClick: () -> Unit) {
    if (selected) {
        Button(onClick = onClick, shape = RoundedCornerShape(18.dp), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)) { Text(text) }
    } else {
        OutlinedButton(onClick = onClick, shape = RoundedCornerShape(18.dp), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)) { Text(text) }
    }
}

@Composable
private fun CenterPin(modifier: Modifier = Modifier) {
    val primary = MaterialTheme.colorScheme.primary
    val onPrimary = MaterialTheme.colorScheme.onPrimary
    Box(modifier.size(54.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val path = Path().apply {
                moveTo(w / 2f, h)
                cubicTo(w * 0.9f, h * 0.55f, w * 0.82f, h * 0.08f, w / 2f, h * 0.08f)
                cubicTo(w * 0.18f, h * 0.08f, w * 0.1f, h * 0.55f, w / 2f, h)
                close()
            }
            drawPath(path, primary)
            drawCircle(onPrimary, radius = w * 0.14f, center = Offset(w / 2f, h * 0.36f))
            drawCircle(primary, radius = w * 0.14f, center = Offset(w / 2f, h * 0.36f), style = Stroke(width = 2.dp.toPx()))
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
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.size(42.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                Text("⌖", color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.Black)
            }
            Column(Modifier.weight(1f)) {
                Text(if (point?.isValid == true) "موقعیت دقیق ثبت شده" else "موقعیت دقیق ثبت نشده", fontWeight = FontWeight.Bold)
                Text(point?.label ?: LocationUtils.normalizeAddress(address), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            }
            OutlinedButton(onClick = onOpenExternalMap, shape = RoundedCornerShape(16.dp), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)) { Text("نقشه") }
        }
    }
}

private fun GeoPoint.toPosition(): Position = Position(latitude = latitude, longitude = longitude)
private fun Position.toGeoPoint(): GeoPoint = GeoPoint(latitude = latitude, longitude = longitude)
