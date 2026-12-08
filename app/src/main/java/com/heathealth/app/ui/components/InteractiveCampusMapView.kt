package com.heathealth.app.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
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
import com.heathealth.app.data.model.FacilityCategory
import com.heathealth.app.data.model.MapType
import com.heathealth.app.ui.theme.BorderLight
import com.heathealth.app.ui.theme.DarkTeal
import com.heathealth.app.ui.theme.HeatGreen
import com.heathealth.app.ui.theme.HeatRed
import com.heathealth.app.ui.theme.PaleAqua
import com.heathealth.app.ui.theme.SurfaceWhite
import com.heathealth.app.ui.theme.TextPrimary
import com.heathealth.app.ui.theme.TextSecondary
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

// Custom Esri Tile Sources for Satellite & Hybrid Views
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
    centerLngOverride: Double? = null
) {
    val context = LocalContext.current

    val validFacilities = facilities.filter { it.latitude != null && it.longitude != null }
    val invalidCount = facilities.size - validFacilities.size

    val defaultLat = selectedCollege?.latitude ?: 12.9716
    val defaultLng = selectedCollege?.longitude ?: 77.5946

    val centerLat = centerLatOverride ?: defaultLat
    val centerLng = centerLngOverride ?: defaultLng

    var mapViewRef: MapView? = null

    Card(
        modifier = if (isFullscreen) {
            modifier.fillMaxSize()
        } else {
            modifier
                .fillMaxWidth()
                .height(380.dp)
                .border(1.dp, BorderLight, RoundedCornerShape(24.dp))
        },
        shape = if (isFullscreen) RoundedCornerShape(0.dp) else RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = PaleAqua.copy(alpha = 0.3f))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    val prefs = ctx.getSharedPreferences("osmdroid_prefs", Context.MODE_PRIVATE)
                    Configuration.getInstance().load(ctx, prefs)
                    Configuration.getInstance().userAgentValue = ctx.packageName

                    MapView(ctx).apply {
                        setMultiTouchControls(true)
                        controller.setZoom(16.5)
                        controller.setCenter(GeoPoint(centerLat, centerLng))
                        mapViewRef = this
                    }
                },
                update = { mapView ->
                    mapViewRef = mapView
                    mapView.overlays.clear()

                    // Configure Tile Source based on selected MapType
                    when (selectedMapType) {
                        MapType.DEFAULT -> mapView.setTileSource(TileSourceFactory.MAPNIK)
                        MapType.SATELLITE -> mapView.setTileSource(EsriWorldImageryTileSource)
                        MapType.TERRAIN -> mapView.setTileSource(EsriWorldPhysicalTileSource)
                        MapType.HYBRID -> mapView.setTileSource(EsriWorldImageryTileSource)
                    }

                    if (centerLatOverride != null && centerLngOverride != null) {
                        mapView.controller.animateTo(GeoPoint(centerLatOverride, centerLngOverride))
                    } else if (selectedCollege != null) {
                        mapView.controller.animateTo(GeoPoint(selectedCollege.latitude, selectedCollege.longitude))
                    }

                    // 1. College Main Campus Pin
                    selectedCollege?.let { college ->
                        val collegeMarker = Marker(mapView).apply {
                            position = GeoPoint(college.latitude, college.longitude)
                            title = college.name
                            snippet = "Campus Center • ${college.address}"
                            icon = createCollegeMarkerDrawable(context, DarkTeal.toArgb())
                        }
                        mapView.overlays.add(collegeMarker)
                    }

                    // 2. Campus Facility Pins
                    validFacilities.forEach { facility ->
                        val lat = facility.latitude ?: return@forEach
                        val lng = facility.longitude ?: return@forEach

                        val isSelected = facility.id == selectedFacility?.id
                        val categoryColor = when (facility.category) {
                            FacilityCategory.DRINKING_WATER -> DarkTeal
                            FacilityCategory.SHADED_AREA -> HeatGreen
                            FacilityCategory.COOL_INDOOR_SPACE -> Color(0xFF0288D1)
                            FacilityCategory.FIRST_AID, FacilityCategory.MEDICAL_FACILITY -> HeatRed
                            FacilityCategory.WASHROOM -> Color(0xFFE7A84A)
                            FacilityCategory.STUDY_LOUNGE -> Color(0xFF7B1FA2)
                        }

                        val marker = Marker(mapView).apply {
                            position = GeoPoint(lat, lng)
                            title = facility.name
                            snippet = "${facility.category.displayName} • ${facility.buildingLocation}"
                            icon = createCategoryMarkerDrawable(context, categoryColor.toArgb(), isSelected)
                            setOnMarkerClickListener { m, _ ->
                                onFacilitySelected(facility)
                                m.showInfoWindow()
                                true
                            }
                        }

                        mapView.overlays.add(marker)

                        if (isSelected) {
                            marker.showInfoWindow()
                            mapView.controller.animateTo(GeoPoint(lat, lng))
                        }
                    }

                    mapView.invalidate()
                }
            )

            // Attribution & Map Type Overlay Banner
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(14.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(SurfaceWhite.copy(alpha = 0.92f))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "${selectedMapType.displayName} Campus View",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = selectedCollege?.name ?: "Campus Location",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = DarkTeal
                )
            }

            // Google Maps Style Controls Stack (Top Right)
            Column(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Map Layers Selector Button
                IconButton(
                    onClick = onMapLayersClicked,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(SurfaceWhite.copy(alpha = 0.95f))
                        .border(1.dp, BorderLight, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Layers,
                        contentDescription = "Map Layers",
                        tint = DarkTeal
                    )
                }

                // Fullscreen Expand / Exit Toggle Button
                IconButton(
                    onClick = onToggleFullscreen,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(SurfaceWhite.copy(alpha = 0.95f))
                        .border(1.dp, BorderLight, CircleShape)
                ) {
                    Icon(
                        imageVector = if (isFullscreen) Icons.Default.CloseFullscreen else Icons.Default.Fullscreen,
                        contentDescription = if (isFullscreen) "Exit Fullscreen" else "Expand Fullscreen Map",
                        tint = DarkTeal
                    )
                }

                // Zoom In Button
                IconButton(
                    onClick = { mapViewRef?.controller?.zoomIn() },
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(SurfaceWhite.copy(alpha = 0.95f))
                        .border(1.dp, BorderLight, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Zoom In",
                        tint = DarkTeal
                    )
                }

                // Zoom Out Button
                IconButton(
                    onClick = { mapViewRef?.controller?.zoomOut() },
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(SurfaceWhite.copy(alpha = 0.95f))
                        .border(1.dp, BorderLight, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = "Zoom Out",
                        tint = DarkTeal
                    )
                }

                // Current Location Button
                IconButton(
                    onClick = onMyLocationClicked,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(SurfaceWhite.copy(alpha = 0.95f))
                        .border(1.dp, BorderLight, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.MyLocation,
                        contentDescription = "My Location",
                        tint = DarkTeal
                    )
                }
            }

            if (invalidCount > 0 && !isFullscreen) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                        .clip(CircleShape)
                        .background(SurfaceWhite.copy(alpha = 0.92f))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(14.dp))
                    Text("$invalidCount building-only facility in Directory List", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
            }
        }
    }
}

private fun createCategoryMarkerDrawable(context: Context, colorArgb: Int, isSelected: Boolean): Drawable {
    val size = if (isSelected) 56 else 44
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
        strokeWidth = 6f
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
