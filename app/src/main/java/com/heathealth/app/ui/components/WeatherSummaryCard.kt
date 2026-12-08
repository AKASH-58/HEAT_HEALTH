package com.heathealth.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbCloudy
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.heathealth.app.R
import com.heathealth.app.data.model.DataSource
import com.heathealth.app.data.model.RiskLevel
import com.heathealth.app.data.model.RiskPrediction
import com.heathealth.app.data.model.WeatherData
import com.heathealth.app.ui.theme.HeatHealthTheme
import com.heathealth.app.ui.theme.withTabularNums
import java.util.Locale

@Composable
fun WeatherSummaryCard(
    weatherData: WeatherData,
    locationLabel: String = "",
    dataSource: DataSource = DataSource.LIVE,
    lastUpdated: String = "",
    riskPrediction: RiskPrediction? = null,
    onMyLocationClick: (() -> Unit)? = null,
    onRefreshClick: (() -> Unit)? = null,
    peakHeatWindow: String? = null
) {
    val colors = HeatHealthTheme.colors
    val effectiveRiskLevel = riskPrediction?.level ?: RiskLevel.LOW
    val riskPalette = colors.riskPalette(effectiveRiskLevel)

    val animatedHeroStart by animateColorAsState(
        targetValue = riskPalette.heroGradientStart,
        animationSpec = tween(durationMillis = 550),
        label = "heroGradStart"
    )
    val animatedHeroEnd by animateColorAsState(
        targetValue = riskPalette.heroGradientEnd,
        animationSpec = tween(durationMillis = 550),
        label = "heroGradEnd"
    )

    val extremePulseTransition = rememberInfiniteTransition(label = "extremeHeroBorder")
    val pulseBorderAlpha by extremePulseTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "extremePulseAlpha"
    )

    val heroBorderBrush = if (riskPalette.isExtremePulsing) {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = pulseBorderAlpha),
                riskPalette.heroGlowColor.copy(alpha = pulseBorderAlpha)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.30f),
                Color.White.copy(alpha = 0.12f)
            )
        )
    }

    val conditionText = weatherData.weatherCondition ?: "Clear Sky"
    val conditionIcon = when {
        conditionText.contains("Clear", ignoreCase = true) -> Icons.Default.WbSunny
        conditionText.contains("Rain", ignoreCase = true) || conditionText.contains("Drizzle", ignoreCase = true) -> Icons.Default.WaterDrop
        conditionText.contains("Cloud", ignoreCase = true) || conditionText.contains("Overcast", ignoreCase = true) -> Icons.Default.WbCloudy
        else -> Icons.Default.WbSunny
    }

    val isLive = dataSource == DataSource.LIVE && !weatherData.isStale
    val isStale = weatherData.isStale || dataSource == DataSource.CACHED
    val isUnavailable = dataSource == DataSource.UNAVAILABLE

    val badgeText = when {
        isLive -> stringResource(R.string.live_data)
        dataSource == DataSource.DEMO -> stringResource(R.string.demonstration_data)
        isStale -> stringResource(R.string.cached_data_offline)
        else -> stringResource(R.string.unavailable)
    }

    val heroShape = RoundedCornerShape(28.dp)

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // 1. Live Atmospheric Hero Command Center
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = if (colors.isDark) 10.dp else 8.dp,
                    shape = heroShape,
                    ambientColor = animatedHeroStart.copy(alpha = 0.45f),
                    spotColor = animatedHeroEnd.copy(alpha = 0.45f)
                ),
            shape = heroShape,
            border = BorderStroke(if (riskPalette.isExtremePulsing) 1.5.dp else 1.dp, heroBorderBrush),
            colors = CardDefaults.cardColors(containerColor = animatedHeroStart),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(animatedHeroStart, animatedHeroEnd)
                        )
                    )
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    // Header Row: Interactive Location Pill & Live Status
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.16f))
                                    .border(1.dp, Color.White.copy(alpha = 0.24f), CircleShape)
                                    .then(
                                        if (onMyLocationClick != null) {
                                            Modifier.bounceClick(onClick = onMyLocationClick)
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = "Use Device Location",
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = locationLabel.ifBlank { stringResource(R.string.weather_summary) },
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(top = 6.dp, start = 4.dp)
                            ) {
                                Icon(
                                    imageVector = conditionIcon,
                                    contentDescription = conditionText,
                                    tint = Color.White.copy(alpha = 0.90f),
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = conditionText,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White.copy(alpha = 0.90f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (onRefreshClick != null) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.16f))
                                        .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                                        .bounceClick(onClick = onRefreshClick),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "Refresh Weather",
                                        tint = Color.White,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.18f))
                                    .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = if (isLive) Icons.Default.CheckCircle else Icons.Default.Warning,
                                    contentDescription = "Status",
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = badgeText,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    // 220° Custom Canvas Thermal Arc Gauge + Bold Tabular Temperature Readout
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(Color.Black.copy(alpha = 0.18f))
                            .border(1.dp, Color.White.copy(alpha = 0.20f), RoundedCornerShape(22.dp))
                            .padding(horizontal = 14.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (riskPrediction != null) {
                            HeatRiskGauge(
                                score = riskPrediction.score ?: (weatherData.temperatureCelsius?.toDouble() ?: 25.0),
                                riskLevel = riskPrediction.level,
                                size = 144.dp,
                                strokeWidth = 13.dp,
                                isSemiCircular = false,
                                onHeroSurface = true
                            )
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = if (riskPrediction != null) 14.dp else 4.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "AMBIENT VS FEELS LIKE",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.78f)
                            )

                            Row(verticalAlignment = Alignment.Bottom) {
                                AnimatedContent(
                                    targetState = if (weatherData.temperatureCelsius != null) "${weatherData.temperatureCelsius}°" else "--°",
                                    label = "ambientTemp"
                                ) { tempText ->
                                    Text(
                                        text = tempText,
                                        style = MaterialTheme.typography.displayLarge.withTabularNums(),
                                        color = Color.White
                                    )
                                }
                                Text(
                                    text = "C",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White.copy(alpha = 0.85f),
                                    modifier = Modifier.padding(bottom = 8.dp, start = 2.dp)
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.22f))
                                    .border(1.dp, Color.White.copy(alpha = 0.30f), CircleShape)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "${stringResource(R.string.feels_like)} ${weatherData.feelsLikeCelsius ?: weatherData.temperatureCelsius ?: "--"}°C",
                                    style = MaterialTheme.typography.labelMedium.withTabularNums(),
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }

                            val maxStr = if (weatherData.maxTemperatureCelsius != null) "${weatherData.maxTemperatureCelsius}°" else "--"
                            val minStr = if (weatherData.minTemperatureCelsius != null) "${weatherData.minTemperatureCelsius}°" else "--"
                            Text(
                                text = "Low $minStr • High $maxStr",
                                style = MaterialTheme.typography.labelSmall.withTabularNums(),
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }

                    // Crisp Student Action Banner
                    val windowPrefix = if (!peakHeatWindow.isNullOrBlank()) "Peak heat around $peakHeatWindow — " else ""
                    val studentTip = when (effectiveRiskLevel) {
                        RiskLevel.LOW -> "Comfortable campus weather — ideal for walking between classes."
                        RiskLevel.MODERATE -> "${windowPrefix}carry your water bottle and pick shaded campus paths."
                        RiskLevel.HIGH -> "${windowPrefix}stick to shaded campus routes and skip midday outdoor sports."
                        RiskLevel.VERY_HIGH, RiskLevel.EXTREME -> "${windowPrefix}move breaks and study sessions inside AC lounges."
                        else -> "Stay hydrated and monitor campus heat updates."
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.16f))
                            .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(16.dp))
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lightbulb,
                                contentDescription = "Action Tip",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = studentTip,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // 2. Interactive Asymmetric Bento Metrics Grid
        BentoWeatherMetricsGrid(
            weatherData = weatherData,
            lastUpdated = lastUpdated,
            isStale = isStale,
            isUnavailable = isUnavailable
        )
    }
}

