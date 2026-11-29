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
import com.heathealth.app.data.repository.EarlyWarning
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EarlyWarningDashboardScreen(
    viewModel: EarlyWarningViewModel = viewModel(),
    onNavigateBack: (() -> Unit)? = null
) {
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
                            color = SurfaceWhite
                        )
                        Text(
                            text = "Workload & Well-being Pattern Support",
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
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DeepNavy)
            )
        },
        containerColor = BackgroundLight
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
                    color = TextPrimary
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
                    color = TextPrimary
                )
            }

            if (uiState.activeWarnings.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceWhite)
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = HeatGreen)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "No active warnings. Your schedule and check-in trends are balanced.",
                                fontSize = 13.sp,
                                color = TextSecondary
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
                            color = TextPrimary
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.History, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Archived Records", fontSize = 11.sp, color = TextSecondary)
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
                                    selectedContainerColor = PrimaryBlue,
                                    selectedLabelColor = SurfaceWhite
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
                        color = TextSecondary,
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
            Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Educational Prototype Notice: Early warning scores are calculated from your voluntary daily check-ins and academic tasks to support self-reflection. They are NOT medical diagnoses or psychiatric evaluations.",
                fontSize = 11.sp,
                color = TextSecondary,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
fun CurrentAssessmentCard(assessment: RiskAssessment?) {
    val riskLevel = assessment?.riskLevel ?: EarlyWarningRiskLevel.INSUFFICIENT_DATA
    val (badgeBg, badgeText, badgeLabel) = when (riskLevel) {
        EarlyWarningRiskLevel.HIGH -> Triple(HeatRed.copy(alpha = 0.15f), HeatRed, "HIGH RISK")
        EarlyWarningRiskLevel.MODERATE -> Triple(HeatOrange.copy(alpha = 0.15f), HeatOrange, "MODERATE RISK")
        EarlyWarningRiskLevel.LOW -> Triple(HeatGreen.copy(alpha = 0.15f), HeatGreen, "LOW RISK")
        EarlyWarningRiskLevel.INSUFFICIENT_DATA -> Triple(BorderLight, TextSecondary, "INSUFFICIENT DATA")
    }

    val assessmentDateStr = SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(assessment?.assessmentTimestamp ?: System.currentTimeMillis()))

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
                        text = "Current Assessment Status",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = TextPrimary
                    )
                    Text(
                        text = "Evaluated on $assessmentDateStr",
                        fontSize = 11.sp,
                        color = TextSecondary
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
                    color = TextSecondary,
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
                            color = TextSecondary,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(BackgroundLight)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Check-ins: ${assessment?.checkInsCount ?: 0}/7 days",
                            fontSize = 11.sp,
                            color = TextSecondary,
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
                    trackColor = BorderLight
                )

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = assessment?.explanation ?: "",
                    fontSize = 13.sp,
                    color = TextPrimary,
                    lineHeight = 18.sp
                )
            }
        }
    }
}

