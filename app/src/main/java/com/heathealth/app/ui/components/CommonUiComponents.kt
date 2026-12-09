package com.heathealth.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.heathealth.app.R
import com.heathealth.app.data.model.DataSource
import com.heathealth.app.data.model.FacilityCategory
import com.heathealth.app.data.model.RiskLevel
import com.heathealth.app.ui.theme.HeatHealthTheme
import com.heathealth.app.ui.theme.withTabularNums
import java.util.Locale

/**
 * Tactile spring bounce feedback on press for cards, chips, and pill actions.
 */
fun Modifier.bounceClick(
    enabled: Boolean = true,
    pressedScale: Float = 0.96f,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "bounceClickScale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            enabled = enabled,
            interactionSource = interactionSource,
            indication = LocalIndication.current,
            onClick = onClick
        )
}

@Composable
fun HeatHealthCard(
    modifier: Modifier = Modifier,
    containerColor: Color = HeatHealthTheme.colors.surface,
    borderColor: Color = HeatHealthTheme.colors.border,
    cornerRadius: Dp = 24.dp,
    elevation: Dp = 2.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = HeatHealthTheme.colors
    val shape = RoundedCornerShape(cornerRadius)
    val shadowModifier = if (!colors.isDark && elevation > 0.dp) {
        Modifier.shadow(
            elevation = elevation * 2,
            shape = shape,
            ambientColor = colors.cardShadow,
            spotColor = colors.cardShadow
        )
    } else {
        Modifier
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(shadowModifier),
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (colors.isDark) 0.dp else 0.dp),
        content = content
    )
}

@Composable
fun ShimmerBox(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 16.dp
) {
    val colors = HeatHealthTheme.colors
    val transition = rememberInfiniteTransition(label = "shimmerTransition")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1100f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1150, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerOffset"
    )

    val brush = Brush.linearGradient(
        colors = listOf(
            colors.shimmerBase,
            colors.shimmerHighlight,
            colors.shimmerBase
        ),
        start = Offset(translateAnim - 320f, 0f),
        end = Offset(translateAnim, 240f)
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(brush)
    )
}

@Composable
fun DashboardSkeletonPlaceholder(modifier: Modifier = Modifier) {
    val colors = HeatHealthTheme.colors
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        HeatHealthCard(containerColor = colors.surface) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                androidx.compose.material3.CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = colors.brandPrimary,
                    strokeWidth = 2.5.dp
                )
                Text(
                    text = "Fetching live weather data...",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.brandPrimary
                )
            }
        }

        HeatHealthCard(containerColor = colors.surface) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        ShimmerBox(modifier = Modifier.width(150.dp).height(20.dp), cornerRadius = 8.dp)
                        ShimmerBox(modifier = Modifier.width(110.dp).height(14.dp), cornerRadius = 6.dp)
                    }
                    ShimmerBox(modifier = Modifier.width(86.dp).height(28.dp), cornerRadius = 14.dp)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ShimmerBox(modifier = Modifier.size(136.dp), cornerRadius = 68.dp)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ShimmerBox(modifier = Modifier.width(96.dp).height(42.dp), cornerRadius = 12.dp)
                        ShimmerBox(modifier = Modifier.width(136.dp).height(16.dp), cornerRadius = 8.dp)
                        ShimmerBox(modifier = Modifier.width(104.dp).height(14.dp), cornerRadius = 6.dp)
                    }
                }

                ShimmerBox(modifier = Modifier.fillMaxWidth().height(46.dp), cornerRadius = 16.dp)

                repeat(3) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ShimmerBox(modifier = Modifier.weight(1f).height(82.dp), cornerRadius = 18.dp)
                        ShimmerBox(modifier = Modifier.weight(1f).height(82.dp), cornerRadius = 18.dp)
                    }
                }
            }
        }

        HeatHealthCard(containerColor = colors.surface) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ShimmerBox(modifier = Modifier.size(44.dp), cornerRadius = 22.dp)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ShimmerBox(modifier = Modifier.fillMaxWidth(0.75f).height(16.dp), cornerRadius = 6.dp)
                    ShimmerBox(modifier = Modifier.fillMaxWidth().height(10.dp), cornerRadius = 5.dp)
                }
                ShimmerBox(modifier = Modifier.width(88.dp).height(38.dp), cornerRadius = 19.dp)
            }
        }
    }
}

