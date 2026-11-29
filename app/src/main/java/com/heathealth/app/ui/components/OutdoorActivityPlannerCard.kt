package com.heathealth.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Schedule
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.heathealth.app.R
import com.heathealth.app.data.model.HourlyForecast
import com.heathealth.app.data.model.RiskLevel
import com.heathealth.app.ui.theme.BorderLight
import com.heathealth.app.ui.theme.DarkTeal
import com.heathealth.app.ui.theme.HeatAmber
import com.heathealth.app.ui.theme.HeatGreen
import com.heathealth.app.ui.theme.HeatOrange
import com.heathealth.app.ui.theme.HeatRed
import com.heathealth.app.ui.theme.LightMint
import com.heathealth.app.ui.theme.PaleAqua
import com.heathealth.app.ui.theme.SurfaceWhite
import com.heathealth.app.ui.theme.TextPrimary
import com.heathealth.app.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OutdoorActivityPlannerCard(
    hourlyForecast: List<HourlyForecast>
) {
    val activities = listOf(
        stringResource(R.string.activity_walking),
        stringResource(R.string.activity_sports),
        stringResource(R.string.activity_commute),
        stringResource(R.string.activity_fieldwork)
    )
    var selectedActivity by remember { mutableStateOf(activities.first()) }

    val defaultHour = hourlyForecast.firstOrNull()?.time ?: "14:00"
    var selectedTime by remember { mutableStateOf(defaultHour) }

    val matchedForecast = hourlyForecast.find { it.time.equals(selectedTime, ignoreCase = true) || it.time.contains(selectedTime) }

    val alternativeCoolerTimes = hourlyForecast.filter {
        it.riskLevel == RiskLevel.LOW || it.riskLevel == RiskLevel.MODERATE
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
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(PaleAqua),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.DirectionsWalk,
                        contentDescription = null,
                        tint = DarkTeal,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column {
                    Text(
                        text = stringResource(R.string.student_outdoor_activity_planner),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = stringResource(R.string.plan_safe_outdoor_times),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            Text(
                text = stringResource(R.string.select_planned_activity),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = TextSecondary
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                activities.forEach { act ->
                    val isSelected = act == selectedActivity
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isSelected) DarkTeal else PaleAqua)
                            .clickable { selectedActivity = act }
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = act,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) SurfaceWhite else DarkTeal
                        )
                    }
                }
            }

            Text(
                text = stringResource(R.string.select_planned_time),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = TextSecondary
            )

            if (hourlyForecast.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    hourlyForecast.take(8).forEach { forecast ->
                        val isSelected = forecast.time == selectedTime
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .border(
                                    1.dp,
                                    if (isSelected) DarkTeal else BorderLight,
                                    CircleShape
                                )
                                .background(if (isSelected) PaleAqua else LightMint)
                                .clickable { selectedTime = forecast.time }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = forecast.time,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) DarkTeal else TextPrimary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            if (matchedForecast != null) {
                val risk = matchedForecast.riskLevel
                val riskColor = when (risk) {
                    RiskLevel.LOW -> HeatGreen
                    RiskLevel.MODERATE -> HeatAmber
                    RiskLevel.HIGH -> HeatOrange
                    RiskLevel.VERY_HIGH, RiskLevel.EXTREME -> HeatRed
                    else -> DarkTeal
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = riskColor.copy(alpha = 0.08f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = null,
                                    tint = riskColor,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = stringResource(R.string.planned_time_label, matchedForecast.time),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            }

                            Text(
                                text = risk.getLocalizedName(),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = riskColor
                            )
                        }

                        Text(
                            text = "Condition: ${matchedForecast.temperatureCelsius}°C (${matchedForecast.humidityPercent}% RH, Feels like ${matchedForecast.feelsLikeCelsius}°C)",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary
                        )

                        val actionRecommendation = when (risk) {
                            RiskLevel.LOW -> stringResource(R.string.rec_low_risk, selectedActivity)
                            RiskLevel.MODERATE -> stringResource(R.string.rec_mod_risk)
                            RiskLevel.HIGH -> stringResource(R.string.rec_high_risk, selectedActivity)
                            RiskLevel.VERY_HIGH, RiskLevel.EXTREME -> stringResource(R.string.rec_extreme_risk)
                            else -> "Maintain baseline hydration and rest precautions."
                        }

                        Text(
                            text = "Recommendation: $actionRecommendation",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = riskColor
                        )
                    }
                }

                if (risk == RiskLevel.HIGH || risk == RiskLevel.VERY_HIGH || risk == RiskLevel.EXTREME) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = stringResource(R.string.suggested_cooler_alternative_times),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = DarkTeal
                        )

                        if (alternativeCoolerTimes.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                alternativeCoolerTimes.take(4).forEach { alt ->
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(PaleAqua)
                                            .clickable { selectedTime = alt.time }
                                            .padding(horizontal = 10.dp, vertical = 5.dp)
                                    ) {
                                        Text(
                                            text = "${alt.time} (${alt.temperatureCelsius}°C - ${alt.riskLevel.getLocalizedName()})",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = DarkTeal
                                        )
                                    }
                                }
                            }
                        } else {
                            Text(
                                text = stringResource(R.string.no_cooler_hours_found),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = LightMint)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = stringResource(R.string.future_risk_estimate_unavailable),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}