@Composable
private fun BentoWeatherMetricsGrid(
    weatherData: WeatherData,
    lastUpdated: String,
    isStale: Boolean,
    isUnavailable: Boolean
) {
    val colors = HeatHealthTheme.colors
    var expandedMetricHint by remember { mutableStateOf<String?>(null) }

    val uvVal = weatherData.uvIndex
    val (uvStatus, uvColor) = when {
        uvVal == null -> "Unavailable" to colors.textMuted
        uvVal < 3.0 -> "Low" to colors.riskPalette(RiskLevel.LOW).accent
        uvVal < 6.0 -> "Moderate" to colors.riskPalette(RiskLevel.MODERATE).accent
        uvVal < 8.0 -> "High" to colors.riskPalette(RiskLevel.HIGH).accent
        else -> "Very High" to colors.riskPalette(RiskLevel.VERY_HIGH).accent
    }
    val uvProgress = uvVal?.let { (it / 11.0).toFloat().coerceIn(0f, 1f) }

    val humVal = weatherData.humidityPercent
    val (humStatus, humColor) = when {
        humVal == null -> "Unavailable" to colors.textMuted
        humVal < 30 -> "Dry Air" to colors.riskPalette(RiskLevel.MODERATE).accent
        humVal <= 65 -> "Balanced" to colors.humidityAccent
        else -> "Muggy" to colors.riskPalette(RiskLevel.HIGH).accent
    }
    val humProgress = humVal?.let { (it / 100f).coerceIn(0f, 1f) }

    val windVal = weatherData.windSpeedKmh
    val (windStatus, windColor) = when {
        windVal == null -> "Unavailable" to colors.textMuted
        windVal < 8 -> "Calm" to colors.windAccent
        windVal <= 22 -> "Breezy" to colors.windAccent
        else -> "Gusty" to colors.riskPalette(RiskLevel.MODERATE).accent
    }

    val cloudVal = weatherData.cloudCoverPercent
    val (cloudStatus, cloudColor) = when {
        cloudVal == null -> "Unavailable" to colors.textMuted
        cloudVal < 25 -> "Clear Sun" to colors.sunAccent
        cloudVal <= 65 -> "Partly Cloudy" to colors.cloudAccent
        else -> "Shaded Sky" to colors.windAccent
    }

    val pressureVal = weatherData.pressureHpa
    val (pressureStatus, pressureColor) = when {
        pressureVal == null -> "Unavailable" to colors.textMuted
        pressureVal < 1005 -> "Low" to colors.riskPalette(RiskLevel.MODERATE).accent
        pressureVal <= 1020 -> "Steady" to colors.pressureAccent
        else -> "High" to colors.brandPrimary
    }

    val hasSunTimes = !weatherData.sunrise.isNullOrBlank() || !weatherData.sunset.isNullOrBlank()
    val sunValue = if (hasSunTimes) {
        val sr = weatherData.sunrise ?: "--"
        val ss = weatherData.sunset ?: "--"
        "$sr • $ss"
    } else {
        "-- / --"
    }
    val sunStatus = if (hasSunTimes) "Daylight" else "Unavailable"

    HeatHealthCard(containerColor = colors.surface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.weather_summary),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Text(
                    text = "Tap any tile",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textMuted
                )
            }

            // Asymmetric Row 1: Wide UV Index card with mini progress bar + Humidity card with mini progress bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BentoMetricTile(
                    icon = Icons.Default.WbSunny,
                    label = "UV Index",
                    value = if (uvVal != null) String.format(Locale.US, "%.1f", uvVal) else "--",
                    status = uvStatus,
                    accentColor = uvColor,
                    progressFraction = uvProgress,
                    onClick = {
                        expandedMetricHint = "UV ${if (uvVal != null) String.format(Locale.US, "%.1f", uvVal) else "--"} ($uvStatus) — Use SPF 30+ sunglasses if crossing open lawns."
                    },
                    modifier = Modifier.weight(1.12f)
                )
                BentoMetricTile(
                    icon = Icons.Default.WaterDrop,
                    label = stringResource(R.string.humidity),
                    value = if (humVal != null) "$humVal%" else "--%",
                    status = humStatus,
                    accentColor = humColor,
                    progressFraction = humProgress,
                    onClick = {
                        expandedMetricHint = "Humidity ${humVal ?: "--"}% ($humStatus) — Sweat evaporation slows down above 65%."
                    },
                    modifier = Modifier.weight(0.88f)
                )
            }

            // Asymmetric Row 2: Wind Speed + Cloud Cover
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BentoMetricTile(
                    icon = Icons.Default.Air,
                    label = stringResource(R.string.wind),
                    value = if (windVal != null) {
                        "$windVal km/h ${weatherData.windDirectionText ?: ""}".trim()
                    } else "-- km/h",
                    status = windStatus,
                    accentColor = windColor,
                    onClick = {
                        expandedMetricHint = "Wind ${windVal ?: "--"} km/h ($windStatus) — Cross-breezes help cool shaded corridors."
                    },
                    modifier = Modifier.weight(0.92f)
                )
                BentoMetricTile(
                    icon = Icons.Default.WbCloudy,
                    label = "Cloud Cover",
                    value = if (cloudVal != null) "$cloudVal%" else "--%",
                    status = cloudStatus,
                    accentColor = cloudColor,
                    onClick = {
                        expandedMetricHint = "Cloud cover ${cloudVal ?: "--"}% ($cloudStatus) — Direct solar load rises sharply under clear skies."
                    },
                    modifier = Modifier.weight(1.08f)
                )
            }

            // Asymmetric Row 3: Pressure + Sunrise / Sunset
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BentoMetricTile(
                    icon = Icons.Default.Compress,
                    label = "Pressure",
                    value = if (pressureVal != null) "$pressureVal hPa" else "-- hPa",
                    status = pressureStatus,
                    accentColor = pressureColor,
                    onClick = {
                        expandedMetricHint = "Barometric pressure ${pressureVal ?: "--"} hPa ($pressureStatus)."
                    },
                    modifier = Modifier.weight(0.88f)
                )
                BentoMetricTile(
                    icon = Icons.Default.WbTwilight,
                    label = "Sunrise / Sunset",
                    value = sunValue,
                    status = sunStatus,
                    accentColor = if (hasSunTimes) colors.sunAccent else colors.textMuted,
                    onClick = {
                        expandedMetricHint = if (hasSunTimes) {
                            "Daylight hours ($sunValue) — Plan outdoor workouts near sunrise or after sunset."
                        } else {
                            "Sunrise & sunset telemetry unavailable offline."
                        }
                    },
                    modifier = Modifier.weight(1.12f)
                )
            }

            AnimatedVisibility(visible = expandedMetricHint != null) {
                expandedMetricHint?.let { hint ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.surfaceAccent)
                            .border(1.dp, colors.borderStrong, RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lightbulb,
                            contentDescription = null,
                            tint = colors.brandPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = hint,
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.textPrimary
                        )
                    }
                }
            }

            val timestampText = if (lastUpdated.isNotEmpty()) lastUpdated else weatherData.timestamp
            val sourceText = if (weatherData.source.isNotEmpty()) weatherData.source else "Open-Meteo"
            val statusLabel = when {
                isUnavailable -> "Weather service unreachable"
                isStale -> "Saved observation ($sourceText) • $timestampText"
                timestampText.isNotEmpty() -> "$sourceText • Updated $timestampText"
                else -> sourceText
            }

            Text(
                text = statusLabel,
                style = MaterialTheme.typography.labelSmall.withTabularNums(),
                color = if (isStale || isUnavailable) colors.riskPalette(RiskLevel.MODERATE).accent else colors.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun BentoMetricTile(
    icon: ImageVector,
    label: String,
    value: String,
    status: String,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    progressFraction: Float? = null
) {
    val colors = HeatHealthTheme.colors
    val animatedBarProgress by animateFloatAsState(
        targetValue = progressFraction ?: 0f,
        animationSpec = tween(durationMillis = 600),
        label = "bentoBarProgress"
    )

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(colors.surfaceTonal)
            .border(1.dp, colors.border, RoundedCornerShape(20.dp))
            .bounceClick(onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(accentColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accentColor,
                    modifier = Modifier.size(17.dp)
                )
            }

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.14f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = status,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.withTabularNums(),
                fontWeight = FontWeight.ExtraBold,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (progressFraction != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.15f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedBarProgress)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(accentColor)
                )
            }
        }
    }
}
