package com.heathealth.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.heathealth.app.R
import com.heathealth.app.data.local.entity.WaterIntakeEntity
import com.heathealth.app.ui.components.HeatHealthCard
import com.heathealth.app.ui.components.ScreenHeader
import com.heathealth.app.ui.components.bounceClick
import com.heathealth.app.ui.theme.HeatHealthTheme
import com.heathealth.app.ui.theme.withTabularNums
import com.heathealth.app.viewmodel.DailyWaterBar
import com.heathealth.app.viewmodel.WaterTrackerViewModel
import com.heathealth.app.viewmodel.WeeklyWaterAnalytics
import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun WaterTrackerScreen(
    viewModel: WaterTrackerViewModel = viewModel(),
    onNavigateToAlerts: () -> Unit = {}
) {
    val colors = HeatHealthTheme.colors
    val uiState by viewModel.uiState.collectAsState()
    val weeklyAnalytics by viewModel.weeklyAnalytics.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val undoLabel = stringResource(R.string.undo)

    LaunchedEffect(uiState.userFeedbackMessage) {
        uiState.userFeedbackMessage?.let { msg ->
            if (uiState.lastDeletedEntry != null) {
                val result = snackbarHostState.showSnackbar(
                    message = msg,
                    actionLabel = undoLabel,
                    duration = SnackbarDuration.Short
                )
                if (result == SnackbarResult.ActionPerformed) {
                    viewModel.undoDelete()
                }
            } else {
                snackbarHostState.showSnackbar(msg)
            }
            viewModel.clearFeedbackMessage()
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
            ScreenHeader(
                title = stringResource(R.string.daily_water_tracker),
                subtitle = stringResource(R.string.daily_water_tracker_sub),
                icon = Icons.Default.WaterDrop,
                onNavigateToAlerts = onNavigateToAlerts
            )

            // 1. Animated Circular Wave Fill + Progress Ring Card
            MainHydrationProgressCard(
                todayTotalMl = uiState.todayTotalMl,
                targetMl = uiState.targetMl,
                progress = uiState.progress,
                progressPercentage = uiState.progressPercentage,
                remainingMl = uiState.remainingMl
            )

            // 2. Tactile Quick-Add Pills (+200 mL, +250 mL, +500 mL)
            QuickAddWaterSection(
                onAddWater = { amount -> viewModel.addQuickWater(amount) }
            )

            // 3. Weekly Analytics Card (Room DB 7-Day Vertical Bar Chart)
            WeeklyHydrationAnalyticsCard(
                analytics = weeklyAnalytics,
                targetMl = uiState.targetMl
            )

            // 4. Custom Water Intake Entry Card
            CustomWaterIntakeCard(
                customAmountInput = uiState.customAmountInput,
                customInputError = uiState.customInputError,
                onAmountChanged = { viewModel.onCustomAmountChanged(it) },
                onAddWater = {
                    keyboardController?.hide()
                    viewModel.addCustomWater()
                }
            )

            // 5. Today's Water Entries History
            TodayWaterEntriesCard(
                entries = uiState.todayEntries,
                onDeleteEntry = { entry -> viewModel.deleteEntry(entry) }
            )

            // Educational / General Guidelines Notice
            HeatHealthCard(
                containerColor = colors.surfaceTonal,
                cornerRadius = 20.dp,
                elevation = 0.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.hydration_notice),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun MainHydrationProgressCard(
    todayTotalMl: Int,
    targetMl: Int,
    progress: Float,
    progressPercentage: Int,
    remainingMl: Int
) {
    val colors = HeatHealthTheme.colors
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "waterProgressAnim"
    )
    val animatedTotal by animateIntAsState(
        targetValue = todayTotalMl,
        animationSpec = tween(durationMillis = 550),
        label = "waterTotalAnim"
    )
    val animatedPercent by animateIntAsState(
        targetValue = progressPercentage,
        animationSpec = tween(durationMillis = 550),
        label = "waterPercentAnim"
    )

    val goalHit = todayTotalMl >= targetMl && targetMl > 0
    val numberFormatter = remember { NumberFormat.getInstance(Locale.US) }
    val formattedTotal = numberFormatter.format(animatedTotal)
    val formattedTarget = numberFormatter.format(targetMl)
    val formattedRemaining = numberFormatter.format(remainingMl)

    HeatHealthCard(containerColor = colors.surface) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            val isCompact = maxWidth < 340.dp
            if (isCompact) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    AnimatedWaveProgressRing(
                        progress = animatedProgress,
                        formattedTotal = formattedTotal,
                        formattedTarget = formattedTarget,
                        percent = animatedPercent,
                        goalHit = goalHit
                    )
                    HydrationDetailsColumn(
                        progressPercentage = animatedPercent,
                        formattedTotal = formattedTotal,
                        formattedRemaining = formattedRemaining,
                        goalHit = goalHit,
                        horizontalAlignment = Alignment.CenterHorizontally
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AnimatedWaveProgressRing(
                        progress = animatedProgress,
                        formattedTotal = formattedTotal,
                        formattedTarget = formattedTarget,
                        percent = animatedPercent,
                        goalHit = goalHit
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HydrationDetailsColumn(
                            progressPercentage = animatedPercent,
                            formattedTotal = formattedTotal,
                            formattedRemaining = formattedRemaining,
                            goalHit = goalHit,
                            horizontalAlignment = Alignment.Start
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimatedWaveProgressRing(
    progress: Float,
    formattedTotal: String,
    formattedTarget: String,
    percent: Int,
    goalHit: Boolean
) {
    val colors = HeatHealthTheme.colors
    val bottleAccent = if (goalHit) colors.statusSuccess else colors.hydrationCyan
    val bottleSecondary = if (goalHit) colors.hydrationAqua else colors.hydrationAqua
    val waveColorBack = bottleAccent.copy(alpha = 0.35f)
    val glassBorderColor = if (goalHit) colors.statusSuccess.copy(alpha = 0.72f) else colors.hydrationCyan.copy(alpha = 0.45f)

    val infiniteTransition = rememberInfiniteTransition(label = "waterWave")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.20f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "goalGlowPulse"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Bottle neck cap accent
        Box(
            modifier = Modifier
                .width(52.dp)
                .height(10.dp)
                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 3.dp, bottomEnd = 3.dp))
                .background(colors.hydrationContainer)
                .border(1.2.dp, glassBorderColor, RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
        )

        // Tall Rounded Glass Wave-Fill Vessel
        Box(
            modifier = Modifier
                .width(126.dp)
                .height(172.dp)
                .clip(RoundedCornerShape(36.dp))
                .background(colors.hydrationContainer.copy(alpha = if (colors.isDark) 0.45f else 0.72f))
                .border(
                    width = if (goalHit) 2.5.dp else 1.8.dp,
                    color = if (goalHit) colors.statusSuccess.copy(alpha = 0.45f + glowPulse * 0.5f) else glassBorderColor,
                    shape = RoundedCornerShape(36.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cornerPx = 36.dp.toPx()
                val vesselPath = Path().apply {
                    addRoundRect(
                        androidx.compose.ui.geometry.RoundRect(
                            left = 0f,
                            top = 0f,
                            right = size.width,
                            bottom = size.height,
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerPx, cornerPx)
                        )
                    )
                }

                clipPath(vesselPath) {
                    val fillHeight = size.height * progress.coerceIn(0f, 1f)
                    val fillTopY = size.height - fillHeight
                    val amplitude = if (progress in 0.02f..0.98f) 6.dp.toPx() else 0f

                    // Back wave layer
                    val backPath = Path().apply {
                        moveTo(0f, size.height)
                        var x = 0f
                        while (x <= size.width) {
                            val normX = x / size.width
                            val y = fillTopY + sin(normX * 2f * PI + wavePhase + 1.5f).toFloat() * amplitude
                            lineTo(x, y)
                            x += 4f
                        }
                        lineTo(size.width, size.height)
                        close()
                    }
                    drawPath(backPath, color = waveColorBack)

                    // Front wave layer with vibrant Ocean Cyan -> Aqua liquid gradient
                    val frontPath = Path().apply {
                        moveTo(0f, size.height)
                        var x = 0f
                        while (x <= size.width) {
                            val normX = x / size.width
                            val y = fillTopY + sin(normX * 2f * PI + wavePhase).toFloat() * amplitude
                            lineTo(x, y)
                            x += 4f
                        }
                        lineTo(size.width, size.height)
                        close()
                    }
                    drawPath(
                        path = frontPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(bottleSecondary.copy(alpha = 0.92f), bottleAccent),
                            startY = fillTopY,
                            endY = size.height
                        )
                    )

                    // Glass specular highlight beam on left
                    drawLine(
                        color = Color.White.copy(alpha = 0.26f),
                        start = Offset(14.dp.toPx(), 20.dp.toPx()),
                        end = Offset(14.dp.toPx(), size.height - 22.dp.toPx()),
                        strokeWidth = 4.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }

            // High-Contrast Readout Pill inside Vessel
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier
                    .padding(horizontal = 10.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(colors.surface.copy(alpha = if (colors.isDark) 0.80f else 0.86f))
                    .border(1.dp, colors.border, RoundedCornerShape(18.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "$percent%",
                    style = MaterialTheme.typography.headlineSmall.withTabularNums(),
                    fontWeight = FontWeight.Black,
                    color = if (goalHit) colors.statusSuccess else colors.hydrationText
                )
                Text(
                    text = "$formattedTotal mL",
                    style = MaterialTheme.typography.labelLarge.withTabularNums(),
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "/ $formattedTarget mL",
                    style = MaterialTheme.typography.labelSmall.withTabularNums(),
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun HydrationDetailsColumn(
    progressPercentage: Int,
    formattedTotal: String,
    formattedRemaining: String,
    goalHit: Boolean,
    horizontalAlignment: Alignment.Horizontal
) {
    val colors = HeatHealthTheme.colors
    val badgeAccent = if (goalHit) colors.statusSuccess else colors.hydrationText
    Column(
        horizontalAlignment = horizontalAlignment,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(R.string.todays_total_intake),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary
        )

        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(if (goalHit) colors.statusSuccess.copy(alpha = 0.16f) else colors.hydrationContainer)
                .border(
                    width = 1.dp,
                    color = if (goalHit) colors.statusSuccess.copy(alpha = 0.45f) else colors.hydrationCyan.copy(alpha = 0.30f),
                    shape = CircleShape
                )
                .padding(horizontal = 12.dp, vertical = 5.dp)
        ) {
            Text(
                text = if (goalHit) "100% Goal Hit!" else "$progressPercentage% Completed",
                style = MaterialTheme.typography.labelMedium.withTabularNums(),
                fontWeight = FontWeight.ExtraBold,
                color = badgeAccent
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(if (goalHit) colors.statusSuccess else colors.hydrationCyan)
            )
            Text(
                text = "$formattedTotal mL consumed",
                style = MaterialTheme.typography.bodyMedium.withTabularNums(),
                fontWeight = FontWeight.Medium,
                color = colors.textPrimary
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(colors.textMuted)
            )
            Text(
                text = "$formattedRemaining mL remaining",
                style = MaterialTheme.typography.bodySmall.withTabularNums(),
                color = colors.textSecondary
            )
        }
    }
}

@Composable
private fun QuickAddWaterSection(
    onAddWater: (Int) -> Unit
) {
    val colors = HeatHealthTheme.colors
    val haptic = LocalHapticFeedback.current

    HeatHealthCard(containerColor = colors.surface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = stringResource(R.string.quick_add_water),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickAddCardItem(
                    amountText = "+200 mL",
                    subtitleText = stringResource(R.string.small_glass),
                    icon = Icons.Default.LocalDrink,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onAddWater(200)
                    }
                )

                QuickAddCardItem(
                    amountText = "+250 mL",
                    subtitleText = stringResource(R.string.standard_cup),
                    icon = Icons.Default.LocalDrink,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onAddWater(250)
                    }
                )

                QuickAddCardItem(
                    amountText = "+500 mL",
                    subtitleText = stringResource(R.string.water_bottle),
                    icon = Icons.Default.WaterDrop,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onAddWater(500)
                    }
                )
            }
        }
    }
}

@Composable
private fun QuickAddCardItem(
    amountText: String,
    subtitleText: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = HeatHealthTheme.colors
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .bounceClick(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, colors.hydrationCyan.copy(alpha = 0.30f)),
        colors = CardDefaults.cardColors(containerColor = colors.hydrationContainer.copy(alpha = 0.68f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 15.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(colors.hydrationGradient),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = amountText,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }

            Text(
                text = amountText,
                style = MaterialTheme.typography.titleSmall.withTabularNums(),
                fontWeight = FontWeight.ExtraBold,
                color = colors.hydrationText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = subtitleText,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary,
                maxLines = 2,
                textAlign = TextAlign.Center,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun WeeklyHydrationAnalyticsCard(
    analytics: WeeklyWaterAnalytics,
    targetMl: Int
) {
    val colors = HeatHealthTheme.colors
    val haptic = LocalHapticFeedback.current
    val bars = analytics.bars
    val maxScale = maxOf(
        targetMl.toFloat(),
        (bars.maxOfOrNull { it.totalMl } ?: 0).toFloat(),
        2500f
    )
    var selectedDateIso by remember(bars) {
        mutableStateOf(bars.lastOrNull { it.isToday }?.dateIso ?: bars.lastOrNull()?.dateIso)
    }
    val selectedBar = bars.firstOrNull { it.dateIso == selectedDateIso } ?: bars.lastOrNull()

    HeatHealthCard(containerColor = colors.surface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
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
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.hydrationContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Analytics,
                            contentDescription = "Weekly Analytics",
                            tint = colors.hydrationText,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column {
                        Text(
                            text = "7-Day Hydration Analytics",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "Tap any bar to inspect daily total & goal",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                }
            }

            // Summary Pills Row (Daily Avg + Goals Hit)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.surfaceTonal)
                        .border(1.dp, colors.border, RoundedCornerShape(16.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "Daily Average",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                    Text(
                        text = "${analytics.dailyAverageMl} mL",
                        style = MaterialTheme.typography.titleMedium.withTabularNums(),
                        fontWeight = FontWeight.Bold,
                        color = colors.hydrationText
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.statusSuccess.copy(alpha = 0.12f))
                        .border(1.dp, colors.statusSuccess.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "Goals Hit (7d)",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = colors.statusSuccess,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${analytics.goalsHitCount} / 7 days",
                            style = MaterialTheme.typography.titleMedium.withTabularNums(),
                            fontWeight = FontWeight.Bold,
                            color = colors.statusSuccess
                        )
                    }
                }
            }

            // Selected Bar Tooltip Banner
            AnimatedVisibility(visible = selectedBar != null) {
                selectedBar?.let { sel ->
                    val pct = if (targetMl > 0) ((sel.totalMl * 100f) / targetMl).toInt() else 0
                    val tooltipColor = if (sel.isGoalHit) colors.statusSuccess else colors.hydrationText
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.hydrationContainer.copy(alpha = 0.65f))
                            .border(1.dp, colors.hydrationCyan.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${sel.dayLabel} (${sel.dateIso})",
                            style = MaterialTheme.typography.labelMedium.withTabularNums(),
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "${sel.totalMl} mL • $pct% of goal",
                            style = MaterialTheme.typography.labelMedium.withTabularNums(),
                            fontWeight = FontWeight.ExtraBold,
                            color = tooltipColor
                        )
                    }
                }
            }

            // Clean Vertical Rounded Bar Chart + Dashed Daily-Goal Line
            if (bars.isNotEmpty()) {
                val targetFraction = (targetMl / maxScale).coerceIn(0f, 1f)
                val goalLineColor = colors.statusSuccess
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.surfaceTonal)
                        .border(1.dp, colors.border, RoundedCornerShape(18.dp))
                        .padding(horizontal = 12.dp, vertical = 14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(145.dp)
                    ) {
                        // Dashed daily goal reference line aligned to bar area (92.dp height from bottom above labels)
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 24.dp)
                                .height(92.dp)
                                .align(Alignment.BottomCenter)
                        ) {
                            val lineY = size.height * (1f - targetFraction)
                            drawLine(
                                color = goalLineColor.copy(alpha = 0.72f),
                                start = Offset(0f, lineY),
                                end = Offset(size.width, lineY),
                                strokeWidth = 1.6.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            bars.forEach { bar ->
                                val isSelectedBar = bar.dateIso == selectedDateIso
                                WeeklyWaterBarColumn(
                                    bar = bar,
                                    maxScale = maxScale,
                                    isSelected = isSelectedBar,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selectedDateIso = bar.dateIso
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(colors.statusSuccess)
                            )
                            Text(
                                text = "Goal Line: $targetMl mL",
                                style = MaterialTheme.typography.labelSmall.withTabularNums(),
                                color = colors.textSecondary
                            )
                        }
                        Text(
                            text = "Tap bar to inspect",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WeeklyWaterBarColumn(
    bar: DailyWaterBar,
    maxScale: Float,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = HeatHealthTheme.colors
    val fraction = (bar.totalMl / maxScale).coerceIn(0f, 1f)
    val animatedHeightFraction by animateFloatAsState(
        targetValue = if (bar.totalMl > 0) fraction.coerceAtLeast(0.07f) else 0.04f,
        animationSpec = tween(durationMillis = 600),
        label = "barHeight_${bar.dateIso}"
    )

    val barBrush = when {
        bar.isGoalHit -> Brush.verticalGradient(listOf(colors.statusSuccess, colors.hydrationCyan))
        bar.isToday -> Brush.verticalGradient(listOf(colors.hydrationAqua, colors.brandPrimary))
        bar.totalMl > 0 -> Brush.verticalGradient(listOf(colors.hydrationAqua.copy(alpha = 0.8f), colors.hydrationCyan.copy(alpha = 0.7f)))
        else -> Brush.verticalGradient(listOf(colors.border, colors.border))
    }

    Column(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(10.dp))
            .bounceClick(pressedScale = 0.94f, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        if (bar.totalMl > 0) {
            Text(
                text = if (bar.totalMl >= 1000) {
                    String.format(Locale.US, "%.1fL", bar.totalMl / 1000f)
                } else {
                    "${bar.totalMl}"
                },
                style = MaterialTheme.typography.labelSmall.withTabularNums(),
                fontWeight = if (bar.isGoalHit || bar.isToday || isSelected) FontWeight.Bold else FontWeight.Medium,
                color = when {
                    bar.isGoalHit -> colors.statusSuccess
                    isSelected -> colors.hydrationText
                    else -> colors.textSecondary
                },
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(4.dp))
        }

        Box(
            modifier = Modifier
                .width(if (isSelected) 24.dp else 20.dp)
                .weight(1f, fill = false)
                .height(92.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.hydrationContainer.copy(alpha = 0.35f))
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(animatedHeightFraction)
                    .clip(RoundedCornerShape(10.dp))
                    .background(barBrush)
                    .then(
                        if (isSelected) {
                            Modifier.border(1.5.dp, colors.textPrimary.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                        } else {
                            Modifier
                        }
                    )
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = bar.dayLabel.take(3),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (bar.isToday || isSelected) FontWeight.ExtraBold else FontWeight.Medium,
            color = if (bar.isToday || isSelected) colors.brandPrimary else colors.textSecondary,
            maxLines = 1
        )
    }
}

@Composable
private fun CustomWaterIntakeCard(
    customAmountInput: String,
    customInputError: String?,
    onAmountChanged: (String) -> Unit,
    onAddWater: () -> Unit
) {
    val colors = HeatHealthTheme.colors
    HeatHealthCard(containerColor = colors.surface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(colors.surfaceAccent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Custom Amount",
                        tint = colors.brandPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Text(
                    text = stringResource(R.string.custom_amount),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = customAmountInput,
                    onValueChange = onAmountChanged,
                    placeholder = { Text("e.g. 350") },
                    suffix = {
                        Text(
                            "mL",
                            fontWeight = FontWeight.Bold,
                            color = colors.brandPrimary,
                            style = MaterialTheme.typography.labelLarge.withTabularNums()
                        )
                    },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    isError = customInputError != null,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { onAddWater() }
                    ),
                    shape = RoundedCornerShape(16.dp)
                )

                Button(
                    onClick = onAddWater,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.brandPrimary,
                        contentColor = colors.onBrandPrimary
                    ),
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    modifier = Modifier.defaultMinSize(minHeight = 52.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = stringResource(R.string.btn_add)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.btn_add), fontWeight = FontWeight.Bold)
                }
            }

            AnimatedVisibility(visible = customInputError != null) {
                Text(
                    text = customInputError ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun TodayWaterEntriesCard(
    entries: List<WaterIntakeEntity>,
    onDeleteEntry: (WaterIntakeEntity) -> Unit
) {
    val colors = HeatHealthTheme.colors
    HeatHealthCard(containerColor = colors.surface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.todays_water_entries),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    modifier = Modifier.weight(1f)
                )

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colors.surfaceAccent)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${entries.size} record${if (entries.size != 1) "s" else ""}",
                        style = MaterialTheme.typography.labelSmall.withTabularNums(),
                        fontWeight = FontWeight.Bold,
                        color = colors.brandPrimary
                    )
                }
            }

            if (entries.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(colors.surfaceAccent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalDrink,
                                contentDescription = null,
                                tint = colors.brandPrimary,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        Text(
                            text = stringResource(R.string.no_water_entries_recorded),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = stringResource(R.string.tap_quick_add_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    entries.forEach { entry ->
                        WaterEntryRowItem(
                            entry = entry,
                            onDelete = { onDeleteEntry(entry) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WaterEntryRowItem(
    entry: WaterIntakeEntity,
    onDelete: () -> Unit
) {
    val colors = HeatHealthTheme.colors
    val formatter = remember { DateTimeFormatter.ofPattern("hh:mm a").withZone(ZoneId.systemDefault()) }
    val formattedTime = remember(entry.timestamp) {
        formatter.format(Instant.ofEpochMilli(entry.timestamp))
    }
    val numberFormatter = remember { NumberFormat.getInstance(Locale.US) }
    val formattedAmount = remember(entry.amountMl) { numberFormatter.format(entry.amountMl) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(colors.surfaceTonal)
            .border(1.dp, colors.border, RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(colors.surfaceAccent),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.WaterDrop,
                    contentDescription = null,
                    tint = colors.brandPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column {
                Text(
                    text = "$formattedAmount mL",
                    style = MaterialTheme.typography.titleMedium.withTabularNums(),
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Text(
                    text = formattedTime,
                    style = MaterialTheme.typography.labelSmall.withTabularNums(),
                    color = colors.textSecondary
                )
            }
        }

        IconButton(
            onClick = onDelete,
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(colors.surface)
        ) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Delete entry",
                tint = colors.statusDanger,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
