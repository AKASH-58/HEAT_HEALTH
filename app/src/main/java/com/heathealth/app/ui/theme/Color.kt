package com.heathealth.app.ui.theme

import androidx.compose.ui.graphics.Color

// ============================================================================
// HeatHealth Design System 2.0 — Electric Indigo, Ocean Cyan & Obsidian/Alabaster
// ============================================================================

// Primary Brand Accent (Electric Indigo & Cobalt)
val ElectricIndigo = Color(0xFF5B5FEF)
val ElectricIndigoBright = Color(0xFF7C83FF)
val ElectricCobalt = Color(0xFF4338CA)
val IndigoSoftTint = Color(0xFFEEF2FF)
val IndigoMutedTint = Color(0xFFE0E7FF)
val DarkIndigoContainer = Color(0xFF1E2448)

// Hydration Exclusives (Vibrant Ocean Cyan & Aqua)
val OceanCyan = Color(0xFF0EA5E9)
val OceanAqua = Color(0xFF38BDF8)
val OceanDeep = Color(0xFF0284C7)
val OceanLightContainer = Color(0xFFE0F2FE)
val OceanDarkContainer = Color(0xFF0C2D48)

// Light Mode Surfaces (Crisp Cool Alabaster + Pure White)
val AlabasterBg = Color(0xFFF4F6FB)
val PureWhite = Color(0xFFFFFFFF)
val AlabasterTonal = Color(0xFFEBEEF6)
val LightHairlineBorder = Color(0xFFE2E8F0)
val LightBorderStrong = Color(0xFFCBD5E1)
val InkPrimary = Color(0xFF0F172A)
val InkSecondary = Color(0xFF475569)
val InkMuted = Color(0xFF94A3B8)

// Dark Mode Surfaces (Midnight Obsidian + Slate-Glass)
val ObsidianBg = Color(0xFF090D16)
val SlateGlassSurface = Color(0xFF121826)
val SlateGlassTonal = Color(0xFF172033)
val SlateGlassElevated = Color(0xFF1E293B)
val DarkGlassBorder = Color(0x14FFFFFF) // 8% White glass border
val DarkGlassBorderStrong = Color(0x29FFFFFF) // 16% White emphasis border
val DarkInkPrimary = Color(0xFFF8FAFC)
val DarkInkSecondary = Color(0xFF94A3B8)
val DarkInkMuted = Color(0xFF64748B)

// Weather-Reactive Hero Gradients
val HeroLowStart = Color(0xFF059669)
val HeroLowEnd = Color(0xFF0284C7)
val HeroLowGlow = Color(0xFF10B981)

val HeroModerateStart = Color(0xFFD97706)
val HeroModerateEnd = Color(0xFFEA580C)
val HeroModerateGlow = Color(0xFFF59E0B)

val HeroHighStart = Color(0xFFEA580C)
val HeroHighEnd = Color(0xFFDC2626)
val HeroHighGlow = Color(0xFFF97316)

val HeroExtremeStart = Color(0xFFDC2626)
val HeroExtremeEnd = Color(0xFF881337)
val HeroExtremeGlow = Color(0xFFFB7185)

// Semantic Heat Risk Tokens (Badges, Gauges, Bento Accents)
val RiskLowAccent = Color(0xFF10B981)
val RiskLowBright = Color(0xFF34D399)
val RiskLowBg = Color(0xFFECFDF5)
val RiskLowOnBadgeLight = Color(0xFF047857)
val RiskLowBorder = Color(0xFFA7F3D0)

val RiskModerateAccent = Color(0xFFF59E0B)
val RiskModerateBright = Color(0xFFFBBF24)
val RiskModerateBg = Color(0xFFFFFBEB)
val RiskModerateOnBadgeLight = Color(0xFFB45309)
val RiskModerateBorder = Color(0xFFFDE68A)

