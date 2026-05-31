package com.msa.eshop.app.components

import androidx.compose.runtime.Composable
import com.msa.eshop.core.GeoPoint

@Composable
internal actual fun MapLibrePickerContent(
    initialPoint: GeoPoint,
    selectedPoint: GeoPoint?,
    loadingLocation: Boolean,
    initialStyleUri: String,
    onPointChanged: (GeoPoint) -> Unit,
    onUseCurrentLocation: () -> Unit
) {
    // The common caller renders MapUnsupportedFallback for Wasm because
    // isMapLibreRenderingSupported() is false on this target. This actual exists
    // only to complete the expect/actual set without linking MapLibre into Wasm.
}
