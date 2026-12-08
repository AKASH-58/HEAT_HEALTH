package com.heathealth.app.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.heathealth.app.data.local.entity.AcademicEventEntity
import com.heathealth.app.data.model.InterventionCategory
import com.heathealth.app.data.model.InterventionPriority
import com.heathealth.app.data.model.InterventionStatus
import com.heathealth.app.data.model.PersonalizedIntervention
import com.heathealth.app.data.model.RiskLevel
import com.heathealth.app.util.PrioritizedTask
import com.heathealth.app.util.StudyPlannerSummary
import com.heathealth.app.viewmodel.PersonalizedInterventionViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

import androidx.compose.material.icons.automirrored.filled.ArrowBack
import com.heathealth.app.ui.theme.HeatHealthTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonalizedInterventionsScreen(
    viewModel: PersonalizedInterventionViewModel = viewModel(),
    onNavigateBack: (() -> Unit)? = null
) {
    val colors = HeatHealthTheme.colors
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedEventForModal by remember { mutableStateOf<String?>(null) }
    var historyFilter by remember { mutableStateOf("All") }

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
                            text = "Personalized Interventions",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "Action Recommendations & Study Pacing",
                            fontSize = 12.sp,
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
                    IconButton(onClick = { viewModel.refreshRecommendations() }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh Recommendations",
                            tint = colors.brandPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.surface)
            )
        },
        containerColor = colors.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Navigation Tab Bar
            TabRow(
                selectedTabIndex = uiState.selectedTab,
                containerColor = colors.surface,
                contentColor = colors.brandPrimary,
                indicator = { tabPositions ->
                    if (uiState.selectedTab < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[uiState.selectedTab]),
                            color = colors.brandPrimary
                        )
                    }
                }
            ) {
                Tab(
                    selected = uiState.selectedTab == 0,
                    onClick = { viewModel.setSelectedTab(0) },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Active Actions", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            if (uiState.activeInterventions.isNotEmpty()) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(colors.brandPrimary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${uiState.activeInterventions.size}",
                                        color = colors.onBrandPrimary,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                )
                Tab(
                    selected = uiState.selectedTab == 1,
                    onClick = { viewModel.setSelectedTab(1) },
                    text = { Text("Study Planner", fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
                )
                Tab(
                    selected = uiState.selectedTab == 2,
                    onClick = { viewModel.setSelectedTab(2) },
                    text = { Text("History", fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (uiState.selectedTab) {
                    0 -> {
                        // Section 1: Non-Clinical Prototype Notice
                        item {
                            NonClinicalInterventionNoticeCard()
                        }

                        // Section 2: Overview Stats
                        item {
                            InterventionOverviewCard(
                                activeCount = uiState.activeInterventions.size,
                                highPriorityCount = uiState.activeInterventions.count { it.priority == InterventionPriority.HIGH },
                                completedCount = uiState.completedInterventions.size,
                                dismissedCount = uiState.dismissedInterventions.size
                            )
                        }

                        // Category Filters
                        item {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                val categories = listOf("All", "Academic", "Sleep", "Stress", "Energy", "Well-being")
                                items(categories) { cat ->
                                    FilterChip(
                                        selected = uiState.selectedCategoryFilter.equals(cat, ignoreCase = true),
                                        onClick = { viewModel.setCategoryFilter(cat) },
                                        label = { Text(cat, fontSize = 12.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = colors.brandPrimary,
                                            selectedLabelColor = colors.onBrandPrimary,
                                            containerColor = colors.surfaceTonal,
                                            labelColor = colors.textPrimary
                                        )
                                    )
                                }
                            }
                        }

                        if (uiState.filteredInterventions.isEmpty()) {
                            item {
                                EmptyInterventionsCard()
                            }
                        } else {
                            // Priority Grouped Sections
                            val highPriorityList = uiState.filteredInterventions.filter { it.priority == InterventionPriority.HIGH }
                            val mediumPriorityList = uiState.filteredInterventions.filter { it.priority == InterventionPriority.MEDIUM }
                            val lowPriorityList = uiState.filteredInterventions.filter { it.priority == InterventionPriority.LOW }

                            if (highPriorityList.isNotEmpty()) {
                                item {
                                    Text(
                                        text = "High Priority Recommendations (${highPriorityList.size})",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = colors.statusDanger
                                    )
                                }
                                items(highPriorityList, key = { it.id }) { item ->
                                    ActiveInterventionCard(
                                        intervention = item,
                                        onComplete = { viewModel.completeIntervention(item.id) },
                                        onDismiss = { viewModel.dismissIntervention(item.id) },
                                        onViewRelatedEvent = { selectedEventForModal = it }
                                    )
                                }
                            }

                            if (mediumPriorityList.isNotEmpty()) {
                                item {
                                    Text(
                                        text = "Medium Priority Recommendations (${mediumPriorityList.size})",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = colors.riskPalette(RiskLevel.HIGH).accent
                                    )
                                }
                                items(mediumPriorityList, key = { it.id }) { item ->
                                    ActiveInterventionCard(
                                        intervention = item,
                                        onComplete = { viewModel.completeIntervention(item.id) },
                                        onDismiss = { viewModel.dismissIntervention(item.id) },
                                        onViewRelatedEvent = { selectedEventForModal = it }
                                    )
                                }
                            }

                            if (lowPriorityList.isNotEmpty()) {
                                item {
                                    Text(
                                        text = "General Well-being & Pacing Recommendations (${lowPriorityList.size})",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = colors.statusSuccess
                                    )
                                }
                                items(lowPriorityList, key = { it.id }) { item ->
                                    ActiveInterventionCard(
                                        intervention = item,
                                        onComplete = { viewModel.completeIntervention(item.id) },
                                        onDismiss = { viewModel.dismissIntervention(item.id) },
                                        onViewRelatedEvent = { selectedEventForModal = it }
                                    )
                                }
                            }
                        }
                    }
                    1 -> {
                        // Study Planner View
                        item {
                            StudyPlannerSummaryCard(summary = uiState.studyPlannerSummary)
                        }

                        if (uiState.studyPlannerSummary == null || uiState.studyPlannerSummary!!.prioritizedTasks.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(colors.surface)
                                        .border(1.dp, colors.border, RoundedCornerShape(18.dp))
                                        .padding(20.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("No pending academic tasks scheduled.", fontSize = 13.sp, color = colors.textSecondary)
                                }
                            }
                        } else {
                            items(uiState.studyPlannerSummary!!.prioritizedTasks, key = { it.event.id }) { task ->
                                PrioritizedTaskCard(task = task)
                            }
                        }
                    }
                    2 -> {
                        // History View
                        item {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                val filters = listOf("All", "Completed", "Dismissed", "Superseded")
                                items(filters) { f ->
                                    FilterChip(
                                        selected = historyFilter.equals(f, ignoreCase = true),
                                        onClick = { historyFilter = f },
                                        label = { Text(f, fontSize = 12.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = colors.brandPrimary,
                                            selectedLabelColor = colors.onBrandPrimary,
                                            containerColor = colors.surfaceTonal,
                                            labelColor = colors.textPrimary
                                        )
                                    )
                                }
                            }
                        }

                        val displayedHistory = when (historyFilter) {
                            "Completed" -> uiState.historyInterventions.filter { it.status == InterventionStatus.COMPLETED }
                            "Dismissed" -> uiState.historyInterventions.filter { it.status == InterventionStatus.DISMISSED }
                            "Superseded" -> uiState.historyInterventions.filter { it.status == InterventionStatus.SUPERSEDED }
                            else -> uiState.historyInterventions
                        }

                        if (displayedHistory.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(colors.surface)
                                        .border(1.dp, colors.border, RoundedCornerShape(18.dp))
                                        .padding(20.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("No historical interventions match the selected filter.", fontSize = 13.sp, color = colors.textSecondary)
                                }
                            }
                        } else {
                            items(displayedHistory, key = { it.id }) { item ->
                                HistoryInterventionCard(intervention = item)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NonClinicalInterventionNoticeCard() {
    val colors = HeatHealthTheme.colors
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surfaceAccent.copy(alpha = 0.7f)),
        border = androidx.compose.foundation.BorderStroke(1.dp, colors.borderStrong)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = colors.brandPrimary, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Educational Prototype Notice: Recommendations are voluntary study planning and rest pacing suggestions derived from your schedule and check-in trends. They do NOT constitute medical treatment or psychological diagnosis.",
                fontSize = 11.sp,
                color = colors.textSecondary,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
fun InterventionOverviewCard(
    activeCount: Int,
    highPriorityCount: Int,
    completedCount: Int,
    dismissedCount: Int
) {
    val colors = HeatHealthTheme.colors
    val highPalette = colors.riskPalette(RiskLevel.HIGH)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, colors.border),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Intervention Engine Overview",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = colors.textPrimary
            )
            Text(
                text = "Practical actions to balance academic preparation and recovery",
                fontSize = 11.sp,
                color = colors.textSecondary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.surfaceAccent)
                        .padding(8.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text("Active", fontSize = 10.sp, color = colors.textSecondary)
                        Text("$activeCount", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = colors.brandPrimary)
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (highPriorityCount > 0) colors.statusDanger.copy(alpha = 0.12f) else colors.surfaceTonal)
                        .padding(8.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text("High Priority", fontSize = 10.sp, color = colors.textSecondary)
                        Text("$highPriorityCount", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = if (highPriorityCount > 0) colors.statusDanger else colors.textPrimary)
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.statusSuccess.copy(alpha = 0.12f))
                        .padding(8.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text("Completed", fontSize = 10.sp, color = colors.textSecondary)
                        Text("$completedCount", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = colors.statusSuccess)
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(highPalette.badgeBg)
                        .padding(8.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text("Dismissed", fontSize = 10.sp, color = colors.textSecondary)
                        Text("$dismissedCount", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = highPalette.accent)
                    }
                }
            }
        }
    }
}

@Composable
fun ActiveInterventionCard(
    intervention: PersonalizedIntervention,
    onComplete: () -> Unit,
    onDismiss: () -> Unit,
    onViewRelatedEvent: (String) -> Unit
) {
    val colors = HeatHealthTheme.colors
    val palette = when (intervention.priority) {
        InterventionPriority.HIGH -> colors.riskPalette(RiskLevel.VERY_HIGH)
        InterventionPriority.MEDIUM -> colors.riskPalette(RiskLevel.HIGH)
        InterventionPriority.LOW -> colors.riskPalette(RiskLevel.LOW)
    }

    val icon = when (intervention.category) {
        InterventionCategory.ACADEMIC_PLANNING -> Icons.Default.Schedule
        InterventionCategory.SLEEP_RECOVERY -> Icons.Default.Bedtime
        InterventionCategory.STRESS_MANAGEMENT -> Icons.Default.Psychology
        InterventionCategory.ENERGY_MANAGEMENT -> Icons.Default.Speed
        InterventionCategory.GENERAL_WELLBEING -> Icons.Default.Lightbulb
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, colors.border),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(imageVector = icon, contentDescription = null, tint = colors.brandPrimary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = intervention.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(palette.badgeBg)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "${intervention.priority.name} PRIORITY",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.accent
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(text = intervention.description, fontSize = 13.sp, color = colors.textSecondary, lineHeight = 18.sp)

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Why this is recommended: ${intervention.reason}",
                fontSize = 12.sp,
                color = colors.textPrimary,
                fontWeight = FontWeight.SemiBold
            )

            // Related Academic Events
            if (intervention.relatedAcademicEventIds.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.surfaceAccent)
                        .clickable { onViewRelatedEvent(intervention.relatedAcademicEventIds.first()) }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.Event, contentDescription = null, tint = colors.brandPrimary, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Related Academic Task (${intervention.relatedAcademicEventIds.size})",
                        fontSize = 11.sp,
                        color = colors.brandPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.surfaceAccent)
                    .padding(12.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Lightbulb, contentDescription = null, tint = colors.brandPrimary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Suggested Action Step (Est. ${intervention.estimatedDurationMinutes} mins)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.brandPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(intervention.recommendedAction, fontSize = 12.sp, color = colors.textPrimary)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.height(36.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, colors.borderStrong)
                ) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Dismiss", fontSize = 11.sp, color = colors.textSecondary)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onComplete,
                    colors = ButtonDefaults.buttonColors(containerColor = colors.brandPrimary, contentColor = colors.onBrandPrimary),
                    modifier = Modifier.height(36.dp),
                    shape = CircleShape
                ) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Mark Completed", fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
fun StudyPlannerSummaryCard(summary: StudyPlannerSummary?) {
    val colors = HeatHealthTheme.colors
    val highPalette = colors.riskPalette(RiskLevel.HIGH)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, colors.border),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Study Prioritization Engine",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = colors.textPrimary
            )
            Text(
                text = summary?.pacingAdvice ?: "Analyzing study load...",
                fontSize = 12.sp,
                color = colors.textSecondary
            )

            if (summary?.highestPriorityTask != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(highPalette.cardBg)
                        .border(1.dp, highPalette.border, RoundedCornerShape(14.dp))
                        .padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Star, contentDescription = null, tint = highPalette.accent, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Top Priority Focus Today:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = highPalette.accent)
                            Text(
                                text = "${summary.highestPriorityTask.event.title} (${summary.highestPriorityTask.event.subject})",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = colors.textPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PrioritizedTaskCard(task: PrioritizedTask) {
    val colors = HeatHealthTheme.colors
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, colors.border)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(colors.brandPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("#${task.priorityRank}", color = colors.onBrandPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = task.event.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = "Urgency: ${task.urgencyScore}/100",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (task.urgencyScore >= 60) colors.statusDanger else colors.brandPrimary
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${task.event.subject} • ${task.event.eventType} • Due: ${task.event.dueDate} (${task.daysRemaining} days left)",
                fontSize = 12.sp,
                color = colors.textSecondary
            )

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Recommendation: ${task.recommendation}",
                fontSize = 12.sp,
                color = colors.textPrimary,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun HistoryInterventionCard(intervention: PersonalizedIntervention) {
    val colors = HeatHealthTheme.colors
    val dateStr = try {
        SimpleDateFormat("MMM d, yyyy 'at' HH:mm", Locale.getDefault()).format(Date(intervention.createdAt))
    } catch (e: Exception) {
        "Recorded"
    }

    val statusColor = when (intervention.status) {
        InterventionStatus.COMPLETED -> colors.statusSuccess
        InterventionStatus.DISMISSED -> colors.riskPalette(RiskLevel.HIGH).accent
        InterventionStatus.SUPERSEDED -> colors.textSecondary
        else -> colors.textSecondary
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, colors.border)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = intervention.title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = colors.textPrimary, modifier = Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(statusColor.copy(alpha = 0.12f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(text = intervention.status.name, fontSize = 10.sp, color = statusColor, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = intervention.description, fontSize = 12.sp, color = colors.textSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "Reason: ${intervention.reason}", fontSize = 11.sp, color = colors.textPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "Recorded: $dateStr", fontSize = 10.sp, color = colors.textSecondary)
        }
    }
}

@Composable
fun EmptyInterventionsCard() {
    val colors = HeatHealthTheme.colors
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, colors.border),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = colors.statusSuccess, modifier = Modifier.size(40.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Text("No Active Interventions Required", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = colors.textPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Your academic schedule and well-being check-ins currently indicate balanced preparation.", fontSize = 12.sp, color = colors.textSecondary)
        }
    }
}
