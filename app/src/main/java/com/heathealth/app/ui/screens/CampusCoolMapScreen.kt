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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.heathealth.app.R
import com.heathealth.app.data.model.CampusFacility
import com.heathealth.app.data.model.DataSource
import com.heathealth.app.data.model.FacilityCategory
import com.heathealth.app.ui.components.CampusFacilityDetailsCard
import com.heathealth.app.ui.components.InteractiveCampusMapView
import com.heathealth.app.ui.components.getLocalizedName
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
import com.heathealth.app.viewmodel.CampusCoolMapViewModel

@OptIn(ExperimentalLayoutApi::class)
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
        val matchesQuery = uiState.searchQuery.isBlank() ||
                fac.name.contains(uiState.searchQuery, ignoreCase = true) ||
                fac.buildingLocation.contains(uiState.searchQuery, ignoreCase = true)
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
                isFullscreen = true,
                onToggleFullscreen = {
                    isFullscreen = false
                    onFullscreenStateChanged(false)
                },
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
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Exit Fullscreen",
                            tint = DarkTeal
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = uiState.selectedCollege.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Full-Screen Collaborative Campus Map",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }

                    OutlinedButton(
                        onClick = { viewModel.openCollegeSearchDialog() },
                        shape = CircleShape,
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = PaleAqua, contentColor = DarkTeal)
                    ) {
                        Text("Switch", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Floating Action Button in Fullscreen Mode
            FloatingActionButton(
                onClick = { viewModel.openAddFacilityDialog() },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = if (uiState.selectedFacility != null) 220.dp else 24.dp, end = 16.dp),
                containerColor = DarkTeal,
                contentColor = SurfaceWhite,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Facility")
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
                        onReportProblemClicked = { viewModel.openReportStatusDialog() }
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
                // Header & Real-time Sync Badge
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
                                    text = stringResource(R.string.real_time_synced),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = HeatGreen
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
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
                    placeholder = { Text(stringResource(R.string.search_facility_placeholder)) },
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
                            text = stringResource(R.string.all_facilities),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isAllSelected) SurfaceWhite else DarkTeal
                        )
                    }

                    FacilityCategory.entries.forEach { cat ->
                        val isSelected = uiState.selectedCategory == cat
                        val catName = when (cat) {
                            FacilityCategory.DRINKING_WATER -> stringResource(R.string.cat_drinking_water)
                            FacilityCategory.SHADED_AREA -> stringResource(R.string.cat_shaded_area)
                            FacilityCategory.COOL_INDOOR_SPACE -> stringResource(R.string.cat_cool_indoor)
                            FacilityCategory.FIRST_AID -> stringResource(R.string.cat_first_aid)
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (isSelected) DarkTeal else PaleAqua)
                                .clickable { viewModel.selectCategory(cat) }
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = catName,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) SurfaceWhite else DarkTeal
                            )
                        }
                    }
                }

                // Stale / Cached Data Banner if offline
                if (uiState.dataSource == DataSource.CACHED && uiState.errorMessage != null) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, HeatAmber, RoundedCornerShape(20.dp)),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = HeatAmber.copy(alpha = 0.12f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CloudOff,
                                    contentDescription = "Offline",
                                    tint = HeatAmber,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = "Campus Facilities Directory",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = if (uiState.lastUpdated.isNotEmpty()) "Updated ${uiState.lastUpdated}" else "Saved Facilities",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }

                            OutlinedButton(
                                onClick = { viewModel.refreshFacilities() },
                                shape = CircleShape,
                                colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceWhite, contentColor = DarkTeal)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.size(4.dp))
                                Text("Retry", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                if (uiState.isLoading && !uiState.isRefreshing) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(color = DarkTeal)
                            Text("Fetching campus facilities...", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                    }
                } else if (uiState.dataSource == DataSource.UNAVAILABLE || (uiState.errorMessage != null && uiState.facilities.isEmpty())) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BorderLight, RoundedCornerShape(24.dp)),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Default.CloudOff, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(44.dp))
                            Text("Directory Offline", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Text("Unable to fetch live facilities. Tap to retry.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)

                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Button(
                                    onClick = { viewModel.refreshFacilities() },
                                    colors = ButtonDefaults.buttonColors(containerColor = DarkTeal),
                                    shape = CircleShape
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.size(4.dp))
                                    Text("Retry", fontWeight = FontWeight.Bold)
                                }

                                OutlinedButton(
                                    onClick = { viewModel.loadSampleFacilities() },
                                    shape = CircleShape,
                                    colors = ButtonDefaults.outlinedButtonColors(containerColor = PaleAqua, contentColor = DarkTeal)
                                ) {
                                    Text("View Saved Directory", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                } else {
                    // Interactive Geographic OpenStreetMap View OR Directory List View
                    if (uiState.isMapView) {
                        InteractiveCampusMapView(
                            facilities = filteredFacilities,
                            selectedFacility = uiState.selectedFacility,
                            onFacilitySelected = { viewModel.selectFacility(it) },
                            selectedCollege = uiState.selectedCollege,
                            isFullscreen = false,
                            onToggleFullscreen = {
                                isFullscreen = true
                                onFullscreenStateChanged(true)
                            },
                            onMyLocationClicked = {
                                Toast.makeText(context, "Centered on ${uiState.selectedCollege.name}", Toast.LENGTH_SHORT).show()
                            },
                            centerLatOverride = uiState.selectedCollege.latitude,
                            centerLngOverride = uiState.selectedCollege.longitude
                        )
                    }

                    // Selected Facility Details Card (if selected)
                    uiState.selectedFacility?.let { facility ->
                        CampusFacilityDetailsCard(
                            facility = facility,
                            onDismiss = { viewModel.selectFacility(null) },
                            onReportProblemClicked = { viewModel.openReportStatusDialog() }
                        )
                    }

                    Text(
                        text = "Campus Directory (${filteredFacilities.size} Facilities)",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    if (filteredFacilities.isEmpty()) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, BorderLight, RoundedCornerShape(20.dp)),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Info, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(32.dp))
                                Text("No Facilities Found for ${uiState.selectedCollege.name}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
                                Text("Be the first student to contribute a water point or shaded area!", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                Button(
                                    onClick = { viewModel.openAddFacilityDialog() },
                                    colors = ButtonDefaults.buttonColors(containerColor = DarkTeal),
                                    shape = CircleShape
                                ) {
                                    Text("+ Add Facility to Campus", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    } else {
                        filteredFacilities.forEach { facility ->
                            CampusFacilityListItem(
                                facility = facility,
                                isSelected = facility.id == uiState.selectedFacility?.id,
                                onClick = { viewModel.selectFacility(facility) }
                            )
                        }
                    }
                }
            }
        }
    }

    // Dialog 1: College Search & Switch Dialog
    if (uiState.isCollegeSearchOpen) {
        AlertDialog(
            onDismissRequest = { viewModel.closeCollegeSearchDialog() },
            shape = RoundedCornerShape(28.dp),
            containerColor = SurfaceWhite,
            title = { Text("Select / Switch College", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = uiState.collegeSearchQuery,
                        onValueChange = { viewModel.searchColleges(it) },
                        placeholder = { Text("Search college, city (Bengaluru, New Delhi...)") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp)
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        uiState.collegesList.forEach { college ->
                            val isSelected = college.id == uiState.selectedCollege.id
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.selectCollege(college) }
                                    .border(1.dp, if (isSelected) DarkTeal else BorderLight, RoundedCornerShape(16.dp)),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = if (isSelected) PaleAqua else LightMint)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(college.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
                                        if (college.isVerified) {
                                            Text("✓", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = HeatGreen)
                                        }
                                    }
                                    Text("${college.city} • ${college.address}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { viewModel.closeCollegeSearchDialog() }
                ) {
                    Text("Close", fontWeight = FontWeight.Bold, color = DarkTeal)
                }
            }
        )
    }
}

@Composable
private fun CampusFacilityListItem(
    facility: CampusFacility,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val categoryColor = when (facility.category) {
        FacilityCategory.DRINKING_WATER -> DarkTeal
        FacilityCategory.SHADED_AREA -> HeatGreen
        FacilityCategory.COOL_INDOOR_SPACE -> Color(0xFF0288D1)
        FacilityCategory.FIRST_AID -> MaterialTheme.colorScheme.error
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .border(1.dp, if (isSelected) DarkTeal else BorderLight, RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = if (isSelected) PaleAqua.copy(alpha = 0.5f) else SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(categoryColor)
                )

                Column {
                    Text(
                        text = facility.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "${facility.category.getLocalizedName()} • ${facility.buildingLocation}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (facility.status.lowercase() == "operational") HeatGreen.copy(alpha = 0.15f) else HeatAmber.copy(alpha = 0.15f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = facility.status.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (facility.status.lowercase() == "operational") HeatGreen else HeatAmber
                )
            }
        }
    }
}
