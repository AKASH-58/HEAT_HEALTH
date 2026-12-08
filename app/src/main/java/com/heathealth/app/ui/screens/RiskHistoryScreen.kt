package com.heathealth.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.heathealth.app.R
import com.heathealth.app.data.local.entity.HeatRiskLogEntity
import com.heathealth.app.data.model.RiskLevel
import com.heathealth.app.ui.components.HeatHealthCard
import com.heathealth.app.ui.components.RiskBadge
import com.heathealth.app.ui.theme.HeatHealthTheme
import com.heathealth.app.ui.theme.withTabularNums
import com.heathealth.app.viewmodel.RiskHistoryViewModel
import com.heathealth.app.viewmodel.RiskTrendsSummary
import com.heathealth.app.viewmodel.TimePeriod
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RiskHistoryScreen(
    viewModel: RiskHistoryViewModel = viewModel(),
    onNavigateBack: () -> Unit = {},
    onNavigateToAlerts: () -> Unit = {}
) {
    val colors = HeatHealthTheme.colors
    val selectedPeriod by viewModel.selectedPeriod.collectAsState()
    val historyLogs by viewModel.historyLogs.collectAsState()
    val summary by viewModel.trendsSummary.collectAsState()

    var showClearConfirm by remember { mutableStateOf(false) }
    var deleteCandidateId by remember { mutableStateOf<Long?>(null) }

    Scaffold(
        containerColor = colors.background,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surface)
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.size(40.dp).clip(CircleShape).background(colors.surfaceAccent)
                    ) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Navigate Back", tint = colors.brandPrimary, modifier = Modifier.size(20.dp))
                    }

                    Column {
                        Text(
                            text = stringResource(R.string.historical_analytics_title),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = stringResource(R.string.historical_analytics_sub),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(
                        onClick = onNavigateToAlerts,
                        modifier = Modifier.size(40.dp).clip(CircleShape).background(colors.surfaceAccent)
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = stringResource(R.string.smart_heat_alerts),
                            tint = colors.brandPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    if (historyLogs.isNotEmpty()) {
                        IconButton(
                            onClick = { showClearConfirm = true },
                            modifier = Modifier.size(40.dp).clip(CircleShape).background(colors.surfaceTonal)
                        ) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Clear History", tint = colors.textSecondary, modifier = Modifier.size(18.dp))
                        }
                    }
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
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TimePeriod.entries.forEach { period ->
                    val isSelected = period == selectedPeriod
                    val periodText = when (period) {
                        TimePeriod.LAST_7_DAYS -> stringResource(R.string.time_period_week)
                        TimePeriod.LAST_30_DAYS -> stringResource(R.string.time_period_month)
                        TimePeriod.ALL_TIME -> stringResource(R.string.time_period_all)
                    }
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.selectPeriod(period) },
                        label = {
                            Text(
                                text = periodText,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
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

            TrendsDashboardCard(summary = summary, periodName = selectedPeriod.displayName, historyLogs = historyLogs)

            StudentInsightsCard(insights = summary.insights)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.historical_prediction_records),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Text(
                    text = stringResource(R.string.records_count, historyLogs.size),
                    style = MaterialTheme.typography.bodySmall.withTabularNums(),
                    color = colors.textSecondary
                )
            }

            if (historyLogs.isEmpty()) {
                EmptyHistoryCard(periodName = selectedPeriod.displayName)
            } else {
                historyLogs.forEach { log ->
                    HistoryRecordCard(log = log, onDelete = { deleteCandidateId = log.id })
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            shape = RoundedCornerShape(28.dp),
            containerColor = colors.surface,
            icon = { Icon(imageVector = Icons.Default.Delete, contentDescription = null, tint = colors.statusDanger) },
            title = { Text(text = stringResource(R.string.clear_risk_history_title), fontWeight = FontWeight.Bold, color = colors.textPrimary) },
            text = { Text(text = stringResource(R.string.clear_risk_history_msg), style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary) },
            confirmButton = {
                Button(
                    onClick = { showClearConfirm = false; viewModel.clearAllLogs() },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.statusDanger),
                    shape = CircleShape
                ) { Text(text = stringResource(R.string.btn_clear_all), fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) { Text(text = stringResource(R.string.btn_cancel), color = colors.textSecondary) }
            }
        )
    }

    if (deleteCandidateId != null) {
        val candidateId = deleteCandidateId!!
        AlertDialog(
            onDismissRequest = { deleteCandidateId = null },
            shape = RoundedCornerShape(28.dp),
            containerColor = colors.surface,
            title = { Text(text = stringResource(R.string.delete_record_title), fontWeight = FontWeight.Bold, color = colors.textPrimary) },
            text = { Text(text = stringResource(R.string.delete_record_msg), style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary) },
            confirmButton = {
                Button(
                    onClick = { deleteCandidateId = null; viewModel.deleteLog(candidateId) },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.statusDanger),
                    shape = CircleShape
                ) { Text(text = stringResource(R.string.btn_delete), fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { deleteCandidateId = null }) { Text(text = stringResource(R.string.btn_cancel), color = colors.textSecondary) }
            }
        )
    }
}

@Composable
private fun TrendsDashboardCard(
    summary: RiskTrendsSummary,
    periodName: String,
    historyLogs: List<HeatRiskLogEntity>
) {
    val colors = HeatHealthTheme.colors
    HeatHealthCard(containerColor = colors.surface) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(colors.surfaceAccent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.Analytics, contentDescription = null, tint = colors.brandPrimary, modifier = Modifier.size(20.dp))
                }
                Text(
                    text = stringResource(R.string.risk_trends, periodName),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(colors.surfaceTonal)
                    .border(1.dp, colors.border, RoundedCornerShape(18.dp))
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "${summary.totalPredictions}", style = MaterialTheme.typography.titleLarge.withTabularNums(), fontWeight = FontWeight.Bold, color = colors.brandPrimary)
                    Text(text = stringResource(R.string.predictions_count), style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val highest = summary.highestRiskCategory
                    val riskColor = if (highest != null) colors.riskPalette(highest).accent else colors.textSecondary
                    Text(text = highest?.displayName ?: "--", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = riskColor)
                    Text(text = stringResource(R.string.peak_risk), style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val avgFeels = summary.averageFeelsLike
                    val formatted = if (avgFeels != null) String.format(Locale.US, "%.1f°C", avgFeels) else "--"
                    Text(text = formatted, style = MaterialTheme.typography.titleMedium.withTabularNums(), fontWeight = FontWeight.Bold, color = colors.textPrimary)
                    Text(text = stringResource(R.string.avg_feels_like), style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                }
            }

            if (summary.totalPredictions > 0) {
                Text(text = stringResource(R.string.risk_category_distribution), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = colors.textPrimary)

                listOf(RiskLevel.LOW, RiskLevel.MODERATE, RiskLevel.HIGH, RiskLevel.VERY_HIGH, RiskLevel.EXTREME).forEach { level ->
                    val count = summary.riskDistribution[level] ?: 0
                    val fraction = if (summary.totalPredictions > 0) count.toFloat() / summary.totalPredictions else 0f
                    val color = colors.riskPalette(level).accent

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = "${level.displayName} Risk", style = MaterialTheme.typography.labelSmall, color = colors.textPrimary)
                            Text(text = "$count (${(fraction * 100).toInt()}%)", style = MaterialTheme.typography.labelSmall.withTabularNums(), fontWeight = FontWeight.Bold, color = color)
                        }

                        LinearProgressIndicator(
                            progress = { fraction },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                            color = color,
                            trackColor = colors.surfaceTonal,
                            strokeCap = StrokeCap.Round
                        )
                    }
                }

                if (historyLogs.size >= 2) {
                    HorizontalDivider(color = colors.border)
                    Text(text = stringResource(R.string.timeline_risk_trend), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                    TimeSeriesTrendChart(logs = historyLogs)
                }
            }
        }
    }
}

