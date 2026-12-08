package com.heathealth.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.heathealth.app.R
import com.heathealth.app.data.model.DataSource
import com.heathealth.app.ui.components.CampusCoolMapShortcutCard
import com.heathealth.app.ui.components.CustomMlPredictorCard
import com.heathealth.app.ui.components.DashboardSkeletonPlaceholder
import com.heathealth.app.ui.components.DisclaimerCard
import com.heathealth.app.ui.components.ErrorCardView
import com.heathealth.app.ui.components.HeatHealthLogo
import com.heathealth.app.ui.components.HourlyForecastCard
import com.heathealth.app.ui.components.OfflineStatusBanner
import com.heathealth.app.ui.components.OutdoorActivityPlannerCard
import com.heathealth.app.ui.components.PersonalSafetyDashboardCard
import com.heathealth.app.ui.components.QuickHydrationWidget
import com.heathealth.app.ui.components.RiskIndicatorCard
import com.heathealth.app.ui.components.SafetyRecommendationsCard
import com.heathealth.app.ui.components.WeatherSummaryCard
import com.heathealth.app.ui.components.bounceClick
import com.heathealth.app.ui.theme.HeatHealthTheme
import com.heathealth.app.util.LocationHelper
import com.heathealth.app.util.NotificationHelper
import com.heathealth.app.viewmodel.DashboardViewModel
import kotlinx.coroutines.launch
import java.time.LocalTime

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = viewModel(),
    isDarkTheme: Boolean = isSystemInDarkTheme(),
    onToggleTheme: () -> Unit = {},
    onNavigateToCoolMap: () -> Unit = {},
    onNavigateToRiskHistory: () -> Unit = {},
    onNavigateToAlerts: () -> Unit = {},
    onNavigateToAcademicWellbeing: () -> Unit = {},
    onNavigateToEarlyWarningDashboard: () -> Unit = {},
    onNavigateToInterventions: () -> Unit = {}
) {
    val colors = HeatHealthTheme.colors
    val uiState by viewModel.uiState.collectAsState()
    val studentName by viewModel.studentNickname.collectAsState()
    val recentRiskLogs by viewModel.recentRiskLogs.collectAsState()
    val recentAlertLogs by viewModel.recentAlertLogs.collectAsState()
    val todayWaterIntakeMl by viewModel.todayWaterIntakeMl.collectAsState()
    val dailyWaterTargetMl by viewModel.dailyWaterTargetMl.collectAsState()
    val weeklyWaterTotalMl by viewModel.weeklyWaterTotalMl.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    fun fetchAndApplyDeviceLocation() {
        LocationHelper.fetchDeviceLocation(
            context = context,
            onLocationRetrieved = { result ->
                viewModel.updateCoordinates(result.latitude, result.longitude, result.locationLabel)
            }
        )
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions.values.any { it }
        if (granted) {
            fetchAndApplyDeviceLocation()
        }
    }

    LaunchedEffect(Unit) {
        val permsToRequest = mutableListOf<String>()
        if (LocationHelper.hasLocationPermission(context)) {
            fetchAndApplyDeviceLocation()
        } else {
            permsToRequest += android.Manifest.permission.ACCESS_FINE_LOCATION
            permsToRequest += android.Manifest.permission.ACCESS_COARSE_LOCATION
        }
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU &&
            !NotificationHelper.hasNotificationPermission(context)
        ) {
            permsToRequest += android.Manifest.permission.POST_NOTIFICATIONS
        }
        if (permsToRequest.isNotEmpty()) {
            locationPermissionLauncher.launch(permsToRequest.toTypedArray())
        }
    }

    val peakHeatWindow = remember(uiState.hourlyForecast) {
        val peakHour = uiState.hourlyForecast.maxByOrNull { it.feelsLikeCelsius }
        peakHour?.time
    }

    Scaffold(
        containerColor = colors.background,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            DashboardGreetingHeader(
                studentName = studentName,
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
                onNavigateToAlerts = onNavigateToAlerts
            )

            AnimatedVisibility(visible = uiState.isRefreshing) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape),
                    color = colors.brandPrimary,
                    trackColor = colors.surfaceAccent,
                    strokeCap = StrokeCap.Round
                )
            }

            if (!uiState.isLoading && uiState.dataSource != DataSource.UNAVAILABLE) {
                OfflineStatusBanner(
                    dataSource = uiState.dataSource,
                    isStale = uiState.weatherData.isStale,
                    lastUpdated = uiState.lastUpdated.ifBlank { uiState.weatherData.lastSuccessfulUpdateTimestamp },
                    onRetry = { viewModel.refreshData() }
                )
            }

            AnimatedContent(
                targetState = when {
                    uiState.isLoading && !uiState.isRefreshing -> "loading"
                    uiState.dataSource == DataSource.UNAVAILABLE ||
                        (uiState.errorMessage != null && !uiState.isRefreshing && uiState.dataSource == DataSource.DEMO && uiState.weatherData.isDemoData) -> "error"
                    else -> "content"
                },
                label = "dashboardContentTransition"
            ) { stateKey ->
                when (stateKey) {
                    "loading" -> DashboardSkeletonPlaceholder()
                    "error" -> ErrorCardView(
                        errorMessage = uiState.errorMessage ?: "Unable to load current weather observations.",
                        onRetry = { viewModel.refreshData() },
                        onLoadSample = { viewModel.loadSampleData() }
                    )
                    else -> {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            WeatherSummaryCard(
                                weatherData = uiState.weatherData,
                                locationLabel = uiState.locationLabel,
                                dataSource = uiState.dataSource,
                                lastUpdated = uiState.lastUpdated,
                                riskPrediction = uiState.riskPrediction,
                                peakHeatWindow = peakHeatWindow,
                                onRefreshClick = { viewModel.refreshData() },
                                onMyLocationClick = {
                                    if (LocationHelper.hasLocationPermission(context)) {
                                        fetchAndApplyDeviceLocation()
                                    } else {
                                        locationPermissionLauncher.launch(
                                            arrayOf(
                                                android.Manifest.permission.ACCESS_FINE_LOCATION,
                                                android.Manifest.permission.ACCESS_COARSE_LOCATION
                                            )
                                        )
                                    }
                                }
                            )

                            QuickHydrationWidget(
                                currentMl = todayWaterIntakeMl,
                                targetMl = dailyWaterTargetMl,
                                onAddWaterClick = { addedAmount ->
                                    viewModel.addQuickWater(addedAmount)
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar(
                                            message = "Logged +$addedAmount mL hydration",
                                            duration = SnackbarDuration.Short
                                        )
                                    }
                                }
                            )

                            RiskIndicatorCard(
                                riskPrediction = uiState.riskPrediction,
                                factors = uiState.factors
                            )

                            HourlyForecastCard(
                                hourlyForecast = uiState.hourlyForecast
                            )

                            OutdoorActivityPlannerCard(
                                hourlyForecast = uiState.hourlyForecast
                            )

                            CampusCoolMapShortcutCard(
                                onClick = onNavigateToCoolMap
                            )

                            PersonalSafetyDashboardCard(
                                latestRisk = uiState.riskPrediction,
                                recentRiskLogs = recentRiskLogs,
                                recentAlertLogs = recentAlertLogs,
                                todayWaterIntakeMl = todayWaterIntakeMl,
                                targetWaterIntakeMl = dailyWaterTargetMl,
                                weeklyWaterTotalMl = weeklyWaterTotalMl,
                                weeklyWaterDaysCount = 7
                            )

                            FeatureShortcutCard(
                                title = stringResource(R.string.heat_risk_history_trends),
                                subtitle = stringResource(R.string.view_recorded_prediction_trends),
                                icon = Icons.Default.Analytics,
                                buttonText = stringResource(R.string.btn_view),
                                onClick = onNavigateToRiskHistory
                            )

                            FeatureShortcutCard(
                                title = "Academic & Well-being Detector",
                                subtitle = "Exam deadlines, study capacity & collision alerts",
                                icon = Icons.Default.School,
                                buttonText = stringResource(R.string.btn_view),
                                onClick = onNavigateToAcademicWellbeing
                            )

                            FeatureShortcutCard(
                                title = "Explainable Early Warnings",
                                subtitle = "7-day workload & well-being risk breakdown",
                                icon = Icons.Default.NotificationsActive,
                                buttonText = stringResource(R.string.btn_view),
                                onClick = onNavigateToEarlyWarningDashboard
                            )

                            FeatureShortcutCard(
                                title = "Personalized Interventions",
                                subtitle = "Adaptive study pacing & recovery breaks",
                                icon = Icons.Default.HealthAndSafety,
                                buttonText = stringResource(R.string.btn_view),
                                onClick = onNavigateToInterventions
                            )

                            CustomMlPredictorCard(
                                customState = uiState.customPrediction,
                                onInputsChanged = { temp, hum, wind ->
                                    viewModel.updateCustomInputs(temp, hum, wind)
                                },
                                onPredictClicked = {
                                    viewModel.runCustomMlPrediction()
                                },
                                onResetToCurrentWeather = {
                                    viewModel.updateCustomInputs(
                                        uiState.weatherData.temperatureCelsius?.toDouble() ?: 28.0,
                                        uiState.weatherData.humidityPercent?.toDouble() ?: 50.0,
                                        uiState.weatherData.windSpeedKmh?.toDouble() ?: 10.0
                                    )
                                }
                            )

                            SafetyRecommendationsCard(
                                recommendations = uiState.recommendations
                            )

                            DisclaimerCard(
                                disclaimerText = uiState.disclaimer
                            )

                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeatureShortcutCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    buttonText: String,
    onClick: () -> Unit
) {
    val colors = HeatHealthTheme.colors
    val shape = RoundedCornerShape(22.dp)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (!colors.isDark) {
                    Modifier.shadow(
                        elevation = 3.dp,
                        shape = shape,
                        ambientColor = colors.cardShadow,
                        spotColor = colors.cardShadow
                    )
                } else {
                    Modifier
                }
            )
            .clip(shape)
            .bounceClick(onClick = onClick),
        shape = shape,
        border = BorderStroke(1.dp, colors.border),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.surfaceAccent)
                        .border(1.dp, colors.brandPrimary.copy(alpha = 0.22f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = colors.brandPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
            }

            Row(
                modifier = Modifier
                    .defaultMinSize(minHeight = 38.dp)
                    .clip(CircleShape)
                    .background(colors.surfaceAccent)
                    .border(1.dp, colors.border, CircleShape)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = buttonText,
                    color = colors.brandPrimary,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1
                )
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = colors.brandPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun DashboardGreetingHeader(
    studentName: String = "Student",
    isDarkTheme: Boolean = isSystemInDarkTheme(),
    onToggleTheme: () -> Unit = {},
    onNavigateToAlerts: () -> Unit = {}
) {
    val colors = HeatHealthTheme.colors
    val currentHour = try { LocalTime.now().hour } catch (e: Exception) { 12 }
    val greetingText = when (currentHour) {
        in 5..11 -> "Good Morning"
        in 12..16 -> "Good Afternoon"
        in 17..21 -> "Good Evening"
        else -> "Hello"
    }

    val displayName = if (studentName.isNotBlank()) studentName else "Student"

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp)
        ) {
            HeatHealthLogo(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, colors.borderStrong, RoundedCornerShape(14.dp))
            )

            Column {
                Text(
                    text = "$greetingText, $displayName",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(colors.surface)
                    .border(1.dp, colors.border, CircleShape)
                    .bounceClick(onClick = onToggleTheme),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                    contentDescription = if (isDarkTheme) "Switch to Light Mode" else "Switch to Dark Mode",
                    tint = if (isDarkTheme) colors.sunAccent else colors.brandPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(colors.surface)
                    .border(1.dp, colors.border, CircleShape)
                    .bounceClick(onClick = onNavigateToAlerts),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.NotificationsActive,
                    contentDescription = stringResource(R.string.smart_heat_alerts),
                    tint = colors.brandPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
