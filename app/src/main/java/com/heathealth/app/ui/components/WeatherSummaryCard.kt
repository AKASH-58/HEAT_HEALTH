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
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import com.heathealth.app.R
import com.heathealth.app.data.model.DataSource
import com.heathealth.app.data.model.WeatherData
import com.heathealth.app.ui.theme.BorderLight
import com.heathealth.app.ui.theme.DarkTeal
import com.heathealth.app.ui.theme.HeatOrange
import com.heathealth.app.ui.theme.LightMint
import com.heathealth.app.ui.theme.PaleAqua
import com.heathealth.app.ui.theme.SurfaceWhite
import com.heathealth.app.ui.theme.TextPrimary
import com.heathealth.app.ui.theme.TextSecondary

@Composable
fun WeatherSummaryCard(
    weatherData: WeatherData,
    locationLabel: String = "",
    dataSource: DataSource = DataSource.LIVE,
    lastUpdated: String = "",
    onMyLocationClick: (() -> Unit)? = null
) {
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
                                fontWeight = FontWeight.Medium,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = if (onMyLocationClick != null) Modifier.clickable { onMyLocationClick() } else Modifier
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(PaleAqua)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Live Status",
                        tint = DarkTeal,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = stringResource(R.string.live_data),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = DarkTeal,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(LightMint)
                    .padding(vertical = 12.dp, horizontal = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                WeatherMetricItem(
                    icon = Icons.Default.Thermostat,
                    label = stringResource(R.string.temp),
                    value = if (weatherData.temperatureCelsius != null) "${weatherData.temperatureCelsius}°C" else "N/A",
                    iconColor = HeatOrange,
                    modifier = Modifier.weight(1f)
                )

                WeatherMetricItem(
                    icon = Icons.Default.WbSunny,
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
                    value = if (weatherData.windSpeedKmh != null) "${weatherData.windSpeedKmh} km/h" else "N/A",
                    iconColor = DarkTeal,
                    modifier = Modifier.weight(1f)
                )
            }

            val timestampText = if (lastUpdated.isNotEmpty()) lastUpdated else weatherData.timestamp
            val sourceText = if (weatherData.source.isNotEmpty()) " (${weatherData.source})" else ""
            val statusLabel = if (timestampText.isNotEmpty()) "Weather Observations$sourceText • Updated $timestampText" else "Weather Observations$sourceText"

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = statusLabel,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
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
                .size(32.dp)
                .clip(CircleShape)
                .background(iconColor.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconColor,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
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
