package com.heathealth.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.heathealth.app.data.model.RiskLevel
import com.heathealth.app.ui.theme.HeatHealthTheme
import com.heathealth.app.ui.theme.RiskExtremeAccent
import com.heathealth.app.ui.theme.RiskHighAccent
import com.heathealth.app.ui.theme.RiskLowAccent
import com.heathealth.app.ui.theme.RiskModerateAccent
import com.heathealth.app.ui.theme.RiskVeryHighAccent
import com.heathealth.app.ui.theme.withTabularNums
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom Canvas 220° glowing thermal arc gauge with rounded caps, animated sweep,
 * glowing tip indicator dot, and bold tabular score display.
 */
@Composable
fun HeatRiskGauge(
    score: Double,
    riskLevel: RiskLevel,
    modifier: Modifier = Modifier,
    size: Dp = 180.dp,
    strokeWidth: Dp = 16.dp,
    showScoreText: Boolean = true,
    customTitle: String? = null,
    isSemiCircular: Boolean = false,
    onHeroSurface: Boolean = false
) {
    val colors = HeatHealthTheme.colors
    val palette = colors.riskPalette(riskLevel)
    val animatedAccent by animateColorAsState(
        targetValue = palette.accent,
        animationSpec = tween(durationMillis = 450),
        label = "gaugeAccent"
    )

    val maxScore = 50.0
    val targetNormalized = (score.coerceIn(0.0, maxScore) / maxScore).toFloat()

    val animatedProgress by animateFloatAsState(
        targetValue = targetNormalized,
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "gaugeProgress"
    )

    val pulseTransition = rememberInfiniteTransition(label = "gaugeGlowPulse")
    val tipGlowMultiplier by pulseTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tipGlowRadius"
    )

    // 220° signature open thermal arc (160°..380°), or 180° semi-circle if requested
    val startAngle = if (isSemiCircular) 180f else 160f
    val totalSweep = if (isSemiCircular) 180f else 220f
    val containerHeight = if (isSemiCircular) size * 0.68f else size

    val arcBrush = if (onHeroSurface) {
        Brush.sweepGradient(
            0.0f to Color.White.copy(alpha = 0.72f),
            0.5f to Color.White.copy(alpha = 0.96f),
            1.0f to Color.White
        )
    } else {
        Brush.sweepGradient(
            0.0f to RiskLowAccent,
            0.35f to RiskModerateAccent,
            0.65f to RiskHighAccent,
            0.85f to RiskVeryHighAccent,
            1.0f to RiskExtremeAccent
        )
    }

    val glowColor = if (onHeroSurface) Color.White else animatedAccent

    val trackColor = when {
        onHeroSurface -> Color.White.copy(alpha = 0.22f)
        colors.isDark -> Color.White.copy(alpha = 0.10f)
        else -> colors.border.copy(alpha = 0.85f)
    }

    Box(
        modifier = modifier.size(width = size, height = containerHeight),
        contentAlignment = if (isSemiCircular) Alignment.BottomCenter else Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val arcDiameter = (this.size.width - strokePx * 1.3f).coerceAtLeast(1f)
            val leftInset = (this.size.width - arcDiameter) / 2f
            val topOffset = strokePx * 0.65f
            val arcTopLeft = Offset(leftInset, topOffset)
            val arcSize = Size(arcDiameter, arcDiameter)

            // Track background arc
            drawArc(
                color = trackColor,
                startAngle = startAngle,
                sweepAngle = totalSweep,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            // Ambient soft outer glow + crisp animated progress sweep
            val sweepAngle = totalSweep * animatedProgress
            if (sweepAngle > 0f) {
                drawArc(
                    color = glowColor.copy(alpha = if (onHeroSurface) 0.25f else 0.18f),
                    startAngle = startAngle,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx * 1.55f, cap = StrokeCap.Round)
                )

                drawArc(
                    brush = arcBrush,
                    startAngle = startAngle,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )

                // Glowing tip indicator dot
                val tipRadians = ((startAngle + sweepAngle) * PI / 180.0)
                val radius = arcDiameter / 2f
                val centerX = leftInset + radius
                val centerY = topOffset + radius
                val dotX = centerX + (radius * cos(tipRadians)).toFloat()
                val dotY = centerY + (radius * sin(tipRadians)).toFloat()

                drawCircle(
                    color = glowColor.copy(alpha = 0.34f),
                    radius = strokePx * 0.72f * tipGlowMultiplier,
                    center = Offset(dotX, dotY)
                )
                drawCircle(
                    color = Color.White,
                    radius = strokePx * 0.44f,
                    center = Offset(dotX, dotY)
                )
                drawCircle(
                    color = if (onHeroSurface) palette.heroGradientStart else animatedAccent,
                    radius = strokePx * 0.26f,
                    center = Offset(dotX, dotY)
                )
            }
        }

        if (showScoreText) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = if (isSemiCircular) Modifier.padding(bottom = 4.dp) else Modifier.padding(horizontal = 8.dp)
            ) {
                AnimatedContent(
                    targetState = String.format(Locale.US, "%.1f°", score),
                    label = "gaugeScoreText"
                ) { scoreStr ->
                    Text(
                        text = scoreStr,
                        style = MaterialTheme.typography.headlineLarge.withTabularNums(),
                        fontWeight = FontWeight.Black,
                        color = if (onHeroSurface) Color.White else colors.textPrimary,
                        fontSize = (size.value * if (isSemiCircular) 0.19f else 0.185f).sp
                    )
                }

                Spacer(modifier = Modifier.height(if (isSemiCircular) 3.dp else 5.dp))

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (onHeroSurface) Color.White.copy(alpha = 0.22f) else palette.badgeBg)
                        .border(
                            width = 1.dp,
                            color = if (onHeroSurface) Color.White.copy(alpha = 0.35f) else palette.border,
                            shape = CircleShape
                        )
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = riskLevel.getLocalizedName(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (onHeroSurface) Color.White else palette.onBadge,
                        fontSize = (size.value * 0.080f).coerceIn(10f, 13f).sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (customTitle != null) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = customTitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (onHeroSurface) Color.White.copy(alpha = 0.85f) else colors.textSecondary,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}
