package com.heathealth.app.ui.screens

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.heathealth.app.R
import com.heathealth.app.data.local.entity.AlertLogEntity
import com.heathealth.app.data.model.DashboardUiState
import com.heathealth.app.data.model.RiskLevel
import com.heathealth.app.network.dto.UpcomingForecastItemDto
import com.heathealth.app.ui.components.HeatHealthCard
import com.heathealth.app.ui.components.RiskBadge
import com.heathealth.app.ui.components.SectionHeader
import com.heathealth.app.ui.components.bounceClick
import com.heathealth.app.ui.theme.HeatHealthTheme
import com.heathealth.app.ui.theme.withTabularNums
import com.heathealth.app.util.NotificationHelper
import com.heathealth.app.viewmodel.AlertsViewModel
import com.heathealth.app.viewmodel.UpcomingForecastUiState
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun AlertsScreen(
    viewModel: AlertsViewModel = viewModel(),
    onNavigateHome: () -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val colors = HeatHealthTheme.colors
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val alertsUiState by viewModel.alertsUiState.collectAsState()
    val upcomingForecastState by viewModel.upcomingForecastState.collectAsState()
    val alertHistory by viewModel.alertHistory.collectAsState()
    val userPrefs by viewModel.userPreferences.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val feedbackMessage by viewModel.feedbackMessage.collectAsState()

    var hasNotificationPermission by remember {
        mutableStateOf(NotificationHelper.hasNotificationPermission(context))
    }
    var pendingActionAfterGrant by remember { mutableStateOf<String?>(null) }

    fun openNotificationSettings() {
        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        }
        context.startActivity(intent)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasNotificationPermission = NotificationHelper.hasNotificationPermission(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotificationPermission = NotificationHelper.hasNotificationPermission(context)
        val pending = pendingActionAfterGrant
        pendingActionAfterGrant = null
        if (granted || hasNotificationPermission) {
            when (pending) {
                "test_alert" -> viewModel.triggerLocalTestNotification(context)
                "enable_alerts" -> viewModel.updateHeatAlertsEnabled(context, true)
            }
        } else {
            coroutineScope.launch {
                val res = snackbarHostState.showSnackbar(
                    message = "Notification permission denied — enable it in Settings to receive alerts.",
                    actionLabel = "Settings",
                    duration = SnackbarDuration.Long
                )
                if (res == SnackbarResult.ActionPerformed) {
                    openNotificationSettings()
                }
            }
        }
    }

    LaunchedEffect(feedbackMessage) {
        feedbackMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
            viewModel.clearFeedbackMessage()
        }
    }

    fun requestNotificationPermissionOrRun(actionTag: String, onAlreadyGranted: () -> Unit) {
        val currentlyGranted = NotificationHelper.hasNotificationPermission(context)
        hasNotificationPermission = currentlyGranted
        if (currentlyGranted) {
            onAlreadyGranted()
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pendingActionAfterGrant = actionTag
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            coroutineScope.launch {
                val res = snackbarHostState.showSnackbar(
                    message = "Notifications are disabled for HeatHealth in system settings.",
                    actionLabel = "Settings",
                    duration = SnackbarDuration.Long
                )
                if (res == SnackbarResult.ActionPerformed) {
                    openNotificationSettings()
                }
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = colors.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Bar with Prominent Home Back Button + Title + Refresh
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 42.dp)
                            .clip(CircleShape)
                            .background(colors.surfaceAccent)
                            .border(1.dp, colors.borderStrong, CircleShape)
                            .bounceClick(onClick = onNavigateHome)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Home",
                            tint = colors.brandPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = null,
                            tint = colors.brandPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(R.string.nav_home),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = colors.brandPrimary
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.smart_heat_alerts),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stringResource(R.string.smart_heat_alerts_sub),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IconButton(
                    onClick = { viewModel.refreshAlerts() },
                    enabled = !isRefreshing,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(colors.surface)
                        .border(1.dp, colors.border, CircleShape)
                ) {
                    if (isRefreshing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = colors.brandPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh Data",
                            tint = colors.brandPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Section A: Live Environmental Thermal Risk
            SectionHeader(title = stringResource(R.string.live_environmental_thermal_risk))

            SmartHeatDashboardCard(
                uiState = alertsUiState,
                onRetry = { viewModel.refreshAlerts() }
            )

            // Section B: Upcoming High-Risk Periods
            SectionHeader(title = stringResource(R.string.upcoming_high_risk_periods))

            UpcomingForecastSection(forecastState = upcomingForecastState)

            // Section C: Alert History Feed with Severity Strips & Clean Empty State
            SectionHeader(
                title = stringResource(R.string.alert_history_advisories),
                trailingAction = if (alertHistory.isNotEmpty()) {
                    {
                        IconButton(
                            onClick = { viewModel.clearAlertHistory() },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(colors.surface)
                                .border(1.dp, colors.border, CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = stringResource(R.string.btn_clear_all),
                                tint = colors.textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                } else null
            )

            AlertHistorySection(alertLogs = alertHistory)

            // Section D: Notification Preferences & Controls
            SectionHeader(title = stringResource(R.string.notification_preferences_controls))

            NotificationPreferencesCard(
                hasPermission = hasNotificationPermission,
                heatAlertsEnabled = userPrefs.heatAlertsEnabled,
                alertThreshold = userPrefs.alertThreshold,
                reminderFrequency = userPrefs.reminderFrequencyHours,
                onToggleEnabled = { enabled ->
                    if (enabled) {
                        requestNotificationPermissionOrRun("enable_alerts") {
                            viewModel.updateHeatAlertsEnabled(context, true)
                        }
                    } else {
                        viewModel.updateHeatAlertsEnabled(context, false)
                    }
                },
                onThresholdSelected = { threshold -> viewModel.updateAlertThreshold(threshold) },
                onFrequencySelected = { freq -> viewModel.updateReminderFrequencyHours(freq) },
                onOpenSettings = { openNotificationSettings() },
                onRequestPermission = {
                    requestNotificationPermissionOrRun("enable_alerts") {
                        openNotificationSettings()
                    }
                },
                onTestAlert = {
                    requestNotificationPermissionOrRun("test_alert") {
                        viewModel.triggerLocalTestNotification(context)
                    }
                }
            )

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun SmartHeatDashboardCard(
    uiState: DashboardUiState,
    onRetry: () -> Unit
) {
    val colors = HeatHealthTheme.colors
    val risk = uiState.riskPrediction.level
    val palette = colors.riskPalette(risk)

    HeatHealthCard(containerColor = colors.surface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (uiState.isLoading) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(color = colors.brandPrimary, modifier = Modifier.size(26.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.evaluating_heat_health_metrics),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }
            } else if (uiState.errorMessage != null && uiState.weatherData.temperatureCelsius == null) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val highPalette = colors.riskPalette(RiskLevel.HIGH)
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(highPalette.badgeBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = highPalette.accent, modifier = Modifier.size(24.dp))
                    }
                    Text(
                        text = stringResource(R.string.prediction_data_unavailable),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Text(
                        text = uiState.errorMessage ?: "Unable to connect to weather & prediction backend.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        textAlign = TextAlign.Center
                    )
                    OutlinedButton(onClick = onRetry, shape = CircleShape) {
                        Text(text = stringResource(R.string.btn_retry), fontWeight = FontWeight.Bold, color = colors.brandPrimary)
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        RiskBadge(level = risk)
                        Text(
                            text = uiState.locationLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (uiState.lastUpdated.isNotEmpty()) {
                        Text(
                            text = uiState.lastUpdated.take(16).replace("T", " "),
                            style = MaterialTheme.typography.labelSmall.withTabularNums(),
                            color = colors.textMuted
                        )
                    }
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Thermostat, contentDescription = null, tint = colors.brandPrimary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${uiState.weatherData.feelsLikeCelsius ?: uiState.weatherData.temperatureCelsius ?: "--"}°C",
                                style = MaterialTheme.typography.titleMedium.withTabularNums(),
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                        }
                        Text(text = stringResource(R.string.feels_like), style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.WaterDrop, contentDescription = null, tint = colors.brandPrimary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${uiState.weatherData.humidityPercent ?: "--"}%",
                                style = MaterialTheme.typography.titleMedium.withTabularNums(),
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                        }
                        Text(text = stringResource(R.string.humidity), style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = uiState.riskPrediction.method,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.brandPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(text = "Engine", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                    }
                }

                if (uiState.factors.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = stringResource(R.string.contributing_factors),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        uiState.factors.forEach { factor ->
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Top) {
                                Text(text = "•", style = MaterialTheme.typography.bodySmall, color = palette.accent)
                                Text(text = factor, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                            }
                        }
                    }
                }

                HorizontalDivider(color = colors.border)

                uiState.recommendations.take(3).forEach { rec ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(colors.surfaceAccent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = colors.brandPrimary, modifier = Modifier.size(14.dp))
                        }
                        Column {
                            Text(text = rec.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                            Text(text = rec.description, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UpcomingForecastSection(
    forecastState: UpcomingForecastUiState
) {
    val colors = HeatHealthTheme.colors
    HeatHealthCard(containerColor = colors.surface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (forecastState.isLoading) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(color = colors.brandPrimary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = stringResource(R.string.loading_hourly_forecast), style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                }
            } else if (!forecastState.isAvailable || forecastState.items.isEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(18.dp))
                    Text(
                        text = forecastState.errorMessage ?: stringResource(R.string.no_upcoming_high_risk_periods),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
            } else {
                forecastState.items.take(4).forEach { item ->
                    UpcomingForecastRow(item = item)
                }
            }
        }
    }
}

@Composable
private fun UpcomingForecastRow(item: UpcomingForecastItemDto) {
    val colors = HeatHealthTheme.colors
    val riskLevel = RiskLevel.fromDisplayName(item.riskLevel)
    val palette = colors.riskPalette(riskLevel)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(palette.cardBg)
            .border(1.dp, palette.border, RoundedCornerShape(16.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f).padding(end = 8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(palette.badgeBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = Icons.Default.Schedule, contentDescription = null, tint = palette.accent, modifier = Modifier.size(18.dp))
            }
            Column {
                Text(text = item.timePeriod, style = MaterialTheme.typography.titleSmall.withTabularNums(), fontWeight = FontWeight.Bold, color = colors.textPrimary)
                Text(
                    text = "${item.temperatureC.toInt()}°C (Feels ${item.apparentTemperatureC?.toInt() ?: item.temperatureC.toInt()}°C) • ${item.humidityPercent.toInt()}% RH",
                    style = MaterialTheme.typography.bodySmall.withTabularNums(),
                    color = colors.textSecondary
                )
            }
        }

        RiskBadge(level = riskLevel)
    }
}

@Composable
private fun AlertHistorySection(
    alertLogs: List<AlertLogEntity>
) {
    val colors = HeatHealthTheme.colors
    if (alertLogs.isEmpty()) {
        HeatHealthCard(containerColor = colors.surface) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Crisp Layered Empty State Vector Graphic
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(colors.surfaceAccent.copy(alpha = 0.45f)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .clip(CircleShape)
                            .background(colors.surfaceAccent)
                            .border(1.dp, colors.borderStrong, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsNone,
                            contentDescription = null,
                            tint = colors.brandPrimary,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.no_historical_heat_risk_alerts),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "You're all clear. Warnings will appear here with severity indicators when heat stress reaches your alert threshold.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            alertLogs.forEach { alert ->
                AlertHistoryCard(alert = alert)
            }
        }
    }
}

@Composable
private fun AlertHistoryCard(alert: AlertLogEntity) {
    val colors = HeatHealthTheme.colors
    val riskLevel = RiskLevel.fromDisplayName(alert.riskLevel)
    val palette = colors.riskPalette(riskLevel)

    val formattedTime = remember(alert.timestamp, alert.isoTimestamp) {
        try {
            if (alert.timestamp > 0L) {
                val now = System.currentTimeMillis()
                val diffMs = (now - alert.timestamp).coerceAtLeast(0L)
                val exactTime = DateTimeFormatter.ofPattern("hh:mm a", Locale.US)
                    .withZone(ZoneId.systemDefault())
                    .format(Instant.ofEpochMilli(alert.timestamp))
                val exactDate = DateTimeFormatter.ofPattern("MMM dd, hh:mm a", Locale.US)
                    .withZone(ZoneId.systemDefault())
                    .format(Instant.ofEpochMilli(alert.timestamp))
                when {
                    diffMs < 60_000L -> "Just now • $exactTime"
                    diffMs < 3_600_000L -> "${diffMs / 60_000L}m ago • $exactTime"
                    diffMs < 86_400_000L -> "${diffMs / 3_600_000L}h ago • $exactTime"
                    diffMs < 604_800_000L -> "${diffMs / 86_400_000L}d ago • $exactDate"
                    else -> exactDate
                }
            } else {
                alert.isoTimestamp.take(16).replace("T", " ")
            }
        } catch (_: Exception) {
            alert.isoTimestamp.take(16).replace("T", " ")
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, colors.border),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            // Left Vertical Severity Color Strip
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(palette.accent)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = alert.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    )
                    RiskBadge(level = riskLevel)
                }

                Text(
                    text = alert.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = alert.triggerSource,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = colors.brandPrimary
                    )
                    Text(
                        text = formattedTime,
                        style = MaterialTheme.typography.labelSmall.withTabularNums(),
                        color = colors.textMuted
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NotificationPreferencesCard(
    hasPermission: Boolean,
    heatAlertsEnabled: Boolean,
    alertThreshold: String,
    reminderFrequency: Int,
    onToggleEnabled: (Boolean) -> Unit,
    onThresholdSelected: (String) -> Unit,
    onFrequencySelected: (Int) -> Unit,
    onOpenSettings: () -> Unit,
    onRequestPermission: () -> Unit,
    onTestAlert: () -> Unit
) {
    val colors = HeatHealthTheme.colors
    HeatHealthCard(containerColor = colors.surface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val highPalette = colors.riskPalette(RiskLevel.HIGH)
            // Permission Status Row (tap row to grant permission or open notification settings)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (hasPermission) colors.surfaceAccent else highPalette.badgeBg)
                    .bounceClick(onClick = onRequestPermission)
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (hasPermission) Icons.Default.CheckCircle else Icons.Default.Warning,
                        contentDescription = null,
                        tint = if (hasPermission) colors.brandPrimary else highPalette.accent,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = if (hasPermission) stringResource(R.string.notification_perm_granted) else stringResource(R.string.notification_perm_required),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = if (hasPermission) stringResource(R.string.android_notifications_enabled) else stringResource(R.string.tap_to_enable_system_perm),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                }

                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(colors.surface)
                ) {
                    Icon(imageVector = Icons.Default.Settings, contentDescription = "Open Settings", tint = colors.brandPrimary, modifier = Modifier.size(18.dp))
                }
            }

            // Toggle Smart Heat Alerts
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                    Text(text = stringResource(R.string.enable_smart_heat_alerts), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                    Text(text = stringResource(R.string.periodically_check_live_risk), style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                }

                Switch(
                    checked = heatAlertsEnabled,
                    onCheckedChange = onToggleEnabled,
                    colors = SwitchDefaults.colors(checkedThumbColor = colors.onBrandPrimary, checkedTrackColor = colors.brandPrimary)
                )
            }

            HorizontalDivider(color = colors.border)

            // Threshold Selector Chips (FlowRow for multilingual safety)
            Text(text = stringResource(R.string.alert_trigger_threshold), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = colors.textPrimary)
            val thresholdOptions = listOf(
                "Moderate" to stringResource(R.string.threshold_moderate),
                "High" to stringResource(R.string.threshold_high),
                "Extreme" to stringResource(R.string.threshold_extreme)
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                thresholdOptions.forEach { (value, label) ->
                    val isSelected = alertThreshold.equals(value, ignoreCase = true)
                    FilterChip(
                        selected = isSelected,
                        onClick = { onThresholdSelected(value) },
                        label = { Text(label, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) },
                        leadingIcon = if (isSelected) {
                            { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null,
                        shape = CircleShape,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.brandPrimary,
                            selectedLabelColor = colors.onBrandPrimary,
                            selectedLeadingIconColor = colors.onBrandPrimary,
                            containerColor = colors.surfaceTonal,
                            labelColor = colors.textPrimary
                        )
                    )
                }
            }

            // Check Frequency Selector Chips
            Text(text = stringResource(R.string.check_frequency_cooldown), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = colors.textPrimary)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(1 to "1 Hour", 2 to "2 Hours", 4 to "4 Hours").forEach { (hours, label) ->
                    val isSelected = reminderFrequency == hours
                    FilterChip(
                        selected = isSelected,
                        onClick = { onFrequencySelected(hours) },
                        label = { Text(label, style = MaterialTheme.typography.labelMedium.withTabularNums(), fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) },
                        shape = CircleShape,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.brandPrimary,
                            selectedLabelColor = colors.onBrandPrimary,
                            containerColor = colors.surfaceTonal,
                            labelColor = colors.textPrimary
                        )
                    )
                }
            }

            Button(
                onClick = onTestAlert,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.brandPrimary,
                    contentColor = colors.onBrandPrimary
                ),
                shape = CircleShape
            ) {
                Icon(imageVector = Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = stringResource(R.string.btn_trigger_sample_heat_alert), fontWeight = FontWeight.Bold)
            }
        }
    }
}