@Composable
fun OfflineStatusBanner(
    dataSource: DataSource,
    isStale: Boolean,
    lastUpdated: String,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (dataSource == DataSource.LIVE && !isStale) return

    val colors = HeatHealthTheme.colors
    val isOffline = dataSource == DataSource.CACHED || isStale
    val modPalette = colors.riskPalette(RiskLevel.MODERATE)
    val accent = if (isOffline) modPalette.accent else colors.brandPrimary
    val containerBg = if (isOffline) modPalette.cardBg else colors.surfaceAccent.copy(alpha = 0.75f)
    val border = if (isOffline) modPalette.border else colors.border

    val message = when {
        dataSource == DataSource.DEMO -> stringResource(R.string.demonstration_data)
        isOffline -> stringResource(R.string.backend_offline_displaying_cached)
        else -> stringResource(R.string.unavailable)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(containerBg)
            .border(1.dp, border, RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = if (isOffline) Icons.Default.WifiOff else Icons.Default.Info,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(18.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = message,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary
            )
            if (lastUpdated.isNotBlank()) {
                Text(
                    text = stringResource(R.string.last_successful_update, lastUpdated),
                    style = MaterialTheme.typography.labelSmall.withTabularNums(),
                    color = colors.textSecondary
                )
            }
        }
        if (onRetry != null) {
            TextButton(
                onClick = onRetry,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = stringResource(R.string.btn_retry),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
            }
        }
    }
}

@Composable
fun ScreenHeader(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onNavigateToAlerts: (() -> Unit)? = null,
    extraAction: (@Composable () -> Unit)? = null
) {
    val colors = HeatHealthTheme.colors
    Row(
        modifier = modifier.fillMaxWidth(),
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
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.brandGradient)
                    .border(1.dp, colors.borderStrong.copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = colors.onBrandPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            extraAction?.invoke()

            if (onNavigateToAlerts != null) {
                IconButton(
                    onClick = onNavigateToAlerts,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(colors.surface)
                        .border(1.dp, colors.border, CircleShape)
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
}

@Composable
fun RiskLevel.getLocalizedName(): String {
    return when (this) {
        RiskLevel.LOW -> stringResource(R.string.risk_low)
        RiskLevel.MODERATE -> stringResource(R.string.risk_moderate)
        RiskLevel.HIGH -> stringResource(R.string.risk_high)
        RiskLevel.VERY_HIGH -> stringResource(R.string.risk_very_high)
        RiskLevel.EXTREME -> stringResource(R.string.risk_extreme)
        RiskLevel.UNKNOWN -> stringResource(R.string.risk_unknown)
    }
}

@Composable
fun FacilityCategory.getLocalizedName(): String {
    return when (this) {
        FacilityCategory.DRINKING_WATER -> stringResource(R.string.cat_drinking_water)
        FacilityCategory.SHADED_AREA -> stringResource(R.string.cat_shaded_area)
        FacilityCategory.COOL_INDOOR_SPACE -> stringResource(R.string.cat_cool_indoor)
        FacilityCategory.FIRST_AID -> stringResource(R.string.cat_first_aid)
        FacilityCategory.WASHROOM -> "Washrooms"
        FacilityCategory.STUDY_LOUNGE -> "AC Lounges"
        FacilityCategory.MEDICAL_FACILITY -> "Medical Facilities"
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    trailingAction: (@Composable () -> Unit)? = null
) {
    val colors = HeatHealthTheme.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            if (icon != null) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.surfaceAccent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = colors.brandPrimary,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
        }

        trailingAction?.invoke()
    }
}

@Composable
fun RiskBadge(
    level: RiskLevel,
    modifier: Modifier = Modifier,
    score: Double? = null
) {
    val palette = HeatHealthTheme.colors.riskPalette(level)
    val animatedBg by animateColorAsState(palette.badgeBg, tween(250), label = "badgeBg")
    val animatedAccent by animateColorAsState(palette.accent, tween(250), label = "badgeAccent")
    val animatedText by animateColorAsState(palette.onBadge, tween(250), label = "badgeText")

    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(animatedBg)
            .border(1.dp, palette.border, CircleShape)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(animatedAccent)
        )
        Text(
            text = level.getLocalizedName() + if (score != null) {
                " (${String.format(Locale.US, "%.1f", score)}°C)"
            } else {
                ""
            },
            style = MaterialTheme.typography.labelSmall.withTabularNums(),
            fontWeight = FontWeight.Bold,
            color = animatedText
        )
    }
}

