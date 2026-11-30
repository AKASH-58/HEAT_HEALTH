package com.heathealth.app.network.dto

import com.google.gson.annotations.SerializedName

data class OpenMeteoCurrentDto(
    @SerializedName("time") val time: String? = null,
    @SerializedName("temperature_2m") val temperature2m: Double? = null,
    @SerializedName("relative_humidity_2m") val relativeHumidity2m: Double? = null,
    @SerializedName("apparent_temperature") val apparentTemperature: Double? = null,
    @SerializedName("wind_speed_10m") val windSpeed10m: Double? = null,
    @SerializedName("wind_direction_10m") val windDirection10m: Double? = null,
    @SerializedName("weather_code") val weatherCode: Int? = null,
    @SerializedName("precipitation") val precipitation: Double? = null
)

data class OpenMeteoDailyDto(
    @SerializedName("time") val time: List<String> = emptyList(),
    @SerializedName("temperature_2m_max") val temperature2mMax: List<Double> = emptyList(),
    @SerializedName("temperature_2m_min") val temperature2mMin: List<Double> = emptyList(),
    @SerializedName("precipitation_probability_max") val precipitationProbabilityMax: List<Int> = emptyList()
)

data class OpenMeteoHourlyDto(
    @SerializedName("time") val time: List<String> = emptyList(),
    @SerializedName("temperature_2m") val temperature2m: List<Double> = emptyList(),
    @SerializedName("relative_humidity_2m") val relativeHumidity2m: List<Double> = emptyList(),
    @SerializedName("apparent_temperature") val apparentTemperature: List<Double> = emptyList(),
    @SerializedName("wind_speed_10m") val windSpeed10m: List<Double> = emptyList(),
    @SerializedName("weather_code") val weatherCode: List<Int> = emptyList(),
    @SerializedName("precipitation_probability") val precipitationProbability: List<Int> = emptyList()
)

data class OpenMeteoForecastResponseDto(
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double,
    @SerializedName("timezone") val timezone: String? = null,
    @SerializedName("current") val current: OpenMeteoCurrentDto? = null,
    @SerializedName("daily") val daily: OpenMeteoDailyDto? = null,
    @SerializedName("hourly") val hourly: OpenMeteoHourlyDto? = null
)

data class OpenMeteoGeocodingResultDto(
    @SerializedName("name") val name: String? = null,
    @SerializedName("admin1") val admin1: String? = null,
    @SerializedName("country") val country: String? = null
)

data class OpenMeteoGeocodingResponseDto(
    @SerializedName("results") val results: List<OpenMeteoGeocodingResultDto>? = null
)
