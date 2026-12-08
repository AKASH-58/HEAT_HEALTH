package com.heathealth.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.heathealth.app.data.model.FacilityCategory
import com.heathealth.app.data.model.RiskLevel

@Immutable
data class RiskVisualTokens(
    val accent: Color,
    val badgeBg: Color,
    val onBadge: Color,
    val cardBg: Color,
    val border: Color,
    val gradientStart: Color,
    val gradientEnd: Color,
    val heroGradientStart: Color,
    val heroGradientEnd: Color,
    val heroGlowColor: Color,
    val isExtremePulsing: Boolean
)

@Immutable
data class HeatHealthColors(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceTonal: Color,
    val surfaceElevated: Color,
    val surfaceAccent: Color,
    val brandPrimary: Color,
    val brandPrimaryDark: Color,
    val brandSecondary: Color,
    val onBrandPrimary: Color,
    val brandGradientStart: Color,
    val brandGradientEnd: Color,
    val hydrationCyan: Color,
    val hydrationAqua: Color,
    val hydrationContainer: Color,
    val hydrationText: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val border: Color,
    val borderStrong: Color,
    val cardShadow: Color,
    val navBarContainer: Color,
    val navIndicator: Color,
    val shimmerBase: Color,
    val shimmerHighlight: Color,
    val statusSuccess: Color,
    val statusWarning: Color,
    val statusDanger: Color,
    val statusInfo: Color,
    val uvAccent: Color,
    val windAccent: Color,
    val cloudAccent: Color,
    val pressureAccent: Color,
    val sunAccent: Color,
    val humidityAccent: Color
) {
    val brandGradient: Brush
        get() = Brush.linearGradient(listOf(brandGradientStart, brandGradientEnd))

    val hydrationGradient: Brush
        get() = Brush.linearGradient(listOf(hydrationCyan, hydrationAqua))

    fun facilityCategoryColor(category: FacilityCategory): Color {
        return when (category) {
            FacilityCategory.DRINKING_WATER -> hydrationCyan
            FacilityCategory.SHADED_AREA -> CategoryShadeEmerald
            FacilityCategory.COOL_INDOOR_SPACE -> CategoryCoolSky
            FacilityCategory.FIRST_AID -> CategoryFirstAidRed
            FacilityCategory.WASHROOM -> CategoryWashroomAmber
            FacilityCategory.STUDY_LOUNGE -> CategoryStudyViolet
            FacilityCategory.MEDICAL_FACILITY -> CategoryMedicalRose
        }
    }

    fun riskPalette(level: RiskLevel): RiskVisualTokens {
        return when (level) {
            RiskLevel.LOW -> if (isDark) {
                RiskVisualTokens(
                    accent = RiskLowBright,
                    badgeBg = RiskLowAccent.copy(alpha = 0.22f),
                    onBadge = RiskLowBright,
                    cardBg = RiskLowAccent.copy(alpha = 0.12f),
                    border = RiskLowAccent.copy(alpha = 0.36f),
                    gradientStart = HeroLowStart.copy(alpha = 0.22f),
                    gradientEnd = SlateGlassSurface,
                    heroGradientStart = HeroLowStart,
                    heroGradientEnd = HeroLowEnd,
                    heroGlowColor = HeroLowGlow,
                    isExtremePulsing = false
                )
            } else {
                RiskVisualTokens(
                    accent = RiskLowAccent,
                    badgeBg = RiskLowBg,
                    onBadge = RiskLowOnBadgeLight,
                    cardBg = RiskLowBg,
                    border = RiskLowBorder,
                    gradientStart = RiskLowBg,
                    gradientEnd = PureWhite,
                    heroGradientStart = HeroLowStart,
                    heroGradientEnd = HeroLowEnd,
                    heroGlowColor = HeroLowGlow,
                    isExtremePulsing = false
                )
            }

            RiskLevel.MODERATE -> if (isDark) {
                RiskVisualTokens(
                    accent = RiskModerateBright,
                    badgeBg = RiskModerateAccent.copy(alpha = 0.22f),
                    onBadge = RiskModerateBright,
                    cardBg = RiskModerateAccent.copy(alpha = 0.13f),
                    border = RiskModerateAccent.copy(alpha = 0.40f),
                    gradientStart = HeroModerateStart.copy(alpha = 0.22f),
                    gradientEnd = SlateGlassSurface,
                    heroGradientStart = HeroModerateStart,
                    heroGradientEnd = HeroModerateEnd,
                    heroGlowColor = HeroModerateGlow,
                    isExtremePulsing = false
                )
            } else {
                RiskVisualTokens(
                    accent = RiskModerateAccent,
                    badgeBg = RiskModerateBg,
                    onBadge = RiskModerateOnBadgeLight,
                    cardBg = RiskModerateBg,
                    border = RiskModerateBorder,
                    gradientStart = RiskModerateBg,
                    gradientEnd = PureWhite,
                    heroGradientStart = HeroModerateStart,
                    heroGradientEnd = HeroModerateEnd,
                    heroGlowColor = HeroModerateGlow,
                    isExtremePulsing = false
                )
            }

            RiskLevel.HIGH -> if (isDark) {
                RiskVisualTokens(
                    accent = RiskHighBright,
                    badgeBg = RiskHighAccent.copy(alpha = 0.24f),
                    onBadge = RiskHighBright,
                    cardBg = RiskHighAccent.copy(alpha = 0.14f),
                    border = RiskHighAccent.copy(alpha = 0.44f),
                    gradientStart = HeroHighStart.copy(alpha = 0.24f),
                    gradientEnd = SlateGlassSurface,
                    heroGradientStart = HeroHighStart,
                    heroGradientEnd = HeroHighEnd,
                    heroGlowColor = HeroHighGlow,
                    isExtremePulsing = false
                )
            } else {
                RiskVisualTokens(
                    accent = RiskHighAccent,
                    badgeBg = RiskHighBg,
                    onBadge = RiskHighOnBadgeLight,
                    cardBg = RiskHighBg,
                    border = RiskHighBorder,
                    gradientStart = RiskHighBg,
                    gradientEnd = PureWhite,
                    heroGradientStart = HeroHighStart,
                    heroGradientEnd = HeroHighEnd,
                    heroGlowColor = HeroHighGlow,
                    isExtremePulsing = false
                )
            }

            RiskLevel.VERY_HIGH -> if (isDark) {
                RiskVisualTokens(
                    accent = RiskVeryHighBright,
                    badgeBg = RiskVeryHighAccent.copy(alpha = 0.26f),
                    onBadge = RiskVeryHighBright,
                    cardBg = RiskVeryHighAccent.copy(alpha = 0.16f),
                    border = RiskVeryHighAccent.copy(alpha = 0.48f),
                    gradientStart = HeroExtremeStart.copy(alpha = 0.26f),
                    gradientEnd = SlateGlassSurface,
                    heroGradientStart = HeroExtremeStart,
                    heroGradientEnd = HeroExtremeEnd,
                    heroGlowColor = HeroExtremeGlow,
                    isExtremePulsing = true
                )
            } else {
                RiskVisualTokens(
                    accent = RiskVeryHighAccent,
                    badgeBg = RiskVeryHighBg,
                    onBadge = RiskVeryHighOnBadgeLight,
                    cardBg = RiskVeryHighBg,
                    border = RiskVeryHighBorder,
                    gradientStart = RiskVeryHighBg,
                    gradientEnd = PureWhite,
                    heroGradientStart = HeroExtremeStart,
                    heroGradientEnd = HeroExtremeEnd,
                    heroGlowColor = HeroExtremeGlow,
                    isExtremePulsing = true
                )
            }

            RiskLevel.EXTREME -> if (isDark) {
                RiskVisualTokens(
                    accent = RiskExtremeBright,
                    badgeBg = RiskExtremeAccent.copy(alpha = 0.55f),
                    onBadge = RiskExtremeBg,
                    cardBg = RiskExtremeAccent.copy(alpha = 0.28f),
                    border = HeroExtremeGlow.copy(alpha = 0.58f),
                    gradientStart = HeroExtremeEnd.copy(alpha = 0.42f),
                    gradientEnd = SlateGlassSurface,
                    heroGradientStart = HeroExtremeStart,
                    heroGradientEnd = HeroExtremeEnd,
                    heroGlowColor = HeroExtremeGlow,
                    isExtremePulsing = true
                )
            } else {
                RiskVisualTokens(
                    accent = RiskExtremeAccent,
                    badgeBg = RiskExtremeBg,
                    onBadge = RiskExtremeOnBadgeLight,
                    cardBg = RiskExtremeBg,
                    border = RiskExtremeBorder,
                    gradientStart = RiskExtremeBg,
                    gradientEnd = PureWhite,
                    heroGradientStart = HeroExtremeStart,
                    heroGradientEnd = HeroExtremeEnd,
                    heroGlowColor = HeroExtremeGlow,
                    isExtremePulsing = true
                )
            }

            RiskLevel.UNKNOWN -> RiskVisualTokens(
                accent = brandPrimary,
                badgeBg = surfaceAccent,
                onBadge = brandPrimary,
                cardBg = surfaceTonal,
                border = border,
                gradientStart = surfaceAccent.copy(alpha = 0.65f),
                gradientEnd = surface,
                heroGradientStart = ElectricIndigo,
                heroGradientEnd = ElectricCobalt,
                heroGlowColor = brandPrimary,
                isExtremePulsing = false
            )
        }
    }
}

