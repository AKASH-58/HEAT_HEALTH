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
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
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
import com.heathealth.app.util.WorkloadStatus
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

    var selectedTabIndex by remember { mutableIntStateOf(0) } // 0: Detector, 1: Collisions, 2: Timeline, 3: Well-being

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
                            text = "Academic Workload Analysis",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = SurfaceWhite
                        )
                        Text(
                            text = "Workload Planner & Busy-Day Detector",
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
                actions = {
                    IconButton(onClick = { viewModel.refreshAnalysis() }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh Analysis",
                            tint = SurfaceWhite
                        )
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
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Academic Task")
            }
        },
        containerColor = BackgroundLight
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Main Navigation Tab Row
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
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Collisions", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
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
                Tab(
                    selected = selectedTabIndex == 2,
                    onClick = { selectedTabIndex = 2 },
                    text = { Text("Timeline", fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
                )
                Tab(
                    selected = selectedTabIndex == 3,
                    onClick = { selectedTabIndex = 3 },
                    text = { Text("Well-being", fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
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
                        // Workload Status Banner
                        item {
                            WorkloadStatusBanner(
                                analysis = uiState.workloadAnalysis,
                                conflictsCount = uiState.conflicts.size
                            )
                        }

                        // Overview Metrics
                        item {
                            OverviewMetricsCard(
                                analysis = uiState.workloadAnalysis,
                                conflictsCount = uiState.conflicts.size,
                                todayCheckIn = uiState.todayCheckIn,
                                onOpenCheckIn = { showCheckInDialog = true }
                            )
                        }

                        // Weekly Workload Bar Chart Visualization
                        item {
                            WorkloadTimelineCard(
                                analysis = uiState.workloadAnalysis,
                                onUpdateTargetHours = { viewModel.setAvailableStudyHours(it) }
                            )
                        }

                        // Busy-Days Identification Section
                        item {
                            BusyDaysCard(analysis = uiState.workloadAnalysis)
                        }

                        // Conflict Summary Banner
                        item {
                            ConflictSummaryBanner(
                                conflicts = uiState.conflicts,
                                onNavigateToConflicts = { selectedTabIndex = 1 }
                            )
                        }

                        // Workload Breakdown & Top Contributor
                        item {
                            WorkloadBreakdownCard(analysis = uiState.workloadAnalysis)
                        }

                        // Calculation Explanation Notice
                        item {
                            CalculationExplanationCard(explanation = uiState.workloadAnalysis?.calculationExplanation ?: "")
                        }

                        // Upcoming Academic Responsibilities Preview
                        item {
                            UpcomingDeadlinesPreviewCard(
                                events = uiState.events.filter { !it.isCompleted }.take(5),
                                onNavigateToPlanner = { selectedTabIndex = 2 },
                                onToggleComplete = { viewModel.toggleCompletion(it) }
                            )
                        }
                    }
                    1 -> {
                        // Collisions & Risk Section
                        if (uiState.conflicts.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    title = "No Academic–Well-being Collisions",
                                    description = "Your academic schedule and self-reported well-being indicators are currently in optimal balance. Keep up the great work!",
                                    actionLabel = "View Academic Timeline",
                                    onAction = { selectedTabIndex = 2 }
                                )
                            }
                        } else {
                            item {
                                Text(
                                    text = "Detected Workload & Recovery Collisions (${uiState.conflicts.size})",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = TextPrimary
                                )
                            }
                            items(uiState.conflicts, key = { it.id }) { conflict ->
                                CollisionDetailCard(
                                    conflict = conflict,
                                    onNavigateToRelatedEvent = { _ ->
                                        viewModel.setCategoryFilter("All")
                                        viewModel.setStatusFilter("All")
                                        selectedTabIndex = 2
                                    }
                                )
                            }
                        }
                    }
                    2 -> {
                        // Academic Timeline & Schedule Section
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
                                    description = "Tap the '+' button to add assignments, examinations, laboratory submissions, or projects.",
                                    onAction = { showAddEventDialog = true },
                                    actionLabel = "Add Academic Event"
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
                    3 -> {
                        // Well-being & Recovery Tracker Section
                        item {
                            WellbeingTodayCard(
                                todayCheckIn = uiState.todayCheckIn,
                                onOpenCheckIn = { showCheckInDialog = true }
                            )
                        }
                        item {
                            CapacitySettingCard(
                                availableStudyHours = uiState.availableStudyHoursPerDay,
                                onUpdateTargetHours = { viewModel.setAvailableStudyHours(it) }
                            )
                        }
                        item {
                            WellbeingTrendsCard(
                                recentCheckIns = uiState.recentCheckIns
                            )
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
fun WorkloadStatusBanner(
    analysis: WorkloadAnalysisResult?,
    conflictsCount: Int
) {
    val status = analysis?.overallWorkloadStatus ?: WorkloadStatus.BALANCED

    val (bgColor, borderColor, icon, statusText, description) = when (status) {
        WorkloadStatus.OVERLOADED -> Tuple5(
            HeatRed.copy(alpha = 0.12f),
            HeatRed.copy(alpha = 0.4f),
            Icons.Default.Warning,
            "HIGH WORKLOAD OVERLOAD",
            "Heavy academic pressure with overloaded preparation hours and ${conflictsCount} active collision risk(s)."
        )
        WorkloadStatus.HEAVY -> Tuple5(
            HeatOrange.copy(alpha = 0.12f),
            HeatOrange.copy(alpha = 0.4f),
            Icons.Default.Warning,
            "HEAVY ACADEMIC PERIOD",
            "Multiple upcoming deadlines with high preparation requirements. Pace study time carefully."
        )
        WorkloadStatus.BALANCED -> Tuple5(
            HeatGreen.copy(alpha = 0.1f),
            HeatGreen.copy(alpha = 0.3f),
            Icons.Default.CheckCircle,
            "BALANCED WORKLOAD",
            "Academic schedule and estimated study hours are well managed within daily capacity."
        )
        WorkloadStatus.LIGHT -> Tuple5(
            PrimaryBlue.copy(alpha = 0.1f),
            PrimaryBlue.copy(alpha = 0.3f),
            Icons.Default.Info,
            "LIGHT ACADEMIC LOAD",
            "Low upcoming deadline pressure. Great time to plan ahead or take recovery rest."
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = androidx.compose.foundation.BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (status == WorkloadStatus.OVERLOADED) HeatRed else if (status == WorkloadStatus.HEAVY) HeatOrange else HeatGreen,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = statusText,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
        }
    }
}

private data class Tuple5<A, B, C, D, E>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D,
    val fifth: E
)

@Composable
fun OverviewMetricsCard(
    analysis: WorkloadAnalysisResult?,
    conflictsCount: Int,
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
                text = "Workload Overview",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricBox(
                    label = "Deadlines",
                    value = "${analysis?.upcomingDeadlinesCount ?: 0}",
                    subtext = "Next 7 days",
                    icon = Icons.Default.Event,
                    tint = PrimaryBlue,
                    modifier = Modifier.weight(1f)
                )

                MetricBox(
                    label = "Busy Days",
                    value = "${analysis?.busyDaysCount ?: 0}",
                    subtext = "${conflictsCount} risk(s)",
                    icon = Icons.Default.Warning,
                    tint = if ((analysis?.busyDaysCount ?: 0) > 0 || conflictsCount > 0) HeatOrange else HeatGreen,
                    modifier = Modifier.weight(1f)
                )

                MetricBox(
                    label = "7-Day Prep",
                    value = "%.1fh".format(analysis?.total7DayPrepHours ?: 0f),
                    subtext = "Est. total",
                    icon = Icons.Default.Schedule,
                    tint = PrimaryBlueDark,
                    modifier = Modifier.weight(1f)
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (todayCheckIn != null) HeatGreen.copy(alpha = 0.1f) else HeatAmber.copy(alpha = 0.15f))
                        .clickable { onOpenCheckIn() }
                        .padding(10.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Icon(
                            imageVector = if (todayCheckIn != null) Icons.Default.CheckCircle else Icons.Default.Psychology,
                            contentDescription = null,
                            tint = if (todayCheckIn != null) HeatGreen else HeatAmber,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (todayCheckIn != null) "Logged" else "Pending",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = if (todayCheckIn != null) HeatGreen else HeatAmber
                        )
                        Text(
                            text = "Check-in",
                            fontSize = 10.sp,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MetricBox(
    label: String,
    value: String,
    subtext: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(BackgroundLight)
            .padding(10.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextPrimary)
            Text(text = label, fontSize = 10.sp, color = TextSecondary)
            if (subtext.isNotBlank()) {
                Text(text = subtext, fontSize = 9.sp, color = TextSecondary.copy(alpha = 0.8f), maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                        text = "7-Day Workload Visualization",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = TextPrimary
                    )
                    Text(
                        text = "Estimated prep hours vs daily study capacity limit",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
                TextButton(onClick = { showCapacityDialog = true }) {
                    Text(
                        text = if (analysis?.availableStudyHoursPerDay != null) "Cap: %.1fh/day".format(analysis.availableStudyHoursPerDay) else "Set Cap",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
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
                                modifier = Modifier.width(80.dp)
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
                                    day.isBusyDay -> HeatOrange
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
                                fontWeight = if (day.isOverloaded || day.isBusyDay) FontWeight.Bold else FontWeight.Normal,
                                color = if (day.isOverloaded) HeatRed else if (day.isBusyDay) HeatOrange else TextPrimary,
                                modifier = Modifier.width(42.dp)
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
                    Text("Enter your target maximum study prep hours per day (e.g. 6.0 hrs):", fontSize = 12.sp)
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
fun BusyDaysCard(analysis: WorkloadAnalysisResult?) {
    val busyDays = analysis?.dailyWorkloads?.filter { it.isBusyDay } ?: emptyList()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = HeatOrange, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Busy-Day Identification (${busyDays.size})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = TextPrimary
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Upcoming days with high preparation demand or multiple approaching deadlines",
                fontSize = 11.sp,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (busyDays.isEmpty()) {
                Text(
                    text = "No high-demand busy days identified in the upcoming 7 days.",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    busyDays.forEach { day ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(HeatOrange.copy(alpha = 0.1f))
                                .border(1.dp, HeatOrange.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${day.dateLabel} (${day.date})",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "%.1f prep hrs • %d task%s".format(day.estimatedHours, day.pendingEventCount, if (day.pendingEventCount > 1) "s" else ""),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = HeatOrange
                                    )
                                }
                                if (!day.busyReason.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Why busy: ${day.busyReason}",
                                        fontSize = 11.sp,
                                        color = TextSecondary
                                    )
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
fun WorkloadBreakdownCard(analysis: WorkloadAnalysisResult?) {
    val breakdown = analysis?.categoryBreakdown ?: emptyList()
    val topContributor = analysis?.topWorkloadContributor

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Workload Breakdown by Task Category",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Preparation hours distribution by academic event type",
                fontSize = 11.sp,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (breakdown.isEmpty()) {
                Text(
                    text = "No category workload breakdown available.",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            } else {
                val maxPrepHours = breakdown.maxOfOrNull { it.totalPrepHours } ?: 1.0f

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    breakdown.forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.eventType,
                                fontSize = 12.sp,
                                color = TextPrimary,
                                modifier = Modifier.width(130.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(14.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(BorderLight)
                            ) {
                                val progress = if (maxPrepHours > 0f) (item.totalPrepHours / maxPrepHours).coerceIn(0f, 1f) else 0f
                                if (progress > 0f) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(progress)
                                            .fillMaxSize()
                                            .background(PrimaryBlue)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "%.1fh (%d)".format(item.totalPrepHours, item.taskCount),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextSecondary,
                                modifier = Modifier.width(65.dp)
                            )
                        }
                    }
                }
            }

            if (topContributor != null) {
                Spacer(modifier = Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(PrimaryBlueLight)
                        .padding(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Star, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Top Workload Contributor:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PrimaryBlueDark)
                            Text(
                                text = "${topContributor.title} (${topContributor.subject}) • Due ${topContributor.dueDate} (%.1fh prep)".format(topContributor.estimatedPrepHours),
                                fontSize = 12.sp,
                                color = TextPrimary,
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
fun CalculationExplanationCard(explanation: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = PrimaryBlueLight),
        border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryBlue.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = explanation,
                fontSize = 11.sp,
                color = TextSecondary,
                lineHeight = 16.sp
            )
        }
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
            colors = CardDefaults.cardColors(containerColor = HeatGreen.copy(alpha = 0.08f)),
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
                        text = "No Collision Warnings Detected",
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "Academic workload and recovery indicators are aligned.",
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
                        text = conflicts.firstOrNull()?.title ?: "Workload or well-being risk detected.",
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
                    text = "Upcoming Academic Responsibilities",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = TextPrimary
                )
                TextButton(onClick = onNavigateToPlanner) {
                    Text("View Timeline →", fontSize = 12.sp)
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
                                    text = "${event.subject} • ${event.eventType} • Due ${event.dueDate} (${if (event.estimatedPrepHours > 0f) "%.1fh prep".format(event.estimatedPrepHours) else "No prep set"})",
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
fun CollisionDetailCard(
    conflict: AcademicConflict,
    onNavigateToRelatedEvent: (AcademicEventEntity) -> Unit
) {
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
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${conflict.severity.name} SEVERITY",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeText
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = conflict.explanation,
                fontSize = 13.sp,
                color = TextSecondary,
                lineHeight = 18.sp
            )

            // Relevant Academic Events Section
            if (conflict.relevantEvents.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Relevant Academic Events:",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(conflict.relevantEvents) { event ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(PrimaryBlueLight)
                                .clickable { onNavigateToRelatedEvent(event) }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${event.title} (${event.dueDate})",
                                fontSize = 11.sp,
                                color = PrimaryBlueDark,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Related Well-being Factors Section
            if (conflict.wellBeingFactors.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Related Well-being Factors:",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = HeatOrange
                )
                conflict.wellBeingFactors.forEach { factor ->
                    Row(
                        modifier = Modifier.padding(top = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.Psychology, contentDescription = null, tint = HeatOrange, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = factor, fontSize = 12.sp, color = TextSecondary)
                    }
                }
            }

            // Contributing Factors Section
            if (conflict.contributingFactors.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Contributing Academic Factors:",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = TextPrimary
                )
                conflict.contributingFactors.forEach { factor ->
                    Text("• $factor", fontSize = 12.sp, color = TextSecondary, modifier = Modifier.padding(start = 4.dp, top = 2.dp))
                }
            }

            // Practical Recommended Actions Section
            if (conflict.suggestedActions.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(PrimaryBlueLight.copy(alpha = 0.5f))
                        .padding(10.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Lightbulb, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Recommended Action Plan",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = PrimaryBlueDark
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        conflict.suggestedActions.forEach { action ->
                            Text(
                                text = "→ $action",
                                fontSize = 11.sp,
                                color = TextPrimary,
                                modifier = Modifier.padding(bottom = 3.dp)
                            )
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
        // Category Chips Row
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val categories = listOf("All", "Assignment", "Examination", "Laboratory Submission", "Project", "Presentation", "Other")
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

            // Sort Order Dropdown Menu
            var showSortMenu by remember { mutableStateOf(false) }
            Box {
                IconButton(onClick = { showSortMenu = true }) {
                    Icon(imageVector = Icons.Default.Sort, contentDescription = "Sort Options", tint = PrimaryBlue)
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
                        text = { Text("Sort by Prep Hours") },
                        onClick = { onSortSelected("Prep Time"); showSortMenu = false }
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

    val categoryIcon = when (event.eventType.lowercase()) {
        "examination", "exam" -> Icons.Default.School
        "laboratory submission", "lab" -> Icons.Default.Science
        "project" -> Icons.Default.Assignment
        else -> Icons.Default.Event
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
                Icon(
                    imageVector = categoryIcon,
                    contentDescription = null,
                    tint = PrimaryBlue,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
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

            if (!event.description.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = event.description,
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
                        text = "Due: ${event.dueDate}${if (!event.dueTime.isNullOrBlank()) " at ${event.dueTime}" else ""}",
                        fontSize = 11.sp,
                        color = if (isOverdue) HeatRed else TextSecondary,
                        fontWeight = if (isOverdue) FontWeight.Bold else FontWeight.Normal
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (event.estimatedPrepHours > 0f) "Est: %.1fh".format(event.estimatedPrepHours) else "Prep: Not set",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }

                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.size(28.dp)) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit Event", tint = PrimaryBlue, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete Event", tint = HeatRed, modifier = Modifier.size(18.dp))
                    }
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
                        text = "Voluntary report for sleep, stress & recovery analysis",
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
                    StatBox("Sleep", "%.1fh".format(todayCheckIn.sleepHours), Icons.Default.Bedtime, PrimaryBlue, Modifier.weight(1f))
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
                        text = "No check-in recorded for today. Submit a 1-minute check-in to track sleep and stress metrics.",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun CapacitySettingCard(
    availableStudyHours: Float?,
    onUpdateTargetHours: (Float?) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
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
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Daily Study Capacity Target",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = TextPrimary
                )
                Text(
                    text = if (availableStudyHours != null) "Current target: %.1f hours/day".format(availableStudyHours) else "No capacity limit set",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
            OutlinedButton(onClick = { showDialog = true }) {
                Text("Adjust Limit")
            }
        }
    }

    if (showDialog) {
        var capText by remember { mutableStateOf((availableStudyHours ?: 6.0f).toString()) }
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Target Daily Study Capacity") },
            text = {
                Column {
                    Text("Enter maximum prep hours you can dedicate per day:", fontSize = 12.sp)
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
                    showDialog = false
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Cancel")
                }
            }
        )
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
                        label = { Text("Priority (Low/Medium/High)") },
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
                    label = { Text("Estimated Prep Hours (e.g. 4.0)") },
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
                        val prepVal = prepHoursText.toFloatOrNull() ?: 0.0f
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
                Text("Your responses are strictly stored locally to calculate workload and recovery collisions.", fontSize = 11.sp, color = TextSecondary)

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

                Text("Self-Reported Stress (1 = Very Low, 10 = High): ${stressLevel.toInt()}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Slider(
                    value = stressLevel,
                    onValueChange = { stressLevel = it },
                    valueRange = 1f..10f,
                    steps = 8
                )

                Text("Self-Reported Energy (1 = Low, 10 = High): ${energyLevel.toInt()}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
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
