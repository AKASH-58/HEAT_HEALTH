package com.heathealth.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Commute
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.heathealth.app.R
import com.heathealth.app.data.model.HourlyForecast
import com.heathealth.app.data.model.RiskLevel
import com.heathealth.app.ui.theme.HeatHealthTheme
import com.heathealth.app.ui.theme.withTabularNums

private data class ActivityOption(
    val titleResId: Int,
    val icon: ImageVector
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OutdoorActivityPlannerCard(
    hourlyForecast: List<HourlyForecast>
) {
    val colors = HeatHealthTheme.colors
    val activityOptions = listOf(
        ActivityOption(R.string.activity_walking, Icons.Default.DirectionsWalk),
        ActivityOption(R.string.activity_sports, Icons.Default.DirectionsRun),
        ActivityOption(R.string.activity_commute, Icons.Default.Commute),
        ActivityOption(R.string.activity_fieldwork, Icons.Default.Science)
    )
    var selectedIndex by remember { mutableIntStateOf(0) }
    val selectedActivity = stringResource(activityOptions[selectedIndex].titleResId)

    var selectedTime by remember(hourlyForecast) {
        mutableStateOf(hourlyForecast.firstOrNull()?.time ?: "14:00")
    }

    val matchedForecast = hourlyForecast.find {
        it.time.equals(selectedTime, ignoreCase = true) || it.time.contains(selectedTime)
    }

    val alternativeCoolerTimes = hourlyForecast.filter {
        it.riskLevel == RiskLevel.LOW || it.riskLevel == RiskLevel.MODERATE
    }

    val bestCoolerWindowText = remember(alternativeCoolerTimes) {
        when {
            alternativeCoolerTimes.isEmpty() -> null
            alternativeCoolerTimes.size == 1 -> "Safe window: ${alternativeCoolerTimes.first().time}"
            else -> "Safe window: ${alternativeCoolerTimes.first().time} – ${alternativeCoolerTimes.last().time}"
        }
    }

    HeatHealthCard(containerColor = colors.surface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(colors.brandGradient),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.DirectionsRun,
                        contentDescription = "Outdoor Activity Planner",
                        tint = colors.onBrandPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column {
                    Text(
                        text = stringResource(R.string.student_outdoor_activity_planner),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Student Activity Verdict Engine",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
            }

            // Activity Category FilterChips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                activityOptions.forEachIndexed { idx, option ->
                    val isSelected = idx == selectedIndex
                    val labelText = stringResource(option.titleResId)
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedIndex = idx },
                        label = {
                            Text(
                                text = labelText,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = if (isSelected) Icons.Default.Check else option.icon,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        shape = CircleShape,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.brandPrimary,
                            selectedLabelColor = colors.onBrandPrimary,
                            selectedLeadingIconColor = colors.onBrandPrimary,
                            containerColor = colors.surfaceTonal,
                            labelColor = colors.textPrimary,
                            iconColor = colors.brandPrimary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = colors.border,
                            selectedBorderColor = colors.brandPrimary
                        )
                    )
                }
            }

            // Hourly Planned Time Selector Strip
            if (hourlyForecast.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.select_planned_time),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textSecondary
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(hourlyForecast, key = { it.time }) { forecast ->
                            val isSelected = forecast.time == selectedTime
                            val hourPalette = colors.riskPalette(forecast.riskLevel)
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedTime = forecast.time },
                                label = {
                                    Text(
                                        text = "${forecast.time} • ${forecast.temperatureCelsius}°",
                                        style = MaterialTheme.typography.labelMedium.withTabularNums(),
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                leadingIcon = {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(if (isSelected) colors.onBrandPrimary else hourPalette.accent)
                                    )
                                },
                                shape = CircleShape,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = colors.brandPrimary,
                                    selectedLabelColor = colors.onBrandPrimary,
                                    containerColor = colors.surfaceTonal,
                                    labelColor = colors.textPrimary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = colors.border,
                                    selectedBorderColor = colors.brandPrimary
                                )
                            )
                        }
                    }
                }
            }

            // High-Contrast Go / Caution / Avoid Verdict Card
            AnimatedContent(
                targetState = Triple(selectedActivity, selectedTime, matchedForecast),
                label = "safetyVerdictCard"
            ) { (activityName, _, forecast) ->
                if (forecast != null) {
                    val palette = colors.riskPalette(forecast.riskLevel)
                    val animatedBg by animateColorAsState(palette.cardBg, tween(300), label = "verdictBg")
                    val animatedBorder by animateColorAsState(palette.border, tween(300), label = "verdictBorder")

                    val (verdictLabel, verdictIcon) = when (forecast.riskLevel) {
                        RiskLevel.LOW -> "GO • SAFE" to Icons.Default.CheckCircle
                        RiskLevel.MODERATE -> "CAUTION" to Icons.Default.Warning
                        RiskLevel.HIGH, RiskLevel.VERY_HIGH, RiskLevel.EXTREME -> "AVOID PEAK" to Icons.Default.Block
                        else -> "CHECK CONDITIONS" to Icons.Default.Info
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(1.5.dp, animatedBorder),
                        colors = CardDefaults.cardColors(containerColor = animatedBg),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(palette.accent)
                                        .padding(horizontal = 12.dp, vertical = 5.dp)
                                ) {
                                    Icon(
                                        imageVector = verdictIcon,
                                        contentDescription = verdictLabel,
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = verdictLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                }

                                RiskBadge(level = forecast.riskLevel)
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = null,
                                    tint = palette.accent,
                                    modifier = Modifier.size(17.dp)
                                )
                                Text(
                                    text = stringResource(R.string.planned_time_label, forecast.time),
                                    style = MaterialTheme.typography.titleSmall.withTabularNums(),
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                            }

                            Text(
                                text = "${forecast.temperatureCelsius}°C (${forecast.humidityPercent}% RH • Feels ${forecast.feelsLikeCelsius}°C)",
                                style = MaterialTheme.typography.bodySmall.withTabularNums(),
                                color = colors.textSecondary
                            )

                            val actionRecommendation = when (forecast.riskLevel) {
                                RiskLevel.LOW -> stringResource(R.string.rec_low_risk, activityName)
                                RiskLevel.MODERATE -> stringResource(R.string.rec_mod_risk)
                                RiskLevel.HIGH -> stringResource(R.string.rec_high_risk, activityName)
                                RiskLevel.VERY_HIGH, RiskLevel.EXTREME -> stringResource(R.string.rec_extreme_risk)
                                else -> "Maintain baseline hydration and rest precautions."
                            }

                            Text(
                                text = actionRecommendation,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textPrimary
                            )
                        }
                    }
                } else {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, colors.border),
                        colors = CardDefaults.cardColors(containerColor = colors.surfaceTonal)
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
                                tint = colors.textSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = stringResource(R.string.future_risk_estimate_unavailable),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                    }
                }
            }

            // Glowing "Best Cooler Window" Banner + Selectable Cooler Slots
            val lowPalette = colors.riskPalette(RiskLevel.LOW)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(lowPalette.cardBg)
                    .border(1.2.dp, lowPalette.border, RoundedCornerShape(18.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AcUnit,
                            contentDescription = null,
                            tint = lowPalette.accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.suggested_cooler_alternative_times),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = lowPalette.onBadge
                        )
                    }

                    if (bestCoolerWindowText != null) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(lowPalette.accent)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = bestCoolerWindowText,
                                style = MaterialTheme.typography.labelSmall.withTabularNums(),
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }

                if (alternativeCoolerTimes.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        alternativeCoolerTimes.take(4).forEach { alt ->
                            val isSelectedAlt = alt.time == selectedTime
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (isSelectedAlt) lowPalette.accent else colors.surface)
                                    .border(1.dp, lowPalette.border, CircleShape)
                                    .bounceClick { selectedTime = alt.time }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "${alt.time} • ${alt.temperatureCelsius}°C (${alt.riskLevel.getLocalizedName()})",
                                    style = MaterialTheme.typography.labelSmall.withTabularNums(),
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelectedAlt) Color.White else colors.textPrimary
                                )
                            }
                        }
                    }
                } else {
                    Text(
                        text = stringResource(R.string.no_cooler_hours_found),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
            }
        }
    }
}
