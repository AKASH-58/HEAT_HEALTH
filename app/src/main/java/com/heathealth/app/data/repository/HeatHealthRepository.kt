package com.heathealth.app.data.repository

import android.util.Log
import com.google.gson.JsonParseException
import com.google.gson.JsonSyntaxException
import com.heathealth.app.data.local.dao.AlertLogDao
import com.heathealth.app.data.local.dao.HeatRiskLogDao
import com.heathealth.app.data.local.entity.AlertLogEntity
import com.heathealth.app.data.local.entity.HeatRiskLogEntity
import com.heathealth.app.data.model.DashboardUiState
import com.heathealth.app.data.model.DataSource
import com.heathealth.app.data.model.HourlyForecast
import com.heathealth.app.data.model.Recommendation
import com.heathealth.app.data.model.RiskLevel
import com.heathealth.app.data.model.RiskPrediction
import com.heathealth.app.data.model.WeatherData
import com.heathealth.app.network.BackendApiConfig
import com.heathealth.app.network.HeatHealthApiService
import com.heathealth.app.network.dto.HeatRiskResponseDto
import com.heathealth.app.network.dto.PredictRequestDto
import com.heathealth.app.network.dto.PredictResponseDto
import com.heathealth.app.util.BaselineHeatRiskEngine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flowOf
import retrofit2.HttpException
import java.io.IOException
import java.util.Locale
import kotlin.math.roundToInt