@Composable
private fun TimeSeriesTrendChart(logs: List<HeatRiskLogEntity>) {
    val colors = HeatHealthTheme.colors
    val sorted = remember(logs) { logs.sortedBy { it.timestamp } }
    val primaryColor = colors.brandPrimary

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(colors.surfaceAccent.copy(alpha = 0.5f))
                .padding(14.dp)
        ) {
            val width = size.width
            val height = size.height

            if (sorted.size >= 2) {
                val stepX = width / (sorted.size - 1)
                val points = sorted.mapIndexed { index, log ->
                    val riskLevel = RiskLevel.fromDisplayName(log.riskLevel)
                    val value = when (riskLevel) {
                        RiskLevel.LOW -> 1f
                        RiskLevel.MODERATE -> 2f
                        RiskLevel.HIGH -> 3f
                        RiskLevel.VERY_HIGH, RiskLevel.EXTREME -> 4f
                        else -> 1f
                    }
                    val x = index * stepX
                    val y = height - ((value - 1f) / 3f * height)
                    Offset(x, y)
                }

                val path = Path().apply {
                    moveTo(points.first().x, points.first().y)
                    for (i in 1 until points.size) {
                        lineTo(points[i].x, points[i].y)
                    }
                }

                drawPath(path = path, color = primaryColor, style = Stroke(width = 4.5f, cap = StrokeCap.Round))
                points.forEach { pt -> drawCircle(color = primaryColor, radius = 5.5f, center = pt) }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = stringResource(R.string.oldest), style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
            Text(text = stringResource(R.string.timeline_trend), style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
            Text(text = stringResource(R.string.latest), style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
        }
    }
}

@Composable
private fun StudentInsightsCard(insights: List<String>) {
    val colors = HeatHealthTheme.colors
    HeatHealthCard(containerColor = colors.surface) {
        Column(modifier = Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier.size(36.dp).clip(CircleShape).background(colors.statusWarning.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.Lightbulb, contentDescription = null, tint = colors.statusWarning, modifier = Modifier.size(20.dp))
                }
                Text(text = stringResource(R.string.student_friendly_insights), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = colors.textPrimary)
            }

            insights.forEach { insight ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                    Box(
                        modifier = Modifier.size(22.dp).clip(CircleShape).background(colors.surfaceAccent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = colors.brandPrimary, modifier = Modifier.size(12.dp))
                    }
                    Text(text = insight, style = MaterialTheme.typography.bodySmall, color = colors.textPrimary)
                }
            }
        }
    }
}