private val LightHeatHealthColors = HeatHealthColors(
    isDark = false,
    background = AlabasterBg,
    surface = PureWhite,
    surfaceTonal = AlabasterTonal,
    surfaceElevated = PureWhite,
    surfaceAccent = IndigoSoftTint,
    brandPrimary = ElectricIndigo,
    brandPrimaryDark = ElectricCobalt,
    brandSecondary = OceanCyan,
    onBrandPrimary = PureWhite,
    brandGradientStart = ElectricIndigo,
    brandGradientEnd = ElectricCobalt,
    hydrationCyan = OceanCyan,
    hydrationAqua = OceanAqua,
    hydrationContainer = OceanLightContainer,
    hydrationText = OceanDeep,
    textPrimary = InkPrimary,
    textSecondary = InkSecondary,
    textMuted = InkMuted,
    border = LightHairlineBorder,
    borderStrong = LightBorderStrong,
    cardShadow = ElectricIndigo.copy(alpha = 0.08f),
    navBarContainer = PureWhite,
    navIndicator = IndigoMutedTint,
    shimmerBase = LightShimmerBase,
    shimmerHighlight = LightShimmerHighlight,
    statusSuccess = RiskLowAccent,
    statusWarning = RiskModerateAccent,
    statusDanger = RiskVeryHighAccent,
    statusInfo = OceanCyan,
    uvAccent = MetricUvViolet,
    windAccent = MetricWindSky,
    cloudAccent = MetricCloudSlate,
    pressureAccent = MetricPressureIndigo,
    sunAccent = MetricSunAmber,
    humidityAccent = MetricHumidityAqua
)

