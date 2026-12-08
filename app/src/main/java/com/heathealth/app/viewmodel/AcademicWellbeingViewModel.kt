package com.heathealth.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.heathealth.app.data.local.HeatHealthDatabase
import com.heathealth.app.data.local.entity.AcademicEventEntity
import com.heathealth.app.data.local.entity.WellbeingEntryEntity
import com.heathealth.app.data.repository.AcademicScheduleRepository
import com.heathealth.app.data.repository.WellbeingRepository
import com.heathealth.app.util.AcademicCollisionDetector
import com.heathealth.app.util.AcademicConflict
import com.heathealth.app.util.WorkloadAnalysisEngine
import com.heathealth.app.util.WorkloadAnalysisResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class FilterState(
    val category: String = "All",
    val status: String = "All",
    val sort: String = "Deadline",
    val availableStudyHours: Float? = 6.0f
)

data class AcademicWellbeingUiState(
    val events: List<AcademicEventEntity> = emptyList(),
    val filteredEvents: List<AcademicEventEntity> = emptyList(),
    val todayCheckIn: WellbeingEntryEntity? = null,
    val recentCheckIns: List<WellbeingEntryEntity> = emptyList(),
    val workloadAnalysis: WorkloadAnalysisResult? = null,
    val conflicts: List<AcademicConflict> = emptyList(),
    val categoryFilter: String = "All",
    val statusFilter: String = "All",
    val sortOrder: String = "Deadline",
    val availableStudyHoursPerDay: Float? = 6.0f,
    val isLoading: Boolean = false,
    val userMessage: String? = null,
    val forecastedPeakTempC: Int? = null,
    val peakHeatWindow: String = "12:00 – 16:00",
    val locationLabel: String = ""
)

class AcademicWellbeingViewModel(application: Application) : AndroidViewModel(application) {

    private val db = HeatHealthDatabase.getDatabase(application)
    private val academicRepository = AcademicScheduleRepository(db.academicEventDao())
    private val wellbeingRepository = WellbeingRepository(db.wellbeingEntryDao())
    private val userPrefsRepo = com.heathealth.app.data.local.datastore.UserPreferencesRepository(application)
    private val heatRepository = com.heathealth.app.data.repository.HeatHealthRepository(
        heatRiskLogDao = db.heatRiskLogDao(),
        alertLogDao = db.alertLogDao()
    )

    private val _uiState = MutableStateFlow(AcademicWellbeingUiState(isLoading = true))
    val uiState: StateFlow<AcademicWellbeingUiState> = _uiState.asStateFlow()

    private val _filterState = MutableStateFlow(FilterState())
    private val _forecastTempC = MutableStateFlow<Int?>(null)
    private val _peakWindow = MutableStateFlow("12:00 – 16:00")
    private val _locationLabel = MutableStateFlow("")

    init {
        observeData()
        loadHeatForecastContext()
    }

    private fun loadHeatForecastContext() {
        viewModelScope.launch {
            try {
                var lat = 12.9716
                var lng = 77.5946
                var label = "Campus"
                userPrefsRepo.userPreferencesFlow.collect { prefs ->
                    if (prefs.lastLatitude != 0.0 && prefs.lastLongitude != 0.0) {
                        lat = prefs.lastLatitude
                        lng = prefs.lastLongitude
                        label = prefs.lastLocationLabel.ifBlank { "Campus" }
                    }
                    val result = heatRepository.fetchHeatRiskData(lat, lng, label)
                    result.getOrNull()?.let { dash ->
                        val maxHourly = dash.hourlyForecast.maxByOrNull { it.feelsLikeCelsius }
                        val peakTemp = dash.weatherData.maxTemperatureCelsius
                            ?: maxHourly?.temperatureCelsius
                            ?: dash.weatherData.temperatureCelsius
                        _forecastTempC.value = peakTemp
                        _locationLabel.value = dash.locationLabel
                        if (maxHourly != null) {
                            val startHour = maxHourly.time.substringBefore(":").toIntOrNull() ?: 13
                            val endHour = (startHour + 3).coerceAtMost(23)
                            _peakWindow.value = String.format("%02d:00 – %02d:00", startHour, endHour)
                        }
                    }
                    return@collect
                }
            } catch (_: Throwable) {
                // Keep defaults cleanly if offline
            }
        }
    }

    private fun observeData() {
        viewModelScope.launch {
            combine(
                academicRepository.allEventsFlow,
                wellbeingRepository.allEntriesFlow,
                _filterState,
                _forecastTempC,
                _peakWindow
            ) { events, entries, filters, peakTemp, peakWin ->
                val todayStr = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
                val todayCheckIn = entries.find { it.date == todayStr }
                val recentCheckIns = entries.take(7)

                val filtered = applyFilterAndSort(events, filters.category, filters.status, filters.sort)
                val analysis = WorkloadAnalysisEngine.analyzeWorkload(
                    events = events,
                    recentCheckIns = recentCheckIns,
                    availableStudyHoursPerDay = filters.availableStudyHours
                )
                val conflicts = AcademicCollisionDetector.detectConflicts(
                    events = events,
                    recentCheckIns = recentCheckIns,
                    availableStudyHoursPerDay = filters.availableStudyHours
                )

                AcademicWellbeingUiState(
                    events = events,
                    filteredEvents = filtered,
                    todayCheckIn = todayCheckIn,
                    recentCheckIns = recentCheckIns,
                    workloadAnalysis = analysis,
                    conflicts = conflicts,
                    categoryFilter = filters.category,
                    statusFilter = filters.status,
                    sortOrder = filters.sort,
                    availableStudyHoursPerDay = filters.availableStudyHours,
                    isLoading = false,
                    userMessage = _uiState.value.userMessage,
                    forecastedPeakTempC = peakTemp,
                    peakHeatWindow = peakWin,
                    locationLabel = _locationLabel.value
                )
            }.collect { newState ->
                _uiState.value = newState
            }
        }
    }

