package com.heathealth.app.util

import com.heathealth.app.data.local.entity.AcademicEventEntity
import com.heathealth.app.data.local.entity.WellbeingEntryEntity
import java.time.LocalDate
import java.time.format.DateTimeFormatter

enum class WorkloadStatus {
    LIGHT,
    BALANCED,
    HEAVY,
    OVERLOADED
}

data class EventTypeWorkload(
    val eventType: String,
    val totalPrepHours: Float,
    val taskCount: Int
)

data class DailyWorkload(
    val date: String, // YYYY-MM-DD
    val dateLabel: String, // e.g. "Mon, Oct 14"
    val estimatedHours: Float,
    val pendingEventCount: Int,
    val isOverloaded: Boolean,
    val isBusyDay: Boolean = false,
    val busyReason: String? = null,
    val eventsOnDay: List<AcademicEventEntity> = emptyList()
)

data class WorkloadAnalysisResult(
    val dailyWorkloads: List<DailyWorkload>,
    val total7DayPrepHours: Float,
    val upcomingDeadlinesCount: Int,
    val overdueEventsCount: Int,
    val availableStudyHoursPerDay: Float?,
    val overloadedDaysCount: Int,
    val busyDaysCount: Int = 0,
    val hasInsufficientData: Boolean,
    val recentAverageReportedStudyHours: Float?,
    val overallWorkloadStatus: WorkloadStatus = WorkloadStatus.BALANCED,
    val categoryBreakdown: List<EventTypeWorkload> = emptyList(),
    val topWorkloadContributor: AcademicEventEntity? = null,
    val calculationExplanation: String = "Workload status is calculated by summing estimated preparation hours for pending academic deadlines over the upcoming 7 days and comparing against target daily study capacity."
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

        val next7DaysStr = (0..6).map { today.plusDays(it.toLong()).format(DATE_FORMATTER) }
        val eventsIn7Days = pendingEvents.filter { it.dueDate in next7DaysStr }

        for (i in 0..6) {
            val currentDate = today.plusDays(i.toLong())
            val dateStr = currentDate.format(DATE_FORMATTER)
            val dateLabel = if (i == 0) "Today" else currentDate.format(DISPLAY_FORMATTER)

            val dayEvents = pendingEvents.filter { it.dueDate == dateStr }
            val dayPrepHours = dayEvents.sumOf { it.estimatedPrepHours.toDouble() }.toFloat()
            val dayEventCount = dayEvents.size

            total7DayHours += dayPrepHours
            totalUpcomingCount += dayEventCount

            val isOverloaded = availableStudyHoursPerDay != null && dayPrepHours > availableStudyHoursPerDay
            val hasHighImpactEvent = dayEvents.any {
                it.priority.equals("High", ignoreCase = true) ||
                        it.eventType in listOf("Examination", "Laboratory Submission", "Project")
            }
            val isBusyDay = isOverloaded || dayEventCount >= 2 || (dayPrepHours >= 5.0f && hasHighImpactEvent)

            val busyReason = when {
                isOverloaded -> "Estimated prep (%.1fh) exceeds target daily capacity (%.1fh)".format(dayPrepHours, availableStudyHoursPerDay)
                dayEventCount >= 2 -> "%d deadlines scheduled on date totaling %.1fh prep".format(dayEventCount, dayPrepHours)
                hasHighImpactEvent -> {
                    val mainEvent = dayEvents.firstOrNull { it.eventType in listOf("Examination", "Laboratory Submission", "Project") } ?: dayEvents.firstOrNull()
                    "High-impact ${mainEvent?.eventType ?: "task"} '${mainEvent?.title}' due requiring %.1fh prep".format(mainEvent?.estimatedPrepHours ?: 0f)
                }
                dayPrepHours > 0f -> "High preparation demand (%.1fh prep hours)".format(dayPrepHours)
                else -> null
            }

            dailyWorkloads.add(
                DailyWorkload(
                    date = dateStr,
                    dateLabel = dateLabel,
                    estimatedHours = dayPrepHours,
                    pendingEventCount = dayEventCount,
                    isOverloaded = isOverloaded,
                    isBusyDay = isBusyDay,
                    busyReason = busyReason,
                    eventsOnDay = dayEvents
                )
            )
        }

        val overloadedDaysCount = dailyWorkloads.count { it.isOverloaded }
        val busyDaysCount = dailyWorkloads.count { it.isBusyDay }
        val hasInsufficientData = availableStudyHoursPerDay == null

        val recentReportedStudyHours = if (recentCheckIns.isNotEmpty()) {
            recentCheckIns.map { it.studyHours }.average().toFloat()
        } else null

        val overallWorkloadStatus = when {
            overdueEvents.isNotEmpty() || overloadedDaysCount >= 2 || total7DayHours >= 20.0f -> WorkloadStatus.OVERLOADED
            overloadedDaysCount >= 1 || total7DayHours >= 12.0f -> WorkloadStatus.HEAVY
            total7DayHours >= 4.0f || totalUpcomingCount >= 2 -> WorkloadStatus.BALANCED
            else -> WorkloadStatus.LIGHT
        }

        // Category Breakdown
        val categoryBreakdown = eventsIn7Days.groupBy { it.eventType.trim() }
            .map { (cat, catEvents) ->
                EventTypeWorkload(
                    eventType = if (cat.isBlank()) "Other" else cat,
                    totalPrepHours = catEvents.sumOf { it.estimatedPrepHours.toDouble() }.toFloat(),
                    taskCount = catEvents.size
                )
            }.sortedByDescending { it.totalPrepHours }

        // Top Workload Contributor
        val topWorkloadContributor = eventsIn7Days.maxByOrNull { it.estimatedPrepHours }

        val explanation = "Workload status ($overallWorkloadStatus) is calculated by analyzing estimated preparation hours for ${totalUpcomingCount} pending tasks over the upcoming 7 days (Total: %.1fh prep). Target daily capacity: %s.".format(
            total7DayHours,
            if (availableStudyHoursPerDay != null) "%.1fh/day".format(availableStudyHoursPerDay) else "Not set"
        )

        return WorkloadAnalysisResult(
            dailyWorkloads = dailyWorkloads,
            total7DayPrepHours = total7DayHours,
            upcomingDeadlinesCount = totalUpcomingCount,
            overdueEventsCount = overdueEvents.size,
            availableStudyHoursPerDay = availableStudyHoursPerDay,
            overloadedDaysCount = overloadedDaysCount,
            busyDaysCount = busyDaysCount,
            hasInsufficientData = hasInsufficientData,
            recentAverageReportedStudyHours = recentReportedStudyHours,
            overallWorkloadStatus = overallWorkloadStatus,
            categoryBreakdown = categoryBreakdown,
            topWorkloadContributor = topWorkloadContributor,
            calculationExplanation = explanation
        )
    }
}
