package com.heathealth.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.heathealth.app.data.local.entity.AcademicEventEntity
import com.heathealth.app.data.local.entity.WellbeingEntryEntity
import com.heathealth.app.ui.theme.BackgroundLight
import com.heathealth.app.ui.theme.BorderLight
import com.heathealth.app.ui.theme.DeepNavy
import com.heathealth.app.ui.theme.HeatAmber
import com.heathealth.app.ui.theme.HeatGreen
import com.heathealth.app.ui.theme.HeatOrange
import com.heathealth.app.ui.theme.HeatRed
import com.heathealth.app.ui.theme.PrimaryBlue
import com.heathealth.app.ui.theme.PrimaryBlueDark
import com.heathealth.app.ui.theme.PrimaryBlueLight
import com.heathealth.app.ui.theme.SurfaceWhite
import com.heathealth.app.ui.theme.TextPrimary
import com.heathealth.app.ui.theme.TextSecondary
import com.heathealth.app.util.AcademicConflict
import com.heathealth.app.util.ConflictSeverity
import com.heathealth.app.util.DailyWorkload
import com.heathealth.app.util.WorkloadAnalysisResult
import com.heathealth.app.viewmodel.AcademicWellbeingViewModel
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AcademicWellbeingScreen(
    viewModel: AcademicWellbeingViewModel = viewModel(),
    onNavigateBack: (() -> Unit)? = null
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var showAddEventDialog by remember { mutableStateOf(false) }
    var editingEvent by remember { mutableStateOf<AcademicEventEntity?>(null) }
    var eventToDelete by remember { mutableStateOf<AcademicEventEntity?>(null) }
    var showCheckInDialog by remember { mutableStateOf(false) }

    var selectedTabIndex by remember { mutableIntStateOf(0) } // 0: Overview, 1: Planner, 2: Well-being, 3: Conflicts

    LaunchedEffect(uiState.userMessage) {
        uiState.userMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearUserMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Academic & Well-being",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = SurfaceWhite
                        )
                        Text(
                            text = "Collision Detector & Workload Planner",
                            fontSize = 12.sp,
                            color = SurfaceWhite.copy(alpha = 0.8f)
                        )
                    }
                },
                navigationIcon = {
                    if (onNavigateBack != null) {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Back",
                                tint = SurfaceWhite
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DeepNavy
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddEventDialog = true },
                containerColor = PrimaryBlue,
                contentColor = SurfaceWhite
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Deadline")
            }
        },
        containerColor = BackgroundLight
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Navigation Tab Row
            TabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = SurfaceWhite,
                contentColor = PrimaryBlue,
                indicator = { tabPositions ->
                    if (selectedTabIndex < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                            color = PrimaryBlue
                        )
                    }
                }
            ) {
                Tab(
                    selected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0 },
                    text = { Text("Overview", fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
                )
                Tab(
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 },
                    text = { Text("Planner", fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
                )
                Tab(
                    selected = selectedTabIndex == 2,
                    onClick = { selectedTabIndex = 2 },
                    text = { Text("Well-being", fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
                )
                Tab(
                    selected = selectedTabIndex == 3,
                    onClick = { selectedTabIndex = 3 },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Conflicts", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            if (uiState.conflicts.isNotEmpty()) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(if (uiState.conflicts.any { it.severity == ConflictSeverity.HIGH }) HeatRed else HeatOrange),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${uiState.conflicts.size}",
                                        color = SurfaceWhite,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (selectedTabIndex) {
                    0 -> {
                        item {
                            ConflictSummaryBanner(
                                conflicts = uiState.conflicts,
                                onNavigateToConflicts = { selectedTabIndex = 3 }
                            )
                        }
                        item {
                            OverviewMetricsCard(
                                analysis = uiState.workloadAnalysis,
                                todayCheckIn = uiState.todayCheckIn,
                                onOpenCheckIn = { showCheckInDialog = true }
                            )
                        }
                        item {
                            WorkloadTimelineCard(
                                analysis = uiState.workloadAnalysis,
                                onUpdateTargetHours = { viewModel.setAvailableStudyHours(it) }
                            )
                        }
                        item {
                            UpcomingDeadlinesPreviewCard(
                                events = uiState.filteredEvents.filter { !it.isCompleted }.take(4),
                                onNavigateToPlanner = { selectedTabIndex = 1 },
                                onToggleComplete = { viewModel.toggleCompletion(it) }
                            )
                        }
                    }
                    1 -> {
                        item {
                            PlannerFilterBar(
                                categoryFilter = uiState.categoryFilter,
                                statusFilter = uiState.statusFilter,
                                sortOrder = uiState.sortOrder,
                                onCategorySelected = { viewModel.setCategoryFilter(it) },
                                onStatusSelected = { viewModel.setStatusFilter(it) },
                                onSortSelected = { viewModel.setSortOrder(it) }
                            )
                        }
                        if (uiState.filteredEvents.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    title = "No Academic Events Found",
                                    description = "Tap the + button to add assignments, exams, or projects.",
                                    onAction = { showAddEventDialog = true },
                                    actionLabel = "Add First Event"
                                )
                            }
                        } else {
                            items(uiState.filteredEvents, key = { it.id }) { event ->
                                AcademicEventItemCard(
                                    event = event,
                                    onToggleComplete = { viewModel.toggleCompletion(event) },
                                    onEdit = { editingEvent = event },
                                    onDelete = { eventToDelete = event }
                                )
                            }
                        }
                    }
                    2 -> {
                        item {
                            WellbeingTodayCard(
                                todayCheckIn = uiState.todayCheckIn,
                                onOpenCheckIn = { showCheckInDialog = true }
                            )
                        }
                        item {
                            WellbeingTrendsCard(
                                recentCheckIns = uiState.recentCheckIns
                            )
                        }
                    }
                    3 -> {
                        if (uiState.conflicts.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    title = "No Conflicts Identified",
                                    description = "Your academic workload and self-reported well-being indicators are currently balanced.",
                                    actionLabel = "View Academic Schedule",
                                    onAction = { selectedTabIndex = 1 }
                                )
                            }
                        } else {
                            items(uiState.conflicts, key = { it.id }) { conflict ->
                                ConflictDetailCard(conflict = conflict)
                            }
                        }
                    }
                }
            }
        }
    }

    // Add / Edit Academic Event Dialog
    if (showAddEventDialog || editingEvent != null) {
        AddEditEventDialog(
            initialEvent = editingEvent,
            onDismiss = {
                showAddEventDialog = false
                editingEvent = null
            },
            onSave = { title, subject, category, description, dateStr, timeStr, timestamp, prepHours, priority ->
                if (editingEvent != null) {
                    val updated = editingEvent!!.copy(
                        title = title,
                        subject = subject,
                        eventType = category,
                        description = description,
                        dueDate = dateStr,
                        dueTime = timeStr,
                        dueTimestamp = timestamp,
                        estimatedPrepHours = prepHours,
                        priority = priority
                    )
                    viewModel.updateEvent(updated)
                } else {
                    viewModel.addEvent(
                        title = title,
                        subject = subject,
                        eventType = category,
                        description = description,
                        dueDate = dateStr,
                        dueTime = timeStr,
                        dueTimestamp = timestamp,
                        estimatedPrepHours = prepHours,
                        priority = priority
                    )
                }
                showAddEventDialog = false
                editingEvent = null
            }
        )
    }

    // Delete Event Confirmation Dialog
    if (eventToDelete != null) {
        AlertDialog(
            onDismissRequest = { eventToDelete = null },
            title = { Text("Delete Academic Event?") },
            text = { Text("Are you sure you want to delete '${eventToDelete?.title}'? This action cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        eventToDelete?.let { viewModel.deleteEvent(it) }
                        eventToDelete = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = HeatRed)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { eventToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Daily Well-being Check-In Dialog
    if (showCheckInDialog) {
        DailyCheckInDialog(
            existingCheckIn = uiState.todayCheckIn,
            onDismiss = { showCheckInDialog = false },
            onSubmit = { sleepHours, studyHours, stress, energy, breakMins, notes ->
                viewModel.submitCheckIn(
                    sleepHours = sleepHours,
                    studyHours = studyHours,
                    stressLevel = stress,
                    energyLevel = energy,
                    breakMinutes = breakMins,
                    personalNotes = notes
                )
                showCheckInDialog = false
            }
        )
    }
}

@Composable
fun ConflictSummaryBanner(
    conflicts: List<AcademicConflict>,
    onNavigateToConflicts: () -> Unit
) {
    if (conflicts.isEmpty()) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = HeatGreen.copy(alpha = 0.1f)),
            border = androidx.compose.foundation.BorderStroke(1.dp, HeatGreen.copy(alpha = 0.3f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = HeatGreen,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Workload & Well-being Balanced",
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "No high-risk academic or recovery collisions detected.",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
        }
    } else {
        val hasHighSeverity = conflicts.any { it.severity == ConflictSeverity.HIGH }
        val bannerBg = if (hasHighSeverity) HeatRed.copy(alpha = 0.12f) else HeatOrange.copy(alpha = 0.12f)
        val bannerBorder = if (hasHighSeverity) HeatRed.copy(alpha = 0.4f) else HeatOrange.copy(alpha = 0.4f)
        val iconColor = if (hasHighSeverity) HeatRed else HeatOrange

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onNavigateToConflicts() },
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = bannerBg),
            border = androidx.compose.foundation.BorderStroke(1.dp, bannerBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${conflicts.size} Detected Collision Warning${if (conflicts.size > 1) "s" else ""}",
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        fontSize = 15.sp
                    )
                    Text(
                        text = conflicts.firstOrNull()?.title ?: "Workload or recovery conflict identified.",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "View Details →",
                    color = PrimaryBlue,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
fun OverviewMetricsCard(
    analysis: WorkloadAnalysisResult?,
    todayCheckIn: WellbeingEntryEntity?,
    onOpenCheckIn: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Dashboard Snapshot",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Pending Workload Metric
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(PrimaryBlueLight)
                        .padding(12.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Schedule, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("7-Day Prep", fontSize = 11.sp, color = TextSecondary)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "%.1f hrs".format(analysis?.total7DayPrepHours ?: 0f),
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = PrimaryBlueDark
                        )
                        Text(
                            text = "${analysis?.upcomingDeadlinesCount ?: 0} deadlines",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                }

                // Check-in Metric
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (todayCheckIn != null) HeatGreen.copy(alpha = 0.1f) else HeatAmber.copy(alpha = 0.15f))
                        .clickable { onOpenCheckIn() }
                        .padding(12.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (todayCheckIn != null) Icons.Default.CheckCircle else Icons.Default.Psychology,
                                contentDescription = null,
                                tint = if (todayCheckIn != null) HeatGreen else HeatAmber,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Today's Check-in", fontSize = 11.sp, color = TextSecondary)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        if (todayCheckIn != null) {
                            Text(
                                text = "Logged",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = HeatGreen
                            )
                            Text(
                                text = "Sleep: %.1fh | Stress: %d/10".format(todayCheckIn.sleepHours, todayCheckIn.stressLevel),
                                fontSize = 10.sp,
                                color = TextSecondary,
                                maxLines = 1
                            )
                        } else {
                            Text(
                                text = "Pending",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = HeatAmber
                            )
                            Text(
                                text = "Tap to submit today",
                                fontSize = 10.sp,
                                color = PrimaryBlue,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WorkloadTimelineCard(
    analysis: WorkloadAnalysisResult?,
    onUpdateTargetHours: (Float?) -> Unit
) {
    var showCapacityDialog by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "7-Day Workload Timeline",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = TextPrimary
                    )
                    Text(
                        text = "Estimated preparation hours due by date",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
                TextButton(onClick = { showCapacityDialog = true }) {
                    Text(
                        text = if (analysis?.availableStudyHoursPerDay != null) "Cap: %.1fh/day".format(analysis.availableStudyHoursPerDay) else "Set Cap",
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (analysis == null || analysis.dailyWorkloads.isEmpty()) {
                Text(
                    text = "No upcoming deadlines recorded.",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            } else {
                val maxHours = (analysis.dailyWorkloads.maxOfOrNull { it.estimatedHours } ?: 8.0f).coerceAtLeast(6.0f)

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    analysis.dailyWorkloads.forEach { day ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = day.dateLabel,
                                fontSize = 11.sp,
                                color = TextSecondary,
                                modifier = Modifier.width(75.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(18.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(BorderLight)
                            ) {
                                val progress = (day.estimatedHours / maxHours).coerceIn(0f, 1f)
                                val barColor = when {
                                    day.isOverloaded -> HeatRed
                                    day.estimatedHours >= 6.0f -> HeatOrange
                                    day.estimatedHours > 0f -> PrimaryBlue
                                    else -> Color.Transparent
                                }
                                if (progress > 0f) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(progress)
                                            .fillMaxSize()
                                            .background(barColor)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "%.1fh".format(day.estimatedHours),
                                fontSize = 11.sp,
                                fontWeight = if (day.isOverloaded) FontWeight.Bold else FontWeight.Normal,
                                color = if (day.isOverloaded) HeatRed else TextPrimary,
                                modifier = Modifier.width(40.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCapacityDialog) {
        var capText by remember { mutableStateOf((analysis?.availableStudyHoursPerDay ?: 6.0f).toString()) }
        AlertDialog(
            onDismissRequest = { showCapacityDialog = false },
            title = { Text("Set Target Daily Capacity") },
            text = {
                Column {
                    Text("Enter your target maximum available study prep hours per day (e.g. 6.0 hrs):", fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = capText,
                        onValueChange = { capText = it },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val floatVal = capText.toFloatOrNull()
                    if (floatVal != null && floatVal > 0f) {
                        onUpdateTargetHours(floatVal)
                    }
                    showCapacityDialog = false
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCapacityDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun UpcomingDeadlinesPreviewCard(
    events: List<AcademicEventEntity>,
    onNavigateToPlanner: () -> Unit,
    onToggleComplete: (AcademicEventEntity) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Upcoming Deadlines",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = TextPrimary
                )
                TextButton(onClick = onNavigateToPlanner) {
                    Text("View All (${events.size})", fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (events.isEmpty()) {
                Text(
                    text = "No pending academic tasks scheduled.",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    events.forEach { event ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(BackgroundLight)
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = event.isCompleted,
                                onCheckedChange = { onToggleComplete(event) },
                                colors = CheckboxDefaults.colors(checkedColor = PrimaryBlue)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = event.title,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${event.subject} • ${event.eventType} • Due ${event.dueDate}",
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                            }
                            PriorityBadge(priority = event.priority)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PlannerFilterBar(
    categoryFilter: String,
    statusFilter: String,
    sortOrder: String,
    onCategorySelected: (String) -> Unit,
    onStatusSelected: (String) -> Unit,
    onSortSelected: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Category Chips
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val categories = listOf("All", "Assignment", "Examination", "Project", "Presentation", "Other")
            items(categories) { cat ->
                FilterChip(
                    selected = categoryFilter.equals(cat, ignoreCase = true),
                    onClick = { onCategorySelected(cat) },
                    label = { Text(cat, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PrimaryBlue,
                        selectedLabelColor = SurfaceWhite
                    )
                )
            }
        }

        // Status & Sort Selector Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("All", "Pending", "Completed", "Overdue").forEach { status ->
                    val isSelected = statusFilter.equals(status, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) PrimaryBlue else BorderLight)
                            .clickable { onStatusSelected(status) }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = status,
                            fontSize = 11.sp,
                            color = if (isSelected) SurfaceWhite else TextSecondary,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            // Sort Order Toggle
            var showSortMenu by remember { mutableStateOf(false) }
            Box {
                IconButton(onClick = { showSortMenu = true }) {
                    Icon(imageVector = Icons.Default.Sort, contentDescription = "Sort", tint = PrimaryBlue)
                }
                DropdownMenu(
                    expanded = showSortMenu,
                    onDismissRequest = { showSortMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Sort by Deadline") },
                        onClick = { onSortSelected("Deadline"); showSortMenu = false }
                    )
                    DropdownMenuItem(
                        text = { Text("Sort by Priority") },
                        onClick = { onSortSelected("Priority"); showSortMenu = false }
                    )
                    DropdownMenuItem(
                        text = { Text("Sort by Title") },
                        onClick = { onSortSelected("Title"); showSortMenu = false }
                    )
                }
            }
        }
    }
}

@Composable
fun AcademicEventItemCard(
    event: AcademicEventEntity,
    onToggleComplete: (AcademicEventEntity) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val isOverdue = !event.isCompleted && try {
        LocalDate.parse(event.dueDate, DateTimeFormatter.ISO_LOCAL_DATE).isBefore(LocalDate.now())
    } catch (e: Exception) {
        false
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = event.isCompleted,
                    onCheckedChange = { onToggleComplete(event) },
                    colors = CheckboxDefaults.colors(checkedColor = PrimaryBlue)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = event.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = if (event.isCompleted) TextSecondary else TextPrimary
                    )
                    Text(
                        text = "${event.subject} • ${event.eventType}",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
                PriorityBadge(priority = event.priority)
            }

            if (!event.description.isNull_or_blank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = event.description ?: "",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 40.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 40.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Event,
                        contentDescription = null,
                        tint = if (isOverdue) HeatRed else TextSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Due: ${event.dueDate}${if (!event.dueTime.isNull_or_blank()) " at ${event.dueTime}" else ""}",
                        fontSize = 11.sp,
                        color = if (isOverdue) HeatRed else TextSecondary,
                        fontWeight = if (isOverdue) FontWeight.Bold else FontWeight.Normal
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Est: %.1fh".format(event.estimatedPrepHours),
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }

                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.size(28.dp)) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit", tint = PrimaryBlue, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = HeatRed, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

private fun String?.isNull_or_blank(): Boolean = this == null || this.trim().isEmpty()

@Composable
fun WellbeingTodayCard(
    todayCheckIn: WellbeingEntryEntity?,
    onOpenCheckIn: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Today's Well-being Check-In",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = TextPrimary
                    )
                    Text(
                        text = "Voluntary self-report for workload collision detection",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
                Button(
                    onClick = onOpenCheckIn,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Text(if (todayCheckIn != null) "Edit Check-In" else "Check In", fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (todayCheckIn != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatBox("Sleep", "%.1fh".format(todayCheckIn.sleepHours), Icons.Default.NightlightRound, PrimaryBlue, Modifier.weight(1f))
                    StatBox("Study", "%.1fh".format(todayCheckIn.studyHours), Icons.Default.Schedule, HeatGreen, Modifier.weight(1f))
                    StatBox("Stress", "${todayCheckIn.stressLevel}/10", Icons.Default.Psychology, if (todayCheckIn.stressLevel >= 7) HeatRed else HeatAmber, Modifier.weight(1f))
                    StatBox("Energy", "${todayCheckIn.energyLevel}/10", Icons.Default.Speed, if (todayCheckIn.energyLevel <= 4) HeatOrange else HeatGreen, Modifier.weight(1f))
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(BackgroundLight)
                        .padding(12.dp)
                ) {
                    Text(
                        text = "No check-in recorded for today. Submit a voluntary 1-minute check-in to track sleep and stress trends.",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun WellbeingTrendsCard(recentCheckIns: List<WellbeingEntryEntity>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Recent Well-being Trends (7 Days)",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (recentCheckIns.isEmpty()) {
                Text(
                    text = "No historical check-in records available.",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    recentCheckIns.forEach { entry ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(BackgroundLight)
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = entry.date, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("Sleep: %.1fh".format(entry.sleepHours), fontSize = 11.sp, color = TextSecondary)
                                Text("Stress: ${entry.stressLevel}/10", fontSize = 11.sp, color = if (entry.stressLevel >= 7) HeatRed else TextSecondary)
                                Text("Energy: ${entry.energyLevel}/10", fontSize = 11.sp, color = if (entry.energyLevel <= 4) HeatOrange else TextSecondary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ConflictDetailCard(conflict: AcademicConflict) {
    val (badgeBg, badgeText, borderColor) = when (conflict.severity) {
        ConflictSeverity.HIGH -> Triple(HeatRed.copy(alpha = 0.15f), HeatRed, HeatRed.copy(alpha = 0.4f))
        ConflictSeverity.MODERATE -> Triple(HeatOrange.copy(alpha = 0.15f), HeatOrange, HeatOrange.copy(alpha = 0.4f))
        ConflictSeverity.LOW -> Triple(HeatGreen.copy(alpha = 0.15f), HeatGreen, HeatGreen.copy(alpha = 0.4f))
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = androidx.compose.foundation.BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = conflict.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(badgeBg)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = conflict.severity.name,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeText
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(text = conflict.explanation, fontSize = 13.sp, color = TextSecondary)

            if (conflict.contributingFactors.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text("Contributing Factors:", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = TextPrimary)
                conflict.contributingFactors.forEach { factor ->
                    Text("• $factor", fontSize = 12.sp, color = TextSecondary)
                }
            }

            if (conflict.suggestedActions.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text("Suggested Actions:", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = PrimaryBlue)
                conflict.suggestedActions.forEach { action ->
                    Text("→ $action", fontSize = 12.sp, color = TextPrimary)
                }
            }
        }
    }
}

@Composable
fun PriorityBadge(priority: String) {
    val (bg, color) = when (priority.lowercase()) {
        "high" -> Pair(HeatRed.copy(alpha = 0.15f), HeatRed)
        "low" -> Pair(HeatGreen.copy(alpha = 0.15f), HeatGreen)
        else -> Pair(HeatAmber.copy(alpha = 0.2f), HeatOrange)
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(text = priority, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
fun StatBox(label: String, value: String, icon: ImageVector, tint: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(BackgroundLight)
            .padding(8.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = value, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TextPrimary)
            Text(text = label, fontSize = 10.sp, color = TextSecondary)
        }
    }
}

@Composable
fun EmptyStateCard(
    title: String,
    description: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Assignment,
                contentDescription = null,
                tint = PrimaryBlue,
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = description, fontSize = 12.sp, color = TextSecondary, modifier = Modifier.padding(horizontal = 16.dp))
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onAction,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Text(actionLabel)
                }
            }
        }
    }
}

@Composable
fun AddEditEventDialog(
    initialEvent: AcademicEventEntity?,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        subject: String,
        category: String,
        description: String?,
        dateStr: String,
        timeStr: String?,
        timestamp: Long,
        prepHours: Float,
        priority: String
    ) -> Unit
) {
    var title by remember { mutableStateOf(initialEvent?.title ?: "") }
    var subject by remember { mutableStateOf(initialEvent?.subject ?: "") }
    var category by remember { mutableStateOf(initialEvent?.eventType ?: "Assignment") }
    var description by remember { mutableStateOf(initialEvent?.description ?: "") }
    var dueDate by remember { mutableStateOf(initialEvent?.dueDate ?: LocalDate.now().plusDays(2).format(DateTimeFormatter.ISO_LOCAL_DATE)) }
    var dueTime by remember { mutableStateOf(initialEvent?.dueTime ?: "17:00") }
    var prepHoursText by remember { mutableStateOf((initialEvent?.estimatedPrepHours ?: 3.0f).toString()) }
    var priority by remember { mutableStateOf(initialEvent?.priority ?: "Medium") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialEvent != null) "Edit Academic Event" else "Add Academic Event") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title (e.g. Midterm Exam)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("Subject (e.g. Computer Science)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = category,
                        onValueChange = { category = it },
                        label = { Text("Category") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = priority,
                        onValueChange = { priority = it },
                        label = { Text("Priority") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dueDate,
                        onValueChange = { dueDate = it },
                        label = { Text("Due Date (YYYY-MM-DD)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = dueTime,
                        onValueChange = { dueTime = it },
                        label = { Text("Due Time (HH:mm)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = prepHoursText,
                    onValueChange = { prepHoursText = it },
                    label = { Text("Estimated Prep Hours") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description (Optional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank() && subject.isNotBlank()) {
                        val prepVal = prepHoursText.toFloatOrNull() ?: 2.0f
                        val timestamp = try {
                            LocalDate.parse(dueDate, DateTimeFormatter.ISO_LOCAL_DATE)
                                .atStartOfDay(ZoneId.systemDefault())
                                .toInstant()
                                .toEpochMilli()
                        } catch (e: Exception) {
                            System.currentTimeMillis() + 86400000L
                        }
                        onSave(title, subject, category, description, dueDate, dueTime, timestamp, prepVal, priority)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun DailyCheckInDialog(
    existingCheckIn: WellbeingEntryEntity?,
    onDismiss: () -> Unit,
    onSubmit: (
        sleepHours: Float,
        studyHours: Float,
        stressLevel: Int,
        energyLevel: Int,
        breakMinutes: Int,
        personalNotes: String?
    ) -> Unit
) {
    var sleepText by remember { mutableStateOf((existingCheckIn?.sleepHours ?: 7.5f).toString()) }
    var studyText by remember { mutableStateOf((existingCheckIn?.studyHours ?: 4.0f).toString()) }
    var stressLevel by remember { mutableFloatStateOf((existingCheckIn?.stressLevel ?: 5).toFloat()) }
    var energyLevel by remember { mutableFloatStateOf((existingCheckIn?.energyLevel ?: 6).toFloat()) }
    var breakText by remember { mutableStateOf((existingCheckIn?.breakMinutes ?: 30).toString()) }
    var notes by remember { mutableStateOf(existingCheckIn?.personalNotes ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Voluntary Daily Check-In") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Your voluntary responses help detect workload and recovery collisions.", fontSize = 11.sp, color = TextSecondary)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = sleepText,
                        onValueChange = { sleepText = it },
                        label = { Text("Sleep (Hours)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = studyText,
                        onValueChange = { studyText = it },
                        label = { Text("Study (Hours)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }

                Text("Self-Reported Stress (1 = Very Low, 10 = Extremely High): ${stressLevel.toInt()}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Slider(
                    value = stressLevel,
                    onValueChange = { stressLevel = it },
                    valueRange = 1f..10f,
                    steps = 8
                )

                Text("Self-Reported Energy (1 = Exhausted, 10 = Highly Energetic): ${energyLevel.toInt()}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Slider(
                    value = energyLevel,
                    onValueChange = { energyLevel = it },
                    valueRange = 1f..10f,
                    steps = 8
                )

                OutlinedTextField(
                    value = breakText,
                    onValueChange = { breakText = it },
                    label = { Text("Rest Break Duration (Minutes)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Personal Notes (Optional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val sleep = sleepText.toFloatOrNull() ?: 7.0f
                    val study = studyText.toFloatOrNull() ?: 4.0f
                    val breakMins = breakText.toIntOrNull() ?: 30
                    onSubmit(sleep, study, stressLevel.toInt(), energyLevel.toInt(), breakMins, notes)
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) {
                Text("Submit Check-In")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