val RiskHighAccent = Color(0xFFF97316)
val RiskHighBright = Color(0xFFFB923C)
val RiskHighBg = Color(0xFFFFF7ED)
val RiskHighOnBadgeLight = Color(0xFFC2410C)
val RiskHighBorder = Color(0xFFFED7AA)

val RiskVeryHighAccent = Color(0xFFEF4444)
val RiskVeryHighBright = Color(0xFFF87171)
val RiskVeryHighBg = Color(0xFFFEF2F2)
val RiskVeryHighOnBadgeLight = Color(0xFFB91C1C)
val RiskVeryHighBorder = Color(0xFFFECACA)

val RiskExtremeAccent = Color(0xFF9F1239)
val RiskExtremeBright = Color(0xFFFB7185)
val RiskExtremeBg = Color(0xFFFFE4E6)
val RiskExtremeOnBadgeLight = Color(0xFF881337)
val RiskExtremeBorder = Color(0xFFFDA4AF)

// Bento Telemetry & Campus Facility Semantic Accents
val MetricUvViolet = Color(0xFF8B5CF6)
val MetricWindSky = OceanCyan
val MetricCloudSlate = Color(0xFF64748B)
val MetricPressureIndigo = ElectricIndigo
val MetricSunAmber = Color(0xFFF59E0B)
val MetricHumidityAqua = OceanAqua

val CategoryWaterCyan = OceanCyan
val CategoryShadeEmerald = RiskLowAccent
val CategoryCoolSky = Color(0xFF2563EB)
val CategoryFirstAidRed = RiskVeryHighAccent
val CategoryWashroomAmber = RiskModerateAccent
val CategoryStudyViolet = Color(0xFF7C3AED)
val CategoryMedicalRose = Color(0xFFE11D48)

// Shimmer Tokens
val LightShimmerBase = Color(0xFFE5EAF5)
val LightShimmerHighlight = Color(0xFFF8FAFC)
val DarkShimmerBase = Color(0xFF161E2E)
val DarkShimmerHighlight = Color(0xFF243047)

// ============================================================================
// Centralized Architectural Aliases for Full Backward-Compatibility
// ============================================================================
val DarkTeal = ElectricIndigo
val DeepTeal = ElectricCobalt
val Turquoise = OceanCyan
val PaleAqua = IndigoSoftTint
val LightMint = AlabasterTonal
val SoftMint = AlabasterBg
val SurfaceWhite = PureWhite
val TextPrimary = InkPrimary
val TextSecondary = InkSecondary
val MutedText = InkMuted
val BorderLight = LightHairlineBorder

val PrimaryTeal = ElectricIndigo
val PrimaryTealDark = ElectricCobalt
val PrimaryTealLight = IndigoSoftTint
val PrimaryBlue = ElectricIndigo
val PrimaryBlueDark = ElectricCobalt
val PrimaryBlueLight = IndigoSoftTint
val DeepNavy = ElectricCobalt
val AccentGreen = RiskLowAccent
val BackgroundLight = AlabasterBg

val StatusSuccess = RiskLowAccent
val StatusWarning = RiskModerateAccent
val StatusDanger = RiskVeryHighAccent
val StatusInfo = OceanCyan

val HeatGreen = RiskLowAccent
val HeatGreenBg = RiskLowBg
val HeatGreenBorder = RiskLowBorder

val HeatAmber = RiskModerateAccent
val HeatAmberBg = RiskModerateBg
val HeatAmberBorder = RiskModerateBorder

val HeatOrange = RiskHighAccent
val HeatOrangeBg = RiskHighBg
val HeatOrangeBorder = RiskHighBorder

val HeatRed = RiskVeryHighAccent
val HeatRedBg = RiskVeryHighBg
val HeatRedBorder = RiskVeryHighBorder
val HeatExtremeRed = RiskExtremeAccent

val HeatRiskBg = RiskHighBg
val HeatRiskBorder = RiskHighBorder
