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
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingFlat
import androidx.compose.material.icons.filled.TrendingUp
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import com.heathealth.app.data.model.RiskLevel
import com.heathealth.app.data.repository.EarlyWarning
import com.heathealth.app.util.EarlyWarningRiskLevel
import com.heathealth.app.util.FactorContribution
import com.heathealth.app.util.MetricTrend
import com.heathealth.app.util.RiskAssessment
import com.heathealth.app.util.TrendAnalysisResult
import com.heathealth.app.util.TrendDirection
import com.heathealth.app.viewmodel.EarlyWarningViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

import androidx.compose.material.icons.automirrored.filled.ArrowBack
import com.heathealth.app.ui.theme.HeatHealthTheme
import com.heathealth.app.ui.theme.withTabularNums

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EarlyWarningDashboardScreen(
    viewModel: EarlyWarningViewModel = viewModel(),
    onNavigateBack: (() -> Unit)? = null
) {
    val colors = HeatHealthTheme.colors
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedWarningForDetails by remember { mutableStateOf<EarlyWarning?>(null) }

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
                            text = "Early Warning Dashboard",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "Workload & Well-being Pattern Support",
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
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.surface)
            )
        },
        containerColor = colors.background
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Educational Non-Clinical Disclaimer Card
            item {
                NonClinicalDisclaimerCard()
            }

            // Current Assessment Card
            item {
                CurrentAssessmentCard(assessment = uiState.riskAssessment)
            }

            // Risk Factor Breakdown Section
            item {
                RiskFactorBreakdownCard(assessment = uiState.riskAssessment)
            }

            // Student Trend Section
            item {
                Text(
                    text = "7-Day Pattern & Trend Analysis",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = colors.textPrimary
                )
            }

            item {
                StudentTrendOverviewCard(trends = uiState.trendAnalysis)
            }

            // Recommendations & Guidance Section
            item {
                GuidanceCard(recommendations = uiState.riskAssessment?.recommendations ?: emptyList())
            }

            // Active Warnings Header & Cards
            item {
                Text(
                    text = "Active Early Warnings (${uiState.activeWarnings.size})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = colors.textPrimary
                )
            }

            if (uiState.activeWarnings.isEmpty()) {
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = colors.statusSuccess)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "No active warnings. Your schedule and check-in trends are balanced.",
                                fontSize = 13.sp,
                                color = colors.textSecondary
                            )
                        }
                    }
                }
            } else {
                items(uiState.activeWarnings, key = { it.id }) { warning ->
                    ActiveWarningCard(
                        warning = warning,
                        onAcknowledge = { viewModel.acknowledgeWarning(warning.id) },
                        onViewDetails = { selectedWarningForDetails = warning }
                    )
                }
            }

            // Warning History Section
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Warning History (${uiState.historyWarnings.size})",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = colors.textPrimary
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.History, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Archived Records", fontSize = 11.sp, color = colors.textSecondary)
                        }
                    }

                    // History Filter Chips
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val filters = listOf("All", "Active", "Acknowledged", "High", "Moderate", "Low")
                        items(filters) { filter ->
                            FilterChip(
                                selected = uiState.selectedFilter.equals(filter, ignoreCase = true),
                                onClick = { viewModel.setFilter(filter) },
                                label = { Text(filter, fontSize = 12.sp) },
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
            }

            if (uiState.filteredWarnings.isEmpty()) {
                item {
                    Text(
                        text = "No recorded warnings match the selected filter.",
                        fontSize = 12.sp,
                        color = colors.textSecondary,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }
            } else {
                items(uiState.filteredWarnings, key = { it.id }) { warning ->
                    HistoryWarningCard(
                        warning = warning,
                        onClick = { selectedWarningForDetails = warning }
                    )
                }
            }
        }
    }

    // Historical Warning Detail Dialog Modal
    if (selectedWarningForDetails != null) {
        WarningDetailDialog(
            warning = selectedWarningForDetails!!,
            onDismiss = { selectedWarningForDetails = null },
            onAcknowledge = {
                viewModel.acknowledgeWarning(selectedWarningForDetails!!.id)
                selectedWarningForDetails = null
            }
        )
    }
}

