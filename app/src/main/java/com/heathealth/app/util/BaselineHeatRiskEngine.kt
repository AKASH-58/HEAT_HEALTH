package com.heathealth.app.util

import com.heathealth.app.data.model.Recommendation
import com.heathealth.app.data.model.RiskLevel
import com.heathealth.app.data.model.RiskPrediction
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt

data class HeatRiskEvaluationResult(
    val riskPrediction: RiskPrediction,
    val factors: List<String>,
    val recommendations: List<Recommendation>
)

object BaselineHeatRiskEngine {
    private const val MODERATE_THRESHOLD = 27.0 // 27°C (~80°F): Caution threshold
    private const val HIGH_THRESHOLD = 32.0     // 32°C (~90°F): High Risk threshold
    private const val EXTREME_THRESHOLD = 41.0  // 41°C (~105°F): Extreme Risk threshold

    fun calculateHeatIndexCelsius(temperatureC: Double, humidityPercent: Double): Double {
        if (temperatureC < 20.0) {
            return temperatureC
        }

        val T = (temperatureC * 9.0 / 5.0) + 32.0
        val RH = humidityPercent

        var hi = 0.5 * (T + 61.0 + ((T - 68.0) * 1.2) + (RH * 0.094))

        if (hi >= 80.0) {
            hi = -42.379 +
                    2.04901523 * T +
                    10.14333127 * RH -
                    0.22475541 * T * RH -
                    0.00683783 * T * T -
                    0.05481717 * RH * RH +
                    0.00122874 * T * T * RH +
                    0.00085282 * T * RH * RH -
                    0.00000199 * T * T * RH * RH

            if (RH < 13.0 && T in 80.0..112.0) {
                val adj = ((13.0 - RH) / 4.0) * sqrt((17.0 - abs(T - 95.0)) / 17.0)
                hi -= adj
            } else if (RH > 85.0 && T in 80.0..87.0) {
                val adj = ((RH - 85.0) / 10.0) * ((87.0 - T) / 5.0)
                hi += adj
            }
        }

        val hiCelsius = (hi - 32.0) * 5.0 / 9.0
        return (hiCelsius * 10.0).roundToInt() / 10.0
    }

