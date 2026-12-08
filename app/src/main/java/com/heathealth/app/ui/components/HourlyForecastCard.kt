package com.heathealth.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.heathealth.app.data.model.HourlyForecast
import com.heathealth.app.ui.theme.HeatHealthTheme
import com.heathealth.app.ui.theme.withTabularNums
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Interactive 24-Hour Temperature & Heat Risk Curve with smooth scrollable Bezier path,
 * translucent gradient fill underneath, glowing data points, and tap/drag scrubbing
 * with subtle TextHandleMove haptics updating a live readout pill.
 */
@Composable
fun HourlyForecastCard(
    hourlyForecast: List<HourlyForecast>
) {
    if (hourlyForecast.isEmpty()) return

    val colors = HeatHealthTheme.colors
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()

    var selectedIndex by remember(hourlyForecast) { mutableIntStateOf(0) }
    val safeIndex = selectedIndex.coerceIn(0, hourlyForecast.lastIndex)
    val selectedItem = hourlyForecast[safeIndex]
    val selectedPalette = colors.riskPalette(selectedItem.riskLevel)

    val chartScrollState = rememberScrollState()

    val slotWidthDp = 64.dp
    val slotWidthPx = with(density) { slotWidthDp.toPx() }

    LaunchedEffect(safeIndex, hourlyForecast.size) {
        if (chartScrollState.maxValue > 0) {
            val targetX = ((safeIndex * slotWidthPx) - chartScrollState.viewportSize / 2f + slotWidthPx / 2f)
                .toInt()
                .coerceIn(0, chartScrollState.maxValue)
            chartScrollState.animateScrollTo(targetX)
        }
    }

    fun selectIndexWithHaptic(newIdx: Int) {
        val clamped = newIdx.coerceIn(0, hourlyForecast.lastIndex)
        if (clamped != selectedIndex) {
            selectedIndex = clamped
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    HeatHealthCard(containerColor = colors.surface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Card Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.surfaceAccent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = "Hourly Forecast",
                            tint = colors.brandPrimary,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    Column {
                        Text(
                            text = "24-Hour Thermal Curve",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "Tap the curve or drag across the scrubber to inspect hours",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                }
            }

            // Live Selected Slot Readout Pill Above Chart
            AnimatedContent(
                targetState = selectedItem,
                label = "hourlyLiveReadoutPill"
            ) { hourItem ->
                val palette = colors.riskPalette(hourItem.riskLevel)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(palette.cardBg)
                        .border(1.dp, palette.border, RoundedCornerShape(20.dp))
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
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = hourlyWeatherIcon(hourItem.time),
                                contentDescription = null,
                                tint = palette.accent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = hourItem.time,
                                style = MaterialTheme.typography.titleSmall.withTabularNums(),
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.textPrimary
                            )
                        }

                        RiskBadge(
                            level = hourItem.riskLevel,
                            score = hourItem.heatIndexScore
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HourlyBreakdownChip(
                            icon = Icons.Default.Thermostat,
                            label = "Ambient",
                            value = "${hourItem.temperatureCelsius}°C",
                            modifier = Modifier.weight(1f)
                        )
                        HourlyBreakdownChip(
                            icon = Icons.Default.WbSunny,
                            label = "Feels Like",
                            value = "${hourItem.feelsLikeCelsius}°C",
                            modifier = Modifier.weight(1f)
                        )
                        HourlyBreakdownChip(
                            icon = Icons.Default.WaterDrop,
                            label = "Humidity",
                            value = "${hourItem.humidityPercent}%",
                            modifier = Modifier.weight(1f)
                        )
                        if (hourItem.windSpeedKmh != null) {
                            HourlyBreakdownChip(
                                icon = Icons.Default.Air,
                                label = "Wind",
                                value = "${hourItem.windSpeedKmh} km/h",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Scrollable Bezier Canvas Chart
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(colors.surfaceTonal)
                    .border(1.dp, colors.border, RoundedCornerShape(20.dp))
            ) {
                val viewportWidthDp = maxWidth
                val totalCanvasWidthDp = max(viewportWidthDp.value, hourlyForecast.size * slotWidthDp.value).dp

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(chartScrollState)
                ) {
                    val tempColors = hourlyForecast.map { colors.riskPalette(it.riskLevel).accent }
                    val minTemp = (hourlyForecast.minOf { it.temperatureCelsius } - 2).toFloat()
                    val maxTemp = (hourlyForecast.maxOf { it.temperatureCelsius } + 3).toFloat()
                    val tempSpan = (maxTemp - minTemp).coerceAtLeast(4f)
                    val labelColor = colors.textSecondary
                    val selectedLabelColor = colors.textPrimary
                    val gridLineColor = colors.borderStrong.copy(alpha = 0.45f)
                    val curveStrokeColor = colors.brandPrimary
                    val fillTopColor = selectedPalette.accent.copy(alpha = 0.30f)

                    Canvas(
                        modifier = Modifier
                            .width(totalCanvasWidthDp)
                            .height(176.dp)
                            .pointerInput(hourlyForecast, totalCanvasWidthDp) {
                                detectTapGestures { offset ->
                                    val count = hourlyForecast.size
                                    if (count > 0) {
                                        val stepX = size.width.toFloat() / count.toFloat()
                                        val tappedIdx = (offset.x / stepX).toInt().coerceIn(0, count - 1)
                                        selectIndexWithHaptic(tappedIdx)
                                    }
                                }
                            }
                            .pointerInput(hourlyForecast, totalCanvasWidthDp) {
                                detectDragGesturesAfterLongPress { change, _ ->
                                    change.consume()
                                    val count = hourlyForecast.size
                                    if (count > 0) {
                                        val stepX = size.width.toFloat() / count.toFloat()
                                        val draggedIdx = (change.position.x / stepX).toInt().coerceIn(0, count - 1)
                                        selectIndexWithHaptic(draggedIdx)
                                    }
                                }
                            }
                    ) {
                        val count = hourlyForecast.size
                        val stepX = size.width / count.toFloat()
                        val topPad = 34.dp.toPx()
                        val bottomPad = 32.dp.toPx()
                        val plotHeight = (size.height - topPad - bottomPad).coerceAtLeast(24f)

                        val points = hourlyForecast.mapIndexed { idx, item ->
                            val norm = ((item.temperatureCelsius - minTemp) / tempSpan).coerceIn(0f, 1f)
                            val x = stepX * idx + stepX / 2f
                            val y = topPad + plotHeight * (1f - norm)
                            Offset(x, y)
                        }

                        // Subtle horizontal baseline
                        drawLine(
                            color = gridLineColor,
                            start = Offset(12.dp.toPx(), size.height - bottomPad + 4.dp.toPx()),
                            end = Offset(size.width - 12.dp.toPx(), size.height - bottomPad + 4.dp.toPx()),
                            strokeWidth = 1.dp.toPx()
                        )

                        if (points.size >= 2) {
                            val linePath = Path().apply {
                                moveTo(points.first().x, points.first().y)
                                for (i in 0 until points.lastIndex) {
                                    val p0 = points[i]
                                    val p1 = points[i + 1]
                                    val ctrlX = (p0.x + p1.x) / 2f
                                    cubicTo(ctrlX, p0.y, ctrlX, p1.y, p1.x, p1.y)
                                }
                            }

                            val fillPath = Path().apply {
                                addPath(linePath)
                                lineTo(points.last().x, size.height - bottomPad + 4.dp.toPx())
                                lineTo(points.first().x, size.height - bottomPad + 4.dp.toPx())
                                close()
                            }

                            drawPath(
                                path = fillPath,
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        fillTopColor,
                                        curveStrokeColor.copy(alpha = 0.08f),
                                        Color.Transparent
                                    ),
                                    startY = topPad,
                                    endY = size.height - bottomPad
                                )
                            )

                            drawPath(
                                path = linePath,
                                brush = Brush.horizontalGradient(
                                    colors = tempColors
                                ),
                                style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }

                        // Vertical dashed highlight guideline at selected point
                        val selPt = points[safeIndex]
                        drawLine(
                            color = selectedPalette.accent.copy(alpha = 0.55f),
                            start = Offset(selPt.x, selPt.y),
                            end = Offset(selPt.x, size.height - bottomPad + 4.dp.toPx()),
                            strokeWidth = 1.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                        )

                        // Glowing points, temperature tags, and time axis labels
                        points.forEachIndexed { idx, pt ->
                            val item = hourlyForecast[idx]
                            val dotAccent = tempColors[idx]
                            val isSel = idx == safeIndex

                            // Halo glow
                            drawCircle(
                                color = dotAccent.copy(alpha = if (isSel) 0.34f else 0.16f),
                                radius = if (isSel) 14.dp.toPx() else 8.dp.toPx(),
                                center = pt
                            )
                            // White ring + colored core
                            drawCircle(
                                color = Color.White,
                                radius = if (isSel) 6.5.dp.toPx() else 4.2.dp.toPx(),
                                center = pt
                            )
                            drawCircle(
                                color = dotAccent,
                                radius = if (isSel) 4.2.dp.toPx() else 2.6.dp.toPx(),
                                center = pt
                            )

                            drawCenteredCanvasText(
                                textMeasurer = textMeasurer,
                                text = "${item.temperatureCelsius}°",
                                style = TextStyle(
                                    fontSize = if (isSel) 12.sp else 11.sp,
                                    fontWeight = if (isSel) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    color = if (isSel) selectedLabelColor else labelColor,
                                    fontFeatureSettings = "tnum"
                                ),
                                centerX = pt.x,
                                topY = pt.y - if (isSel) 24.dp.toPx() else 19.dp.toPx()
                            )

                            drawCenteredCanvasText(
                                textMeasurer = textMeasurer,
                                text = item.time,
                                style = TextStyle(
                                    fontSize = 11.sp,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSel) selectedLabelColor else labelColor,
                                    fontFeatureSettings = "tnum"
                                ),
                                centerX = pt.x,
                                topY = size.height - bottomPad + 8.dp.toPx()
                            )
                        }
                    }
                }
            }

            // Interactive Horizontal Drag Scrubber Track (scrubbing across all hours cleanly without fighting scroll)
            if (hourlyForecast.size > 1) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(26.dp)
                            .clip(CircleShape)
                            .background(colors.surfaceTonal)
                            .border(1.dp, colors.border, CircleShape)
                            .pointerInput(hourlyForecast) {
                                detectTapGestures { offset ->
                                    val fraction = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                                    val idx = (fraction * hourlyForecast.lastIndex).roundToInt()
                                    selectIndexWithHaptic(idx)
                                }
                            }
                            .pointerInput(hourlyForecast) {
                                detectHorizontalDragGestures { change, _ ->
                                    change.consume()
                                    val fraction = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                                    val idx = (fraction * hourlyForecast.lastIndex).roundToInt()
                                    selectIndexWithHaptic(idx)
                                }
                            }
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        hourlyForecast.forEachIndexed { idx, item ->
                            val isSel = idx == safeIndex
                            val dotColor = colors.riskPalette(item.riskLevel).accent
                            Box(
                                modifier = Modifier
                                    .size(if (isSel) 14.dp else 7.dp)
                                    .clip(CircleShape)
                                    .background(if (isSel) dotColor else dotColor.copy(alpha = 0.45f))
                                    .then(
                                        if (isSel) {
                                            Modifier.border(2.dp, Color.White, CircleShape)
                                        } else {
                                            Modifier
                                        }
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCenteredCanvasText(
    textMeasurer: TextMeasurer,
    text: String,
    style: TextStyle,
    centerX: Float,
    topY: Float
) {
    val result = textMeasurer.measure(text = text, style = style)
    val left = (centerX - result.size.width / 2f).coerceIn(0f, (size.width - result.size.width).coerceAtLeast(0f))
    drawText(
        textLayoutResult = result,
        topLeft = Offset(left, topY.coerceAtLeast(0f))
    )
}

@Composable
private fun HourlyBreakdownChip(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val colors = HeatHealthTheme.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surface)
            .border(1.dp, colors.border, RoundedCornerShape(14.dp))
            .padding(horizontal = 8.dp, vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = colors.brandPrimary,
            modifier = Modifier.size(15.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.withTabularNums(),
            fontWeight = FontWeight.Bold,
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
}

private fun hourlyWeatherIcon(timeStr: String): ImageVector {
    val hourNum = timeStr.split(":").firstOrNull()?.toIntOrNull() ?: 12
    return when {
        hourNum in 6..9 -> Icons.Default.WbTwilight
        hourNum in 10..17 -> Icons.Default.WbSunny
        hourNum in 18..20 -> Icons.Default.WbTwilight
        else -> Icons.Default.NightsStay
    }
}
