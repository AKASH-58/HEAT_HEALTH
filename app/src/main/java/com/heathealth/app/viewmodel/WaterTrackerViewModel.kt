package com.heathealth.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.heathealth.app.data.local.HeatHealthDatabase
import com.heathealth.app.data.local.datastore.UserPreferencesRepository
import com.heathealth.app.data.local.entity.WaterIntakeEntity
import com.heathealth.app.data.model.WaterTrackerUiState
import com.heathealth.app.data.repository.StudentProfileRepository
import com.heathealth.app.data.repository.WaterIntakeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale

data class DailyWaterBar(
    val dayLabel: String,
    val dateIso: String,
    val totalMl: Int,
    val targetMl: Int,
    val isGoalHit: Boolean,
    val isToday: Boolean
)

data class WeeklyWaterAnalytics(
    val bars: List<DailyWaterBar> = emptyList(),
    val dailyAverageMl: Int = 0,
    val goalsHitCount: Int = 0,
    val totalWeeklyMl: Int = 0
)

class WaterTrackerViewModel(
    application: Application,
    private val waterRepository: WaterIntakeRepository,
    private val profileRepository: StudentProfileRepository
) : AndroidViewModel(application) {

    constructor(application: Application) : this(
        application,
        WaterIntakeRepository(HeatHealthDatabase.getDatabase(application).waterIntakeDao()),
        StudentProfileRepository(
            HeatHealthDatabase.getDatabase(application).studentProfileDao(),
            UserPreferencesRepository(application)
        )
    )

    private val _uiState = MutableStateFlow(WaterTrackerUiState(isLoading = true))
    val uiState: StateFlow<WaterTrackerUiState> = _uiState.asStateFlow()

    val weeklyAnalytics: StateFlow<WeeklyWaterAnalytics> = combine(
        waterRepository.getAllWaterIntakeHistory(),
        profileRepository.profileFlow
    ) { allEntries, profile ->
        computeWeeklyAnalytics(allEntries, profile.hydrationTargetMl)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WeeklyWaterAnalytics()
    )

    init {
        viewModelScope.launch {
            combine(
                waterRepository.getTodayWaterEntries(),
                waterRepository.getTodayTotalMl(),
                profileRepository.profileFlow
            ) { entries, total, profile ->
                _uiState.value.copy(
                    todayEntries = entries,
                    todayTotalMl = total,
                    targetMl = profile.hydrationTargetMl,
                    isLoading = false
                )
            }.collect { newState ->
                _uiState.value = newState
            }
        }
    }

    private fun computeWeeklyAnalytics(
        entries: List<WaterIntakeEntity>,
        targetMl: Int
    ): WeeklyWaterAnalytics {
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        val totalsByDate = entries.groupBy { entity ->
            Instant.ofEpochMilli(entity.timestamp).atZone(zone).toLocalDate()
        }.mapValues { (_, dayEntries) ->
            dayEntries.sumOf { it.amountMl }
        }

        val bars = (6L downTo 0L).map { offset ->
            val date = today.minusDays(offset)
            val total = totalsByDate[date] ?: 0
            val label = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault())
            DailyWaterBar(
                dayLabel = label,
                dateIso = date.toString(),
                totalMl = total,
                targetMl = targetMl,
                isGoalHit = targetMl > 0 && total >= targetMl,
                isToday = offset == 0L
            )
        }

        val totalWeekly = bars.sumOf { it.totalMl }
        val activeDays = bars.count { it.totalMl > 0 }
        val avgDaily = if (activeDays > 0) totalWeekly / activeDays else 0
        val goalsHit = bars.count { it.isGoalHit }

        return WeeklyWaterAnalytics(
            bars = bars,
            dailyAverageMl = avgDaily,
            goalsHitCount = goalsHit,
            totalWeeklyMl = totalWeekly
        )
    }

    fun addQuickWater(amountMl: Int) {
        if (amountMl <= 0) return
        viewModelScope.launch {
            waterRepository.addWaterIntake(amountMl = amountMl, note = "Quick add ${amountMl}ml")
            _uiState.value = _uiState.value.copy(
                userFeedbackMessage = "Added ${amountMl} mL of water.",
                customInputError = null
            )
        }
    }

    fun onCustomAmountChanged(value: String) {
        val filtered = value.filter { it.isDigit() }
        _uiState.value = _uiState.value.copy(
            customAmountInput = filtered,
            customInputError = null
        )
    }

    fun addCustomWater() {
        val input = _uiState.value.customAmountInput
        val amount = input.toIntOrNull()
        if (amount == null || amount <= 0) {
            _uiState.value = _uiState.value.copy(customInputError = "Please enter a valid amount > 0 mL.")
            return
        }
        if (amount > 3000) {
            _uiState.value = _uiState.value.copy(customInputError = "Single entry cannot exceed 3000 mL.")
            return
        }

        viewModelScope.launch {
            waterRepository.addWaterIntake(amountMl = amount, note = "Custom log")
            _uiState.value = _uiState.value.copy(
                customAmountInput = "",
                customInputError = null,
                userFeedbackMessage = "Added ${amount} mL of water."
            )
        }
    }

    fun deleteEntry(entry: WaterIntakeEntity) {
        viewModelScope.launch {
            waterRepository.deleteWaterIntake(entry)
            _uiState.value = _uiState.value.copy(
                lastDeletedEntry = entry,
                userFeedbackMessage = "Deleted entry: ${entry.amountMl} mL."
            )
        }
    }

    fun undoDelete() {
        val entry = _uiState.value.lastDeletedEntry ?: return
        viewModelScope.launch {
            waterRepository.addWaterIntake(
                amountMl = entry.amountMl,
                note = entry.note,
                timestamp = entry.timestamp
            )
            _uiState.value = _uiState.value.copy(
                lastDeletedEntry = null,
                userFeedbackMessage = "Restored entry: ${entry.amountMl} mL."
            )
        }
    }

    fun clearFeedbackMessage() {
        _uiState.value = _uiState.value.copy(userFeedbackMessage = null)
    }
}
