package com.heathealth.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbCloudy
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.heathealth.app.R
import com.heathealth.app.data.model.DataSource
import com.heathealth.app.data.model.WeatherData
import com.heathealth.app.ui.theme.BorderLight
import com.heathealth.app.ui.theme.DarkTeal
import com.heathealth.app.ui.theme.HeatAmber
import com.heathealth.app.ui.theme.HeatOrange
import com.heathealth.app.ui.theme.LightMint
import com.heathealth.app.ui.theme.PaleAqua
import com.heathealth.app.ui.theme.StatusDanger
import com.heathealth.app.ui.theme.SurfaceWhite
import com.heathealth.app.ui.theme.TextPrimary
import com.heathealth.app.ui.theme.TextSecondary

@Composable
fun WeatherSummaryCard(
    weatherData: WeatherData,
    locationLabel: String = "",
    dataSource: DataSource = DataSource.LIVE,
    lastUpdated: String = "",
    onMyLocationClick: (() -> Unit)? = null,
    onRefreshClick: (() -> Unit)? = null
) {
    val conditionText = weatherData.weatherCondition ?: "Clear Sky"
    val conditionIcon = when {
        conditionText.contains("Clear", ignoreCase = true) -> Icons.Default.WbSunny
        conditionText.contains("Rain", ignoreCase = true) || conditionText.contains("Drizzle", ignoreCase = true) -> Icons.Default.WaterDrop
        conditionText.contains("Cloud", ignoreCase = true) || conditionText.contains("Overcast", ignoreCase = true) -> Icons.Default.WbCloudy
        else -> Icons.Default.WbCloudy
    }

    val isLive = dataSource == DataSource.LIVE && !weatherData.isStale
    val isStale = weatherData.isStale || dataSource == DataSource.CACHED
    val isUnavailable = dataSource == DataSource.UNAVAILABLE

    val badgeColor = when {
        isLive -> DarkTeal
        isStale -> HeatAmber
        else -> StatusDanger
    }

    val badgeBg = when {
        isLive -> PaleAqua
        isStale -> HeatAmber.copy(alpha = 0.15f)
        else -> StatusDanger.copy(alpha = 0.12f)
    }

    val badgeText = when {
        isLive -> stringResource(R.string.live_data)
        isStale -> "Stale Data"
        else -> "Unavailable"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BorderLight, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header Row: Locality & Live Status Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = stringResource(R.string.weather_summary),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (onMyLocationClick != null) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = "Use Device Location",
                                tint = DarkTeal,
                                modifier = Modifier
                                    .size(16.dp)
                                    .clickable { onMyLocationClick() }
                            )
                        }
                        if (locationLabel.isNotEmpty()) {
                            Text(
                                text = locationLabel,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = if (onMyLocationClick != null) Modifier.clickable { onMyLocationClick() } else Modifier
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (onRefreshClick != null) {
                        IconButton(
                            onClick = onRefreshClick,
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(LightMint)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Refresh Weather",
                                tint = DarkTeal,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(badgeBg)
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (isLive) Icons.Default.CheckCircle else Icons.Default.Warning,
                            contentDescription = "Status",
                            tint = badgeColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = badgeColor,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Main Temperature & Condition Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(PaleAqua.copy(alpha = 0.4f))
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (weatherData.temperatureCelsius != null) "${weatherData.temperatureCelsius}°" else "--°",
                            fontSize = 42.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "C",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkTeal,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }

                    // High / Low Range
                    val maxStr = if (weatherData.maxTemperatureCelsius != null) "${weatherData.maxTemperatureCelsius}°C" else "--"
                    val minStr = if (weatherData.minTemperatureCelsius != null) "${weatherData.minTemperatureCelsius}°C" else "--"
                    Text(
                        text = "High: $maxStr • Low: $minStr",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(DarkTeal.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = conditionIcon,
                            contentDescription = conditionText,
                            tint = DarkTeal,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Text(
                        text = conditionText,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Primary 4 Metrics Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(LightMint)
                    .padding(vertical = 12.dp, horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                WeatherMetricItem(
                    icon = Icons.Default.Thermostat,
                    label = stringResource(R.string.feels_like),
                    value = if (weatherData.feelsLikeCelsius != null) "${weatherData.feelsLikeCelsius}°C" else "N/A",
                    iconColor = HeatOrange,
                    modifier = Modifier.weight(1f)
                )

                WeatherMetricItem(
                    icon = Icons.Default.WaterDrop,
                    label = stringResource(R.string.humidity),
                    value = if (weatherData.humidityPercent != null) "${weatherData.humidityPercent}%" else "N/A",
                    iconColor = DarkTeal,
                    modifier = Modifier.weight(1f)
                )

                WeatherMetricItem(
                    icon = Icons.Default.Air,
                    label = stringResource(R.string.wind),
                    value = if (weatherData.windSpeedKmh != null) "${weatherData.windSpeedKmh}km/h ${weatherData.windDirectionText ?: ""}".trim() else "N/A",
                    iconColor = DarkTeal,
                    modifier = Modifier.weight(1f)
                )

                WeatherMetricItem(
                    icon = Icons.Default.Cloud,
                    label = "Precip",
                    value = if (weatherData.precipitationProbabilityPercent != null) "${weatherData.precipitationProbabilityPercent}%" else "0%",
                    iconColor = DarkTeal,
                    modifier = Modifier.weight(1f)
                )
            }

            // Secondary Extended Metrics Row (Pressure, UV Index, Cloud Cover, Visibility/Sun)
            if (weatherData.pressureHpa != null || weatherData.uvIndex != null || weatherData.cloudCoverPercent != null || weatherData.sunrise != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(PaleAqua.copy(alpha = 0.25f))
                        .padding(vertical = 10.dp, horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    WeatherMetricItem(
                        icon = Icons.Default.Compress,
                        label = "Pressure",
                        value = if (weatherData.pressureHpa != null) "${weatherData.pressureHpa} hPa" else "N/A",
                        iconColor = DarkTeal,
                        modifier = Modifier.weight(1f)
                    )

                    WeatherMetricItem(
                        icon = Icons.Default.WbSunny,
                        label = "UV Index",
                        value = if (weatherData.uvIndex != null) String.format(java.util.Locale.US, "%.1f", weatherData.uvIndex) else "N/A",
                        iconColor = HeatOrange,
                        modifier = Modifier.weight(1f)
                    )

                    WeatherMetricItem(
                        icon = Icons.Default.WbCloudy,
                        label = "Cloud Cover",
                        value = if (weatherData.cloudCoverPercent != null) "${weatherData.cloudCoverPercent}%" else "N/A",
                        iconColor = DarkTeal,
                        modifier = Modifier.weight(1f)
                    )

                    WeatherMetricItem(
                        icon = Icons.Default.WbSunny,
                        label = "Sun",
                        value = if (weatherData.sunrise != null && weatherData.sunset != null) "${weatherData.sunrise}/${weatherData.sunset}" else "N/A",
                        iconColor = DarkTeal,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            val timestampText = if (lastUpdated.isNotEmpty()) lastUpdated else weatherData.timestamp
            val sourceText = if (weatherData.source.isNotEmpty()) " (${weatherData.source})" else ""
            val statusLabel = when {
                isUnavailable -> "Backend weather service unreachable"
                isStale -> "Stale Data$sourceText • Last updated $timestampText"
                timestampText.isNotEmpty() -> "Backend Live Sync$sourceText • Updated $timestampText"
                else -> "Backend Live Sync$sourceText"
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = statusLabel,
                style = MaterialTheme.typography.labelSmall,
                color = if (isStale || isUnavailable) HeatOrange else TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun WeatherMetricItem(
    icon: ImageVector,
    label: String,
    value: String,
    iconColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(iconColor.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconColor,
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
