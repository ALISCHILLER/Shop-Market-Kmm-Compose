package com.msa.eshop.app.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.msa.eshop.core.GeoPoint
import com.msa.eshop.core.MapDefaults
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.rememberCameraState
import org.maplibre.compose.map.GestureOptions
import org.maplibre.compose.map.MapOptions
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.OrnamentOptions
import org.maplibre.compose.style.BaseStyle
import org.maplibre.compose.util.ClickResult
import org.maplibre.spatialk.geojson.Position

@Composable
internal actual fun MapLibrePickerContent(
    initialPoint: GeoPoint,
    selectedPoint: GeoPoint?,
    loadingLocation: Boolean,
    initialStyleUri: String,
    onPointChanged: (GeoPoint) -> Unit,
    onUseCurrentLocation: () -> Unit
) {
    var selectedStyle by remember(initialStyleUri) { mutableStateOf(initialStyleUri) }
    val cameraState = rememberCameraState(
        firstPosition = CameraPosition(
            target = initialPoint.toPosition(),
            zoom = MapDefaults.PickerZoom
        )
    )

    LaunchedEffect(selectedPoint?.latitude, selectedPoint?.longitude) {
        val point = selectedPoint?.takeIf { it.isValid } ?: return@LaunchedEffect
        cameraState.position = cameraState.position.copy(
            target = point.toPosition(),
            zoom = MapDefaults.PickerZoom
        )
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
                cameraState.position = cameraState.position.copy(
                    target = position,
                    zoom = cameraState.position.zoom
                )
                ClickResult.Consume
            },
            onMapLoadFailed = {
                // Keep the shell stable; users still have the external-map fallback in the summary row.
            },
            options = MapOptions(
                gestureOptions = GestureOptions.Standard,
                ornamentOptions = OrnamentOptions.OnlyLogo
            )
        )

        CenterPin(modifier = Modifier.align(Alignment.Center))

        Surface(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
            shape = RoundedCornerShape(18.dp),
            tonalElevation = 4.dp
        ) {
            Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                Text(
                    "برای انتخاب، روی نقشه بزن یا نقشه را جابه‌جا کن",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "مختصات فعلی مرکز: ${cameraState.position.target.toGeoPoint().label}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        FilterChipLike("Liberty", selectedStyle == MapDefaults.OpenFreeMapLibertyStyle) {
            selectedStyle = MapDefaults.OpenFreeMapLibertyStyle
        }
        FilterChipLike("Bright", selectedStyle == MapDefaults.OpenFreeMapBrightStyle) {
            selectedStyle = MapDefaults.OpenFreeMapBrightStyle
        }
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

private fun GeoPoint.toPosition(): Position = Position(latitude = latitude, longitude = longitude)
private fun Position.toGeoPoint(): GeoPoint = GeoPoint(latitude = latitude, longitude = longitude)
