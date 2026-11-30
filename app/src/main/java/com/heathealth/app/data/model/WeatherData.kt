package com.heathealth.app.data.model

data class WeatherData(
    val temperatureCelsius: Int? = 23,
    val humidityPercent: Int? = 47,
    val feelsLikeCelsius: Int? = 23,
    val windSpeedKmh: Int? = 9,
    val windDirectionText: String? = "SW",
    val weatherCondition: String? = "Mostly Cloudy",
    val precipitationProbabilityPercent: Int? = 10,
    val minTemperatureCelsius: Int? = 16,
    val maxTemperatureCelsius: Int? = 28,
    val timestamp: String = "",
    val source: String = "Open-Meteo API",
    val isDemoData: Boolean = false
)