@Composable
fun RiskFactorBreakdownCard(assessment: RiskAssessment?) {
    val contributions = assessment?.factorContributions ?: emptyList()
    val factors = assessment?.contributingFactors ?: emptyList()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Assessment Score Breakdown",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = TextPrimary
            )
            Text(
                text = "Points contributed by each evaluation factor",
                fontSize = 11.sp,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (contributions.isEmpty()) {
                Text(
                    text = "No factor breakdown available.",
                    fontSize = 12.sp,
                    color = TextSecondary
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
                                color = TextPrimary,
                                modifier = Modifier.width(120.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(14.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(BorderLight)
                            ) {
                                val progress = (item.points.toFloat() / item.maxPoints.toFloat()).coerceIn(0f, 1f)
                                val color = if (item.points >= item.maxPoints * 0.5f) HeatOrange else PrimaryBlue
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
                                color = TextSecondary,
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
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                factors.forEach { factor ->
                    Text(
                        text = "• $factor",
                        fontSize = 12.sp,
                        color = TextSecondary,
                        modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun StudentTrendOverviewCard(trends: TrendAnalysisResult?) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "7-Day Pattern Overview",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = trends?.overallSummary ?: "Analyzing historical trends...",
                fontSize = 12.sp,
                color = TextSecondary,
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
    val (iconVector, tint) = when (trend?.direction) {
        TrendDirection.INCREASING -> Pair(Icons.Default.TrendingUp, HeatOrange)
        TrendDirection.DECREASING -> Pair(Icons.Default.TrendingDown, HeatRed)
        TrendDirection.STABLE -> Pair(Icons.Default.TrendingFlat, HeatGreen)
        else -> Pair(Icons.Default.TrendingFlat, TextSecondary)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(BackgroundLight)
            .padding(10.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = icon, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TextPrimary)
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
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun GuidanceCard(recommendations: List<String>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.Lightbulb, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Recommended Action Steps",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = TextPrimary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            if (recommendations.isEmpty()) {
                Text(
                    text = "Maintain balanced study habits and daily voluntary check-ins.",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    recommendations.forEach { rec ->
                        Text(
                            text = "→ $rec",
                            fontSize = 12.sp,
                            color = TextPrimary,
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
    val (badgeBg, badgeText) = when (warning.riskLevel.uppercase()) {
        "HIGH" -> Pair(HeatRed.copy(alpha = 0.15f), HeatRed)
        "MODERATE" -> Pair(HeatOrange.copy(alpha = 0.15f), HeatOrange)
        else -> Pair(HeatGreen.copy(alpha = 0.15f), HeatGreen)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onViewDetails() },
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
                    text = warning.title,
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
                        text = "${warning.riskLevel} (${warning.riskScore} pts)",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeText
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(text = warning.explanation, fontSize = 13.sp, color = TextSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onViewDetails) {
                    Text("View Full Details →", fontSize = 12.sp)
                }

                Button(
                    onClick = onAcknowledge,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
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
    val dateStr = try {
        SimpleDateFormat("MMM d, yyyy 'at' HH:mm", Locale.getDefault()).format(Date(warning.createdAt))
    } catch (e: Exception) {
        "Recorded"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = warning.title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = TextPrimary, modifier = Modifier.weight(1f))
                Text(
                    text = if (warning.acknowledged) "Archived" else "Active",
                    fontSize = 11.sp,
                    color = if (warning.acknowledged) HeatGreen else HeatOrange,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = warning.explanation, fontSize = 12.sp, color = TextSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = dateStr, fontSize = 10.sp, color = TextSecondary)
        }
    }
}

@Composable
fun WarningDetailDialog(
    warning: EarlyWarning,
    onDismiss: () -> Unit,
    onAcknowledge: () -> Unit
) {
    val dateStr = try {
        SimpleDateFormat("EEEE, MMM d, yyyy 'at' HH:mm", Locale.getDefault()).format(Date(warning.createdAt))
    } catch (e: Exception) {
        "Recorded"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(warning.title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(text = "Recorded: $dateStr", fontSize = 11.sp, color = TextSecondary)
                Text(text = warning.explanation, fontSize = 13.sp, color = TextPrimary)

                if (warning.contributingFactors.isNotEmpty()) {
                    Text(text = "Contributing Factors:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TextPrimary)
                    warning.contributingFactors.forEach { factor ->
                        Text(text = "• $factor", fontSize = 12.sp, color = TextSecondary)
                    }
                }

                if (warning.recommendations.isNotEmpty()) {
                    Text(text = "Recommended Steps:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = PrimaryBlue)
                    warning.recommendations.forEach { rec ->
                        Text(text = "→ $rec", fontSize = 12.sp, color = TextPrimary)
                    }
                }
            }
        },
        confirmButton = {
            if (!warning.acknowledged) {
                Button(
                    onClick = onAcknowledge,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Text("Acknowledge & Archive")
                }
            } else {
                TextButton(onClick = onDismiss) {
                    Text("Close")
                }
            }
        },
        dismissButton = {
            if (!warning.acknowledged) {
                TextButton(onClick = onDismiss) {
                    Text("Close")
                }
            }
        }
    )
}
