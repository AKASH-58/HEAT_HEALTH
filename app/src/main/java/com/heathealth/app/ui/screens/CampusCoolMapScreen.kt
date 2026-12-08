package com.heathealth.app.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WbShade
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import com.heathealth.app.R
import com.heathealth.app.data.model.CampusFacility
import com.heathealth.app.data.model.College
import com.heathealth.app.data.model.DataSource
import com.heathealth.app.data.model.FacilityCategory
import com.heathealth.app.data.model.FacilityEditLog
import com.heathealth.app.data.model.MapType
import com.heathealth.app.ui.components.CampusFacilityDetailsContent
import com.heathealth.app.ui.components.InteractiveCampusMapView
import com.heathealth.app.ui.theme.HeatHealthTheme
import com.heathealth.app.util.LocationHelper
import com.heathealth.app.viewmodel.CampusCoolMapViewModel

private enum class MapFilterChipOption(
    val label: String,
    val icon: ImageVector
) {
    ALL("All", Icons.Default.Map),
    AC_LOUNGES("AC Lounges", Icons.Default.AcUnit),
    WATER_REFILLS("Water Refills", Icons.Default.LocalDrink),
    SHADED_PATHS("Shaded Paths", Icons.Default.WbShade),
    GREEN_SPOTS("Green Spots", Icons.Default.Park),
    FIRST_AID("First Aid", Icons.Default.LocalHospital)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampusCoolMapScreen(
    viewModel: CampusCoolMapViewModel = viewModel(),
    onFullscreenStateChanged: (Boolean) -> Unit = {},
    onNavigateToAlerts: () -> Unit = {}
) {
    val context = LocalContext.current
    val colors = HeatHealthTheme.colors
    val uiState by viewModel.uiState.collectAsState()

    var activeChipFilter by remember { mutableStateOf(MapFilterChipOption.ALL) }
    var showSearchBar by remember { mutableStateOf(false) }
    var recenterSignal by remember { mutableIntStateOf(0) }
    var userLat by remember { mutableStateOf<Double?>(null) }
    var userLng by remember { mutableStateOf<Double?>(null) }
    var zoomInAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var zoomOutAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    LaunchedEffect(Unit) {
        onFullscreenStateChanged(false)
        if (LocationHelper.hasLocationPermission(context)) {
            LocationHelper.fetchDeviceLocation(
                context = context,
                onLocationRetrieved = { loc ->
                    userLat = loc.latitude
                    userLng = loc.longitude
                }
            )
        }
    }

    BackHandler(enabled = uiState.selectedFacility != null) {
        viewModel.selectFacility(null)
    }

    val filteredFacilities = remember(uiState.facilities, uiState.selectedCategory, uiState.searchQuery, activeChipFilter) {
        uiState.facilities.filter { fac ->
            val matchesVmCategory = uiState.selectedCategory == null || fac.category == uiState.selectedCategory
            val matchesChip = when (activeChipFilter) {
                MapFilterChipOption.ALL -> true
                MapFilterChipOption.AC_LOUNGES -> {
                    fac.category == FacilityCategory.COOL_INDOOR_SPACE ||
                        fac.category == FacilityCategory.STUDY_LOUNGE ||
                        fac.name.contains("AC", ignoreCase = true) ||
                        fac.description.contains("air-condition", ignoreCase = true)
                }
                MapFilterChipOption.WATER_REFILLS -> fac.category == FacilityCategory.DRINKING_WATER
                MapFilterChipOption.SHADED_PATHS -> fac.category == FacilityCategory.SHADED_AREA
                MapFilterChipOption.GREEN_SPOTS -> {
                    fac.category == FacilityCategory.SHADED_AREA ||
                        fac.name.contains("garden", ignoreCase = true) ||
                        fac.name.contains("park", ignoreCase = true) ||
                        fac.name.contains("tree", ignoreCase = true) ||
                        fac.name.contains("lawn", ignoreCase = true) ||
                        fac.description.contains("canopy", ignoreCase = true) ||
                        fac.description.contains("green", ignoreCase = true)
                }
                MapFilterChipOption.FIRST_AID -> {
                    fac.category == FacilityCategory.FIRST_AID ||
                        fac.category == FacilityCategory.MEDICAL_FACILITY
                }
            }
            val q = uiState.searchQuery.trim()
            val matchesQuery = q.isBlank() ||
                fac.name.contains(q, ignoreCase = true) ||
                fac.buildingName.contains(q, ignoreCase = true) ||
                fac.floorNumber.contains(q, ignoreCase = true) ||
                (fac.roomNumber?.contains(q, ignoreCase = true) == true) ||
                (fac.nearbyLandmark?.contains(q, ignoreCase = true) == true) ||
                fac.buildingLocation.contains(q, ignoreCase = true)

            matchesVmCategory && matchesChip && matchesQuery
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        AnimatedContent(
            targetState = uiState.isMapView,
            label = "coolMapModeTransition"
        ) { isMap ->
            if (isMap) {
                // Full-Bleed Map Layout
                Box(modifier = Modifier.fillMaxSize()) {
                    InteractiveCampusMapView(
                        facilities = filteredFacilities,
                        selectedFacility = uiState.selectedFacility,
                        onFacilitySelected = { facility -> viewModel.selectFacility(facility) },
                        selectedCollege = uiState.selectedCollege,
                        selectedMapType = uiState.selectedMapType,
                        isFullscreen = true,
                        centerLatOverride = uiState.selectedCollege.latitude,
                        centerLngOverride = uiState.selectedCollege.longitude,
                        showBuiltInControls = false,
                        recenterSignal = recenterSignal,
                        onZoomInRegister = { zoomInAction = it },
                        onZoomOutRegister = { zoomOutAction = it }
                    )

                    // Bottom-Right Floating Zoom Capsule + Recenter FAB
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 16.dp, bottom = 20.dp),
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = colors.surface.copy(alpha = 0.92f),
                            shadowElevation = 4.dp,
                            border = BorderStroke(1.dp, colors.border)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                IconButton(
                                    onClick = { zoomInAction?.invoke() },
                                    modifier = Modifier.size(42.dp)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Zoom In", tint = colors.brandPrimary)
                                }
                                Box(
                                    modifier = Modifier
                                        .width(26.dp)
                                        .height(1.dp)
                                        .background(colors.border)
                                )
                                IconButton(
                                    onClick = { zoomOutAction?.invoke() },
                                    modifier = Modifier.size(42.dp)
                                ) {
                                    Icon(Icons.Default.Remove, contentDescription = "Zoom Out", tint = colors.brandPrimary)
                                }
                            }
                        }

                        FloatingActionButton(
                            onClick = {
                                recenterSignal += 1
                                Toast.makeText(
                                    context,
                                    "Centered on ${uiState.selectedCollege.name}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            containerColor = colors.brandPrimary,
                            contentColor = colors.onBrandPrimary,
                            shape = CircleShape
                        ) {
                            Icon(
                                imageVector = Icons.Default.MyLocation,
                                contentDescription = "Recenter Map"
                            )
                        }
                    }

                    // Bottom-Left Status / Offline Pill
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(start = 16.dp, bottom = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (uiState.isLoading || uiState.isRefreshing) {
                            Surface(
                                shape = CircleShape,
                                color = colors.surface.copy(alpha = 0.94f),
                                shadowElevation = 4.dp,
                                border = BorderStroke(1.dp, colors.border)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        color = colors.brandPrimary,
                                        strokeWidth = 2.dp
                                    )
                                    Text(
                                        text = stringResource(R.string.fetching_verified_campus_facilities),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.textPrimary
                                    )
                                }
                            }
                        } else if (uiState.dataSource == DataSource.UNAVAILABLE && uiState.facilities.isEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = colors.surface.copy(alpha = 0.95f),
                                shadowElevation = 4.dp,
                                border = BorderStroke(1.dp, colors.border)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.campus_server_connection_issue),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textPrimary
                                    )
                                    TextButton(
                                        onClick = { viewModel.loadSampleFacilities() },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = stringResource(R.string.view_demo_directory),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.brandPrimary
                                        )
                                    }
                                }
                            }
                        } else {
                            Surface(
                                shape = CircleShape,
                                color = colors.surface.copy(alpha = 0.92f),
                                shadowElevation = 3.dp,
                                border = BorderStroke(1.dp, colors.border),
                                onClick = { viewModel.toggleViewMode() }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.FormatListBulleted,
                                        contentDescription = null,
                                        tint = colors.brandPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "${filteredFacilities.size} spots",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Directory List View Mode
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 128.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.campus_directory, filteredFacilities.size),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            TextButton(onClick = { viewModel.refreshFacilities() }) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Refresh")
                            }
                        }
                    }

                    if (filteredFacilities.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(22.dp),
                                border = BorderStroke(1.dp, colors.border),
                                colors = CardDefaults.cardColors(containerColor = colors.surface)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Search,
                                        contentDescription = null,
                                        tint = colors.textSecondary,
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.no_facilities_found, activeChipFilter.label),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = stringResource(R.string.be_first_student_to_contribute),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textSecondary
                                    )
                                }
                            }
                        }
                    } else {
                        items(filteredFacilities, key = { it.id }) { facility ->
                            CampusFacilityListItemCard(
                                facility = facility,
                                isSelected = facility.id == uiState.selectedFacility?.id,
                                onClick = { viewModel.selectFacility(facility) }
                            )
                        }
                    }
                }
            }
        }

        // Floating Translucent Top Overlay (Campus Bar + Filter Chips)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top Glassmorphic Control Bar
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                shape = RoundedCornerShape(24.dp),
                color = colors.surface.copy(alpha = 0.86f),
                shadowElevation = 6.dp,
                border = BorderStroke(1.dp, colors.borderStrong.copy(alpha = 0.7f))
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { viewModel.openCollegeSearchDialog() }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(colors.surfaceAccent),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.School,
                                    contentDescription = "Select College",
                                    tint = colors.brandPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = uiState.selectedCollege.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${uiState.selectedCollege.city} • Tap to switch",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { showSearchBar = !showSearchBar },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = if (showSearchBar) Icons.Default.Close else Icons.Default.Search,
                                    contentDescription = "Search Facilities",
                                    tint = colors.brandPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(
                                onClick = { viewModel.openMapLayersSheet() },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Layers,
                                    contentDescription = "Map Layers",
                                    tint = colors.brandPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(
                                onClick = { viewModel.toggleViewMode() },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = if (uiState.isMapView) Icons.Default.FormatListBulleted else Icons.Default.Map,
                                    contentDescription = "Toggle List or Map",
                                    tint = colors.brandPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(
                                onClick = { viewModel.openAddFacilityDialog() },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = stringResource(R.string.btn_add_facility),
                                    tint = colors.brandPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    AnimatedVisibility(visible = showSearchBar) {
                        OutlinedTextField(
                            value = uiState.searchQuery,
                            onValueChange = { viewModel.updateSearchQuery(it) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp, bottom = 4.dp),
                            placeholder = {
                                Text(
                                    stringResource(R.string.search_facility_placeholder),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = {
                                Icon(Icons.Default.Search, contentDescription = null, tint = colors.textSecondary)
                            },
                            trailingIcon = {
                                if (uiState.searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear", tint = colors.textSecondary)
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp)
                        )
                    }
                }
            }

            // Floating Translucent Filter Chips Row
            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(MapFilterChipOption.entries) { chip ->
                    val isSelected = activeChipFilter == chip
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            activeChipFilter = chip
                            if (uiState.selectedCategory != null) {
                                viewModel.selectCategory(null)
                            }
                        },
                        label = {
                            Text(
                                text = chip.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = chip.icon,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        shape = CircleShape,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.brandPrimary,
                            selectedLabelColor = colors.onBrandPrimary,
                            selectedLeadingIconColor = colors.onBrandPrimary,
                            containerColor = colors.surface.copy(alpha = 0.85f),
                            labelColor = colors.textPrimary,
                            iconColor = colors.brandPrimary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = colors.border,
                            selectedBorderColor = colors.brandPrimary
                        ),
                        elevation = FilterChipDefaults.filterChipElevation(elevation = 3.dp)
                    )
                }
            }
        }
    }

    // Facility Detail Sheet (Material 3 ModalBottomSheet triggered when tapping a map marker or list item)
    uiState.selectedFacility?.let { selectedFac ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { viewModel.selectFacility(null) },
            sheetState = sheetState,
            containerColor = colors.surface,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            CampusFacilityDetailsContent(
                facility = selectedFac,
                referenceLat = userLat ?: uiState.selectedCollege.latitude,
                referenceLng = userLng ?: uiState.selectedCollege.longitude,
                onDismiss = { viewModel.selectFacility(null) },
                onEditFacilityClicked = { viewModel.openEditFacilityDialog() },
                onReportProblemClicked = { viewModel.openReportStatusDialog() },
                onViewHistoryClicked = { viewModel.openEditHistoryDialog(selectedFac.id) },
                onDeleteFacilityClicked = { viewModel.deleteFacility(selectedFac.id) },
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
            )
        }
    }

    // Map Layers Bottom Sheet
    if (uiState.isMapLayersSheetOpen) {
        MapLayersBottomSheet(
            selectedMapType = uiState.selectedMapType,
            onMapTypeSelected = { viewModel.selectMapType(it) },
            onDismiss = { viewModel.closeMapLayersSheet() }
        )
    }

    // Report Status Dialog
    if (uiState.isReportStatusDialogOpen && uiState.selectedFacility != null) {
        val currentFac = uiState.selectedFacility!!
        ReportFacilityStatusDialog(
            facility = currentFac,
            onDismiss = { viewModel.closeReportStatusDialog() },
            onSubmit = { status, note ->
                viewModel.reportFacilityStatus(currentFac.id, status, note)
            }
        )
    }

    // Add Facility Structured Dialog
    if (uiState.isAddFacilityDialogOpen) {
        AddFacilityStructuredDialog(
            selectedCollege = uiState.selectedCollege,
            onDismiss = { viewModel.closeAddFacilityDialog() },
            onSubmit = { name, category, desc, bName, bWing, floor, room, landmark, directions, lat, lng, hours, contact ->
                viewModel.submitNewFacility(
                    name = name,
                    category = category,
                    description = desc,
                    buildingName = bName,
                    blockWing = bWing,
                    floorNumber = floor,
                    roomNumber = room,
                    nearbyLandmark = landmark,
                    detailedDirections = directions,
                    latitude = lat,
                    longitude = lng,
                    openingHours = hours,
                    contactInfo = contact
                )
            }
        )
    }

    // Edit Facility Prefilled Dialog
    if (uiState.isEditFacilityDialogOpen && uiState.selectedFacility != null) {
        val currentFacility = uiState.selectedFacility!!
        EditFacilityStructuredDialog(
            facility = currentFacility,
            selectedCollege = uiState.selectedCollege,
            onDismiss = { viewModel.closeEditFacilityDialog() },
            onSubmit = { name, category, desc, bName, bWing, floor, room, landmark, directions, lat, lng, status, hours, contact ->
                viewModel.submitFacilityEdit(
                    facilityId = currentFacility.id,
                    name = name,
                    category = category,
                    description = desc,
                    buildingName = bName,
                    blockWing = bWing,
                    floorNumber = floor,
                    roomNumber = room,
                    nearbyLandmark = landmark,
                    detailedDirections = directions,
                    latitude = lat,
                    longitude = lng,
                    status = status,
                    openingHours = hours,
                    contactInfo = contact,
                    editorName = "Campus Contributor"
                )
            }
        )
    }

    // View History Audit Log Dialog
    if (uiState.isEditHistoryDialogOpen && uiState.selectedFacility != null) {
        FacilityChangeHistoryDialog(
            facility = uiState.selectedFacility!!,
            logs = uiState.facilityEditLogs,
            onRestoreVersion = { log -> viewModel.restoreFacilityVersion(uiState.selectedFacility!!.id, log.id) },
            onDismiss = { viewModel.closeEditHistoryDialog() }
        )
    }

    // Switch College Dialog
    if (uiState.isCollegeSearchOpen) {
        SelectCollegeDialog(
            colleges = uiState.collegesList,
            searchQuery = uiState.collegeSearchQuery,
            onSearchQueryChange = { viewModel.searchColleges(it) },
            onCollegeSelected = { viewModel.selectCollege(it) },
            onDismiss = { viewModel.closeCollegeSearchDialog() }
        )
    }
}