@Composable
fun DataSourceBadge(
    dataSource: DataSource,
    modifier: Modifier = Modifier,
    onHeroSurface: Boolean = false
) {
    val colors = HeatHealthTheme.colors
    val modPalette = colors.riskPalette(RiskLevel.MODERATE)
    val dangerPalette = colors.riskPalette(RiskLevel.VERY_HIGH)

    val (text, color, bgColor) = if (onHeroSurface) {
        when (dataSource) {
            DataSource.LIVE -> Triple(
                stringResource(R.string.live_data),
                Color.White,
                Color.White.copy(alpha = 0.18f)
            )
            DataSource.CACHED -> Triple(
                stringResource(R.string.cached_data_offline),
                Color.White,
                Color.Black.copy(alpha = 0.28f)
            )
            DataSource.DEMO -> Triple(
                stringResource(R.string.demonstration_data),
                Color.White,
                Color.White.copy(alpha = 0.18f)
            )
            DataSource.UNAVAILABLE -> Triple(
                stringResource(R.string.unavailable),
                Color.White,
                Color.Black.copy(alpha = 0.35f)
            )
        }
    } else {
        when (dataSource) {
            DataSource.LIVE -> Triple(
                stringResource(R.string.live_data),
                colors.brandPrimary,
                colors.surfaceAccent
            )
            DataSource.CACHED -> Triple(
                stringResource(R.string.cached_data_offline),
                modPalette.accent,
                modPalette.badgeBg
            )
            DataSource.DEMO -> Triple(
                stringResource(R.string.demonstration_data),
                colors.brandPrimary,
                colors.surfaceAccent
            )
            DataSource.UNAVAILABLE -> Triple(
                stringResource(R.string.unavailable),
                dangerPalette.accent,
                dangerPalette.badgeBg
            )
        }
    }

    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(bgColor)
            .border(
                width = 1.dp,
                color = if (onHeroSurface) Color.White.copy(alpha = 0.25f) else color.copy(alpha = 0.22f),
                shape = CircleShape
            )
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (dataSource == DataSource.LIVE) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(if (onHeroSurface) Color.White else colors.statusSuccess)
            )
        } else {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = text,
                tint = color,
                modifier = Modifier.size(13.dp)
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    val colors = HeatHealthTheme.colors
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.defaultMinSize(minHeight = 48.dp),
        shape = CircleShape,
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.brandGradientStart,
            contentColor = colors.onBrandPrimary,
            disabledContainerColor = colors.surfaceTonal,
            disabledContentColor = colors.textMuted
        )
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    val colors = HeatHealthTheme.colors
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.defaultMinSize(minHeight = 48.dp),
        shape = CircleShape,
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
        border = BorderStroke(1.dp, colors.borderStrong),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = colors.surfaceAccent.copy(alpha = 0.65f),
            contentColor = colors.brandPrimary
        )
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun ErrorCardView(
    errorMessage: String,
    onRetry: () -> Unit,
    onLoadSample: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = HeatHealthTheme.colors
    val dangerPalette = colors.riskPalette(RiskLevel.VERY_HIGH)
    HeatHealthCard(
        modifier = modifier,
        containerColor = colors.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(dangerPalette.badgeBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CloudOff,
                    contentDescription = null,
                    tint = dangerPalette.accent,
                    modifier = Modifier.size(28.dp)
                )
            }

            Text(
                text = stringResource(R.string.backend_connection_issue),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                textAlign = TextAlign.Center
            )

            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PrimaryButton(
                    text = stringResource(R.string.btn_retry),
                    onClick = onRetry,
                    icon = Icons.Default.Refresh,
                    modifier = Modifier.weight(1f)
                )

                SecondaryButton(
                    text = stringResource(R.string.btn_view_offline_demo),
                    onClick = onLoadSample,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