class HeatHealthRepository(
    private var apiService: HeatHealthApiService = BackendApiConfig.createApiService(),
    private val heatRiskLogDao: HeatRiskLogDao? = null,
    private val alertLogDao: AlertLogDao? = null,
    private val enableCandidateFailover: Boolean = true
) {

    suspend fun checkBackendHealth(): Boolean {
        return BackendApiConfig.verifyBackendHealth(BackendApiConfig.baseUrl)
    }

    suspend fun fetchHeatRiskData(
        latitude: Double,
        longitude: Double,
        label: String? = null
    ): Result<DashboardUiState> {
        try {
            val dto = apiService.getHeatRisk(latitude, longitude, label)
            val state = mapDtoToUiState(dto, latitude, longitude, label)
            persistRiskLog(dto, label)
            return Result.success(state)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: HttpException) {
            val code = e.code()
            if (code == 400 || code == 422) {
                return Result.failure(IllegalArgumentException("Invalid input coordinates (Latitude -90..90, Longitude -180..180). HTTP $code", e))
            } else {
                return Result.failure(IOException("Server error ($code): ${e.message()}", e))
            }
        } catch (e: JsonSyntaxException) {
            return Result.failure(IllegalArgumentException("Received malformed JSON data from server.", e))
        } catch (e: JsonParseException) {
            return Result.failure(IllegalArgumentException("Received malformed JSON payload structure from server.", e))
        } catch (initialErr: Exception) {
            if (enableCandidateFailover) {
                for (candidateUrl in BackendApiConfig.getCandidateBaseUrls()) {
                    try {
                        val service = BackendApiConfig.createApiService(candidateUrl)
                        val dto = service.getHeatRisk(latitude, longitude, label)
                        BackendApiConfig.baseUrl = candidateUrl
                        this.apiService = service
                        val state = mapDtoToUiState(dto, latitude, longitude, label)
                        persistRiskLog(dto, label)
                        return Result.success(state)
                    } catch (e: kotlinx.coroutines.CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        // ignore and try next candidate
                    }
                }

                // High-Availability Fallback 1: Fetch directly from Open-Meteo API on device
                val directResult = fetchDirectOpenMeteoHeatRiskData(latitude, longitude, label)
                if (directResult.isSuccess) {
                    return directResult
                }

                // High-Availability Fallback 2: Retrieve latest Room DB saved log
                val cachedState = getLatestCachedState()
                if (cachedState != null) {
                    return Result.success(cachedState.copy(errorMessage = "Backend offline — Showing saved observations."))
                }
            }

            val details = initialErr.localizedMessage ?: "Unable to connect to backend server"
            return Result.failure(IOException("Unable to connect to FastAPI backend at http://127.0.0.1:8000. Backend offline. ($details)", initialErr))
        }
    }

    private suspend fun fetchDirectOpenMeteoHeatRiskData(
        latitude: Double,
        longitude: Double,
        label: String?
    ): Result<DashboardUiState> {
        return try {
            val openMeteoService = BackendApiConfig.createOpenMeteoApiService()
            val forecastRes = openMeteoService.getForecast(latitude, longitude)

            val current = forecastRes.current
                ?: return Result.failure(IOException("Open-Meteo current weather data unavailable"))

            val daily = forecastRes.daily
            val hourly = forecastRes.hourly

            val tempC = current.temperature2m ?: 23.0
            val humPercent = current.relativeHumidity2m ?: 47.0
            val apparentTempC = current.apparentTemperature ?: tempC
            val windSpeedKmh = current.windSpeed10m ?: 9.0
            val windDirectionText = BaselineHeatRiskEngine.getWindDirectionText(current.windDirection10m)
            val weatherCondition = BaselineHeatRiskEngine.getWeatherConditionText(current.weatherCode)

            val maxTempC = daily?.temperature2mMax?.firstOrNull()?.roundToInt() ?: 28
            val minTempC = daily?.temperature2mMin?.firstOrNull()?.roundToInt() ?: 16
            val precipProb = daily?.precipitationProbabilityMax?.firstOrNull()
                ?: hourly?.precipitationProbability?.firstOrNull() ?: 10

            val evalResult = BaselineHeatRiskEngine.evaluateRisk(
                temperatureC = tempC,
                humidityPercent = humPercent,
                windSpeedKmh = windSpeedKmh,
                apparentTemperatureC = apparentTempC
            )

            val nowIso = java.time.Instant.now().toString()

            val weatherData = WeatherData(
                temperatureCelsius = tempC.roundToInt(),
                humidityPercent = humPercent.roundToInt(),
                feelsLikeCelsius = apparentTempC.roundToInt(),
                windSpeedKmh = windSpeedKmh.roundToInt(),
                windDirectionText = windDirectionText,
                weatherCondition = weatherCondition,
                precipitationProbabilityPercent = precipProb,
                minTemperatureCelsius = minTempC,
                maxTemperatureCelsius = maxTempC,
                timestamp = nowIso.take(16).replace("T", " "),
                source = "Open-Meteo Direct API",
                isDemoData = false
            )

            val hourlyList = mutableListOf<HourlyForecast>()
            if (hourly != null && hourly.time.isNotEmpty()) {
                val count = minOf(24, hourly.time.size)
                for (i in 0 until count) {
                    val timeStr = hourly.time[i].takeLast(5)
                    val hTemp = hourly.temperature2m.getOrNull(i) ?: tempC
                    val hHum = hourly.relativeHumidity2m.getOrNull(i) ?: humPercent
                    val hApparent = hourly.apparentTemperature.getOrNull(i) ?: hTemp
                    val hWind = hourly.windSpeed10m.getOrNull(i) ?: windSpeedKmh

                    val hEval = BaselineHeatRiskEngine.evaluateRisk(hTemp, hHum, hWind, hApparent)

                    hourlyList.add(
                        HourlyForecast(
                            time = timeStr,
                            temperatureCelsius = hTemp.roundToInt(),
                            humidityPercent = hHum.roundToInt(),
                            feelsLikeCelsius = hApparent.roundToInt(),
                            windSpeedKmh = hWind.roundToInt(),
                            riskLevel = hEval.riskPrediction.level,
                            heatIndexScore = hEval.riskPrediction.score
                        )
                    )
                }
            }

            val resolvedLabel = if (!label.isNullOrBlank() && !label.contains("New Delhi") && !label.contains("0.0")) {
                label
            } else {
                "Device Location (${String.format(Locale.US, "%.2f", latitude)}, ${String.format(Locale.US, "%.2f", longitude)})"
            }

            val uiState = DashboardUiState(
                weatherData = weatherData,
                hourlyForecast = hourlyList,
                riskPrediction = evalResult.riskPrediction,
                factors = evalResult.factors,
                recommendations = evalResult.recommendations,
                disclaimer = "Prototype Notice: Environmental heat risk assessment is calculated via NOAA/NWS Heat Index Engine. It is not a medical diagnosis.",
                isLoading = false,
                isRefreshing = false,
                errorMessage = null,
                locationLabel = resolvedLabel,
                latitude = latitude,
                longitude = longitude,
                lastUpdated = nowIso.take(16).replace("T", " "),
                dataSource = DataSource.LIVE
            )

            // Diagnostic Telemetry Logging
            Log.i("WeatherDiagnostic", """
                ================ WEATHER DIAGNOSTIC LOG ================
                Coordinates: ($latitude, $longitude)
                Locality: $resolvedLabel
                Provider: Open-Meteo Direct API
                Request Timestamp: $nowIso
                Observation Timestamp: ${weatherData.timestamp}
                Temperature: ${weatherData.temperatureCelsius}°C (High: ${weatherData.maxTemperatureCelsius}°C, Low: ${weatherData.minTemperatureCelsius}°C)
                Feels Like: ${weatherData.feelsLikeCelsius}°C
                Condition: ${weatherData.weatherCondition}
                Humidity: ${weatherData.humidityPercent}%
                Wind: ${weatherData.windSpeedKmh} km/h ${weatherData.windDirectionText}
                Precipitation Probability: ${weatherData.precipitationProbabilityPercent}%
                =======================================================
            """.trimIndent())

            // Persist to Room DB
            heatRiskLogDao?.let { dao ->
                try {
                    val nowMs = System.currentTimeMillis()
                    val log = HeatRiskLogEntity(
                        timestamp = nowMs,
                        isoTimestamp = nowIso,
                        riskLevel = evalResult.riskPrediction.level.displayName,
                        riskScore = evalResult.riskPrediction.score,
                        temperatureCelsius = tempC.roundToInt(),
                        humidityPercent = humPercent.roundToInt(),
                        feelsLikeCelsius = apparentTempC.roundToInt(),
                        locationLabel = resolvedLabel
                    )
                    dao.insertLog(log)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            Result.success(uiState)
        } catch (e: Exception) {
            Result.failure(IOException("Failed to fetch live weather from Open-Meteo: ${e.localizedMessage}", e))
        }
    }

    private suspend fun persistRiskLog(dto: HeatRiskResponseDto, label: String?) {
        heatRiskLogDao?.let { dao ->
            try {
                val nowMs = System.currentTimeMillis()
                val targetLabel = label ?: dto.location.locationLabel ?: "Current Location"
                val latest = dao.getLatestLog()

                if (latest != null &&
                    latest.locationLabel.equals(targetLabel, ignoreCase = true) &&
                    latest.riskLevel.equals(dto.risk.level, ignoreCase = true) &&
                    (nowMs - latest.timestamp) < 60000L
                ) {
                    return
                }

                val log = HeatRiskLogEntity(
                    timestamp = nowMs,
                    isoTimestamp = dto.metadata.predictionTimestamp,
                    riskLevel = dto.risk.level,
                    riskScore = dto.risk.score,
                    temperatureCelsius = dto.weather.temperature.roundToInt(),
                    humidityPercent = dto.weather.relativeHumidity.roundToInt(),
                    feelsLikeCelsius = (dto.weather.apparentTemperature ?: dto.weather.temperature).roundToInt(),
                    locationLabel = targetLabel
                )
                dao.insertLog(log)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    suspend fun getLatestCachedState(): DashboardUiState? {
        val latestLog = heatRiskLogDao?.getLatestLog() ?: return null
        val riskLevel = RiskLevel.fromDisplayName(latestLog.riskLevel)
        return DashboardUiState(
            latitude = 0.0,
            longitude = 0.0,
            locationLabel = latestLog.locationLabel,
            weatherData = WeatherData(
                temperatureCelsius = latestLog.temperatureCelsius,
                humidityPercent = latestLog.humidityPercent,
                feelsLikeCelsius = latestLog.feelsLikeCelsius,
                source = "Local Room DB Cache",
                isDemoData = false
            ),
            riskPrediction = RiskPrediction(
                level = riskLevel,
                score = latestLog.riskScore,
                scoreInterpretation = "${riskLevel.displayName} thermal stress risk recorded",
                method = "Baseline Rule Engine (Cached)",
                title = "${riskLevel.displayName} Heat Risk",
                subtitle = "Cached Observation",
                description = "${riskLevel.displayName} risk level from local DB cache.",
                isDemoData = false
            ),
            dataSource = DataSource.CACHED,
            isLoading = false,
            isRefreshing = false
        )
    }

    fun getRecentRiskLogs(limit: Int = 5): Flow<List<HeatRiskLogEntity>> {
        return heatRiskLogDao?.getRecentLogs(limit) ?: flowOf(emptyList())
    }

    fun getAllRiskLogs(): Flow<List<HeatRiskLogEntity>> {
        return heatRiskLogDao?.getAllLogs() ?: flowOf(emptyList())
    }

    fun getRiskLogsSince(minTimestamp: Long): Flow<List<HeatRiskLogEntity>> {
        return heatRiskLogDao?.getLogsSince(minTimestamp) ?: flowOf(emptyList())
    }

    suspend fun deleteRiskLogById(id: Long): Result<Boolean> {
        return try {
            heatRiskLogDao?.deleteLogById(id)
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun clearAllRiskLogs(): Result<Boolean> {
        return try {
            heatRiskLogDao?.clearAllLogs()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getRecentAlertLogs(limit: Int = 5): Flow<List<AlertLogEntity>> {
        return alertLogDao?.getRecentAlerts(limit) ?: flowOf(emptyList())
    }

    suspend fun predictCustomHeatRisk(
        temperature: Double,
        humidity: Double,
        windSpeed: Double? = null
    ): Result<PredictResponseDto> {
        val req = PredictRequestDto(
            temperatureC = temperature,
            humidityPercent = humidity,
            windSpeedKmh = windSpeed
        )

        try {
            val res = apiService.predictHeatRisk(req)
            return Result.success(res)
        } catch (e: HttpException) {
            val code = e.code()
            if (code == 400 || code == 422) {
                return Result.failure(IllegalArgumentException("Invalid prediction parameters (Temp -100..80°C, Humidity 0..100%). HTTP $code", e))
            } else {
                return Result.failure(IOException("Server error ($code) during prediction: ${e.message()}", e))
            }
        } catch (e: JsonSyntaxException) {
            return Result.failure(IllegalArgumentException("Received malformed JSON prediction response.", e))
        } catch (e: JsonParseException) {
            return Result.failure(IllegalArgumentException("Received invalid prediction response structure.", e))
        } catch (initialErr: Exception) {
            if (enableCandidateFailover) {
                val candidates = listOf(BackendApiConfig.baseUrl) + BackendApiConfig.getCandidateBaseUrls()
                for (candidateUrl in candidates.distinct()) {
                    try {
                        val service = BackendApiConfig.createApiService(candidateUrl)
                        val res = service.predictHeatRisk(req)
                        BackendApiConfig.baseUrl = candidateUrl
                        this.apiService = service
                        return Result.success(res)
                    } catch (e: Exception) {
                        // ignore
                    }
                }
            }

            // Client-side direct evaluation fallback
            val eval = BaselineHeatRiskEngine.evaluateRisk(temperature, humidity, windSpeed)
            val res = PredictResponseDto(
                riskLevel = eval.riskPrediction.level.displayName,
                riskScore = eval.riskPrediction.score,
                predictionMessage = eval.riskPrediction.scoreInterpretation,
                factors = eval.factors,
                safetyRecommendations = eval.recommendations.map {
                    com.heathealth.app.network.dto.RecommendationDto(
                        id = it.id,
                        title = it.title,
                        description = it.description,
                        category = it.category
                    )
                },
                modelVersion = "1.0.0-nws-rule-engine",
                isDemoModel = false
            )
            return Result.success(res)
        }
    }

    private fun mapDtoToUiState(
        dto: HeatRiskResponseDto,
        latitude: Double,
        longitude: Double,
        label: String?
    ): DashboardUiState {
        val w = dto.weather
        val r = dto.risk

        val weatherData = WeatherData(
            temperatureCelsius = w.temperature.roundToInt(),
            humidityPercent = w.relativeHumidity.roundToInt(),
            feelsLikeCelsius = (w.apparentTemperature ?: w.temperature).roundToInt(),
            windSpeedKmh = w.windSpeed?.roundToInt(),
            windDirectionText = w.windDirection ?: "SW",
            weatherCondition = w.weatherCondition ?: "Clear Sky",
            pressureHpa = w.pressure?.roundToInt(),
            cloudCoverPercent = w.cloudCover?.roundToInt(),
            uvIndex = w.uvIndex,
            visibilityKm = w.visibility?.let { if (it > 100) it / 1000.0 else it },
            sunrise = w.sunrise,
            sunset = w.sunset,
            precipitationProbabilityPercent = w.precipitationProbability ?: 0,
            minTemperatureCelsius = w.tempMin?.roundToInt(),
            maxTemperatureCelsius = w.tempMax?.roundToInt(),
            timestamp = w.timestamp,
            source = w.source,
            isDemoData = false,
            lastSuccessfulUpdateTimestamp = w.lastSuccessfulUpdateTimestamp ?: w.timestamp,
            isStale = w.isStale,
            dataFreshnessSeconds = w.dataFreshnessSeconds ?: 0
        )

        val hourlyList = dto.hourlyForecast.map { h ->
            HourlyForecast(
                time = h.time,
                temperatureCelsius = h.temperature.roundToInt(),
                humidityPercent = h.relativeHumidity.roundToInt(),
                feelsLikeCelsius = (h.apparentTemperature ?: h.temperature).roundToInt(),
                windSpeedKmh = h.windSpeed?.roundToInt(),
                riskLevel = RiskLevel.fromDisplayName(h.heatRiskLevel),
                heatIndexScore = h.heatIndexScore
            )
        }

        val riskLevel = RiskLevel.fromDisplayName(r.level)
        val riskPrediction = RiskPrediction(
            level = riskLevel,
            score = r.score,
            scoreInterpretation = r.scoreInterpretation,
            method = r.method,
            title = "${riskLevel.displayName} Heat Risk",
            subtitle = r.method,
            description = r.scoreInterpretation,
            isDemoData = false
        )

        val recommendations = dto.recommendations.map {
            Recommendation(
                id = it.id,
                title = it.title,
                description = it.description,
                category = it.category
            )
        }

        val resolvedLabel = label ?: dto.location.locationLabel ?: "Coordinates ($latitude, $longitude)"

        Log.i("WeatherDiagnostic", """
            ================ WEATHER DIAGNOSTIC LOG (BACKEND) ================
            Coordinates: ($latitude, $longitude)
            Locality: $resolvedLabel
            Provider: ${w.source}
            Observation Timestamp: ${w.timestamp}
            Temperature: ${weatherData.temperatureCelsius}°C (High: ${weatherData.maxTemperatureCelsius}°C, Low: ${weatherData.minTemperatureCelsius}°C)
            Feels Like: ${weatherData.feelsLikeCelsius}°C
            Condition: ${weatherData.weatherCondition}
            Humidity: ${weatherData.humidityPercent}%
            Wind: ${weatherData.windSpeedKmh} km/h ${weatherData.windDirectionText}
            Precipitation Probability: ${weatherData.precipitationProbabilityPercent}%
            ==================================================================
        """.trimIndent())

        return DashboardUiState(
            weatherData = weatherData,
            hourlyForecast = hourlyList,
            riskPrediction = riskPrediction,
            factors = dto.factors,
            recommendations = recommendations,
            disclaimer = "Prototype Notice: HeatHealth environmental heat risk assessment is calculated via ${r.method}. It is not a medical diagnosis.",
            isLoading = false,
            isRefreshing = false,
            errorMessage = null,
            locationLabel = resolvedLabel,
            latitude = latitude,
            longitude = longitude,
            lastUpdated = dto.metadata.predictionTimestamp,
            dataSource = if (w.isStale) DataSource.CACHED else DataSource.LIVE
        )
    }

    fun getDashboardSampleData(): DashboardUiState {
        val sampleHourly = listOf(
            HourlyForecast("12:00", 33, 60, 37, 10, RiskLevel.MODERATE, 37.5),
            HourlyForecast("13:00", 35, 58, 39, 12, RiskLevel.HIGH, 39.2),
            HourlyForecast("14:00", 36, 55, 41, 14, RiskLevel.EXTREME, 41.5),
            HourlyForecast("15:00", 36, 52, 40, 15, RiskLevel.HIGH, 40.8),
            HourlyForecast("16:00", 34, 56, 38, 11, RiskLevel.HIGH, 38.6),
            HourlyForecast("17:00", 32, 62, 36, 9, RiskLevel.MODERATE, 36.1),
            HourlyForecast("18:00", 30, 68, 34, 8, RiskLevel.MODERATE, 34.2)
        )

        return DashboardUiState(
            weatherData = WeatherData(
                temperatureCelsius = 34,
                humidityPercent = 65,
                feelsLikeCelsius = 38,
                windSpeedKmh = 10,
                windDirectionText = "SW",
                weatherCondition = "Mostly Cloudy",
                precipitationProbabilityPercent = 10,
                minTemperatureCelsius = 22,
                maxTemperatureCelsius = 36,
                source = "Demo Provider",
                isDemoData = true
            ),
            hourlyForecast = sampleHourly,
            riskPrediction = RiskPrediction(
                level = RiskLevel.MODERATE,
                title = "Sample Risk Assessment",
                subtitle = "Demo Prediction",
                description = "Thermal conditions are elevated with moderate heat stress risk.",
                isDemoData = true
            ),
            factors = listOf(
                "Elevated ambient temperature (34°C)",
                "High relative humidity (65%)"
            ),
            recommendations = listOf(
                Recommendation(
                    id = "1",
                    title = "Drink water regularly",
                    description = "Stay hydrated throughout the day even if you do not feel thirsty."
                ),
                Recommendation(
                    id = "2",
                    title = "Seek shaded or cool area",
                    description = "Rest in air-conditioned or shaded campus spots during peak heat hours."
                ),
                Recommendation(
                    id = "3",
                    title = "Limit outdoor activity",
                    description = "Avoid strenuous physical exercise during midday sun exposure."
                ),
                Recommendation(
                    id = "4",
                    title = "Monitor warning signs",
                    description = "Watch for dizziness, fatigue, or muscle cramps in high heat."
                )
            ),
            disclaimer = "Prototype Notice: HeatHealth is an early-phase research prototype and does not provide a medical diagnosis or official heat warning. Always follow instructions from public health authorities.",
            isLoading = false,
            isRefreshing = false,
            errorMessage = null,
            dataSource = DataSource.DEMO
        )
    }

    // Phase 8 Smart Heat Alerts Methods
    suspend fun fetchAlertHistory(limit: Int = 20, offset: Int = 0): Result<List<AlertLogEntity>> {
        try {
            val response = apiService.getAlertHistory(limit, offset)
            val remoteEntities = response.alerts.map { dto ->
                AlertLogEntity(
                    isoTimestamp = dto.isoTimestamp,
                    timestamp = dto.timestamp,
                    title = dto.title,
                    description = dto.description,
                    riskLevel = dto.riskLevel,
                    triggerSource = dto.triggerSource
                )
            }

            alertLogDao?.let { dao ->
                remoteEntities.forEach { entity ->
                    try {
                        dao.insertAlert(entity)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }

            val merged = mergeWithLocalAlerts(remoteEntities, limit)
            return Result.success(merged)
        } catch (initialErr: Exception) {
            if (enableCandidateFailover) {
                for (candidateUrl in BackendApiConfig.getCandidateBaseUrls()) {
                    try {
                        val service = BackendApiConfig.createApiService(candidateUrl)
                        val response = service.getAlertHistory(limit, offset)
                        BackendApiConfig.baseUrl = candidateUrl
                        this.apiService = service
                        val remoteEntities = response.alerts.map { dto ->
                            AlertLogEntity(
                                isoTimestamp = dto.isoTimestamp,
                                timestamp = dto.timestamp,
                                title = dto.title,
                                description = dto.description,
                                riskLevel = dto.riskLevel,
                                triggerSource = dto.triggerSource
                            )
                        }
                        return Result.success(mergeWithLocalAlerts(remoteEntities, limit))
                    } catch (e: Exception) {
                        // ignore and try next candidate
                    }
                }
            }

            return try {
                val localAlerts: List<AlertLogEntity> = alertLogDao?.getRecentAlerts(limit)?.firstOrNull() ?: emptyList()
                Result.success(localAlerts)
            } catch (e: Exception) {
                Result.failure(IOException("Failed to fetch alert history: ${initialErr.localizedMessage}", initialErr))
            }
        }
    }

    private suspend fun mergeWithLocalAlerts(
        remoteEntities: List<AlertLogEntity>,
        limit: Int
    ): List<AlertLogEntity> {
        val localAlerts = try {
            alertLogDao?.getRecentAlerts(limit)?.firstOrNull() ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
        return (localAlerts + remoteEntities)
            .distinctBy { "${it.timestamp}_${it.title}_${it.riskLevel}" }
            .sortedByDescending { it.timestamp }
            .take(limit)
    }

    suspend fun logAlert(
        title: String,
        description: String,
        riskLevel: String,
        triggerSource: String = "Local Risk Monitor",
        recommendations: List<String> = emptyList()
    ): Result<AlertLogEntity> {
        val nowMs = System.currentTimeMillis()
        val nowIso = java.time.Instant.ofEpochMilli(nowMs).toString()

        val entity = AlertLogEntity(
            timestamp = nowMs,
            isoTimestamp = nowIso,
            title = title,
            description = description,
            riskLevel = riskLevel,
            triggerSource = triggerSource
        )

        alertLogDao?.insertAlert(entity)

        try {
            val req = com.heathealth.app.network.dto.CreateAlertRequestDto(
                title = title,
                description = description,
                riskLevel = riskLevel,
                triggerSource = triggerSource,
                recommendations = recommendations
            )
            apiService.createAlertHistory(req)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return Result.success(entity)
    }

    suspend fun clearAlertHistory(): Result<Boolean> {
        alertLogDao?.clearAllAlerts()
        try {
            apiService.clearAlertHistory()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return Result.success(true)
    }

    suspend fun fetchUpcomingForecast(
        latitude: Double,
        longitude: Double,
        label: String? = null
    ): Result<com.heathealth.app.network.dto.UpcomingForecastResponseDto> {
        try {
            val res = apiService.getUpcomingForecast(latitude, longitude, label)
            return Result.success(res)
        } catch (initialErr: Exception) {
            if (enableCandidateFailover) {
                for (candidateUrl in BackendApiConfig.getCandidateBaseUrls()) {
                    try {
                        val service = BackendApiConfig.createApiService(candidateUrl)
                        val res = service.getUpcomingForecast(latitude, longitude, label)
                        BackendApiConfig.baseUrl = candidateUrl
                        this.apiService = service
                        return Result.success(res)
                    } catch (e: Exception) {
                        // try next
                    }
                }

                // Direct Open-Meteo Fallback for Upcoming Risk Periods when backend is unavailable
                val directForecast = fetchDirectOpenMeteoUpcomingForecast(latitude, longitude, label)
                if (directForecast.isSuccess) {
                    return directForecast
                }
            }
            return Result.failure(IOException("Failed to fetch upcoming forecast: ${initialErr.localizedMessage}", initialErr))
        }
    }

    private suspend fun fetchDirectOpenMeteoUpcomingForecast(
        latitude: Double,
        longitude: Double,
        label: String?
    ): Result<com.heathealth.app.network.dto.UpcomingForecastResponseDto> {
        return try {
            val openMeteoService = BackendApiConfig.createOpenMeteoApiService()
            val forecastRes = openMeteoService.getForecast(latitude, longitude)
            val hourly = forecastRes.hourly
                ?: return Result.failure(IOException("Open-Meteo hourly forecast unavailable"))

            val items = mutableListOf<com.heathealth.app.network.dto.UpcomingForecastItemDto>()
            val count = minOf(24, hourly.time.size)
            for (i in 0 until count step 3) {
                val timeStr = hourly.time[i].takeLast(5)
                val temp = hourly.temperature2m.getOrNull(i) ?: continue
                val hum = hourly.relativeHumidity2m.getOrNull(i) ?: 50.0
                val apparent = hourly.apparentTemperature.getOrNull(i) ?: temp
                val wind = hourly.windSpeed10m.getOrNull(i) ?: 8.0
                val eval = BaselineHeatRiskEngine.evaluateRisk(temp, hum, wind, apparent)
                items.add(
                    com.heathealth.app.network.dto.UpcomingForecastItemDto(
                        timePeriod = timeStr,
                        temperatureC = temp,
                        humidityPercent = hum,
                        apparentTemperatureC = apparent,
                        riskLevel = eval.riskPrediction.level.displayName,
                        recommendations = eval.recommendations.map { it.title }
                    )
                )
            }

            // Sort peak heat risk windows first while preserving meaningful upcoming slots
            val prioritized = items.sortedByDescending {
                RiskLevel.fromDisplayName(it.riskLevel).ordinal
            }.take(6)

            Result.success(
                com.heathealth.app.network.dto.UpcomingForecastResponseDto(
                    forecastAvailable = prioritized.isNotEmpty(),
                    locationLabel = label?.takeIf { it.isNotBlank() } ?: "Device Location",
                    items = prioritized,
                    generatedAt = java.time.Instant.now().toString()
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun evaluateAlert(
        temperature: Double,
        humidity: Double,
        userThreshold: String,
        lastAlertedRiskLevel: String
    ): Result<com.heathealth.app.network.dto.AlertEvaluationResponseDto> {
        try {
            val req = com.heathealth.app.network.dto.AlertEvaluationRequestDto(
                temperatureC = temperature,
                humidityPercent = humidity,
                userThreshold = userThreshold,
                lastAlertedRiskLevel = lastAlertedRiskLevel
            )
            val res = apiService.evaluateAlert(req)
            return Result.success(res)
        } catch (e: Exception) {
            return Result.failure(IOException("Alert evaluation failed: ${e.localizedMessage}", e))
        }
    }

    suspend fun fetchRemoteAlertPreferences(): Result<com.heathealth.app.network.dto.AlertPreferencesDto> {
        try {
            val res = apiService.getAlertPreferences()
            return Result.success(res)
        } catch (e: Exception) {
            return Result.failure(IOException("Failed to fetch alert preferences: ${e.localizedMessage}", e))
        }
    }

    suspend fun updateRemoteAlertPreferences(
        prefs: com.heathealth.app.network.dto.AlertPreferencesDto
    ): Result<com.heathealth.app.network.dto.AlertPreferencesDto> {
        try {
            val res = apiService.updateAlertPreferences(prefs)
            return Result.success(res)
        } catch (e: Exception) {
            return Result.failure(IOException("Failed to update alert preferences: ${e.localizedMessage}", e))
        }
    }

    suspend fun registerDeviceToken(token: String): Result<Boolean> {
        try {
            val req = com.heathealth.app.network.dto.DeviceTokenRequestDto(deviceToken = token)
            apiService.registerDeviceToken(req)
            return Result.success(true)
        } catch (e: Exception) {
            return Result.failure(IOException("Failed to register device token: ${e.localizedMessage}", e))
        }
    }
}
