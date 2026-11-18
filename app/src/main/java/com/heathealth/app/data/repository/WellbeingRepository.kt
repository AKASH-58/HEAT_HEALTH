package com.heathealth.app.data.repository

import com.heathealth.app.data.local.dao.WellbeingEntryDao
import com.heathealth.app.data.local.entity.WellbeingEntryEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class WellbeingRepository(
    private val wellbeingEntryDao: WellbeingEntryDao
) {

    val allEntriesFlow: Flow<List<WellbeingEntryEntity>> = wellbeingEntryDao.getAllEntriesFlow()

    suspend fun getEntryForDate(date: String): WellbeingEntryEntity? {
        return wellbeingEntryDao.getEntryForDate(date)
    }

    fun getEntryForDateFlow(date: String): Flow<WellbeingEntryEntity?> {
        return wellbeingEntryDao.getEntryForDateFlow(date)
    }

    suspend fun getTodayEntry(): WellbeingEntryEntity? {
        val todayStr = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        return getEntryForDate(todayStr)
    }

    suspend fun getRecentEntries(limit: Int = 7): List<WellbeingEntryEntity> {
        return wellbeingEntryDao.getRecentEntries(limit)
    }

    suspend fun saveCheckIn(
        date: String = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE),
        sleepHours: Float,
        studyHours: Float,
        stressLevel: Int,
        energyLevel: Int,
        breakMinutes: Int,
        personalNotes: String? = null
    ): Boolean {
        require(sleepHours in 0.0f..24.0f) { "Sleep duration must be between 0 and 24 hours" }
        require(studyHours in 0.0f..24.0f) { "Study duration must be between 0 and 24 hours" }
        require(stressLevel in 1..10) { "Stress level must be on a scale of 1 to 10" }
        require(energyLevel in 1..10) { "Energy level must be on a scale of 1 to 10" }
        require(breakMinutes in 0..1440) { "Break duration must be between 0 and 1440 minutes" }

        val entry = WellbeingEntryEntity(
            date = date.trim(),
            sleepHours = sleepHours,
            studyHours = studyHours,
            stressLevel = stressLevel,
            energyLevel = energyLevel,
            breakMinutes = breakMinutes,
            personalNotes = personalNotes?.trim(),
            timestamp = System.currentTimeMillis()
        )
        return wellbeingEntryDao.insertOrUpdateEntry(entry) >= 0
    }

    suspend fun deleteCheckIn(date: String): Boolean {
        return wellbeingEntryDao.deleteEntryForDate(date) > 0
    }
}