private val DarkHeatHealthColors = HeatHealthColors(
    isDark = true,
    background = ObsidianBg,
    surface = SlateGlassSurface,
    surfaceTonal = SlateGlassTonal,
    surfaceElevated = SlateGlassElevated,
    surfaceAccent = DarkIndigoContainer,
    brandPrimary = ElectricIndigoBright,
    brandPrimaryDark = ElectricIndigo,
    brandSecondary = OceanAqua,
    onBrandPrimary = PureWhite,
    brandGradientStart = ElectricIndigoBright,
    brandGradientEnd = ElectricIndigo,
    hydrationCyan = OceanCyan,
    hydrationAqua = OceanAqua,
    hydrationContainer = OceanDarkContainer,
    hydrationText = OceanAqua,
    textPrimary = DarkInkPrimary,
    textSecondary = DarkInkSecondary,
    textMuted = DarkInkMuted,
    border = DarkGlassBorder,
    borderStrong = DarkGlassBorderStrong,
    cardShadow = ObsidianBg.copy(alpha = 0.55f),
    navBarContainer = SlateGlassSurface,
    navIndicator = DarkIndigoContainer,
    shimmerBase = DarkShimmerBase,
    shimmerHighlight = DarkShimmerHighlight,
    statusSuccess = RiskLowBright,
    statusWarning = RiskModerateBright,
    statusDanger = RiskVeryHighBright,
    statusInfo = OceanAqua,
    uvAccent = Color(0xFFA78BFA),
    windAccent = OceanAqua,
    cloudAccent = DarkInkSecondary,
    pressureAccent = ElectricIndigoBright,
    sunAccent = RiskModerateBright,
    humidityAccent = OceanAqua
)