    private fun applyFilterAndSort(
        events: List<AcademicEventEntity>,
        category: String,
        status: String,
        sort: String
    ): List<AcademicEventEntity> {
        val today = LocalDate.now()

        var filtered = events.filter { event ->
            val matchesCategory = category == "All" || event.eventType.equals(category, ignoreCase = true)
            val matchesStatus = when (status) {
                "Pending" -> !event.isCompleted
                "Completed" -> event.isCompleted
                "Overdue" -> {
                    if (event.isCompleted) false else {
                        try {
                            val eventDate = LocalDate.parse(event.dueDate, DateTimeFormatter.ISO_LOCAL_DATE)
                            eventDate.isBefore(today)
                        } catch (e: Exception) {
                            false
                        }
                    }
                }
                else -> true
            }
            matchesCategory && matchesStatus
        }

        filtered = when (sort) {
            "Priority" -> {
                val priorityMap = mapOf("High" to 1, "Medium" to 2, "Low" to 3)
                filtered.sortedBy { priorityMap[it.priority] ?: 2 }
            }
            "Prep Time" -> filtered.sortedByDescending { it.estimatedPrepHours }
            "Title" -> filtered.sortedBy { it.title.lowercase() }
            else -> filtered.sortedBy { it.dueTimestamp } // Deadline default
        }

        return filtered
    }

    fun addEvent(
        title: String,
        subject: String,
        eventType: String,
        description: String?,
        dueDate: String,
        dueTime: String?,
        dueTimestamp: Long,
        estimatedPrepHours: Float,
        priority: String
    ) {
        viewModelScope.launch {
            try {
                academicRepository.insertEvent(
                    title = title,
                    subject = subject,
                    eventType = eventType,
                    description = description,
                    dueDate = dueDate,
                    dueTime = dueTime,
                    dueTimestamp = dueTimestamp,
                    estimatedPrepHours = estimatedPrepHours,
                    priority = priority
                )
                _uiState.update { it.copy(userMessage = "Academic event added successfully") }
            } catch (e: Exception) {
                _uiState.update { it.copy(userMessage = "Failed to add event: ${e.message}") }
            }
        }
    }

    fun updateEvent(event: AcademicEventEntity) {
        viewModelScope.launch {
            try {
                academicRepository.updateEvent(event)
                _uiState.update { it.copy(userMessage = "Academic event updated") }
            } catch (e: Exception) {
                _uiState.update { it.copy(userMessage = "Failed to update event: ${e.message}") }
            }
        }
    }

    fun deleteEvent(event: AcademicEventEntity) {
        viewModelScope.launch {
            try {
                academicRepository.deleteEvent(event)
                _uiState.update { it.copy(userMessage = "Academic event deleted") }
            } catch (e: Exception) {
                _uiState.update { it.copy(userMessage = "Failed to delete event: ${e.message}") }
            }
        }
    }

    fun toggleCompletion(event: AcademicEventEntity) {
        viewModelScope.launch {
            try {
                academicRepository.setCompletionStatus(event.id, !event.isCompleted)
                val msg = if (!event.isCompleted) "Marked as completed" else "Marked as pending"
                _uiState.update { it.copy(userMessage = msg) }
            } catch (e: Exception) {
                _uiState.update { it.copy(userMessage = "Failed to update status: ${e.message}") }
            }
        }
    }

    fun submitCheckIn(
        sleepHours: Float,
        studyHours: Float,
        stressLevel: Int,
        energyLevel: Int,
        breakMinutes: Int,
        personalNotes: String?
    ) {
        viewModelScope.launch {
            try {
                wellbeingRepository.saveCheckIn(
                    sleepHours = sleepHours,
                    studyHours = studyHours,
                    stressLevel = stressLevel,
                    energyLevel = energyLevel,
                    breakMinutes = breakMinutes,
                    personalNotes = personalNotes
                )
                _uiState.update { it.copy(userMessage = "Daily well-being check-in saved") }
            } catch (e: Exception) {
                _uiState.update { it.copy(userMessage = "Failed to save check-in: ${e.message}") }
            }
        }
    }

    fun setCategoryFilter(category: String) {
        _filterState.update { it.copy(category = category) }
    }

    fun setStatusFilter(status: String) {
        _filterState.update { it.copy(status = status) }
    }

    fun setSortOrder(sort: String) {
        _filterState.update { it.copy(sort = sort) }
    }

    fun setAvailableStudyHours(hours: Float?) {
        _filterState.update { it.copy(availableStudyHours = hours) }
    }

    fun refreshAnalysis() {
        _filterState.update { it.copy() }
        _uiState.update { it.copy(userMessage = "Analysis refreshed") }
    }

    fun clearUserMessage() {
        _uiState.update { it.copy(userMessage = null) }
    }
}
