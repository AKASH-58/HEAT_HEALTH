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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingFlat
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import com.heathealth.app.ui.theme.PrimaryBlueLight
import com.heathealth.app.ui.theme.SurfaceWhite
import com.heathealth.app.ui.theme.TextPrimary
import com.heathealth.app.ui.theme.TextSecondary
import com.heathealth.app.util.EarlyWarningRiskLevel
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
                            text = "Explainable Early Warnings",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = SurfaceWhite
                        )
                        Text(
                            text = "Pattern Analysis & Risk Predictors",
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
            // Section A: Overall Risk Summary Card
            item {
                RiskSummaryCard(assessment = uiState.riskAssessment)
            }

            // Non-Clinical Disclaimer Notice
            item {
                NonClinicalDisclaimerCard()
            }

            // Section B: Active Warnings Header & Cards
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
                                text = "No active early warnings. Workload and recovery are balanced.",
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
                        onAcknowledge = { viewModel.acknowledgeWarning(warning.id) }
                    )
                }
            }

            // Section C: Trend Overview
            item {
                Text(
                    text = "7-Day Pattern & Trend Analysis",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = TextPrimary
                )
            }

            item {
                TrendOverviewGrid(trends = uiState.trendAnalysis)
            }

            // Section D: Warning History & Filters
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
                        text = "No warnings found matching selected filter.",
                        fontSize = 12.sp,
                        color = TextSecondary,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }
            } else {
                items(uiState.filteredWarnings, key = { it.id }) { warning ->
                    HistoryWarningCard(warning = warning)
                }
            }
        }
    }
}

@Composable
fun RiskSummaryCard(assessment: RiskAssessment?) {
    val riskLevel = assessment?.riskLevel ?: EarlyWarningRiskLevel.INSUFFICIENT_DATA
    val (badgeBg, badgeText, badgeLabel) = when (riskLevel) {
        EarlyWarningRiskLevel.HIGH -> Triple(HeatRed.copy(alpha = 0.15f), HeatRed, "HIGH RISK")
        EarlyWarningRiskLevel.MODERATE -> Triple(HeatOrange.copy(alpha = 0.15f), HeatOrange, "MODERATE RISK")
        EarlyWarningRiskLevel.LOW -> Triple(HeatGreen.copy(alpha = 0.15f), HeatGreen, "LOW RISK")
        EarlyWarningRiskLevel.INSUFFICIENT_DATA -> Triple(BorderLight, TextSecondary, "INSUFFICIENT DATA")
    }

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
                        text = "Overall Warning Score",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = TextPrimary
                    )
                    Text(
                        text = "Calculated from workload, sleep, stress & energy",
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
                    text = "Not enough information yet to generate a reliable early warning.",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${assessment?.riskScore ?: 0}",
                        fontSize = 32.sp,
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
                    color = TextPrimary
                )
            }
        }
    }
}

@Composable
fun NonClinicalDisclaimerCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = PrimaryBlueLight),
        border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryBlue.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Educational Prototype Notice: Early warning indicators are prototype evaluation scores based on voluntary check-ins and do NOT constitute clinical medical diagnoses.",
                fontSize = 11.sp,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun ActiveWarningCard(
    warning: EarlyWarning,
    onAcknowledge: () -> Unit
) {
    val (badgeBg, badgeText) = when (warning.riskLevel.uppercase()) {
        "HIGH" -> Pair(HeatRed.copy(alpha = 0.15f), HeatRed)
        "MODERATE" -> Pair(HeatOrange.copy(alpha = 0.15f), HeatOrange)
        else -> Pair(HeatGreen.copy(alpha = 0.15f), HeatGreen)
    }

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
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeText
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(text = warning.explanation, fontSize = 13.sp, color = TextSecondary)

            if (warning.contributingFactors.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Why this was triggered:", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = TextPrimary)
                warning.contributingFactors.forEach { factor ->
                    Text("• $factor", fontSize = 12.sp, color = TextSecondary)
                }
            }

            if (warning.recommendations.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Recommended Actions:", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = PrimaryBlue)
                warning.recommendations.forEach { rec ->
                    Text("→ $rec", fontSize = 12.sp, color = TextPrimary)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = onAcknowledge,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Acknowledge & Archive", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun TrendOverviewGrid(trends: TrendAnalysisResult?) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Pattern Summary",
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = PrimaryBlue
            )
            Text(
                text = trends?.overallSummary ?: "Analyzing historical trends...",
                fontSize = 13.sp,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(14.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TrendBox("Workload", trends?.workloadTrend, Icons.Default.Schedule, Modifier.weight(1f))
                    TrendBox("Sleep", trends?.sleepTrend, Icons.Default.NightlightRound, Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TrendBox("Stress", trends?.stressTrend, Icons.Default.Psychology, Modifier.weight(1f))
                    TrendBox("Energy", trends?.energyTrend, Icons.Default.Speed, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun TrendBox(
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
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = tint
            )
        }
    }
}

@Composable
fun HistoryWarningCard(warning: EarlyWarning) {
    val dateStr = try {
        SimpleDateFormat("MMM d, yyyy 'at' HH:mm", Locale.getDefault()).format(Date(warning.createdAt))
    } catch (e: Exception) {
        "Recorded"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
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