val LocalHeatHealthColors = staticCompositionLocalOf { LightHeatHealthColors }

private val HeatHealthLightColorScheme = lightColorScheme(
    primary = ElectricIndigo,
    onPrimary = PureWhite,
    primaryContainer = IndigoSoftTint,
    onPrimaryContainer = ElectricCobalt,
    secondary = OceanCyan,
    onSecondary = PureWhite,
    secondaryContainer = OceanLightContainer,
    onSecondaryContainer = OceanDeep,
    tertiary = MetricUvViolet,
    onTertiary = PureWhite,
    background = AlabasterBg,
    onBackground = InkPrimary,
    surface = PureWhite,
    onSurface = InkPrimary,
    surfaceVariant = AlabasterTonal,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = AlabasterBg,
    surfaceContainer = PureWhite,
    surfaceContainerHigh = IndigoSoftTint,
    outline = LightHairlineBorder,
    outlineVariant = LightBorderStrong,
    error = RiskVeryHighAccent,
    onError = PureWhite
)

private val HeatHealthDarkColorScheme = darkColorScheme(
    primary = ElectricIndigoBright,
    onPrimary = PureWhite,
    primaryContainer = DarkIndigoContainer,
    onPrimaryContainer = DarkInkPrimary,
    secondary = OceanAqua,
    onSecondary = ObsidianBg,
    secondaryContainer = OceanDarkContainer,
    onSecondaryContainer = DarkInkPrimary,
    tertiary = Color(0xFFA78BFA),
    onTertiary = ObsidianBg,
    background = ObsidianBg,
    onBackground = DarkInkPrimary,
    surface = SlateGlassSurface,
    onSurface = DarkInkPrimary,
    surfaceVariant = SlateGlassTonal,
    onSurfaceVariant = DarkInkSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = SlateGlassSurface,
    surfaceContainer = SlateGlassTonal,
    surfaceContainerHigh = SlateGlassElevated,
    outline = DarkGlassBorder,
    outlineVariant = DarkGlassBorderStrong,
    error = RiskVeryHighBright,
    onError = ObsidianBg
)

object HeatHealthTheme {
    val colors: HeatHealthColors
        @Composable
        @ReadOnlyComposable
        get() = LocalHeatHealthColors.current
}

/**
 * Forces HeatHealth's custom Electric Indigo / Obsidian / Alabaster palette by default
 * (`dynamicColor = false`) so Android 12+ Material You wallpaper tinting never overrides brand colors.
 */
@Composable
fun HeatHealthTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> HeatHealthDarkColorScheme
        else -> HeatHealthLightColorScheme
    }
    val extendedColors = if (darkTheme) DarkHeatHealthColors else LightHeatHealthColors

    CompositionLocalProvider(LocalHeatHealthColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