@Composable
fun NonClinicalDisclaimerCard() {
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
                text = "Educational Prototype Notice: Early warning scores are calculated from your voluntary daily check-ins and academic tasks to support self-reflection. They are NOT medical diagnoses or psychiatric evaluations.",
                fontSize = 11.sp,
                color = colors.textSecondary,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
fun CurrentAssessmentCard(assessment: RiskAssessment?) {
    val colors = HeatHealthTheme.colors
    val riskLevel = assessment?.riskLevel ?: EarlyWarningRiskLevel.INSUFFICIENT_DATA
    val (badgeBg, badgeText, badgeLabel) = when (riskLevel) {
        EarlyWarningRiskLevel.HIGH -> Triple(colors.riskPalette(RiskLevel.VERY_HIGH).badgeBg, colors.riskPalette(RiskLevel.VERY_HIGH).accent, "HIGH RISK")
        EarlyWarningRiskLevel.MODERATE -> Triple(colors.riskPalette(RiskLevel.HIGH).badgeBg, colors.riskPalette(RiskLevel.HIGH).accent, "MODERATE RISK")
        EarlyWarningRiskLevel.LOW -> Triple(colors.riskPalette(RiskLevel.LOW).badgeBg, colors.riskPalette(RiskLevel.LOW).accent, "LOW RISK")
        EarlyWarningRiskLevel.INSUFFICIENT_DATA -> Triple(colors.surfaceTonal, colors.textSecondary, "INSUFFICIENT DATA")
    }

    val assessmentDateStr = SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(assessment?.assessmentTimestamp ?: System.currentTimeMillis()))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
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
                Column {
                    Text(
                        text = "Current Assessment Status",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Evaluated on $assessmentDateStr",
                        fontSize = 11.sp,
                        color = colors.textSecondary
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(badgeBg)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = badgeLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeText
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (riskLevel == EarlyWarningRiskLevel.INSUFFICIENT_DATA) {
                Text(
                    text = "Fewer than 2 voluntary check-ins and no pending academic tasks recorded. Submit regular check-ins to enable early warning tracking.",
                    fontSize = 13.sp,
                    color = colors.textSecondary,
                    lineHeight = 18.sp
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${assessment?.riskScore ?: 0}",
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Bold,
                            color = badgeText
                        )
                        Text(
                            text = " / 100 pts",
                            fontSize = 14.sp,
                            color = colors.textSecondary,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.surfaceTonal)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Check-ins: ${assessment?.checkInsCount ?: 0}/7 days",
                            fontSize = 11.sp,
                            color = colors.textSecondary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { ((assessment?.riskScore ?: 0) / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = badgeText,
                    trackColor = colors.surfaceTonal
                )

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = assessment?.explanation ?: "",
                    fontSize = 13.sp,
                    color = colors.textPrimary,
                    lineHeight = 18.sp
                )
            }
        }
    }
}