@Composable
private fun HistoryRecordCard(
    log: HeatRiskLogEntity,
    onDelete: () -> Unit
) {
    val colors = HeatHealthTheme.colors
    val riskLevel = RiskLevel.fromDisplayName(log.riskLevel)

    val formattedDate = remember(log.timestamp) {
        try {
            val instant = Instant.ofEpochMilli(log.timestamp)
            DateTimeFormatter.ofPattern("MMM dd, yyyy • hh:mm a", Locale.US)
                .withZone(ZoneId.systemDefault())
                .format(instant)
        } catch (e: Exception) {
            log.isoTimestamp.take(16).replace("T", " ")
        }
    }

    HeatHealthCard(containerColor = colors.surface, cornerRadius = 20.dp) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RiskBadge(level = riskLevel, score = log.riskScore)
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(34.dp).clip(CircleShape).background(colors.surfaceTonal)
                ) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete record", tint = colors.statusDanger, modifier = Modifier.size(16.dp))
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                    Icon(imageVector = Icons.Default.LocationOn, contentDescription = null, tint = colors.brandPrimary, modifier = Modifier.size(16.dp))
                    Text(text = log.locationLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(imageVector = Icons.Default.History, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(14.dp))
                    Text(text = formattedDate, style = MaterialTheme.typography.labelSmall.withTabularNums(), color = colors.textSecondary)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.surfaceTonal)
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(imageVector = Icons.Default.Thermostat, contentDescription = null, tint = colors.brandPrimary, modifier = Modifier.size(14.dp))
                    Text(text = "${log.temperatureCelsius}°C", style = MaterialTheme.typography.labelSmall.withTabularNums(), color = colors.textPrimary)
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(imageVector = Icons.Default.WaterDrop, contentDescription = null, tint = colors.brandPrimary, modifier = Modifier.size(14.dp))
                    Text(text = "${log.humidityPercent}%", style = MaterialTheme.typography.labelSmall.withTabularNums(), color = colors.textPrimary)
                }

                Text(text = "Feels ${log.feelsLikeCelsius}°C", style = MaterialTheme.typography.labelSmall.withTabularNums(), fontWeight = FontWeight.Bold, color = colors.brandPrimary)
            }
        }
    }
}

@Composable
private fun EmptyHistoryCard(periodName: String) {
    val colors = HeatHealthTheme.colors
    HeatHealthCard(containerColor = colors.surface) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(imageVector = Icons.Default.History, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(36.dp))
            Text(
                text = stringResource(R.string.no_predictions_recorded_for, periodName),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.fetch_live_risk_to_build_history),
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}
