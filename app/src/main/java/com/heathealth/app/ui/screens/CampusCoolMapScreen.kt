package com.heathealth.app.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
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
import com.heathealth.app.ui.components.CampusFacilityDetailsCard
import com.heathealth.app.ui.components.InteractiveCampusMapView
import com.heathealth.app.ui.theme.BorderLight
import com.heathealth.app.ui.theme.DarkTeal
import com.heathealth.app.ui.theme.HeatAmber
import com.heathealth.app.ui.theme.HeatGreen
import com.heathealth.app.ui.theme.LightMint
import com.heathealth.app.ui.theme.PaleAqua
import com.heathealth.app.ui.theme.SoftMint
import com.heathealth.app.ui.theme.SurfaceWhite
import com.heathealth.app.ui.theme.TextPrimary
import com.heathealth.app.ui.theme.TextSecondary
import com.heathealth.app.util.LocationHelper
import com.heathealth.app.viewmodel.CampusCoolMapViewModel

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CampusCoolMapScreen(
    viewModel: CampusCoolMapViewModel = viewModel(),
    onFullscreenStateChanged: (Boolean) -> Unit = {},
    onNavigateToAlerts: () -> Unit = {}
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    var isFullscreen by rememberSaveable { mutableStateOf(false) }

    BackHandler(enabled = isFullscreen) {
        isFullscreen = false
        onFullscreenStateChanged(false)
    }

    val filteredFacilities = uiState.facilities.filter { fac ->
        val matchesCategory = uiState.selectedCategory == null || fac.category == uiState.selectedCategory
        val q = uiState.searchQuery.trim()
        val matchesQuery = q.isBlank() ||
                fac.name.contains(q, ignoreCase = true) ||
                fac.buildingName.contains(q, ignoreCase = true) ||
                fac.floorNumber.contains(q, ignoreCase = true) ||
                (fac.roomNumber?.contains(q, ignoreCase = true) == true) ||
                (fac.nearbyLandmark?.contains(q, ignoreCase = true) == true) ||
                fac.buildingLocation.contains(q, ignoreCase = true)
        matchesCategory && matchesQuery
    }

    if (isFullscreen) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SoftMint)
        ) {
            InteractiveCampusMapView(
                facilities = filteredFacilities,
                selectedFacility = uiState.selectedFacility,
                onFacilitySelected = { viewModel.selectFacility(it) },
                selectedCollege = uiState.selectedCollege,
                selectedMapType = uiState.selectedMapType,
                isFullscreen = true,
                onToggleFullscreen = {
                    isFullscreen = false
                    onFullscreenStateChanged(false)
                },
                onMapLayersClicked = { viewModel.openMapLayersSheet() },
                onMyLocationClicked = {
                    Toast.makeText(context, "Centered on ${uiState.selectedCollege.name}", Toast.LENGTH_SHORT).show()
                },
                centerLatOverride = uiState.selectedCollege.latitude,
                centerLngOverride = uiState.selectedCollege.longitude
            )

            // Fullscreen Top Overlay Header Controls
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(SurfaceWhite.copy(alpha = 0.95f))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = {
                        isFullscreen = false
                        onFullscreenStateChanged(false)
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Exit Fullscreen", tint = DarkTeal)
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = uiState.selectedCollege.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "${filteredFacilities.size} Facilities Found",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }

                    IconButton(onClick = { viewModel.openAddFacilityDialog() }) {
                        Icon(Icons.Default.Add, contentDescription = "Add Facility", tint = DarkTeal)
                    }
                }
            }

            // Bottom Panel for Selected Facility in Fullscreen Mode
            uiState.selectedFacility?.let { facility ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(16.dp)
                ) {
                    CampusFacilityDetailsCard(
                        facility = facility,
                        onDismiss = { viewModel.selectFacility(null) },
                        onEditFacilityClicked = { viewModel.openEditFacilityDialog() },
                        onReportProblemClicked = { viewModel.openReportStatusDialog() },
                        onViewHistoryClicked = { viewModel.openEditHistoryDialog(facility.id) }
                    )
                }
            }
        }
    } else {
        Scaffold(
            containerColor = SoftMint,
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { viewModel.openAddFacilityDialog() },
                    containerColor = DarkTeal,
                    contentColor = SurfaceWhite,
                    shape = CircleShape
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Text("Add Facility", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header & Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(PaleAqua),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Map,
                                contentDescription = "Cool Map",
                                tint = DarkTeal,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Column {
                            Text(
                                text = stringResource(R.string.campus_cool_map),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.Sync, contentDescription = null, tint = HeatGreen, modifier = Modifier.size(12.dp))
                                Text(
                                    text = "Verified Campus Directory",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TextSecondary
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        // Directory List Icon Button
                        IconButton(
                            onClick = { viewModel.openDirectoryListDialog() },
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(PaleAqua)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ListAlt,
                                contentDescription = "Campus Directory List",
                                tint = DarkTeal,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // Notifications / Alerts Button
                        IconButton(
                            onClick = onNavigateToAlerts,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(PaleAqua)
                        ) {
                            Icon(
                                imageVector = Icons.Default.NotificationsActive,
                                contentDescription = stringResource(R.string.smart_heat_alerts),
                                tint = DarkTeal,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // Map vs List View Toggle
                        IconButton(
                            onClick = { viewModel.toggleViewMode() },
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(PaleAqua)
                        ) {
                            Icon(
                                imageVector = if (uiState.isMapView) Icons.Default.FormatListBulleted else Icons.Default.Map,
                                contentDescription = "Toggle View Mode",
                                tint = DarkTeal,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Active College Selection Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BorderLight, RoundedCornerShape(24.dp)),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(PaleAqua),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.School, contentDescription = null, tint = DarkTeal, modifier = Modifier.size(20.dp))
                            }
                            Column {
                                Text(
                                    text = uiState.selectedCollege.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "${uiState.selectedCollege.city} • ${uiState.selectedCollege.address}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }

                        Button(
                            onClick = { viewModel.openCollegeSearchDialog() },
                            colors = ButtonDefaults.buttonColors(containerColor = DarkTeal),
                            shape = CircleShape
                        ) {
                            Text(stringResource(R.string.switch_college), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (uiState.isRefreshing) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth().clip(CircleShape),
                        color = DarkTeal
                    )
                }

                // Search Bar
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = { viewModel.updateSearchQuery(it) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search drinking water, washrooms, study lounges, building...") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = TextSecondary
                        )
                    },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear search", tint = TextSecondary)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp)
                )

                // Category Filter Chips
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val isAllSelected = uiState.selectedCategory == null
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isAllSelected) DarkTeal else PaleAqua)
                            .clickable { viewModel.selectCategory(null) }
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = "All Facilities (${uiState.facilities.size})",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isAllSelected) SurfaceWhite else DarkTeal
                        )
                    }

                    FacilityCategory.entries.forEach { cat ->
                        val isSelected = uiState.selectedCategory == cat
                        val count = uiState.facilities.count { it.category == cat }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (isSelected) DarkTeal else PaleAqua)
                                .clickable { viewModel.selectCategory(cat) }
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = "${cat.displayName} ($count)",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) SurfaceWhite else DarkTeal
                            )
                        }
                    }
                }

                // Main Interactive Campus Map View or Facility List View
                if (uiState.isMapView) {
                    InteractiveCampusMapView(
                        facilities = filteredFacilities,
                        selectedFacility = uiState.selectedFacility,
                        onFacilitySelected = { viewModel.selectFacility(it) },
                        selectedCollege = uiState.selectedCollege,
                        selectedMapType = uiState.selectedMapType,
                        isFullscreen = false,
                        onToggleFullscreen = {
                            isFullscreen = true
                            onFullscreenStateChanged(true)
                        },
                        onMapLayersClicked = { viewModel.openMapLayersSheet() },
                        onMyLocationClicked = {
                            Toast.makeText(context, "Centered on ${uiState.selectedCollege.name}", Toast.LENGTH_SHORT).show()
                        },
                        centerLatOverride = uiState.selectedCollege.latitude,
                        centerLngOverride = uiState.selectedCollege.longitude
                    )
                }

                // Selected Facility Details Card
                uiState.selectedFacility?.let { facility ->
                    CampusFacilityDetailsCard(
                        facility = facility,
                        onDismiss = { viewModel.selectFacility(null) },
                        onEditFacilityClicked = { viewModel.openEditFacilityDialog() },
                        onReportProblemClicked = { viewModel.openReportStatusDialog() },
                        onViewHistoryClicked = { viewModel.openEditHistoryDialog(facility.id) }
                    )
                }

                // Facility Cards List View
                if (!uiState.isMapView || uiState.selectedFacility == null) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Campus Facilities Directory",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )

                            IconButton(onClick = { viewModel.refreshFacilities() }) {
                                Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = DarkTeal)
                            }
                        }

                        if (filteredFacilities.isEmpty()) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, BorderLight, RoundedCornerShape(20.dp)),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(32.dp))
                                        Text("No matching facilities found", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
                                        Text("Try clearing filters or search terms.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                }
                            }
                        } else {
                            filteredFacilities.forEach { facility ->
                                CampusFacilityListItemCard(
                                    facility = facility,
                                    isSelected = facility.id == uiState.selectedFacility?.id,
                                    onClick = { viewModel.selectFacility(facility) }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))
            }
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

    // Directory List Popup Dialog
    if (uiState.isDirectoryListOpen) {
        CampusDirectoryListDialog(
            facilities = filteredFacilities,
            searchQuery = uiState.searchQuery,
            onSearchChange = { viewModel.updateSearchQuery(it) },
            onFacilitySelected = {
                viewModel.selectFacility(it)
                viewModel.closeDirectoryListDialog()
            },
            onDismiss = { viewModel.closeDirectoryListDialog() }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MapLayersBottomSheet(
    selectedMapType: MapType,
    onMapTypeSelected: (MapType) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceWhite,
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
                    Icon(Icons.Default.Layers, contentDescription = null, tint = DarkTeal)
                    Text("Select Map Layer", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = TextPrimary)
                }

                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Clear, contentDescription = "Close", tint = TextSecondary)
                }
            }

            Text(
                text = "Choose your preferred Google Maps-style visualization layer.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )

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
                            .clickable { onMapTypeSelected(type) }
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) DarkTeal else BorderLight,
                                shape = RoundedCornerShape(16.dp)
                            ),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) PaleAqua else LightMint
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
                                    .background(if (isSelected) DarkTeal else SurfaceWhite),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Map,
                                    contentDescription = type.displayName,
                                    tint = if (isSelected) SurfaceWhite else DarkTeal,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Text(
                                text = type.displayName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) DarkTeal else TextPrimary
                            )

                            Text(
                                text = type.description,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                modifier = Modifier.height(30.dp)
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
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) DarkTeal else BorderLight,
                shape = RoundedCornerShape(20.dp)
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) PaleAqua.copy(alpha = 0.4f) else SurfaceWhite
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
                        .background(PaleAqua)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = facility.category.displayName,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = DarkTeal
                    )
                }

                if (facility.isVerified) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = HeatGreen, modifier = Modifier.size(14.dp))
                        Text("VERIFIED", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = HeatGreen)
                    }
                }
            }

            Text(
                text = facility.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Text(
                text = "${facility.buildingName} • ${facility.floorNumber}${if (!facility.roomNumber.isNullOrBlank()) " (${facility.roomNumber})" else ""}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = DarkTeal
            )

            if (!facility.nearbyLandmark.isNullOrBlank()) {
                Text(
                    text = "Landmark: ${facility.nearbyLandmark}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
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
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .border(1.dp, BorderLight, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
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
                        color = TextPrimary
                    )

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Clear, contentDescription = "Close", tint = TextSecondary)
                    }
                }

                Text(
                    text = "Register a new cooling or hydration point for ${selectedCollege.name}.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                Text("1. BASIC INFORMATION", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = DarkTeal)

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Facility Name *") },
                    placeholder = { Text("e.g. Library Purified Water Dispenser") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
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
                        shape = RoundedCornerShape(12.dp)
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
                    shape = RoundedCornerShape(12.dp)
                )

                Text("2. EXACT CAMPUS INDOOR LOCATION", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = DarkTeal)

                OutlinedTextField(
                    value = buildingName,
                    onValueChange = { buildingName = it },
                    label = { Text("Building Name *") },
                    placeholder = { Text("e.g. Main Academic Block") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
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
                            shape = RoundedCornerShape(12.dp)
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
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                OutlinedTextField(
                    value = roomNumber,
                    onValueChange = { roomNumber = it },
                    label = { Text("Room / Door Number") },
                    placeholder = { Text("e.g. Near Room 204") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = nearbyLandmark,
                    onValueChange = { nearbyLandmark = it },
                    label = { Text("Nearby Landmark") },
                    placeholder = { Text("e.g. Opposite Computer Science Department") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = detailedDirections,
                    onValueChange = { detailedDirections = it },
                    label = { Text("Detailed Indoor Directions") },
                    placeholder = { Text("e.g. Take main staircase to 2nd floor, turn left...") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Text("3. OUTDOOR GEOGRAPHICAL LOCATION", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = DarkTeal)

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
                    colors = ButtonDefaults.buttonColors(containerColor = PaleAqua, contentColor = DarkTeal),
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
                        color = TextSecondary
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
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = CircleShape
                    ) {
                        Text("Cancel")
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
                        modifier = Modifier.weight(1f).height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DarkTeal),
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
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .border(1.dp, BorderLight, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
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
                        Icon(Icons.Default.Edit, contentDescription = null, tint = DarkTeal)
                        Text("Edit Facility Details", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = TextPrimary)
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Clear, contentDescription = "Close", tint = TextSecondary)
                    }
                }

                Text(
                    text = "Update indoor directions or status for ${facility.name}. Changes will be logged to community audit history.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                Text("1. BASIC INFORMATION", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = DarkTeal)

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Facility Name *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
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
                        shape = RoundedCornerShape(12.dp)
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
                    shape = RoundedCornerShape(12.dp)
                )

                Text("2. EXACT CAMPUS INDOOR LOCATION", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = DarkTeal)

                OutlinedTextField(
                    value = buildingName,
                    onValueChange = { buildingName = it },
                    label = { Text("Building Name *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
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
                            shape = RoundedCornerShape(12.dp)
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
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                OutlinedTextField(
                    value = roomNumber,
                    onValueChange = { roomNumber = it },
                    label = { Text("Room Number") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = nearbyLandmark,
                    onValueChange = { nearbyLandmark = it },
                    label = { Text("Nearby Landmark") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = detailedDirections,
                    onValueChange = { detailedDirections = it },
                    label = { Text("Detailed Indoor Directions") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Text("3. AVAILABILITY & GPS LOCATION", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = DarkTeal)

                OutlinedTextField(
                    value = status,
                    onValueChange = { status = it },
                    label = { Text("Status (e.g. Operational, Under Maintenance)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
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
                    colors = ButtonDefaults.buttonColors(containerColor = PaleAqua, contentColor = DarkTeal),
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
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = CircleShape
                    ) {
                        Text("Cancel")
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
                        modifier = Modifier.weight(1f).height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DarkTeal),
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
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .height(520.dp)
                .border(1.dp, BorderLight, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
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
                        Icon(Icons.Default.History, contentDescription = null, tint = DarkTeal)
                        Text("Facility Edit History", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = TextPrimary)
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Clear, contentDescription = "Close", tint = TextSecondary)
                    }
                }

                Text(
                    text = "Audit trail of community updates for ${facility.name}.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (logs.isEmpty()) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, BorderLight, RoundedCornerShape(16.dp)),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = LightMint)
                        ) {
                            Box(modifier = Modifier.padding(16.dp)) {
                                Text("No previous edits logged. Current version is original.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                    } else {
                        logs.forEach { log ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, BorderLight, RoundedCornerShape(16.dp)),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = LightMint)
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
                                        Text(log.studentName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = DarkTeal)
                                        Text(log.timestamp, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                    }

                                    Text("Changed: ${log.changedFields}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                                    Text(log.summary, style = MaterialTheme.typography.bodySmall, color = TextSecondary)

                                    OutlinedButton(
                                        onClick = { onRestoreVersion(log) },
                                        modifier = Modifier.align(Alignment.End).height(36.dp),
                                        shape = CircleShape,
                                        colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceWhite, contentColor = DarkTeal)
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
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderLight, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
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
                    Text("Select Campus", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = TextPrimary)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Clear, contentDescription = "Close", tint = TextSecondary)
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search college or city...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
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
                                }
                                .border(1.dp, BorderLight, RoundedCornerShape(16.dp)),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = LightMint)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(college.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
                                Text("${college.city} • ${college.address}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CampusDirectoryListDialog(
    facilities: List<CampusFacility>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onFacilitySelected: (CampusFacility) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .height(550.dp)
                .border(1.dp, BorderLight, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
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
                    Text("Campus Facility Directory", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = TextPrimary)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Clear, contentDescription = "Close", tint = TextSecondary)
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search by name, building, floor, room...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (facilities.isEmpty()) {
                        Text("No facilities matching search criteria.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    } else {
                        facilities.forEach { facility ->
                            CampusFacilityListItemCard(
                                facility = facility,
                                isSelected = false,
                                onClick = { onFacilitySelected(facility) }
                            )
                        }
                    }
                }
            }
        }
    }
}