@Composable
fun RiskFactorBreakdownCard(assessment: RiskAssessment?) {
    val colors = HeatHealthTheme.colors
    val contributions = assessment?.factorContributions ?: emptyList()
    val factors = assessment?.contributingFactors ?: emptyList()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, colors.border),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Assessment Score Breakdown",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = colors.textPrimary
            )
            Text(
                text = "Points contributed by each evaluation factor",
                fontSize = 11.sp,
                color = colors.textSecondary
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (contributions.isEmpty()) {
                Text(
                    text = "No factor breakdown available.",
                    fontSize = 12.sp,
                    color = colors.textSecondary
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    contributions.forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.categoryName,
                                fontSize = 12.sp,
                                color = colors.textPrimary,
                                modifier = Modifier.width(120.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(14.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(colors.surfaceTonal)
                            ) {
                                val progress = (item.points.toFloat() / item.maxPoints.toFloat()).coerceIn(0f, 1f)
                                val color = if (item.points >= item.maxPoints * 0.5f) colors.riskPalette(RiskLevel.HIGH).accent else colors.brandPrimary
                                if (progress > 0f) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(progress)
                                            .fillMaxSize()
                                            .background(color)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${item.points}/${item.maxPoints} pts",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textSecondary,
                                modifier = Modifier.width(55.dp)
                            )
                        }
                    }
                }
            }

            if (factors.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Specific Contributing Factors:",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                factors.forEach { factor ->
                    Text(
                        text = "• $factor",
                        fontSize = 12.sp,
                        color = colors.textSecondary,
                        modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun StudentTrendOverviewCard(trends: TrendAnalysisResult?) {
    val colors = HeatHealthTheme.colors
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, colors.border),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "7-Day Pattern Overview",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = trends?.overallSummary ?: "Analyzing historical trends...",
                fontSize = 12.sp,
                color = colors.textSecondary,
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricTrendCard("Academic Workload", trends?.workloadTrend, Icons.Default.Schedule, Modifier.weight(1f))
                    MetricTrendCard("Sleep Duration", trends?.sleepTrend, Icons.Default.Bedtime, Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricTrendCard("Stress Level", trends?.stressTrend, Icons.Default.Psychology, Modifier.weight(1f))
                    MetricTrendCard("Energy Level", trends?.energyTrend, Icons.Default.Speed, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun MetricTrendCard(
    title: String,
    trend: MetricTrend?,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    val colors = HeatHealthTheme.colors
    val (iconVector, tint) = when (trend?.direction) {
        TrendDirection.INCREASING -> Pair(Icons.Default.TrendingUp, colors.riskPalette(RiskLevel.HIGH).accent)
        TrendDirection.DECREASING -> Pair(Icons.Default.TrendingDown, colors.statusDanger)
        TrendDirection.STABLE -> Pair(Icons.Default.TrendingFlat, colors.statusSuccess)
        else -> Pair(Icons.Default.TrendingFlat, colors.textSecondary)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surfaceTonal)
            .border(1.dp, colors.border, RoundedCornerShape(14.dp))
            .padding(10.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = icon, contentDescription = null, tint = colors.brandPrimary, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = colors.textPrimary)
                Spacer(modifier = Modifier.weight(1f))
                Icon(imageVector = iconVector, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = trend?.direction?.name ?: "NO DATA",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = tint
            )
            if (trend?.interpretation != null) {
                Text(
                    text = trend.interpretation,
                    fontSize = 10.sp,
                    color = colors.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun GuidanceCard(recommendations: List<String>) {
    val colors = HeatHealthTheme.colors
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, colors.border),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.Lightbulb, contentDescription = null, tint = colors.brandPrimary, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Recommended Action Steps",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = colors.textPrimary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            if (recommendations.isEmpty()) {
                Text(
                    text = "Maintain balanced study habits and daily voluntary check-ins.",
                    fontSize = 12.sp,
                    color = colors.textSecondary
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    recommendations.forEach { rec ->
                        Text(
                            text = "→ $rec",
                            fontSize = 12.sp,
                            color = colors.textPrimary,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ActiveWarningCard(
    warning: EarlyWarning,
    onAcknowledge: () -> Unit,
    onViewDetails: () -> Unit
) {
    val colors = HeatHealthTheme.colors
    val palette = when (warning.riskLevel.uppercase()) {
        "HIGH" -> colors.riskPalette(RiskLevel.VERY_HIGH)
        "MODERATE" -> colors.riskPalette(RiskLevel.HIGH)
        else -> colors.riskPalette(RiskLevel.LOW)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onViewDetails() },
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
                Text(
                    text = warning.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = colors.textPrimary,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.badgeBg)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${warning.riskLevel} (${warning.riskScore} pts)",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.accent
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(text = warning.explanation, fontSize = 13.sp, color = colors.textSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onViewDetails) {
                    Text("View Full Details →", fontSize = 12.sp, color = colors.brandPrimary)
                }

                Button(
                    onClick = onAcknowledge,
                    colors = ButtonDefaults.buttonColors(containerColor = colors.brandPrimary, contentColor = colors.onBrandPrimary),
                    shape = CircleShape
                ) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Acknowledge", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun HistoryWarningCard(
    warning: EarlyWarning,
    onClick: () -> Unit
) {
    val colors = HeatHealthTheme.colors
    val dateStr = try {
        SimpleDateFormat("MMM d, yyyy 'at' HH:mm", Locale.getDefault()).format(Date(warning.createdAt))
    } catch (e: Exception) {
        "Recorded"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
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
                Text(text = warning.title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = colors.textPrimary, modifier = Modifier.weight(1f))
                Text(
                    text = if (warning.acknowledged) "Archived" else "Active",
                    fontSize = 11.sp,
                    color = if (warning.acknowledged) colors.statusSuccess else colors.riskPalette(RiskLevel.HIGH).accent,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = warning.explanation, fontSize = 12.sp, color = colors.textSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = dateStr, fontSize = 10.sp, color = colors.textSecondary)
        }
    }
}

@Composable
fun WarningDetailDialog(
    warning: EarlyWarning,
    onDismiss: () -> Unit,
    onAcknowledge: () -> Unit
) {
    val colors = HeatHealthTheme.colors
    val dateStr = try {
        SimpleDateFormat("EEEE, MMM d, yyyy 'at' HH:mm", Locale.getDefault()).format(Date(warning.createdAt))
    } catch (e: Exception) {
        "Recorded"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        title = { Text(warning.title, color = colors.textPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(text = "Recorded: $dateStr", fontSize = 11.sp, color = colors.textSecondary)
                Text(text = warning.explanation, fontSize = 13.sp, color = colors.textPrimary)

                if (warning.contributingFactors.isNotEmpty()) {
                    Text(text = "Contributing Factors:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = colors.textPrimary)
                    warning.contributingFactors.forEach { factor ->
                        Text(text = "• $factor", fontSize = 12.sp, color = colors.textSecondary)
                    }
                }

                if (warning.recommendations.isNotEmpty()) {
                    Text(text = "Recommended Steps:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = colors.brandPrimary)
                    warning.recommendations.forEach { rec ->
                        Text(text = "→ $rec", fontSize = 12.sp, color = colors.textPrimary)
                    }
                }
            }
        },
        confirmButton = {
            if (!warning.acknowledged) {
                Button(
                    onClick = onAcknowledge,
                    colors = ButtonDefaults.buttonColors(containerColor = colors.brandPrimary, contentColor = colors.onBrandPrimary),
                    shape = CircleShape
                ) {
                    Text("Acknowledge & Archive")
                }
            } else {
                TextButton(onClick = onDismiss) {
                    Text("Close", color = colors.brandPrimary)
                }
            }
        },
        dismissButton = {
            if (!warning.acknowledged) {
                TextButton(onClick = onDismiss) {
                    Text("Close", color = colors.textSecondary)
                }
            }
        }
    )
}