    fun evaluateRisk(
        temperatureC: Double,
        humidityPercent: Double,
        windSpeedKmh: Double? = null,
        apparentTemperatureC: Double? = null
    ): HeatRiskEvaluationResult {
        val calculatedHi = calculateHeatIndexCelsius(temperatureC, humidityPercent)
        var effectiveScore = apparentTemperatureC ?: calculatedHi
        effectiveScore = maxOf(effectiveScore, temperatureC)
        effectiveScore = (effectiveScore * 10.0).roundToInt() / 10.0

        val (level, interpretation) = when {
            effectiveScore < MODERATE_THRESHOLD -> RiskLevel.LOW to "Thermal conditions are within normal comfort limits for most healthy individuals. Low environmental heat stress risk."
            effectiveScore < HIGH_THRESHOLD -> RiskLevel.MODERATE to "Warm thermal conditions present moderate environmental heat strain. Fatigue is possible with prolonged outdoor exposure or strenuous activity."
            effectiveScore < EXTREME_THRESHOLD -> RiskLevel.HIGH to "Significant heat strain risk. Outdoor exertion or prolonged exposure is likely to cause heat cramps, exhaustion, or dehydration."
            else -> RiskLevel.EXTREME to "Dangerous extreme thermal strain. High probability of heat stroke, fainting, or severe heat illness with continued outdoor exposure."
        }

        val factors = mutableListOf<String>()
        if (temperatureC >= 30.0) {
            factors.add("Elevated air temperature (${temperatureC.roundToInt()}°C)")
        } else if (temperatureC >= 25.0) {
            factors.add("Warm ambient temperature (${temperatureC.roundToInt()}°C)")
        }

        if (humidityPercent >= 60.0) {
            factors.add("High relative humidity (${humidityPercent.roundToInt()}%) restricts body sweat evaporation")
        } else if (humidityPercent <= 25.0 && temperatureC >= 30.0) {
            factors.add("Low relative humidity (${humidityPercent.roundToInt()}%) accelerates dehydration rate")
        }

        if (windSpeedKmh != null) {
            if (windSpeedKmh < 8.0) {
                factors.add("Low wind speed (${windSpeedKmh.roundToInt()} km/h) limits natural convective body cooling")
            } else if (windSpeedKmh > 25.0 && temperatureC >= 35.0) {
                factors.add("Hot wind convection (${windSpeedKmh.roundToInt()} km/h) may increase heat gain")
            }
        } else {
            factors.add("Wind speed measurement unavailable")
        }

        if (apparentTemperatureC != null && (apparentTemperatureC - temperatureC) >= 2.0) {
            factors.add("Apparent 'feels-like' temperature (${apparentTemperatureC.roundToInt()}°C) exceeds air temperature")
        }

        if (factors.isEmpty()) {
            factors.add("Thermal conditions are within normal baseline ranges.")
        }

        val riskPrediction = RiskPrediction(
            level = level,
            score = effectiveScore,
            scoreInterpretation = interpretation,
            method = "NOAA/NWS Heat Index Engine",
            title = "${level.displayName} Heat Risk",
            subtitle = "NOAA/NWS Standard",
            description = interpretation,
            isDemoData = false
        )

        val recommendations = mutableListOf(
            Recommendation(
                id = "1",
                title = "Maintain regular hydration",
                description = "Drink clean water frequently throughout the day, even before feeling thirsty.",
                category = "Hydration"
            ),
            Recommendation(
                id = "2",
                title = "Take shaded breaks",
                description = "Rest periodically in cool, ventilated, or shaded areas during outdoor activity.",
                category = "Rest & Environment"
            )
        )

        if (level == RiskLevel.HIGH || level == RiskLevel.VERY_HIGH || level == RiskLevel.EXTREME) {
            recommendations.add(
                Recommendation(
                    id = "3",
                    title = "Limit peak outdoor activity",
                    description = "Avoid heavy physical exertion during peak afternoon heat (11:00 AM to 4:00 PM).",
                    category = "Activity Reduction"
                )
            )
            recommendations.add(
                Recommendation(
                    id = "4",
                    title = "Watch for heat illness signs",
                    description = "Monitor for dizziness, headache, nausea, rapid pulse, or muscle cramps.",
                    category = "Health Vigilance"
                )
            )
        } else {
            recommendations.add(
                Recommendation(
                    id = "3",
                    title = "Wear lightweight clothing",
                    description = "Wear loose, light-colored, and breathable garments when venturing outdoors.",
                    category = "Personal Protection"
                )
            )
            recommendations.add(
                Recommendation(
                    id = "4",
                    title = "Stay aware of indoor heat",
                    description = "Ensure indoor spaces are well ventilated or fan-cooled during warm hours.",
                    category = "Indoor Comfort"
                )
            )
        }

        return HeatRiskEvaluationResult(
            riskPrediction = riskPrediction,
            factors = factors,
            recommendations = recommendations
        )
    }

    fun getWindDirectionText(degrees: Double?): String {
        if (degrees == null) return ""
        val directions = arrayOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
        val index = (((degrees % 360) + 22.5) / 45.0).toInt() % 8
        return directions[index]
    }

    fun getWeatherConditionText(weatherCode: Int?): String {
        if (weatherCode == null) return "Clear Sky"
        return when (weatherCode) {
            0 -> "Clear Sky"
            1 -> "Mainly Clear"
            2 -> "Partly Cloudy"
            3 -> "Mostly Cloudy"
            45, 48 -> "Foggy"
            51, 53, 55 -> "Light Drizzle"
            56, 57 -> "Freezing Drizzle"
            61, 63, 65 -> "Rainy"
            66, 67 -> "Freezing Rain"
            71, 73, 75 -> "Snowfall"
            77 -> "Snow Grains"
            80, 81, 82 -> "Rain Showers"
            85, 86 -> "Snow Showers"
            95, 96, 99 -> "Thunderstorm"
            else -> "Partly Sunny"
        }
    }
}
