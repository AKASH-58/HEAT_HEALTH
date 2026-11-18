package com.heathealth.app.util

import com.heathealth.app.data.local.entity.AcademicEventEntity
import com.heathealth.app.data.local.entity.WellbeingEntryEntity
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class DailyWorkload(
    val date: String, // YYYY-MM-DD
    val dateLabel: String, // e.g. "Mon, Oct 14"
    val estimatedHours: Float,
    val pendingEventCount: Int,
    val isOverloaded: Boolean
)

data class WorkloadAnalysisResult(
    val dailyWorkloads: List<DailyWorkload>,
    val total7DayPrepHours: Float,
    val upcomingDeadlinesCount: Int,
    val overdueEventsCount: Int,
    val availableStudyHoursPerDay: Float?,
    val overloadedDaysCount: Int,
    val hasInsufficientData: Boolean,
    val recentAverageReportedStudyHours: Float?
)

object WorkloadAnalysisEngine {

    private val DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE
    private val DISPLAY_FORMATTER = DateTimeFormatter.ofPattern("EEE, MMM d")

    fun analyzeWorkload(
        events: List<AcademicEventEntity>,
        recentCheckIns: List<WellbeingEntryEntity>,
        availableStudyHoursPerDay: Float? = null,
        today: LocalDate = LocalDate.now()
    ): WorkloadAnalysisResult {
        // Exclude completed events
        val pendingEvents = events.filter { !it.isCompleted }

        // Overdue events: due date before today
        val overdueEvents = pendingEvents.filter {
            try {
                val eventDate = LocalDate.parse(it.dueDate, DATE_FORMATTER)
                eventDate.isBefore(today)
            } catch (e: Exception) {
                false
            }
        }

        val dailyWorkloads = mutableListOf<DailyWorkload>()
        var total7DayHours = 0.0f
        var totalUpcomingCount = 0

        for (i in 0..6) {
            val currentDate = today.plusDays(i.toLong())
            val dateStr = currentDate.format(DATE_FORMATTER)
            val dateLabel = if (i == 0) "Today" else currentDate.format(DISPLAY_FORMATTER)

            // Events due on currentDate
            val dayEvents = pendingEvents.filter { it.dueDate == dateStr }
            val dayPrepHours = dayEvents.map { it.estimatedPrepHours }.sum()
            val dayEventCount = dayEvents.size

            total7DayHours += dayPrepHours
            totalUpcomingCount += dayEventCount

            val isOverloaded = availableStudyHoursPerDay != null && dayPrepHours > availableStudyHoursPerDay

            dailyWorkloads.add(
                DailyWorkload(
                    date = dateStr,
                    dateLabel = dateLabel,
                    estimatedHours = dayPrepHours,
                    pendingEventCount = dayEventCount,
                    isOverloaded = isOverloaded
                )
            )
        }

        val overloadedDaysCount = dailyWorkloads.count { it.isOverloaded }
        val hasInsufficientData = availableStudyHoursPerDay == null

        val recentReportedStudyHours = if (recentCheckIns.isNotEmpty()) {
            recentCheckIns.map { it.studyHours }.average().toFloat()
        } else null

        return WorkloadAnalysisResult(
            dailyWorkloads = dailyWorkloads,
            total7DayPrepHours = total7DayHours,
            upcomingDeadlinesCount = totalUpcomingCount,
            overdueEventsCount = overdueEvents.size,
            availableStudyHoursPerDay = availableStudyHoursPerDay,
            overloadedDaysCount = overloadedDaysCount,
            hasInsufficientData = hasInsufficientData,
            recentAverageReportedStudyHours = recentReportedStudyHours
        )
    }
}