@Composable
private fun ReportFacilityStatusDialog(
    facility: CampusFacility,
    onDismiss: () -> Unit,
    onSubmit: (status: String, note: String?) -> Unit
) {
    val colors = HeatHealthTheme.colors
    var selectedStatus by remember { mutableStateOf("Under Maintenance") }
    var note by remember { mutableStateOf("") }
    val statusOptions = listOf("Operational", "Under Maintenance", "Closed", "Low Water Pressure")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, colors.border),
            colors = CardDefaults.cardColors(containerColor = colors.surface)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.ReportProblem, contentDescription = null, tint = colors.brandPrimary)
                    Text(
                        text = stringResource(R.string.btn_report_issue),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                }

                Text(
                    text = "Update availability status for ${facility.name}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    statusOptions.forEach { opt ->
                        val isSel = opt == selectedStatus
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isSel) colors.surfaceAccent else colors.surfaceTonal)
                                .border(1.dp, if (isSel) colors.brandPrimary else colors.border, RoundedCornerShape(14.dp))
                                .clickable { selectedStatus = opt }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = opt,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSel) colors.brandPrimary else colors.textPrimary
                            )
                            if (isSel) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = colors.brandPrimary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Optional Note") },
                    placeholder = { Text("e.g. Dispenser filter being cleaned") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 46.dp),
                        shape = CircleShape
                    ) {
                        Text(stringResource(R.string.btn_cancel))
                    }
                    Button(
                        onClick = { onSubmit(selectedStatus, note.ifBlank { null }) },
                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 46.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.brandPrimary,
                            contentColor = colors.onBrandPrimary
                        ),
                        shape = CircleShape
                    ) {
                        Text(stringResource(R.string.btn_save), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MapLayersBottomSheet(
    selectedMapType: MapType,
    onMapTypeSelected: (MapType) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = HeatHealthTheme.colors
    val sheetState = rememberModalBottomSheetState()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.Layers, contentDescription = null, tint = colors.brandPrimary)
                    Text("Select Map Layer", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                }

                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Clear, contentDescription = "Close", tint = colors.textSecondary)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MapType.entries.forEach { type ->
                    val isSelected = type == selectedMapType
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onMapTypeSelected(type) },
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) colors.brandPrimary else colors.border),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) colors.surfaceAccent else colors.surfaceTonal
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) colors.brandPrimary else colors.surface),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Map,
                                    contentDescription = type.displayName,
                                    tint = if (isSelected) colors.onBrandPrimary else colors.brandPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Text(
                                text = type.displayName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) colors.brandPrimary else colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun CampusFacilityListItemCard(
    facility: CampusFacility,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val colors = HeatHealthTheme.colors
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) colors.brandPrimary else colors.border),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) colors.surfaceAccent.copy(alpha = 0.55f) else colors.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colors.surfaceAccent)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = facility.category.displayName,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.brandPrimary
                    )
                }

                if (facility.isVerified) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = colors.statusSuccess, modifier = Modifier.size(14.dp))
                        Text("VERIFIED", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = colors.statusSuccess)
                    }
                }
            }

            Text(
                text = facility.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )

            Text(
                text = "${facility.buildingName} • ${facility.floorNumber}${if (!facility.roomNumber.isNullOrBlank()) " (${facility.roomNumber})" else ""}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.brandPrimary
            )

            if (!facility.openingHours.isNullOrBlank()) {
                Text(
                    text = "Hours: ${facility.openingHours}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddFacilityStructuredDialog(
    selectedCollege: College,
    onDismiss: () -> Unit,
    onSubmit: (
        name: String, category: String, desc: String, bName: String, bWing: String?,
        floor: String, room: String?, landmark: String?, directions: String?,
        lat: Double?, lng: Double?, hours: String?, contact: String?
    ) -> Unit
) {
    val context = LocalContext.current
    val colors = HeatHealthTheme.colors

    var name by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(FacilityCategory.DRINKING_WATER) }
    var categoryDropdownExpanded by remember { mutableStateOf(false) }

    var description by remember { mutableStateOf("") }
    var buildingName by remember { mutableStateOf("") }
    var blockWing by remember { mutableStateOf("") }

    var floorNumber by remember { mutableStateOf("Ground Floor") }
    var floorDropdownExpanded by remember { mutableStateOf(false) }

    var roomNumber by remember { mutableStateOf("") }
    var nearbyLandmark by remember { mutableStateOf("") }
    var detailedDirections by remember { mutableStateOf("") }

    var latitude by remember { mutableStateOf<Double?>(selectedCollege.latitude) }
    var longitude by remember { mutableStateOf<Double?>(selectedCollege.longitude) }

    var openingHours by remember { mutableStateOf("08:00 AM - 08:00 PM") }
    var contactInfo by remember { mutableStateOf("") }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    val floorOptions = listOf("Basement", "Ground Floor", "First Floor", "Second Floor", "Third Floor", "Fourth Floor", "Roof Top")

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(0.92f),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, colors.border),
            colors = CardDefaults.cardColors(containerColor = colors.surface)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Add Campus Facility",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Clear, contentDescription = "Close", tint = colors.textSecondary)
                    }
                }

                Text(
                    text = "Register a new cooling or hydration point for ${selectedCollege.name}.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )

                Text("1. BASIC INFORMATION", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = colors.brandPrimary)

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Facility Name *") },
                    placeholder = { Text("e.g. Library Purified Water Dispenser") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )

                ExposedDropdownMenuBox(
                    expanded = categoryDropdownExpanded,
                    onExpandedChange = { categoryDropdownExpanded = !categoryDropdownExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedCategory.displayName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Facility Category *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryDropdownExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )

                    ExposedDropdownMenu(
                        expanded = categoryDropdownExpanded,
                        onDismissRequest = { categoryDropdownExpanded = false }
                    ) {
                        FacilityCategory.entries.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.displayName) },
                                onClick = {
                                    selectedCategory = cat
                                    categoryDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Short Description *") },
                    placeholder = { Text("e.g. Cold water dispenser with clean filters") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )

                Text("2. EXACT CAMPUS INDOOR LOCATION", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = colors.brandPrimary)

                OutlinedTextField(
                    value = buildingName,
                    onValueChange = { buildingName = it },
                    label = { Text("Building Name *") },
                    placeholder = { Text("e.g. Main Academic Block") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ExposedDropdownMenuBox(
                        expanded = floorDropdownExpanded,
                        onExpandedChange = { floorDropdownExpanded = !floorDropdownExpanded },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = floorNumber,
                            onValueChange = { floorNumber = it },
                            label = { Text("Floor *") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = floorDropdownExpanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        )

                        ExposedDropdownMenu(
                            expanded = floorDropdownExpanded,
                            onDismissRequest = { floorDropdownExpanded = false }
                        ) {
                            floorOptions.forEach { opt ->
                                DropdownMenuItem(
                                    text = { Text(opt) },
                                    onClick = {
                                        floorNumber = opt
                                        floorDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = blockWing,
                        onValueChange = { blockWing = it },
                        label = { Text("Block / Wing") },
                        placeholder = { Text("e.g. A Wing") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )
                }

                OutlinedTextField(
                    value = roomNumber,
                    onValueChange = { roomNumber = it },
                    label = { Text("Room / Door Number") },
                    placeholder = { Text("e.g. Near Room 204") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )

                OutlinedTextField(
                    value = nearbyLandmark,
                    onValueChange = { nearbyLandmark = it },
                    label = { Text("Nearby Landmark") },
                    placeholder = { Text("e.g. Opposite Computer Science Department") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )

                OutlinedTextField(
                    value = detailedDirections,
                    onValueChange = { detailedDirections = it },
                    label = { Text("Detailed Indoor Directions") },
                    placeholder = { Text("e.g. Take main staircase to 2nd floor, turn left...") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )

                Text("3. OUTDOOR GEOGRAPHICAL LOCATION", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = colors.brandPrimary)

                Button(
                    onClick = {
                        if (LocationHelper.hasLocationPermission(context)) {
                            LocationHelper.fetchDeviceLocation(
                                context,
                                onLocationRetrieved = { locResult ->
                                    latitude = locResult.latitude
                                    longitude = locResult.longitude
                                    Toast.makeText(context, "GPS location captured!", Toast.LENGTH_SHORT).show()
                                }
                            )
                        } else {
                            Toast.makeText(context, "Location permission required", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.surfaceAccent, contentColor = colors.brandPrimary),
                    shape = CircleShape,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Use My Current Phone GPS Location", fontWeight = FontWeight.Bold)
                }

                if (latitude != null && longitude != null) {
                    Text(
                        text = "Captured Coordinates: ${String.format("%.4f", latitude)}, ${String.format("%.4f", longitude)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp),
                        shape = CircleShape
                    ) {
                        Text(stringResource(R.string.btn_cancel))
                    }

                    Button(
                        onClick = {
                            if (name.isBlank() || description.isBlank() || buildingName.isBlank()) {
                                errorMessage = "Please fill in Facility Name, Short Description, and Building Name."
                            } else {
                                onSubmit(
                                    name.trim(),
                                    selectedCategory.displayName,
                                    description.trim(),
                                    buildingName.trim(),
                                    blockWing.ifBlank { null },
                                    floorNumber.trim(),
                                    roomNumber.ifBlank { null },
                                    nearbyLandmark.ifBlank { null },
                                    detailedDirections.ifBlank { null },
                                    latitude,
                                    longitude,
                                    openingHours.ifBlank { null },
                                    contactInfo.ifBlank { null }
                                )
                            }
                        },
                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.brandPrimary,
                            contentColor = colors.onBrandPrimary
                        ),
                        shape = CircleShape
                    ) {
                        Text("Submit Facility", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditFacilityStructuredDialog(
    facility: CampusFacility,
    selectedCollege: College,
    onDismiss: () -> Unit,
    onSubmit: (
        name: String, category: String, desc: String, bName: String, bWing: String?,
        floor: String, room: String?, landmark: String?, directions: String?,
        lat: Double?, lng: Double?, status: String, hours: String?, contact: String?
    ) -> Unit
) {
    val context = LocalContext.current
    val colors = HeatHealthTheme.colors

    var name by remember { mutableStateOf(facility.name) }
    var selectedCategory by remember { mutableStateOf(facility.category) }
    var categoryDropdownExpanded by remember { mutableStateOf(false) }

    var description by remember { mutableStateOf(facility.description) }
    var buildingName by remember { mutableStateOf(facility.buildingName) }
    var blockWing by remember { mutableStateOf(facility.blockWing ?: "") }

    var floorNumber by remember { mutableStateOf(facility.floorNumber) }
    var floorDropdownExpanded by remember { mutableStateOf(false) }

    var roomNumber by remember { mutableStateOf(facility.roomNumber ?: "") }
    var nearbyLandmark by remember { mutableStateOf(facility.nearbyLandmark ?: "") }
    var detailedDirections by remember { mutableStateOf(facility.detailedDirections ?: "") }

    var latitude by remember { mutableStateOf(facility.latitude) }
    var longitude by remember { mutableStateOf(facility.longitude) }

    var status by remember { mutableStateOf(facility.status) }
    var openingHours by remember { mutableStateOf(facility.openingHours ?: "08:00 AM - 08:00 PM") }
    var contactInfo by remember { mutableStateOf(facility.contactInfo ?: "") }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    val floorOptions = listOf("Basement", "Ground Floor", "First Floor", "Second Floor", "Third Floor", "Fourth Floor", "Roof Top")

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(0.92f),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, colors.border),
            colors = CardDefaults.cardColors(containerColor = colors.surface)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, tint = colors.brandPrimary)
                        Text("Edit Facility Details", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Clear, contentDescription = "Close", tint = colors.textSecondary)
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Facility Name *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )

                ExposedDropdownMenuBox(
                    expanded = categoryDropdownExpanded,
                    onExpandedChange = { categoryDropdownExpanded = !categoryDropdownExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedCategory.displayName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryDropdownExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )

                    ExposedDropdownMenu(
                        expanded = categoryDropdownExpanded,
                        onDismissRequest = { categoryDropdownExpanded = false }
                    ) {
                        FacilityCategory.entries.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.displayName) },
                                onClick = {
                                    selectedCategory = cat
                                    categoryDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Short Description *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )

                OutlinedTextField(
                    value = buildingName,
                    onValueChange = { buildingName = it },
                    label = { Text("Building Name *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ExposedDropdownMenuBox(
                        expanded = floorDropdownExpanded,
                        onExpandedChange = { floorDropdownExpanded = !floorDropdownExpanded },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = floorNumber,
                            onValueChange = { floorNumber = it },
                            label = { Text("Floor *") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = floorDropdownExpanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        )

                        ExposedDropdownMenu(
                            expanded = floorDropdownExpanded,
                            onDismissRequest = { floorDropdownExpanded = false }
                        ) {
                            floorOptions.forEach { opt ->
                                DropdownMenuItem(
                                    text = { Text(opt) },
                                    onClick = {
                                        floorNumber = opt
                                        floorDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = blockWing,
                        onValueChange = { blockWing = it },
                        label = { Text("Block / Wing") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )
                }

                OutlinedTextField(
                    value = roomNumber,
                    onValueChange = { roomNumber = it },
                    label = { Text("Room Number") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )

                OutlinedTextField(
                    value = nearbyLandmark,
                    onValueChange = { nearbyLandmark = it },
                    label = { Text("Nearby Landmark") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )

                OutlinedTextField(
                    value = detailedDirections,
                    onValueChange = { detailedDirections = it },
                    label = { Text("Detailed Indoor Directions") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )

                OutlinedTextField(
                    value = status,
                    onValueChange = { status = it },
                    label = { Text("Status") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )

                Button(
                    onClick = {
                        if (LocationHelper.hasLocationPermission(context)) {
                            LocationHelper.fetchDeviceLocation(
                                context,
                                onLocationRetrieved = { locResult ->
                                    latitude = locResult.latitude
                                    longitude = locResult.longitude
                                    Toast.makeText(context, "GPS location updated!", Toast.LENGTH_SHORT).show()
                                }
                            )
                        } else {
                            Toast.makeText(context, "Location permission required", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.surfaceAccent, contentColor = colors.brandPrimary),
                    shape = CircleShape,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Recapture Phone GPS Location", fontWeight = FontWeight.Bold)
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp),
                        shape = CircleShape
                    ) {
                        Text(stringResource(R.string.btn_cancel))
                    }

                    Button(
                        onClick = {
                            if (name.isBlank() || description.isBlank() || buildingName.isBlank()) {
                                errorMessage = "Please fill in Facility Name, Short Description, and Building Name."
                            } else {
                                onSubmit(
                                    name.trim(),
                                    selectedCategory.displayName,
                                    description.trim(),
                                    buildingName.trim(),
                                    blockWing.ifBlank { null },
                                    floorNumber.trim(),
                                    roomNumber.ifBlank { null },
                                    nearbyLandmark.ifBlank { null },
                                    detailedDirections.ifBlank { null },
                                    latitude,
                                    longitude,
                                    status.trim(),
                                    openingHours.ifBlank { null },
                                    contactInfo.ifBlank { null }
                                )
                            }
                        },
                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.brandPrimary,
                            contentColor = colors.onBrandPrimary
                        ),
                        shape = CircleShape
                    ) {
                        Text("Save Edits", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun FacilityChangeHistoryDialog(
    facility: CampusFacility,
    logs: List<FacilityEditLog>,
    onRestoreVersion: (FacilityEditLog) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = HeatHealthTheme.colors
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .height(520.dp),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, colors.border),
            colors = CardDefaults.cardColors(containerColor = colors.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.History, contentDescription = null, tint = colors.brandPrimary)
                        Text("Facility Edit History", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Clear, contentDescription = "Close", tint = colors.textSecondary)
                    }
                }

                Text(
                    text = "Audit trail of community updates for ${facility.name}.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (logs.isEmpty()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, colors.border),
                            colors = CardDefaults.cardColors(containerColor = colors.surfaceTonal)
                        ) {
                            Box(modifier = Modifier.padding(16.dp)) {
                                Text("No previous edits logged. Current version is original.", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                            }
                        }
                    } else {
                        logs.forEach { log ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, colors.border),
                                colors = CardDefaults.cardColors(containerColor = colors.surfaceTonal)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(log.studentName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = colors.brandPrimary)
                                        Text(log.timestamp, style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                                    }

                                    Text("Changed: ${log.changedFields}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
                                    Text(log.summary, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)

                                    OutlinedButton(
                                        onClick = { onRestoreVersion(log) },
                                        modifier = Modifier.align(Alignment.End).defaultMinSize(minHeight = 36.dp),
                                        shape = CircleShape,
                                        colors = ButtonDefaults.outlinedButtonColors(containerColor = colors.surface, contentColor = colors.brandPrimary)
                                    ) {
                                        Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Restore Version", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectCollegeDialog(
    colleges: List<College>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onCollegeSelected: (College) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = HeatHealthTheme.colors
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, colors.border),
            colors = CardDefaults.cardColors(containerColor = colors.surface)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .height(400.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Select Campus", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Clear, contentDescription = "Close", tint = colors.textSecondary)
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search college or city...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    colleges.forEach { college ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    onCollegeSelected(college)
                                    onDismiss()
                                },
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, colors.border),
                            colors = CardDefaults.cardColors(containerColor = colors.surfaceTonal)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(college.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                                Text("${college.city} • ${college.address}", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                            }
                        }
                    }
                }
            }
        }
    }
}
