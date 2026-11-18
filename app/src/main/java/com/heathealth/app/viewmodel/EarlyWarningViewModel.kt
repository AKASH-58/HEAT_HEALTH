package com.heathealth.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.heathealth.app.data.local.HeatHealthDatabase
import com.heathealth.app.data.repository.AcademicScheduleRepository
import com.heathealth.app.data.repository.EarlyWarning
import com.heathealth.app.data.repository.EarlyWarningRepository
import com.heathealth.app.data.repository.WellbeingRepository
import com.heathealth.app.util.AcademicConflict
import com.heathealth.app.util.EarlyWarningEngine
import com.heathealth.app.util.EarlyWarningRiskLevel
import com.heathealth.app.util.RiskAssessment
import com.heathealth.app.util.StudentTrendAnalyzer
import com.heathealth.app.util.TrendAnalysisResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class EarlyWarningUiState(
    val riskAssessment: RiskAssessment? = null,
    val activeWarnings: List<EarlyWarning> = emptyList(),
    val historyWarnings: List<EarlyWarning> = emptyList(),
    val filteredWarnings: List<EarlyWarning> = emptyList(),
    val trendAnalysis: TrendAnalysisResult? = null,
    val conflicts: List<AcademicConflict> = emptyList(),
    val selectedFilter: String = "All", // All, Active, High, Moderate, Low, Acknowledged
    val isLoading: Boolean = false,
    val userMessage: String? = null
)

class EarlyWarningViewModel(application: Application) : AndroidViewModel(application) {

    private val db = HeatHealthDatabase.getDatabase(application)
    private val academicRepository = AcademicScheduleRepository(db.academicEventDao())
    private val wellbeingRepository = WellbeingRepository(db.wellbeingEntryDao())
    private val warningRepository = EarlyWarningRepository(db.earlyWarningDao())

    private val _uiState = MutableStateFlow(EarlyWarningUiState(isLoading = true))
    val uiState: StateFlow<EarlyWarningUiState> = _uiState.asStateFlow()

    private val _selectedFilter = MutableStateFlow("All")

    init {
        observeData()
        observeAssessmentForPersistence()
    }

    private fun observeData() {
        viewModelScope.launch {
            // Pure reactive combine transformation with ZERO database persistence side-effects
            combine(
                academicRepository.allEventsFlow,
                wellbeingRepository.allEntriesFlow,
                warningRepository.allWarningsFlow,
                _selectedFilter
            ) { events, entries, warningEntities, filter ->
                val today = LocalDate.now()

                val (assessment, conflicts) = EarlyWarningEngine.evaluateEarlyWarning(
                    events = events,
                    checkIns = entries,
                    today = today
                )

                val trends = StudentTrendAnalyzer.analyzeTrends(events, entries, today)

                val domainWarnings = warningEntities.map { entity ->
                    val factors = if (entity.contributingFactorsJson.isBlank()) emptyList() else entity.contributingFactorsJson.split("|||")
                    val recs = if (entity.recommendationsJson.isBlank()) emptyList() else entity.recommendationsJson.split("|||")
                    EarlyWarning(
                        id = entity.id,
                        category = entity.category,
                        riskLevel = entity.riskLevel,
                        riskScore = entity.riskScore,
                        title = entity.title,
                        explanation = entity.explanation,
                        contributingFactors = factors,
                        recommendations = recs,
                        createdAt = entity.createdAt,
                        acknowledged = entity.acknowledged,
                        acknowledgedAt = entity.acknowledgedAt,
                        fingerprint = entity.fingerprint
                    )
                }

                val active = domainWarnings.filter { !it.acknowledged }
                val filtered = when (filter) {
                    "Active" -> active
                    "Acknowledged" -> domainWarnings.filter { it.acknowledged }
                    "High" -> domainWarnings.filter { it.riskLevel.equals("HIGH", ignoreCase = true) }
                    "Moderate" -> domainWarnings.filter { it.riskLevel.equals("MODERATE", ignoreCase = true) }
                    "Low" -> domainWarnings.filter { it.riskLevel.equals("LOW", ignoreCase = true) }
                    else -> domainWarnings
                }

                EarlyWarningUiState(
                    riskAssessment = assessment,
                    activeWarnings = active,
                    historyWarnings = domainWarnings,
                    filteredWarnings = filtered,
                    trendAnalysis = trends,
                    conflicts = conflicts,
                    selectedFilter = filter,
                    isLoading = false,
                    userMessage = _uiState.value.userMessage
                )
            }.collect { newState ->
                _uiState.value = newState
            }
        }
    }

    private fun observeAssessmentForPersistence() {
        viewModelScope.launch {
            uiState
                .distinctUntilChangedBy { it.riskAssessment }
                .collect { state ->
                    val assessment = state.riskAssessment ?: return@collect
                    if (assessment.riskLevel == EarlyWarningRiskLevel.MODERATE || assessment.riskLevel == EarlyWarningRiskLevel.HIGH) {
                        generateAndSaveEarlyWarning(assessment)
                    }
                }
        }
    }

    fun generateAndSaveEarlyWarning(assessment: RiskAssessment) {
        viewModelScope.launch {
            val todayStr = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
            val fingerprint = EarlyWarningEngine.generateFingerprint(
                category = "Academic & Recovery Warning",
                riskLevel = assessment.riskLevel.name,
                factors = assessment.contributingFactors,
                dateStr = todayStr
            )

            val title = when (assessment.riskLevel) {
                EarlyWarningRiskLevel.HIGH -> "High Academic Pressure & Recovery Strain Warning"
                else -> "Moderate Academic Workload Advisory"
            }

            warningRepository.saveWarning(
                category = "Academic & Recovery Warning",
                riskLevel = assessment.riskLevel.name,
                riskScore = assessment.riskScore,
                title = title,
                explanation = assessment.explanation,
                contributingFactors = assessment.contributingFactors,
                recommendations = assessment.recommendations,
                fingerprint = fingerprint
            )
        }
    }

    fun acknowledgeWarning(warningId: String) {
        viewModelScope.launch {
            try {
                val success = warningRepository.acknowledgeWarning(warningId)
                if (success) {
                    _uiState.update { it.copy(userMessage = "Warning acknowledged and archived") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(userMessage = "Failed to acknowledge warning: ${e.message}") }
            }
        }
    }

    fun setFilter(filter: String) {
        _selectedFilter.value = filter
    }

    fun clearUserMessage() {
        _uiState.update { it.copy(userMessage = null) }
    }
}
