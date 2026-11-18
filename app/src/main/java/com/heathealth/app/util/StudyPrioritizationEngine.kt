package com.heathealth.app.util

import com.heathealth.app.data.local.entity.AcademicEventEntity
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

data class PrioritizedTask(
    val event: AcademicEventEntity,
    val priorityRank: Int, // 1 is highest priority
    val urgencyScore: Int, // 0 - 100
    val daysRemaining: Long,
    val isUrgent: Boolean,
    val recommendation: String
)

data class StudyPlannerSummary(
    val prioritizedTasks: List<PrioritizedTask>,
    val totalPendingPrepHours: Float,
    val highestPriorityTask: PrioritizedTask?,
    val overloadedDays: List<DailyWorkload>,
    val pacingAdvice: String
)

object StudyPrioritizationEngine {

    private val DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE

    fun analyzeAndPrioritize(
        events: List<AcademicEventEntity>,
        availableStudyHoursPerDay: Float? = null,
        today: LocalDate = LocalDate.now()
    ): StudyPlannerSummary {
        val pendingEvents = events.filter { !it.isCompleted }

        val workloadAnalysis = WorkloadAnalysisEngine.analyzeWorkload(
            events = events,
            recentCheckIns = emptyList(),
            availableStudyHoursPerDay = availableStudyHoursPerDay,
            today = today
        )

        val rankedTasks = pendingEvents.map { event ->
            val dueDate = try {
                LocalDate.parse(event.dueDate, DATE_FORMATTER)
            } catch (e: Exception) {
                today.plusDays(7)
            }

            val daysRemaining = ChronoUnit.DAYS.between(today, dueDate)

            // Urgency scoring calculation
            var score = 0
            when {
                daysRemaining <= 0 -> score += 50 // Overdue or due today
                daysRemaining == 1L -> score += 40
                daysRemaining <= 3L -> score += 30
                daysRemaining <= 7L -> score += 15
                else -> score += 5
            }

            when (event.priority.lowercase()) {
                "high" -> score += 30
                "medium" -> score += 15
                "low" -> score += 5
            }

            when (event.eventType.lowercase()) {
                "examination" -> score += 20
                "project" -> score += 15
                "presentation" -> score += 10
                else -> score += 5
            }

            score = score.coerceIn(0, 100)
            val isUrgent = daysRemaining <= 2 || score >= 60

            val rec = when {
                daysRemaining <= 0 -> "Immediate action required: Deadline is today or overdue."
                daysRemaining <= 2 -> "Urgent: Dedicate primary study focus today to this task."
                score >= 50 -> "High priority: Begin initial preparation in 25-minute blocks."
                else -> "Moderate priority: Schedule preparation across upcoming open study slots."
            }

            PrioritizedTask(
                event = event,
                priorityRank = 0, // Will be set after sorting
                urgencyScore = score,
                daysRemaining = daysRemaining,
                isUrgent = isUrgent,
                recommendation = rec
            )
        }.sortedWith(
            compareByDescending<PrioritizedTask> { it.urgencyScore }
                .thenBy { it.daysRemaining }
                .thenByDescending { it.event.estimatedPrepHours }
        ).mapIndexed { index, task ->
            task.copy(priorityRank = index + 1)
        }

        val totalPrepHours = pendingEvents.sumOf { it.estimatedPrepHours.toDouble() }.toFloat()
        val topTask = rankedTasks.firstOrNull()
        val overloadedDays = workloadAnalysis.dailyWorkloads.filter { it.isOverloaded }

        val pacingAdvice = when {
            rankedTasks.isEmpty() -> "No pending academic deadlines. Use open study hours for general revision or rest."
            overloadedDays.isNotEmpty() -> "Workload exceeds daily capacity on ${overloadedDays.size} days. Shift preparation early for ${topTask?.event?.title ?: "upcoming exams"}."
            topTask != null && topTask.isUrgent -> "Urgent focus: Allocate your first study block today to '${topTask.event.title}' (Due in ${topTask.daysRemaining} days)."
            else -> "Steady preparation: Distribute estimated prep hours evenly over available study days."
        }

        return StudyPlannerSummary(
            prioritizedTasks = rankedTasks,
            totalPendingPrepHours = totalPrepHours,
            highestPriorityTask = topTask,
            overloadedDays = overloadedDays,
            pacingAdvice = pacingAdvice
        )
    }
}
