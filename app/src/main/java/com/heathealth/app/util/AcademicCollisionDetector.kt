package com.heathealth.app.util

import com.heathealth.app.data.local.entity.AcademicEventEntity
import com.heathealth.app.data.local.entity.WellbeingEntryEntity
import java.time.LocalDate
import java.time.format.DateTimeFormatter

enum class ConflictSeverity {
    LOW,
    MODERATE,
    HIGH
}

data class AcademicConflict(
    val id: String,
    val title: String,
    val category: String,
    val severity: ConflictSeverity,
    val explanation: String,
    val contributingFactors: List<String>,
    val relevantEvents: List<AcademicEventEntity>,
    val wellBeingFactors: List<String> = emptyList(),
    val suggestedActions: List<String>
)

object AcademicCollisionDetector {

    private val DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE

    /**
     * Evaluates academic deadlines and voluntary well-being check-ins for collision risks.
     * Note: Thresholds are prototype evaluation metrics and NOT clinically validated medical diagnostics.
     */
    fun detectConflicts(
        events: List<AcademicEventEntity>,
        recentCheckIns: List<WellbeingEntryEntity>,
        availableStudyHoursPerDay: Float? = null,
        today: LocalDate = LocalDate.now()
    ): List<AcademicConflict> {
        val pendingEvents = events.filter { !it.isCompleted }
        val conflicts = mutableListOf<AcademicConflict>()

        if (pendingEvents.isEmpty() && recentCheckIns.isEmpty()) {
            return conflicts
        }

        val next7DaysStr = (0..6).map { today.plusDays(it.toLong()).format(DATE_FORMATTER) }
        val eventsInNext7Days = pendingEvents.filter { it.dueDate in next7DaysStr }

        // 1. Deadline Clustering & Overlapping Deadlines Rule
        val eventsByDate = eventsInNext7Days.groupBy { it.dueDate }

        eventsByDate.forEach { (date, dayEvents) ->
            val highPriorityCount = dayEvents.count {
                it.priority.equals("High", ignoreCase = true) ||
                        it.eventType in listOf("Examination", "Project", "Laboratory Submission")
            }
            if (dayEvents.size >= 3 || highPriorityCount >= 2) {
                val factors = mutableListOf<String>()
                factors.add("${dayEvents.size} academic deadlines scheduled on $date")
                if (highPriorityCount > 0) {
                    factors.add("$highPriorityCount high-priority, examination, or lab tasks on same day")
                }

                val severity = if (dayEvents.size >= 4 || highPriorityCount >= 3) ConflictSeverity.HIGH else ConflictSeverity.MODERATE

                conflicts.add(
                    AcademicConflict(
                        id = "cluster_$date",
                        title = "Deadline Clustering on $date",
                        category = "Deadline Clustering",
                        severity = severity,
                        explanation = "Concentration of multiple major deadlines on $date creates an academic bottleneck.",
                        contributingFactors = factors,
                        relevantEvents = dayEvents,
                        wellBeingFactors = emptyList(),
                        suggestedActions = listOf(
                            "Start preparation early for ${dayEvents.firstOrNull()?.title ?: "upcoming tasks"}",
                            "Break down large assignments into smaller daily milestones",
                            "Request an extension if multiple exam schedules conflict"
                        )
                    )
                )
            }
        }

        // 48-Hour Rolling Window Overlap Check (if not already captured by single day cluster)
        for (i in 0..5) {
            val d1Str = today.plusDays(i.toLong()).format(DATE_FORMATTER)
            val d2Str = today.plusDays(i + 1L).format(DATE_FORMATTER)
            val windowEvents = pendingEvents.filter { it.dueDate == d1Str || it.dueDate == d2Str }
            val windowHighPriority = windowEvents.count {
                it.priority.equals("High", ignoreCase = true) ||
                        it.eventType in listOf("Examination", "Project", "Laboratory Submission")
            }

            if (windowEvents.size >= 4 && conflicts.none { it.id.startsWith("cluster_") && (it.id.contains(d1Str) || it.id.contains(d2Str)) }) {
                conflicts.add(
                    AcademicConflict(
                        id = "overlap_${d1Str}_$d2Str",
                        title = "Overlapping Deadlines ($d1Str – $d2Str)",
                        category = "Overlapping Deadlines",
                        severity = if (windowHighPriority >= 3) ConflictSeverity.HIGH else ConflictSeverity.MODERATE,
                        explanation = "A tight 48-hour window between $d1Str and $d2Str contains ${windowEvents.size} pending deadlines.",
                        contributingFactors = listOf(
                            "${windowEvents.size} deadlines within a 48-hour period",
                            "$windowHighPriority high-priority tasks, exams, or lab submissions"
                        ),
                        relevantEvents = windowEvents,
                        wellBeingFactors = emptyList(),
                        suggestedActions = listOf(
                            "Create a structured study timetable covering both days",
                            "Complete lighter tasks early to free up time for exams/labs"
                        )
                    )
                )
            }
        }

        // 2. Workload Overload Rule
        if (availableStudyHoursPerDay != null && availableStudyHoursPerDay > 0) {
            next7DaysStr.forEach { date ->
                val dayEvents = pendingEvents.filter { it.dueDate == date }
                val totalPrepHours = dayEvents.sumOf { it.estimatedPrepHours.toDouble() }.toFloat()

                if (totalPrepHours > availableStudyHoursPerDay) {
                    val excessHours = totalPrepHours - availableStudyHoursPerDay
                    val severity = if (excessHours >= 4.0f) ConflictSeverity.HIGH else ConflictSeverity.MODERATE

                    conflicts.add(
                        AcademicConflict(
                            id = "overload_$date",
                            title = "Estimated Workload Overload ($date)",
                            category = "Workload Overload",
                            severity = severity,
                            explanation = "Estimated prep workload (%.1f hrs) exceeds your target available study time (%.1f hrs) by %.1f hrs.".format(totalPrepHours, availableStudyHoursPerDay, excessHours),
                            contributingFactors = listOf(
                                "Total estimated prep: %.1f hours".format(totalPrepHours),
                                "Available study capacity: %.1f hours/day".format(availableStudyHoursPerDay),
                                "Exceeds daily capacity by %.1f hours".format(excessHours)
                            ),
                            relevantEvents = dayEvents,
                            wellBeingFactors = emptyList(),
                            suggestedActions = listOf(
                                "Shift early prep work to preceding lighter days",
                                "Prioritize high-impact exam or project tasks first",
                                "Adjust estimated prep hours or seek study group collaboration"
                            )
                        )
                    )
                }
            }
        }

        // 3. Heavy Academic Period Rule
        val total7DayPrepHours = eventsInNext7Days.sumOf { it.estimatedPrepHours.toDouble() }.toFloat()
        if (eventsInNext7Days.size >= 4 && total7DayPrepHours >= 15.0f && conflicts.none { it.category == "Heavy Academic Period" }) {
            conflicts.add(
                AcademicConflict(
                    id = "heavy_academic_period",
                    title = "Heavy Academic Load Period",
                    category = "Heavy Academic Period",
                    severity = if (total7DayPrepHours >= 22.0f) ConflictSeverity.HIGH else ConflictSeverity.MODERATE,
                    explanation = "Facing a high-density academic week with ${eventsInNext7Days.size} upcoming deadlines totaling %.1f prep hours.".format(total7DayPrepHours),
                    contributingFactors = listOf(
                        "${eventsInNext7Days.size} upcoming deadlines in the next 7 days",
                        "Total 7-day preparation demand: %.1f hours".format(total7DayPrepHours)
                    ),
                    relevantEvents = eventsInNext7Days,
                    wellBeingFactors = emptyList(),
                    suggestedActions = listOf(
                        "Pace your studying with structured daily prep goals",
                        "Avoid leaving major project milestones for the final night",
                        "Plan mandatory recovery breaks between study blocks"
                    )
                )
            )
        }

        // 4. Well-Being Collision Rules (Sleep, Stress, Energy, Compound Risk)
        // ONLY evaluate if student voluntarily submitted recent check-ins (prevents false warnings)
        if (recentCheckIns.isNotEmpty()) {
            val validSleepEntries = recentCheckIns.filter { it.sleepHours > 0 }
            val avgSleep = if (validSleepEntries.isNotEmpty()) validSleepEntries.map { it.sleepHours }.average().toFloat() else null
            val avgStress = recentCheckIns.map { it.stressLevel }.average().toFloat()
            val avgEnergy = recentCheckIns.map { it.energyLevel }.average().toFloat()
            val avgBreak = recentCheckIns.map { it.breakMinutes }.average().toFloat()

            val hasCompoundRisk = avgSleep != null && avgSleep < 6.0f && avgStress >= 7.0f && total7DayPrepHours >= 8.0f

            if (hasCompoundRisk) {
                conflicts.add(
                    AcademicConflict(
                        id = "compound_risk",
                        title = "Compound Well-Being & Academic Risk",
                        category = "Compound Risk",
                        severity = ConflictSeverity.HIGH,
                        explanation = "High-risk collision: Inadequate sleep (%.1f hrs/night) and high stress (%.1f/10) combined with heavy academic demand (%.1f prep hrs).".format(avgSleep, avgStress, total7DayPrepHours),
                        contributingFactors = listOf(
                            "Upcoming 7-day academic workload: %.1f prep hours across ${eventsInNext7Days.size} deadlines".format(total7DayPrepHours)
                        ),
                        relevantEvents = eventsInNext7Days,
                        wellBeingFactors = listOf(
                            "Average sleep deficit: %.1f hrs/night (Below 7-8h target)".format(avgSleep),
                            "Elevated stress level: %.1f/10".format(avgStress)
                        ),
                        suggestedActions = listOf(
                            "Prioritize immediate rest before attempting further high-intensity studying",
                            "Consult campus academic counseling or course instructors for deadline flexibility",
                            "Focus strictly on high-priority tasks and defer minor activities"
                        )
                    )
                )
            } else {
                // Sleep Deprivation + Academic Pressure
                if (avgSleep != null && avgSleep < 6.0f && total7DayPrepHours >= 5.0f) {
                    conflicts.add(
                        AcademicConflict(
                            id = "sleep_deprivation",
                            title = "Sleep Deficit & Academic Load Collision",
                            category = "Sleep Deprivation",
                            severity = if (avgSleep < 5.0f && total7DayPrepHours >= 10.0f) ConflictSeverity.HIGH else ConflictSeverity.MODERATE,
                            explanation = "Self-reported average sleep (%.1f hrs) is below recommended rest levels while facing %.1f hrs of upcoming academic prep.".format(avgSleep, total7DayPrepHours),
                            contributingFactors = listOf(
                                "Upcoming 7-day academic workload: %.1f prep hours".format(total7DayPrepHours)
                            ),
                            relevantEvents = eventsInNext7Days,
                            wellBeingFactors = listOf(
                                "Self-reported sleep average: %.1f hrs/night (Target: 7-8 hrs)".format(avgSleep)
                            ),
                            suggestedActions = listOf(
                                "Prioritize a 7-8 hour sleep schedule to maintain cognitive retention",
                                "Avoid late-night cramming right before examinations",
                                "Schedule short 20-minute power naps if feeling exhausted"
                            )
                        )
                    )
                }

                // High Self-Reported Stress + Heavy Workload
                if (avgStress >= 7.0f && eventsInNext7Days.isNotEmpty()) {
                    conflicts.add(
                        AcademicConflict(
                            id = "high_stress",
                            title = "Elevated Stress & Upcoming Deadlines",
                            category = "Stress & Fatigue",
                            severity = if (avgStress >= 8.5f || eventsInNext7Days.size >= 4) ConflictSeverity.HIGH else ConflictSeverity.MODERATE,
                            explanation = "Voluntary check-ins indicate elevated self-reported stress (%.1f/10) with ${eventsInNext7Days.size} upcoming academic deadlines.".format(avgStress),
                            contributingFactors = listOf(
                                "${eventsInNext7Days.size} pending deadlines in the next 7 days"
                            ),
                            relevantEvents = eventsInNext7Days,
                            wellBeingFactors = listOf(
                                "Self-reported stress level: %.1f/10 (High stress range)".format(avgStress)
                            ),
                            suggestedActions = listOf(
                                "Integrate regular 10-15 minute rest breaks during study sessions",
                                "Reach out to campus academic advisors or peer study support",
                                "Engage in light physical walking or hydration breaks"
                            )
                        )
                    )
                }

                // Low Energy + High Workload / Low Recovery
                if (avgEnergy <= 4.0f && avgBreak < 30.0f && total7DayPrepHours >= 4.0f) {
                    conflicts.add(
                        AcademicConflict(
                            id = "low_energy_recovery",
                            title = "Low Energy & Insufficient Study Recovery",
                            category = "Recovery Deficit",
                            severity = ConflictSeverity.MODERATE,
                            explanation = "Self-reported energy levels are low (%.1f/10) with limited reported break periods (%.0f mins/day).".format(avgEnergy, avgBreak),
                            contributingFactors = listOf(
                                "Pending academic workload: %.1f prep hours".format(total7DayPrepHours)
                            ),
                            relevantEvents = eventsInNext7Days,
                            wellBeingFactors = listOf(
                                "Self-reported energy level: %.1f/10".format(avgEnergy),
                                "Reported daily break duration: %.0f minutes/day".format(avgBreak)
                            ),
                            suggestedActions = listOf(
                                "Schedule structured Pomodoro breaks (50 mins study / 10 mins break)",
                                "Ensure adequate fluid and hydration intake",
                                "Move study location to a quiet, air-conditioned campus space"
                            )
                        )
                    )
                }
            }
        }

        return conflicts
    }
}
