package com.heathealth.app.data.model

data class WeatherData(
    val temperatureCelsius: Int? = null,
    val humidityPercent: Int? = null,
    val feelsLikeCelsius: Int? = null,
    val windSpeedKmh: Int? = null,
    val windDirectionText: String? = null,
    val weatherCondition: String? = null,
    val pressureHpa: Int? = null,
    val cloudCoverPercent: Int? = null,
    val uvIndex: Double? = null,
    val visibilityKm: Double? = null,
    val sunrise: String? = null,
    val sunset: String? = null,
    val precipitationProbabilityPercent: Int? = null,
    val minTemperatureCelsius: Int? = null,
    val maxTemperatureCelsius: Int? = null,
    val timestamp: String = "",
    val source: String = "Open-Meteo API",
    val isDemoData: Boolean = false,
    val lastSuccessfulUpdateTimestamp: String = "",
    val isStale: Boolean = false,
    val dataFreshnessSeconds: Int = 0
)
