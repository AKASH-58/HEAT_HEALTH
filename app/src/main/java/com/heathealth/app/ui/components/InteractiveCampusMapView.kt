package com.heathealth.app.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloseFullscreen
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.heathealth.app.data.model.CampusFacility
import com.heathealth.app.data.model.College
import com.heathealth.app.data.model.MapType
import com.heathealth.app.ui.theme.HeatHealthTheme
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

// Custom Esri Tile Sources for Satellite & Terrain Views
val EsriWorldImageryTileSource = object : OnlineTileSourceBase(
    "EsriWorldImagery",
    0, 19, 256, ".jpg",
    arrayOf("https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/")
) {
    override fun getTileURLString(pMapTileIndex: Long): String {
        val zoom = org.osmdroid.util.MapTileIndex.getZoom(pMapTileIndex)
        val x = org.osmdroid.util.MapTileIndex.getX(pMapTileIndex)
        val y = org.osmdroid.util.MapTileIndex.getY(pMapTileIndex)
        return "https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/$zoom/$y/$x"
    }
}

val EsriWorldPhysicalTileSource = object : OnlineTileSourceBase(
    "EsriWorldPhysical",
    0, 18, 256, ".jpg",
    arrayOf("https://server.arcgisonline.com/ArcGIS/rest/services/World_Physical_Map/MapServer/tile/")
) {
    override fun getTileURLString(pMapTileIndex: Long): String {
        val zoom = org.osmdroid.util.MapTileIndex.getZoom(pMapTileIndex)
        val x = org.osmdroid.util.MapTileIndex.getX(pMapTileIndex)
        val y = org.osmdroid.util.MapTileIndex.getY(pMapTileIndex)
        return "https://server.arcgisonline.com/ArcGIS/rest/services/World_Physical_Map/MapServer/tile/$zoom/$y/$x"
    }
}

