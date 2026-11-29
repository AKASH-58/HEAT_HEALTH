package com.heathealth.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.heathealth.app.data.local.HeatHealthDatabase
import com.heathealth.app.data.repository.AcademicScheduleRepository
import com.heathealth.app.data.repository.EarlyWarningRepository
import com.heathealth.app.data.repository.InterventionRepository
import com.heathealth.app.data.repository.WellbeingRepository
import com.heathealth.app.data.model.InterventionStatus
import com.heathealth.app.data.model.PersonalizedIntervention
import com.heathealth.app.util.EarlyWarningEngine
import com.heathealth.app.util.PersonalizedInterventionEngine
import com.heathealth.app.util.PrioritizedTask
import com.heathealth.app.util.StudentTrendAnalyzer
import com.heathealth.app.util.StudyPlannerSummary
import com.heathealth.app.util.StudyPrioritizationEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class PersonalizedInterventionUiState(
    val activeInterventions: List<PersonalizedIntervention> = emptyList(),
    val completedInterventions: List<PersonalizedIntervention> = emptyList(),
    val dismissedInterventions: List<PersonalizedIntervention> = emptyList(),
    val historyInterventions: List<PersonalizedIntervention> = emptyList(),
    val filteredInterventions: List<PersonalizedIntervention> = emptyList(),
    val generatedCandidateInterventions: List<PersonalizedIntervention> = emptyList(),
    val studyPlannerSummary: StudyPlannerSummary? = null,
    val selectedTab: Int = 0, // 0: Active Recommendations, 1: Study Planner, 2: History
    val selectedCategoryFilter: String = "All",
    val isLoading: Boolean = false,
    val userMessage: String? = null
)

class PersonalizedInterventionViewModel(application: Application) : AndroidViewModel(application) {

    private val db = HeatHealthDatabase.getDatabase(application)
    private val academicRepository = AcademicScheduleRepository(db.academicEventDao())
    private val wellbeingRepository = WellbeingRepository(db.wellbeingEntryDao())
    private val warningRepository = EarlyWarningRepository(db.earlyWarningDao())
    private val interventionRepository = InterventionRepository(db.interventionDao())

    private val _uiState = MutableStateFlow(PersonalizedInterventionUiState(isLoading = true))
    val uiState: StateFlow<PersonalizedInterventionUiState> = _uiState.asStateFlow()

    private val _selectedCategoryFilter = MutableStateFlow("All")
    private val _selectedTab = MutableStateFlow(0)

    init {
        observeData()
        observeAndSyncInterventions()
    }

    private fun observeData() {
        viewModelScope.launch {
            // Pure reactive combine transformation with ZERO database persistence side-effects
            combine(
                academicRepository.allEventsFlow,
                wellbeingRepository.allEntriesFlow,
                interventionRepository.allInterventionsFlow,
                _selectedCategoryFilter,
                _selectedTab
            ) { events, entries, interventionEntities, filter, tab ->
                val today = LocalDate.now()

                val (assessment, conflicts) = EarlyWarningEngine.evaluateEarlyWarning(events, entries, today = today)
                val trends = StudentTrendAnalyzer.analyzeTrends(events, entries, today)

                // Generate candidate personalized interventions
                val candidates = PersonalizedInterventionEngine.generateInterventions(
                    events = events,
                    checkIns = entries,
                    riskAssessment = assessment,
                    conflicts = conflicts,
                    trendAnalysis = trends,
                    today = today
                )

                // Generate Study Planner Summary
                val studySummary = StudyPrioritizationEngine.analyzeAndPrioritize(
                    events = events,
                    today = today
                )

                val domainInterventions = interventionEntities.map { entity ->
                    InterventionRepository.run { entity.toDomainModel() }
                }

                val active = domainInterventions.filter { it.status == InterventionStatus.ACTIVE }
                val completed = domainInterventions.filter { it.status == InterventionStatus.COMPLETED }
                val dismissed = domainInterventions.filter { it.status == InterventionStatus.DISMISSED }
                val history = domainInterventions.filter { it.status != InterventionStatus.ACTIVE }

                val filtered = when (filter) {
                    "Academic" -> active.filter { it.category == com.heathealth.app.data.model.InterventionCategory.ACADEMIC_PLANNING }
                    "Sleep" -> active.filter { it.category == com.heathealth.app.data.model.InterventionCategory.SLEEP_RECOVERY }
                    "Stress" -> active.filter { it.category == com.heathealth.app.data.model.InterventionCategory.STRESS_MANAGEMENT }
                    "Energy" -> active.filter { it.category == com.heathealth.app.data.model.InterventionCategory.ENERGY_MANAGEMENT }
                    "Well-being" -> active.filter { it.category == com.heathealth.app.data.model.InterventionCategory.GENERAL_WELLBEING }
                    else -> active
                }

                PersonalizedInterventionUiState(
                    activeInterventions = active,
                    completedInterventions = completed,
                    dismissedInterventions = dismissed,
                    historyInterventions = history,
                    filteredInterventions = filtered,
                    generatedCandidateInterventions = candidates,
                    studyPlannerSummary = studySummary,
                    selectedTab = tab,
                    selectedCategoryFilter = filter,
                    isLoading = false,
                    userMessage = _uiState.value.userMessage
                )
            }.collect { newState ->
                _uiState.value = newState
            }
        }
    }

    private fun observeAndSyncInterventions() {
        viewModelScope.launch {
            uiState
                .distinctUntilChangedBy { it.generatedCandidateInterventions }
                .collect { state ->
                    if (state.generatedCandidateInterventions.isNotEmpty()) {
                        interventionRepository.updateActiveInterventions(state.generatedCandidateInterventions)
                    }
                }
        }
    }

    fun completeIntervention(id: String) {
        viewModelScope.launch {
            try {
                val success = interventionRepository.updateStatus(id, InterventionStatus.COMPLETED)
                if (success) {
                    _uiState.update { it.copy(userMessage = "Intervention marked as completed!") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(userMessage = "Failed to complete intervention: ${e.message}") }
            }
        }
    }

    fun dismissIntervention(id: String) {
        viewModelScope.launch {
            try {
                val success = interventionRepository.updateStatus(id, InterventionStatus.DISMISSED)
                if (success) {
                    _uiState.update { it.copy(userMessage = "Intervention dismissed") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(userMessage = "Failed to dismiss intervention: ${e.message}") }
            }
        }
    }

    fun setCategoryFilter(category: String) {
        _selectedCategoryFilter.value = category
    }

    fun setSelectedTab(tabIndex: Int) {
        _selectedTab.value = tabIndex
    }

    fun refreshRecommendations() {
        viewModelScope.launch {
            _uiState.update { it.copy(userMessage = "Recommendations refreshed") }
        }
    }

    fun clearUserMessage() {
        _uiState.update { it.copy(userMessage = null) }
    }
}
