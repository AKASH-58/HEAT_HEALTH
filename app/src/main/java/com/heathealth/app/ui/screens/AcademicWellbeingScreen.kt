package com.heathealth.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Thermostat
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
import com.heathealth.app.data.model.RiskLevel
import com.heathealth.app.ui.components.HeatHealthCard
import com.heathealth.app.ui.theme.HeatHealthTheme
import com.heathealth.app.ui.theme.withTabularNums
import com.heathealth.app.util.AcademicConflict
import com.heathealth.app.util.ConflictSeverity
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
    val colors = HeatHealthTheme.colors
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var showAddEventDialog by remember { mutableStateOf(false) }
    var editingEvent by remember { mutableStateOf<AcademicEventEntity?>(null) }
    var eventToDelete by remember { mutableStateOf<AcademicEventEntity?>(null) }
    var showCheckInDialog by remember { mutableStateOf(false) }

    var selectedTabIndex by remember { mutableIntStateOf(0) }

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
                            text = "Academic & Heat Collision",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "Deadline Overlaps & Recovery Planner",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary
                        )
                    }
                },
                navigationIcon = {
                    if (onNavigateBack != null) {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = colors.brandPrimary
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.refreshAnalysis() }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh Analysis",
                            tint = colors.brandPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.surface)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddEventDialog = true },
                containerColor = colors.brandPrimary,
                contentColor = colors.onBrandPrimary,
                shape = CircleShape
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Academic Task")
            }
        },
        containerColor = colors.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            TabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = colors.surface,
                contentColor = colors.brandPrimary,
                indicator = { tabPositions ->
                    if (selectedTabIndex < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                            color = colors.brandPrimary
                        )
                    }
                }
            ) {
                Tab(
                    selected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0 },
                    text = { Text("Overview", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1) }
                )
                Tab(
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Collisions", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                            if (uiState.conflicts.isNotEmpty()) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(if (uiState.conflicts.any { it.severity == ConflictSeverity.HIGH }) colors.statusDanger else colors.statusWarning),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${uiState.conflicts.size}",
                                        color = Color.White,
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
                    text = { Text("Timeline", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1) }
                )
                Tab(
                    selected = selectedTabIndex == 3,
                    onClick = { selectedTabIndex = 3 },
                    text = { Text("Well-being", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1) }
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
                            WorkloadStatusBanner(
                                analysis = uiState.workloadAnalysis,
                                conflictsCount = uiState.conflicts.size
                            )
                        }
                        item {
                            OverviewMetricsCard(
                                analysis = uiState.workloadAnalysis,
                                conflictsCount = uiState.conflicts.size,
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
                            BusyDaysCard(analysis = uiState.workloadAnalysis)
                        }
                        item {
                            ConflictSummaryBanner(
                                conflicts = uiState.conflicts,
                                onNavigateToConflicts = { selectedTabIndex = 1 }
                            )
                        }
                        item {
                            WorkloadBreakdownCard(analysis = uiState.workloadAnalysis)
                        }
                        item {
                            CalculationExplanationCard(explanation = uiState.workloadAnalysis?.calculationExplanation ?: "")
                        }
                        item {
                            UpcomingDeadlinesPreviewCard(
                                events = uiState.events.filter { !it.isCompleted }.take(5),
                                onNavigateToPlanner = { selectedTabIndex = 2 },
                                onToggleComplete = { viewModel.toggleCompletion(it) }
                            )
                        }
                    }
                    1 -> {
                        if (uiState.conflicts.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    title = "No Academic & Heat Collisions",
                                    description = "Your exam deadlines, study capacity, and forecast heat windows are currently balanced.",
                                    actionLabel = "View Academic Timeline",
                                    onAction = { selectedTabIndex = 2 }
                                )
                            }
                        } else {
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "Collision Timeline (${uiState.conflicts.size})",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = "Overlaps between academic deadlines, recovery capacity, and peak heat windows",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textSecondary
                                    )
                                }
                            }
                            items(uiState.conflicts, key = { it.id }) { conflict ->
                                CollisionDetailCard(
                                    conflict = conflict,
                                    forecastedPeakTempC = uiState.forecastedPeakTempC,
                                    peakHeatWindow = uiState.peakHeatWindow,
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
                                    description = "Tap '+' to add exams, assignments, lab submissions, or projects.",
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
                            WellbeingTrendsCard(recentCheckIns = uiState.recentCheckIns)
                        }
                    }
                }
            }
        }
    }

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
                    colors = ButtonDefaults.textButtonColors(contentColor = colors.statusDanger)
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CollisionDetailCard(
    conflict: AcademicConflict,
    forecastedPeakTempC: Int? = null,
    peakHeatWindow: String = "12:00 – 16:00",
    onNavigateToRelatedEvent: (AcademicEventEntity) -> Unit
) {
    val colors = HeatHealthTheme.colors
    val riskLevel = when (conflict.severity) {
        ConflictSeverity.HIGH -> RiskLevel.VERY_HIGH
        ConflictSeverity.MODERATE -> RiskLevel.HIGH
        ConflictSeverity.LOW -> RiskLevel.LOW
    }
    val palette = colors.riskPalette(riskLevel)
    var actionsExpanded by remember { mutableStateOf(true) }

    val dateRangeWindow = remember(conflict, peakHeatWindow) {
        val dates = conflict.relevantEvents.map { it.dueDate }.distinct().sorted()
        val dateStr = when {
            dates.isEmpty() -> "Upcoming 7 days"
            dates.size == 1 -> dates.first()
            else -> "${dates.first()} – ${dates.last()}"
        }
        "$dateStr • $peakHeatWindow"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Vertical Timeline Rail & Node
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .width(20.dp)
                .fillMaxHeight()
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 18.dp)
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(palette.accent)
                    .border(2.dp, colors.surface, CircleShape)
            )
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .weight(1f)
                    .padding(vertical = 4.dp)
                    .background(palette.border)
            )
        }

        // Collision Timeline Card with Glowing Left Accent Bar
        Card(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = 4.dp),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, palette.border),
            colors = CardDefaults.cardColors(containerColor = colors.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = if (colors.isDark) 0.dp else 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
            ) {
                // Glowing Left Accent Strip
                Box(
                    modifier = Modifier
                        .width(6.dp)
                        .fillMaxHeight()
                        .background(
                            androidx.compose.ui.graphics.Brush.verticalGradient(
                                listOf(palette.heroGlowColor, palette.accent, palette.heroGlowColor.copy(alpha = 0.65f))
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Header: Severity Badge & Forecasted Peak Temp
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(palette.badgeBg)
                                .border(1.dp, palette.border, CircleShape)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${conflict.severity.name} SEVERITY",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = palette.onBadge
                            )
                        }

                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(colors.surfaceTonal)
                                .border(1.dp, colors.border, CircleShape)
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Thermostat,
                                contentDescription = null,
                                tint = palette.accent,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (forecastedPeakTempC != null) {
                                    "Peak ${forecastedPeakTempC}°C"
                                } else {
                                    "Heat Window"
                                },
                                style = MaterialTheme.typography.labelSmall.withTabularNums(),
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                        }
                    }

                    // Title
                    Text(
                        text = conflict.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )

                    // Date/Time Window Row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = colors.brandPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = dateRangeWindow,
                            style = MaterialTheme.typography.labelMedium.withTabularNums(),
                            fontWeight = FontWeight.SemiBold,
                            color = colors.brandPrimary
                        )
                    }

                    Text(
                        text = conflict.explanation,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )

                    if (conflict.relevantEvents.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(conflict.relevantEvents) { event ->
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(colors.surfaceAccent)
                                        .clickable { onNavigateToRelatedEvent(event) }
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = "${event.title} (${event.dueDate})",
                                        style = MaterialTheme.typography.labelSmall.withTabularNums(),
                                        color = colors.brandPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }

                    if (conflict.wellBeingFactors.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            conflict.wellBeingFactors.forEach { factor ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Psychology,
                                        contentDescription = null,
                                        tint = palette.accent,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = factor,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textSecondary
                                    )
                                }
                            }
                        }
                    }

                    // Expandable "Smart Survival Plan" Section (AC study lounges & hydration intervals)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.surfaceAccent.copy(alpha = 0.60f))
                            .border(1.dp, colors.borderStrong.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                            .clickable { actionsExpanded = !actionsExpanded }
                            .padding(12.dp)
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
                                Icon(
                                    imageVector = Icons.Default.Lightbulb,
                                    contentDescription = null,
                                    tint = colors.brandPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Smart Survival Plan",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.brandPrimary
                                )
                            }

                            Icon(
                                imageVector = if (actionsExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = if (actionsExpanded) "Collapse" else "Expand",
                                tint = colors.brandPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        AnimatedVisibility(visible = actionsExpanded) {
                            Column(
                                modifier = Modifier.padding(top = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AcUnit,
                                        contentDescription = null,
                                        tint = colors.hydrationCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "AC Study Lounge: Relocate peak study blocks ($peakHeatWindow) to cooled library wings or AC lounges.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textPrimary
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.SelfImprovement,
                                        contentDescription = null,
                                        tint = colors.statusSuccess,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Hydration & Rest Intervals: Drink 250 mL cool water every 45 min with a 10 min shaded recovery pause.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textPrimary
                                    )
                                }

                                conflict.suggestedActions.forEach { action ->
                                    Text(
                                        text = "• $action",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textSecondary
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
fun WorkloadStatusBanner(
    analysis: WorkloadAnalysisResult?,
    conflictsCount: Int
) {
    val colors = HeatHealthTheme.colors
    val status = analysis?.overallWorkloadStatus ?: WorkloadStatus.BALANCED
    val riskLevel = when (status) {
        WorkloadStatus.OVERLOADED -> RiskLevel.VERY_HIGH
        WorkloadStatus.HEAVY -> RiskLevel.HIGH
        WorkloadStatus.BALANCED -> RiskLevel.LOW
        WorkloadStatus.LIGHT -> RiskLevel.UNKNOWN
    }
    val palette = colors.riskPalette(riskLevel)
    val (icon, title, desc) = when (status) {
        WorkloadStatus.OVERLOADED -> Triple(
            Icons.Default.Warning,
            "HIGH WORKLOAD OVERLOAD",
            "Heavy academic pressure with $conflictsCount active collision risk(s)."
        )
        WorkloadStatus.HEAVY -> Triple(
            Icons.Default.Warning,
            "HEAVY ACADEMIC PERIOD",
            "Multiple approaching deadlines — pace study blocks in cool indoor spaces."
        )
        WorkloadStatus.BALANCED -> Triple(
            Icons.Default.CheckCircle,
            "BALANCED WORKLOAD",
            "Academic schedule and estimated study hours fit within daily capacity."
        )
        WorkloadStatus.LIGHT -> Triple(
            Icons.Default.Info,
            "LIGHT ACADEMIC LOAD",
            "Low upcoming deadline pressure. Good window to rest or plan ahead."
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, palette.border),
        colors = CardDefaults.cardColors(containerColor = palette.cardBg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = palette.accent, modifier = Modifier.size(28.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                Text(text = desc, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
            }
        }
    }
}

@Composable
fun OverviewMetricsCard(
    analysis: WorkloadAnalysisResult?,
    conflictsCount: Int,
    todayCheckIn: WellbeingEntryEntity?,
    onOpenCheckIn: () -> Unit
) {
    val colors = HeatHealthTheme.colors
    HeatHealthCard(containerColor = colors.surface) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Workload Overview",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricBox(
                    label = "Deadlines",
                    value = "${analysis?.upcomingDeadlinesCount ?: 0}",
                    subtext = "Next 7 days",
                    icon = Icons.Default.Event,
                    tint = colors.brandPrimary,
                    modifier = Modifier.weight(1f)
                )
                MetricBox(
                    label = "Busy Days",
                    value = "${analysis?.busyDaysCount ?: 0}",
                    subtext = "$conflictsCount risk(s)",
                    icon = Icons.Default.Warning,
                    tint = if ((analysis?.busyDaysCount ?: 0) > 0 || conflictsCount > 0) colors.riskPalette(RiskLevel.HIGH).accent else colors.statusSuccess,
                    modifier = Modifier.weight(1f)
                )
                MetricBox(
                    label = "7-Day Prep",
                    value = "%.1fh".format(analysis?.total7DayPrepHours ?: 0f),
                    subtext = "Est. total",
                    icon = Icons.Default.Schedule,
                    tint = colors.brandPrimary,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (todayCheckIn != null) colors.statusSuccess.copy(alpha = 0.12f) else colors.statusWarning.copy(alpha = 0.14f))
                        .clickable { onOpenCheckIn() }
                        .padding(10.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Icon(
                            imageVector = if (todayCheckIn != null) Icons.Default.CheckCircle else Icons.Default.Psychology,
                            contentDescription = null,
                            tint = if (todayCheckIn != null) colors.statusSuccess else colors.statusWarning,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (todayCheckIn != null) "Logged" else "Check-in",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (todayCheckIn != null) colors.statusSuccess else colors.statusWarning,
                            maxLines = 1
                        )
                        Text(
                            text = "Daily",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary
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
    val colors = HeatHealthTheme.colors
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surfaceTonal)
            .border(1.dp, colors.border, RoundedCornerShape(14.dp))
            .padding(10.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, style = MaterialTheme.typography.titleSmall.withTabularNums(), fontWeight = FontWeight.Bold, color = colors.textPrimary)
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = colors.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (subtext.isNotBlank()) {
                Text(text = subtext, style = MaterialTheme.typography.labelSmall, color = colors.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
fun WorkloadTimelineCard(
    analysis: WorkloadAnalysisResult?,
    onUpdateTargetHours: (Float?) -> Unit
) {
    val colors = HeatHealthTheme.colors
    var showCapacityDialog by remember { mutableStateOf(false) }

    HeatHealthCard(containerColor = colors.surface) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "7-Day Workload Visualization",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Estimated prep hours vs daily study capacity",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
                TextButton(onClick = { showCapacityDialog = true }) {
                    Text(
                        text = if (analysis?.availableStudyHoursPerDay != null) {
                            "Cap: %.1fh/d".format(analysis.availableStudyHoursPerDay)
                        } else "Set Cap",
                        style = MaterialTheme.typography.labelMedium.withTabularNums(),
                        fontWeight = FontWeight.Bold,
                        color = colors.brandPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (analysis == null || analysis.dailyWorkloads.isEmpty()) {
                Text(
                    text = "No upcoming deadlines recorded.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(vertical = 8.dp)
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
                                style = MaterialTheme.typography.labelSmall.withTabularNums(),
                                color = colors.textSecondary,
                                modifier = Modifier.width(80.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(14.dp)
                                    .clip(CircleShape)
                                    .background(colors.surfaceTonal)
                            ) {
                                val progress = (day.estimatedHours / maxHours).coerceIn(0f, 1f)
                                val barColor = when {
                                    day.isOverloaded -> colors.statusDanger
                                    day.isBusyDay -> colors.riskPalette(RiskLevel.HIGH).accent
                                    day.estimatedHours > 0f -> colors.brandPrimary
                                    else -> Color.Transparent
                                }
                                if (progress > 0f) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(progress)
                                            .fillMaxSize()
                                            .clip(CircleShape)
                                            .background(barColor)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "%.1fh".format(day.estimatedHours),
                                style = MaterialTheme.typography.labelSmall.withTabularNums(),
                                fontWeight = if (day.isOverloaded || day.isBusyDay) FontWeight.Bold else FontWeight.Normal,
                                color = if (day.isOverloaded) colors.statusDanger else if (day.isBusyDay) colors.riskPalette(RiskLevel.HIGH).accent else colors.textPrimary,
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
                    Text("Enter target max study prep hours/day (e.g. 6.0):", style = MaterialTheme.typography.bodySmall)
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
                    capText.toFloatOrNull()?.takeIf { it > 0f }?.let(onUpdateTargetHours)
                    showCapacityDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showCapacityDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun BusyDaysCard(analysis: WorkloadAnalysisResult?) {
    val colors = HeatHealthTheme.colors
    val busyDays = analysis?.dailyWorkloads?.filter { it.isBusyDay } ?: emptyList()

    HeatHealthCard(containerColor = colors.surface) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = colors.riskPalette(RiskLevel.HIGH).accent, modifier = Modifier.size(20.dp))
                Text(
                    text = "Busy-Day Identification (${busyDays.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            }

            if (busyDays.isEmpty()) {
                Text(
                    text = "No high-demand busy days identified in the upcoming 7 days.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            } else {
                busyDays.forEach { day ->
                    val highPalette = colors.riskPalette(RiskLevel.HIGH)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(highPalette.cardBg)
                            .border(1.dp, highPalette.border, RoundedCornerShape(14.dp))
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${day.dateLabel} (${day.date})",
                                style = MaterialTheme.typography.labelLarge.withTabularNums(),
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "%.1fh • %d task(s)".format(day.estimatedHours, day.pendingEventCount),
                                style = MaterialTheme.typography.labelSmall.withTabularNums(),
                                fontWeight = FontWeight.Bold,
                                color = highPalette.onBadge
                            )
                        }
                        if (!day.busyReason.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = day.busyReason, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WorkloadBreakdownCard(analysis: WorkloadAnalysisResult?) {
    val colors = HeatHealthTheme.colors
    val breakdown = analysis?.categoryBreakdown ?: emptyList()
    val topContributor = analysis?.topWorkloadContributor

    HeatHealthCard(containerColor = colors.surface) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Workload Breakdown by Category",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )

            if (breakdown.isEmpty()) {
                Text("No category workload breakdown available.", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
            } else {
                val maxPrepHours = breakdown.maxOfOrNull { it.totalPrepHours } ?: 1.0f
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    breakdown.forEach { item ->
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = item.eventType,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textPrimary,
                                modifier = Modifier.width(120.dp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(12.dp)
                                    .clip(CircleShape)
                                    .background(colors.surfaceTonal)
                            ) {
                                val progress = if (maxPrepHours > 0f) (item.totalPrepHours / maxPrepHours).coerceIn(0f, 1f) else 0f
                                if (progress > 0f) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(progress)
                                            .fillMaxSize()
                                            .clip(CircleShape)
                                            .background(colors.brandPrimary)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "%.1fh (%d)".format(item.totalPrepHours, item.taskCount),
                                style = MaterialTheme.typography.labelSmall.withTabularNums(),
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textSecondary,
                                modifier = Modifier.width(60.dp)
                            )
                        }
                    }
                }
            }

            if (topContributor != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.surfaceAccent)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(imageVector = Icons.Default.Star, contentDescription = null, tint = colors.brandPrimary, modifier = Modifier.size(18.dp))
                    Column {
                        Text("Top Workload Contributor", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = colors.brandPrimary)
                        Text(
                            text = "${topContributor.title} (${topContributor.subject}) • Due ${topContributor.dueDate} (%.1fh)".format(topContributor.estimatedPrepHours),
                            style = MaterialTheme.typography.bodySmall.withTabularNums(),
                            color = colors.textPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CalculationExplanationCard(explanation: String) {
    val colors = HeatHealthTheme.colors
    HeatHealthCard(containerColor = colors.surfaceTonal, elevation = 0.dp) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = colors.brandPrimary, modifier = Modifier.size(20.dp))
            Text(text = explanation, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
        }
    }
}

@Composable
fun ConflictSummaryBanner(
    conflicts: List<AcademicConflict>,
    onNavigateToConflicts: () -> Unit
) {
    val colors = HeatHealthTheme.colors
    val hasConflicts = conflicts.isNotEmpty()
    val hasHigh = conflicts.any { it.severity == ConflictSeverity.HIGH }
    val palette = when {
        !hasConflicts -> colors.riskPalette(RiskLevel.LOW)
        hasHigh -> colors.riskPalette(RiskLevel.VERY_HIGH)
        else -> colors.riskPalette(RiskLevel.HIGH)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (hasConflicts) Modifier.clickable { onNavigateToConflicts() } else Modifier),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, palette.border),
        colors = CardDefaults.cardColors(containerColor = palette.cardBg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = if (hasConflicts) Icons.Default.Warning else Icons.Default.CheckCircle,
                contentDescription = null,
                tint = palette.accent,
                modifier = Modifier.size(26.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (hasConflicts) "${conflicts.size} Collision Warning(s) Detected" else "No Collision Warnings",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Text(
                    text = if (hasConflicts) (conflicts.firstOrNull()?.title ?: "Tap to inspect recommendations") else "Academic workload & recovery indicators are aligned.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (hasConflicts) {
                Text(
                    text = "View",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = palette.onBadge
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
    val colors = HeatHealthTheme.colors
    HeatHealthCard(containerColor = colors.surface) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Upcoming Responsibilities", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                TextButton(onClick = onNavigateToPlanner) {
                    Text("Timeline", color = colors.brandPrimary, fontWeight = FontWeight.Bold)
                }
            }

            if (events.isEmpty()) {
                Text("No pending academic tasks scheduled.", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
            } else {
                events.forEach { event ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.surfaceTonal)
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = event.isCompleted,
                            onCheckedChange = { onToggleComplete(event) },
                            colors = CheckboxDefaults.colors(checkedColor = colors.brandPrimary)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(event.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = colors.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                text = "${event.subject} • Due ${event.dueDate}",
                                style = MaterialTheme.typography.bodySmall.withTabularNums(),
                                color = colors.textSecondary
                            )
                        }
                        PriorityBadge(priority = event.priority)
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
    val colors = HeatHealthTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val categories = listOf("All", "Assignment", "Examination", "Laboratory Submission", "Project", "Presentation", "Other")
            items(categories) { cat ->
                FilterChip(
                    selected = categoryFilter.equals(cat, ignoreCase = true),
                    onClick = { onCategorySelected(cat) },
                    label = { Text(cat, style = MaterialTheme.typography.labelMedium) },
                    shape = CircleShape,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.brandPrimary,
                        selectedLabelColor = colors.onBrandPrimary,
                        containerColor = colors.surface,
                        labelColor = colors.textPrimary
                    )
                )
            }
        }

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
                            .clip(CircleShape)
                            .background(if (isSelected) colors.brandPrimary else colors.surface)
                            .border(1.dp, if (isSelected) colors.brandPrimary else colors.border, CircleShape)
                            .clickable { onStatusSelected(status) }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = status,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) colors.onBrandPrimary else colors.textSecondary,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }

            var showSortMenu by remember { mutableStateOf(false) }
            Box {
                IconButton(onClick = { showSortMenu = true }) {
                    Icon(imageVector = Icons.Default.Sort, contentDescription = "Sort Options", tint = colors.brandPrimary)
                }
                DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                    listOf("Deadline", "Priority", "Prep Time", "Title").forEach { opt ->
                        DropdownMenuItem(
                            text = { Text("Sort by $opt") },
                            onClick = { onSortSelected(opt); showSortMenu = false }
                        )
                    }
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
    val colors = HeatHealthTheme.colors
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

    HeatHealthCard(containerColor = colors.surface, cornerRadius = 20.dp) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = event.isCompleted,
                    onCheckedChange = { onToggleComplete(event) },
                    colors = CheckboxDefaults.colors(checkedColor = colors.brandPrimary)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(imageVector = categoryIcon, contentDescription = null, tint = colors.brandPrimary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = event.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (event.isCompleted) colors.textSecondary else colors.textPrimary
                    )
                    Text(
                        text = "${event.subject} • ${event.eventType}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
                PriorityBadge(priority = event.priority)
            }

            if (!event.description.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = event.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 42.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 42.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Event,
                        contentDescription = null,
                        tint = if (isOverdue) colors.statusDanger else colors.textSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Due: ${event.dueDate}${if (!event.dueTime.isNullOrBlank()) " ${event.dueTime}" else ""}",
                        style = MaterialTheme.typography.labelSmall.withTabularNums(),
                        color = if (isOverdue) colors.statusDanger else colors.textSecondary,
                        fontWeight = if (isOverdue) FontWeight.Bold else FontWeight.Normal
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (event.estimatedPrepHours > 0f) "%.1fh".format(event.estimatedPrepHours) else "--",
                        style = MaterialTheme.typography.labelSmall.withTabularNums(),
                        color = colors.textSecondary
                    )
                }

                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.size(30.dp)) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit Event", tint = colors.brandPrimary, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(30.dp)) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete Event", tint = colors.statusDanger, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun PriorityBadge(priority: String) {
    val colors = HeatHealthTheme.colors
    val palette = when (priority.lowercase()) {
        "high" -> colors.riskPalette(RiskLevel.VERY_HIGH)
        "low" -> colors.riskPalette(RiskLevel.LOW)
        else -> colors.riskPalette(RiskLevel.HIGH)
    }
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(palette.badgeBg)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(text = priority, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = palette.onBadge)
    }
}

@Composable
fun WellbeingTodayCard(
    todayCheckIn: WellbeingEntryEntity?,
    onOpenCheckIn: () -> Unit
) {
    val colors = HeatHealthTheme.colors
    HeatHealthCard(containerColor = colors.surface) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Today's Well-being Check-In", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                    Text("Sleep, stress & recovery tracking", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                }
                Button(
                    onClick = onOpenCheckIn,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = colors.brandPrimary, contentColor = colors.onBrandPrimary)
                ) {
                    Text(if (todayCheckIn != null) "Edit" else "Check In", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }

            if (todayCheckIn != null) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatBox("Sleep", "%.1fh".format(todayCheckIn.sleepHours), Icons.Default.Bedtime, colors.brandPrimary, Modifier.weight(1f))
                    StatBox("Study", "%.1fh".format(todayCheckIn.studyHours), Icons.Default.Schedule, colors.statusSuccess, Modifier.weight(1f))
                    StatBox("Stress", "${todayCheckIn.stressLevel}/10", Icons.Default.Psychology, if (todayCheckIn.stressLevel >= 7) colors.statusDanger else colors.statusWarning, Modifier.weight(1f))
                    StatBox("Energy", "${todayCheckIn.energyLevel}/10", Icons.Default.Speed, if (todayCheckIn.energyLevel <= 4) colors.riskPalette(RiskLevel.HIGH).accent else colors.statusSuccess, Modifier.weight(1f))
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.surfaceTonal)
                        .padding(14.dp)
                ) {
                    Text(
                        text = "No check-in recorded for today. Log sleep and stress to refine collision detection.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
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
    val colors = HeatHealthTheme.colors
    var showDialog by remember { mutableStateOf(false) }

    HeatHealthCard(containerColor = colors.surface) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Daily Study Capacity", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                Text(
                    text = if (availableStudyHours != null) "%.1f hours/day".format(availableStudyHours) else "Not set",
                    style = MaterialTheme.typography.bodySmall.withTabularNums(),
                    color = colors.textSecondary
                )
            }
            OutlinedButton(onClick = { showDialog = true }, shape = CircleShape) {
                Text("Adjust", color = colors.brandPrimary, fontWeight = FontWeight.Bold)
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
                    Text("Maximum prep hours per day:", style = MaterialTheme.typography.bodySmall)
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
                    capText.toFloatOrNull()?.takeIf { it > 0f }?.let(onUpdateTargetHours)
                    showDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun WellbeingTrendsCard(recentCheckIns: List<WellbeingEntryEntity>) {
    val colors = HeatHealthTheme.colors
    HeatHealthCard(containerColor = colors.surface) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Recent Well-being Trends (7 Days)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.textPrimary)

            if (recentCheckIns.isEmpty()) {
                Text("No historical check-in records available.", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
            } else {
                recentCheckIns.forEach { entry ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.surfaceTonal)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = entry.date, style = MaterialTheme.typography.labelMedium.withTabularNums(), fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Sleep %.1fh".format(entry.sleepHours), style = MaterialTheme.typography.labelSmall.withTabularNums(), color = colors.textSecondary)
                            Text("Stress ${entry.stressLevel}/10", style = MaterialTheme.typography.labelSmall.withTabularNums(), color = if (entry.stressLevel >= 7) colors.statusDanger else colors.textSecondary)
                            Text("Energy ${entry.energyLevel}/10", style = MaterialTheme.typography.labelSmall.withTabularNums(), color = if (entry.energyLevel <= 4) colors.riskPalette(RiskLevel.HIGH).accent else colors.textSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatBox(label: String, value: String, icon: ImageVector, tint: Color, modifier: Modifier = Modifier) {
    val colors = HeatHealthTheme.colors
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surfaceTonal)
            .padding(10.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.height(3.dp))
            Text(text = value, style = MaterialTheme.typography.labelLarge.withTabularNums(), fontWeight = FontWeight.Bold, color = colors.textPrimary)
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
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
    val colors = HeatHealthTheme.colors
    HeatHealthCard(containerColor = colors.surface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(colors.surfaceAccent),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = Icons.Default.Assignment, contentDescription = null, tint = colors.brandPrimary, modifier = Modifier.size(28.dp))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.textPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = description, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = onAction,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = colors.brandPrimary, contentColor = colors.onBrandPrimary)
                ) {
                    Text(actionLabel, fontWeight = FontWeight.Bold)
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
        title: String, subject: String, category: String, description: String?,
        dateStr: String, timeStr: String?, timestamp: Long, prepHours: Float, priority: String
    ) -> Unit
) {
    val colors = HeatHealthTheme.colors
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
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title (e.g. Midterm Exam)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = priority, onValueChange = { priority = it }, label = { Text("Priority") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = dueDate, onValueChange = { dueDate = it }, label = { Text("YYYY-MM-DD") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = dueTime, onValueChange = { dueTime = it }, label = { Text("HH:mm") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = prepHoursText, onValueChange = { prepHoursText = it }, label = { Text("Est. Prep Hours") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description (Optional)") }, modifier = Modifier.fillMaxWidth())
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
                colors = ButtonDefaults.buttonColors(containerColor = colors.brandPrimary, contentColor = colors.onBrandPrimary)
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun DailyCheckInDialog(
    existingCheckIn: WellbeingEntryEntity?,
    onDismiss: () -> Unit,
    onSubmit: (
        sleepHours: Float, studyHours: Float, stressLevel: Int,
        energyLevel: Int, breakMinutes: Int, personalNotes: String?
    ) -> Unit
) {
    val colors = HeatHealthTheme.colors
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
                Text("Stored strictly locally to compute workload and recovery collisions.", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = sleepText, onValueChange = { sleepText = it }, label = { Text("Sleep (hrs)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = studyText, onValueChange = { studyText = it }, label = { Text("Study (hrs)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                }

                Text("Stress (1–10): ${stressLevel.toInt()}", style = MaterialTheme.typography.labelMedium.withTabularNums(), fontWeight = FontWeight.SemiBold)
                Slider(value = stressLevel, onValueChange = { stressLevel = it }, valueRange = 1f..10f, steps = 8)

                Text("Energy (1–10): ${energyLevel.toInt()}", style = MaterialTheme.typography.labelMedium.withTabularNums(), fontWeight = FontWeight.SemiBold)
                Slider(value = energyLevel, onValueChange = { energyLevel = it }, valueRange = 1f..10f, steps = 8)

                OutlinedTextField(value = breakText, onValueChange = { breakText = it }, label = { Text("Break Duration (mins)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes (Optional)") }, modifier = Modifier.fillMaxWidth())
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
                colors = ButtonDefaults.buttonColors(containerColor = colors.brandPrimary, contentColor = colors.onBrandPrimary)
            ) { Text("Submit") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