@Composable
fun InteractiveCampusMapView(
    facilities: List<CampusFacility>,
    selectedFacility: CampusFacility?,
    onFacilitySelected: (CampusFacility) -> Unit,
    modifier: Modifier = Modifier,
    selectedCollege: College? = null,
    selectedMapType: MapType = MapType.DEFAULT,
    isFullscreen: Boolean = false,
    onToggleFullscreen: () -> Unit = {},
    onMapLayersClicked: () -> Unit = {},
    onMyLocationClicked: () -> Unit = {},
    centerLatOverride: Double? = null,
    centerLngOverride: Double? = null,
    showBuiltInControls: Boolean = true,
    recenterSignal: Int = 0,
    onZoomInRegister: ((() -> Unit) -> Unit)? = null,
    onZoomOutRegister: ((() -> Unit) -> Unit)? = null
) {
    val context = LocalContext.current
    val colors = HeatHealthTheme.colors

    val validFacilities = facilities.filter { it.latitude != null && it.longitude != null }
    val invalidCount = facilities.size - validFacilities.size

    val defaultLat = selectedCollege?.latitude ?: 12.9716
    val defaultLng = selectedCollege?.longitude ?: 77.5946

    val centerLat = centerLatOverride ?: defaultLat
    val centerLng = centerLngOverride ?: defaultLng

    var mapViewRef by remember { mutableStateOf<MapView?>(null) }
    var lastCenterKey by remember { mutableStateOf<String?>(null) }
    var lastSelectedFacId by remember { mutableStateOf<String?>(null) }
    var lastAppliedMapType by remember { mutableStateOf<MapType?>(null) }

    val contentBox: @Composable () -> Unit = {
        Box(modifier = Modifier.fillMaxSize()) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    val prefs = ctx.getSharedPreferences("osmdroid_prefs", Context.MODE_PRIVATE)
                    Configuration.getInstance().load(ctx, prefs)
                    Configuration.getInstance().userAgentValue = ctx.packageName

                    MapView(ctx).apply {
                        setMultiTouchControls(true)
                        setBuiltInZoomControls(false)
                        controller.setZoom(16.5)
                        controller.setCenter(GeoPoint(centerLat, centerLng))
                        mapViewRef = this
                        onZoomInRegister?.invoke { this.controller.zoomIn() }
                        onZoomOutRegister?.invoke { this.controller.zoomOut() }
                    }
                },
                update = { mapView ->
                    mapViewRef = mapView
                    onZoomInRegister?.invoke { mapView.controller.zoomIn() }
                    onZoomOutRegister?.invoke { mapView.controller.zoomOut() }

                    if (lastAppliedMapType != selectedMapType) {
                        when (selectedMapType) {
                            MapType.DEFAULT -> mapView.setTileSource(TileSourceFactory.MAPNIK)
                            MapType.SATELLITE -> mapView.setTileSource(EsriWorldImageryTileSource)
                            MapType.TERRAIN -> mapView.setTileSource(EsriWorldPhysicalTileSource)
                            MapType.HYBRID -> mapView.setTileSource(EsriWorldImageryTileSource)
                        }
                        lastAppliedMapType = selectedMapType
                    }

                    val targetCenterKey = "${selectedCollege?.id}_${centerLat}_${centerLng}_$recenterSignal"
                    if (lastCenterKey != targetCenterKey) {
                        mapView.controller.animateTo(GeoPoint(centerLat, centerLng))
                        if (recenterSignal > 0) {
                            mapView.controller.setZoom(16.8)
                        }
                        lastCenterKey = targetCenterKey
                    }

                    mapView.overlays.clear()

                    // 1. College Main Campus Pin
                    selectedCollege?.let { college ->
                        val collegeMarker = Marker(mapView).apply {
                            position = GeoPoint(college.latitude, college.longitude)
                            title = college.name
                            snippet = "Campus Center • ${college.address}"
                            icon = createCollegeMarkerDrawable(context, colors.brandPrimary.toArgb())
                        }
                        mapView.overlays.add(collegeMarker)
                    }

                    // 2. Campus Facility Pins
                    validFacilities.forEach { facility ->
                        val lat = facility.latitude ?: return@forEach
                        val lng = facility.longitude ?: return@forEach

                        val isSelected = facility.id == selectedFacility?.id
                        val categoryColor = colors.facilityCategoryColor(facility.category)

                        val marker = Marker(mapView).apply {
                            position = GeoPoint(lat, lng)
                            title = facility.name
                            snippet = "${facility.category.displayName} • ${facility.buildingLocation}"
                            icon = createCategoryMarkerDrawable(context, categoryColor.toArgb(), isSelected)
                            setOnMarkerClickListener { _, _ ->
                                onFacilitySelected(facility)
                                true
                            }
                        }

                        mapView.overlays.add(marker)
                    }

                    val currentSelId = selectedFacility?.id
                    if (currentSelId != null && currentSelId != lastSelectedFacId) {
                        val selLat = selectedFacility.latitude
                        val selLng = selectedFacility.longitude
                        if (selLat != null && selLng != null) {
                            mapView.controller.animateTo(GeoPoint(selLat, selLng))
                        }
                    }
                    lastSelectedFacId = currentSelId

                    mapView.invalidate()
                }
            )

            if (showBuiltInControls) {
                Column(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.surface.copy(alpha = 0.92f))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "${selectedMapType.displayName} Campus View",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Text(
                        text = selectedCollege?.name ?: "Campus Location",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.brandPrimary
                    )
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MapControlCircleButton(Icons.Default.Layers, "Map Layers", onMapLayersClicked)
                    MapControlCircleButton(
                        if (isFullscreen) Icons.Default.CloseFullscreen else Icons.Default.Fullscreen,
                        if (isFullscreen) "Exit Fullscreen" else "Expand Fullscreen Map",
                        onToggleFullscreen
                    )
                    MapControlCircleButton(Icons.Default.Add, "Zoom In") { mapViewRef?.controller?.zoomIn() }
                    MapControlCircleButton(Icons.Default.Remove, "Zoom Out") { mapViewRef?.controller?.zoomOut() }
                    MapControlCircleButton(Icons.Default.MyLocation, "My Location", onMyLocationClicked)
                }

                if (invalidCount > 0 && !isFullscreen) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp)
                            .clip(CircleShape)
                            .background(colors.surface.copy(alpha = 0.92f))
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = null,
                            tint = colors.textSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            "$invalidCount building-only facility in Directory List",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary
                        )
                    }
                }
            }
        }
    }

    if (isFullscreen || !showBuiltInControls) {
        Box(modifier = modifier.fillMaxSize()) {
            contentBox()
        }
    } else {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .height(380.dp),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, colors.border),
            colors = CardDefaults.cardColors(containerColor = colors.surfaceAccent.copy(alpha = 0.3f))
        ) {
            contentBox()
        }
    }
}

@Composable
private fun MapControlCircleButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    val colors = HeatHealthTheme.colors
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(colors.surface.copy(alpha = 0.94f))
            .border(1.dp, colors.border, CircleShape)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = colors.brandPrimary
        )
    }
}

private fun createCategoryMarkerDrawable(context: Context, colorArgb: Int, isSelected: Boolean): Drawable {
    val size = if (isSelected) 64 else 48
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val paint = Paint().apply {
        isAntiAlias = true
        color = colorArgb
        style = Paint.Style.FILL
    }

    val strokePaint = Paint().apply {
        isAntiAlias = true
        color = android.graphics.Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = if (isSelected) 8f else 6f
    }

    val rect = RectF(6f, 6f, (size - 6).toFloat(), (size - 6).toFloat())
    canvas.drawOval(rect, paint)
    canvas.drawOval(rect, strokePaint)

    return BitmapDrawable(context.resources, bitmap)
}

private fun createCollegeMarkerDrawable(context: Context, colorArgb: Int): Drawable {
    val size = 64
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val paint = Paint().apply {
        isAntiAlias = true
        color = colorArgb
        style = Paint.Style.FILL
    }

    val strokePaint = Paint().apply {
        isAntiAlias = true
        color = android.graphics.Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 8f
    }

    val rect = RectF(8f, 8f, (size - 8).toFloat(), (size - 8).toFloat())
    canvas.drawRoundRect(rect, 16f, 16f, paint)
    canvas.drawRoundRect(rect, 16f, 16f, strokePaint)

    return BitmapDrawable(context.resources, bitmap)
}
