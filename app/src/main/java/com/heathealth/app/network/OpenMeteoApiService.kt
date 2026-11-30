package com.heathealth.app.network

import com.heathealth.app.network.dto.OpenMeteoForecastResponseDto
import com.heathealth.app.network.dto.OpenMeteoGeocodingResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface OpenMeteoApiService {

    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,relative_humidity_2m,apparent_temperature,wind_speed_10m,wind_direction_10m,weather_code,precipitation",
        @Query("daily") daily: String = "temperature_2m_max,temperature_2m_min,precipitation_probability_max",
        @Query("hourly") hourly: String = "temperature_2m,relative_humidity_2m,apparent_temperature,wind_speed_10m,weather_code,precipitation_probability",
        @Query("timezone") timezone: String = "auto"
    ): OpenMeteoForecastResponseDto

    @GET("v1/reverse")
    suspend fun reverseGeocode(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("count") count: Int = 1
    ): OpenMeteoGeocodingResponseDto
}
