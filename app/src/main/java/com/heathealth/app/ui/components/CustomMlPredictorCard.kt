package com.heathealth.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Umbrella
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.heathealth.app.R
import com.heathealth.app.data.model.CustomPredictionState
import com.heathealth.app.data.model.RiskLevel
import com.heathealth.app.ui.theme.HeatHealthTheme
import com.heathealth.app.ui.theme.withTabularNums
import com.heathealth.app.util.BaselineHeatRiskEngine
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private data class SimulatorScenarioPreset(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val tempC: Double,
    val humidityPct: Double,
    val windKmh: Double
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomMlPredictorCard(
    customState: CustomPredictionState,
    onInputsChanged: (Double, Double, Double) -> Unit,
    onPredictClicked: () -> Unit,
    onResetToCurrentWeather: (() -> Unit)? = null
) {
    val colors = HeatHealthTheme.colors

    var activePresetId by remember { mutableStateOf<String?>(null) }
    var animatePresetSliders by remember { mutableStateOf(false) }

    LaunchedEffect(animatePresetSliders) {
        if (animatePresetSliders) {
            delay(560)
            animatePresetSliders = false
        }
    }

    val animatedTemp by animateFloatAsState(
        targetValue = customState.temperatureC.toFloat(),
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "presetTempAnim"
    )
    val animatedHumidity by animateFloatAsState(
        targetValue = customState.humidityPercent.toFloat(),
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "presetHumAnim"
    )
    val animatedWind by animateFloatAsState(
        targetValue = customState.windSpeedKmh.toFloat(),
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "presetWindAnim"
    )

    val displayedTemp = if (animatePresetSliders) animatedTemp else customState.temperatureC.toFloat()
    val displayedHumidity = if (animatePresetSliders) animatedHumidity else customState.humidityPercent.toFloat()
    val displayedWind = if (animatePresetSliders) animatedWind else customState.windSpeedKmh.toFloat()

    val scenarios = remember {
        listOf(
            SimulatorScenarioPreset("exam_walk", "Midday Exam Walk", Icons.Default.School, 39.0, 55.0, 8.0),
            SimulatorScenarioPreset("sports", "Afternoon Sports", Icons.Default.DirectionsRun, 36.0, 65.0, 14.0),
            SimulatorScenarioPreset("rainy", "Humid Rainy Day", Icons.Default.Umbrella, 27.0, 88.0, 22.0)
        )
    }

    // Live-updating baseline preview so the top gauge responds immediately as sliders animate/move
    val liveEval = remember(
        customState.temperatureC,
        customState.humidityPercent,
        customState.windSpeedKmh
    ) {
        BaselineHeatRiskEngine.evaluateRisk(
            temperatureC = customState.temperatureC,
            humidityPercent = customState.humidityPercent,
            windSpeedKmh = customState.windSpeedKmh
        )
    }

    val activeResult = customState.predictionResult
    val displayedRiskLevel = if (activeResult != null) {
        RiskLevel.fromDisplayName(activeResult.riskLevel)
    } else {
        liveEval.riskPrediction.level
    }
    val displayedScore = activeResult?.riskScore ?: liveEval.riskPrediction.score ?: customState.temperatureC
    val displayedMessage = activeResult?.predictionMessage ?: liveEval.riskPrediction.description

    val palette = colors.riskPalette(displayedRiskLevel)
    val animatedHeroStart by animateColorAsState(palette.heroGradientStart, tween(450), label = "simHeroStart")
    val animatedHeroEnd by animateColorAsState(palette.heroGradientEnd, tween(450), label = "simHeroEnd")

    HeatHealthCard(containerColor = colors.surface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.brandGradient),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Psychology,
                        contentDescription = "ML Predictor",
                        tint = colors.onBrandPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column {
                    Text(
                        text = stringResource(R.string.custom_heat_risk_simulator),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Text(
                        text = stringResource(R.string.custom_heat_risk_sub),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
            }

            // Pinned Live-Morphing Predicted Risk Gauge Card at TOP
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                colors = CardDefaults.cardColors(containerColor = animatedHeroStart),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(animatedHeroStart, animatedHeroEnd)
                            )
                        )
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HeatRiskGauge(
                        score = displayedScore,
                        riskLevel = displayedRiskLevel,
                        size = 128.dp,
                        strokeWidth = 11.dp,
                        isSemiCircular = false,
                        onHeroSurface = true
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.20f))
                                .border(1.dp, Color.White.copy(alpha = 0.30f), CircleShape)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (activeResult != null) {
                                    stringResource(R.string.prototype_ml_model)
                                } else {
                                    "LIVE SIMULATION"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        Text(
                            text = stringResource(R.string.heat_index_score, String.format("%.1f", displayedScore)),
                            style = MaterialTheme.typography.titleSmall.withTabularNums(),
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )

                        Text(
                            text = displayedMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.90f)
                        )
                    }
                }
            }

            // One-Tap Scenario Preset Chips (smoothly animate all 3 sliders together)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Quick Student Scenarios",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.textSecondary
                )

                LazyRow(
                    contentPadding = PaddingValues(end = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(scenarios, key = { it.id }) { preset ->
                        val isSelected = activePresetId == preset.id
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                activePresetId = preset.id
                                animatePresetSliders = true
                                onInputsChanged(preset.tempC, preset.humidityPct, preset.windKmh)
                            },
                            label = {
                                Text(
                                    text = preset.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = preset.icon,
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

                    if (onResetToCurrentWeather != null) {
                        item {
                            val isSelected = activePresetId == "live_reset"
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    activePresetId = "live_reset"
                                    animatePresetSliders = true
                                    onResetToCurrentWeather()
                                },
                                label = {
                                    Text(
                                        text = "Reset to Live Weather",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                shape = CircleShape,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = colors.brandPrimary,
                                    selectedLabelColor = colors.onBrandPrimary,
                                    selectedLeadingIconColor = colors.onBrandPrimary,
                                    containerColor = colors.surfaceAccent,
                                    labelColor = colors.brandPrimary,
                                    iconColor = colors.brandPrimary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = colors.borderStrong,
                                    selectedBorderColor = colors.brandPrimary
                                )
                            )
                        }
                    }
                }
            }

            // Styled Parameter Sliders (15–50°C, 10–100%, 0–50 km/h)
            SimulatorSliderControl(
                icon = Icons.Default.Thermostat,
                label = stringResource(R.string.temperature_label),
                valueText = "${displayedTemp.roundToInt()}°C",
                value = displayedTemp,
                valueRange = 15f..50f,
                minLabel = "15°C",
                maxLabel = "50°C",
                accentColor = colors.riskPalette(RiskLevel.HIGH).accent,
                onValueChange = {
                    activePresetId = null
                    animatePresetSliders = false
                    onInputsChanged(it.toDouble(), customState.humidityPercent, customState.windSpeedKmh)
                }
            )

            SimulatorSliderControl(
                icon = Icons.Default.WaterDrop,
                label = stringResource(R.string.relative_humidity),
                valueText = "${displayedHumidity.roundToInt()}%",
                value = displayedHumidity,
                valueRange = 10f..100f,
                minLabel = "10%",
                maxLabel = "100%",
                accentColor = colors.brandPrimary,
                onValueChange = {
                    activePresetId = null
                    animatePresetSliders = false
                    onInputsChanged(customState.temperatureC, it.toDouble(), customState.windSpeedKmh)
                }
            )

            SimulatorSliderControl(
                icon = Icons.Default.Air,
                label = stringResource(R.string.wind_speed),
                valueText = "${displayedWind.roundToInt()} km/h",
                value = displayedWind,
                valueRange = 0f..50f,
                minLabel = "0 km/h",
                maxLabel = "50 km/h",
                accentColor = colors.hydrationCyan,
                onValueChange = {
                    activePresetId = null
                    animatePresetSliders = false
                    onInputsChanged(customState.temperatureC, customState.humidityPercent, it.toDouble())
                }
            )

            // Action Buttons (Multilingual FlowRow)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onPredictClicked,
                    enabled = !customState.isPredicting,
                    modifier = Modifier
                        .weight(1f, fill = true)
                        .defaultMinSize(minHeight = 48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.brandGradientStart,
                        contentColor = colors.onBrandPrimary
                    ),
                    shape = CircleShape
                ) {
                    if (customState.isPredicting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = colors.onBrandPrimary,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.running_ml_inference),
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Psychology,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.btn_predict_custom_heat_risk),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (onResetToCurrentWeather != null) {
                    OutlinedButton(
                        onClick = {
                            activePresetId = "live_reset"
                            animatePresetSliders = true
                            onResetToCurrentWeather()
                        },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, colors.borderStrong),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = colors.surfaceAccent.copy(alpha = 0.55f),
                            contentColor = colors.brandPrimary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Reset",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            customState.errorMessage?.let { err ->
                Text(
                    text = err,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun SimulatorSliderControl(
    icon: ImageVector,
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    minLabel: String,
    maxLabel: String,
    accentColor: Color,
    onValueChange: (Float) -> Unit
) {
    val colors = HeatHealthTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(colors.surfaceTonal)
            .border(1.dp, colors.border, RoundedCornerShape(20.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp)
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
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary
                )
            }

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.16f))
                    .border(1.dp, accentColor.copy(alpha = 0.38f), CircleShape)
                    .padding(horizontal = 11.dp, vertical = 4.dp)
            ) {
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.labelLarge.withTabularNums(),
                    fontWeight = FontWeight.ExtraBold,
                    color = accentColor
                )
            }
        }

        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = accentColor,
                activeTrackColor = accentColor,
                inactiveTrackColor = colors.borderStrong
            )
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = minLabel,
                style = MaterialTheme.typography.labelSmall.withTabularNums(),
                color = colors.textMuted
            )
            Text(
                text = maxLabel,
                style = MaterialTheme.typography.labelSmall.withTabularNums(),
                color = colors.textMuted
            )
        }
    }
}
