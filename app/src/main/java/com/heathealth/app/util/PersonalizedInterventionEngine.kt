package com.heathealth.app.util

import com.heathealth.app.data.local.entity.AcademicEventEntity
import com.heathealth.app.data.local.entity.WellbeingEntryEntity
import com.heathealth.app.data.model.InterventionCategory
import com.heathealth.app.data.model.InterventionPriority
import com.heathealth.app.data.model.PersonalizedIntervention
import java.security.MessageDigest
import java.time.LocalDate
import java.time.format.DateTimeFormatter

object PersonalizedInterventionEngine {

    private val DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE

    fun generateInterventions(
        events: List<AcademicEventEntity>,
        checkIns: List<WellbeingEntryEntity>,
        riskAssessment: RiskAssessment?,
        conflicts: List<AcademicConflict>,
        trendAnalysis: TrendAnalysisResult?,
        today: LocalDate = LocalDate.now()
    ): List<PersonalizedIntervention> {
        val interventions = mutableListOf<PersonalizedIntervention>()
        val todayStr = today.format(DATE_FORMATTER)
        val pendingEvents = events.filter { !it.isCompleted }

        val next7DaysStr = (0..6).map { today.plusDays(it.toLong()).format(DATE_FORMATTER) }
        val upcomingEvents = pendingEvents.filter { it.dueDate in next7DaysStr }

        // 1. ACADEMIC PLANNING & MULTIPLE DEADLINES INTERVENTION
        val heavyPrepEvents = upcomingEvents.filter { it.estimatedPrepHours >= 4.0f || it.priority.equals("High", ignoreCase = true) }
        val hasClusteringConflict = conflicts.any { it.category == "Deadline Clustering" || it.category == "Overlapping Deadlines" }

        if (upcomingEvents.size >= 3 || hasClusteringConflict) {
            val priority = if (heavyPrepEvents.size >= 2 || hasClusteringConflict || (riskAssessment?.riskScore ?: 0) >= 50) InterventionPriority.HIGH else InterventionPriority.MEDIUM
            val reason = "Concentration of ${upcomingEvents.size} pending deadlines scheduled in the next 7 days."
            val fp = generateFingerprint("ACADEMIC_PLANNING", priority.name, reason, todayStr)

            interventions.add(
                PersonalizedIntervention(
                    id = "int_acad_cluster_${fp.take(8)}",
                    title = "Priority Matrix for Multiple Deadlines",
                    description = "Facing multiple approaching deadlines. Focus on nearest high-weight examination and project tasks first.",
                    category = InterventionCategory.ACADEMIC_PLANNING,
                    priority = priority,
                    reason = reason,
                    recommendedAction = "Create a priority list: dedicate morning hours to your highest-weight exam and chunk remaining tasks into 25-minute milestones.",
                    estimatedDurationMinutes = 45,
                    relatedAcademicEventIds = upcomingEvents.map { it.id },
                    createdAt = System.currentTimeMillis(),
                    fingerprint = fp
                )
            )
        } else if (heavyPrepEvents.isNotEmpty() || (riskAssessment != null && riskAssessment.riskScore >= 25)) {
            val topEvent = heavyPrepEvents.firstOrNull() ?: upcomingEvents.firstOrNull()
            val priority = if (heavyPrepEvents.size >= 2 || (riskAssessment?.riskScore ?: 0) >= 50) InterventionPriority.HIGH else InterventionPriority.MEDIUM
            val eventTitle = topEvent?.title ?: "Upcoming Deadlines"
            val reason = if (topEvent != null) "Major task '$eventTitle' due on ${topEvent.dueDate} requiring %.1fh preparation.".format(topEvent.estimatedPrepHours)
            else "Upcoming academic workload pressure detected in next 7 days."

            val fp = generateFingerprint("ACADEMIC_PLANNING", priority.name, reason, todayStr)

            interventions.add(
                PersonalizedIntervention(
                    id = "int_acad_${fp.take(8)}",
                    title = "Prioritize $eventTitle Preparation",
                    description = "Break heavy preparation into structured 25-minute Pomodoro focus blocks with 5-minute rest breaks.",
                    category = InterventionCategory.ACADEMIC_PLANNING,
                    priority = priority,
                    reason = reason,
                    recommendedAction = "Schedule 2 focused 25-minute study sessions today for ${topEvent?.subject ?: "your key subject"}.",
                    estimatedDurationMinutes = 50,
                    relatedAcademicEventIds = listOfNotNull(topEvent?.id),
                    createdAt = System.currentTimeMillis(),
                    fingerprint = fp
                )
            )
        }

        // 2. SLEEP AND RECOVERY INTERVENTION
        val recentSleepCheckIns = checkIns.take(7).filter { it.sleepHours > 0 }
        val avgSleep = if (recentSleepCheckIns.isNotEmpty()) recentSleepCheckIns.map { it.sleepHours }.average().toFloat() else null

        if ((avgSleep != null && avgSleep < 6.0f) || trendAnalysis?.sleepTrend?.direction == TrendDirection.DECREASING) {
            val priority = if (avgSleep != null && avgSleep < 5.0f) InterventionPriority.HIGH else InterventionPriority.MEDIUM
            val reason = "Recent sleep duration average (%.1f hrs) is below rest target during high workload.".format(avgSleep ?: 5.5f)
            val fp = generateFingerprint("SLEEP_RECOVERY", priority.name, reason, todayStr)

            interventions.add(
                PersonalizedIntervention(
                    id = "int_sleep_${fp.take(8)}",
                    title = "Protect Nightly Sleep Routine",
                    description = "Consistent 7-8 hours of sleep is vital for memory consolidation and exam performance.",
                    category = InterventionCategory.SLEEP_RECOVERY,
                    priority = priority,
                    reason = reason,
                    recommendedAction = "Set a firm study wrap-up deadline tonight at 10:30 PM to allow 7.5 hours of continuous rest.",
                    estimatedDurationMinutes = 15,
                    relatedAcademicEventIds = upcomingEvents.map { it.id },
                    createdAt = System.currentTimeMillis(),
                    fingerprint = fp
                )
            )
        }

        // 3. STRESS MANAGEMENT INTERVENTION
        val recentStressCheckIns = checkIns.take(7)
        val avgStress = if (recentStressCheckIns.isNotEmpty()) recentStressCheckIns.map { it.stressLevel }.average().toFloat() else null

        if ((avgStress != null && avgStress >= 6.5f) || trendAnalysis?.stressTrend?.direction == TrendDirection.INCREASING) {
            val priority = if (avgStress != null && avgStress >= 8.0f) InterventionPriority.HIGH else InterventionPriority.MEDIUM
            val reason = "Self-reported stress levels are elevated (%.1f/10) with upcoming academic deadlines.".format(avgStress ?: 7.0f)
            val fp = generateFingerprint("STRESS_MANAGEMENT", priority.name, reason, todayStr)

            interventions.add(
                PersonalizedIntervention(
                    id = "int_stress_${fp.take(8)}",
                    title = "Schedule Mindful Recovery Break",
                    description = "Take structured rest breaks and consider visiting campus quiet study lounges or academic guidance support.",
                    category = InterventionCategory.STRESS_MANAGEMENT,
                    priority = priority,
                    reason = reason,
                    recommendedAction = "Take a 10-minute relaxation walk or quiet break away from screens before starting your next task.",
                    estimatedDurationMinutes = 10,
                    relatedAcademicEventIds = upcomingEvents.map { it.id },
                    createdAt = System.currentTimeMillis(),
                    fingerprint = fp
                )
            )
        }

        // 4. ENERGY MANAGEMENT INTERVENTION
        val recentEnergyCheckIns = checkIns.take(7)
        val avgEnergy = if (recentEnergyCheckIns.isNotEmpty()) recentEnergyCheckIns.map { it.energyLevel }.average().toFloat() else null

        if ((avgEnergy != null && avgEnergy <= 4.0f) || trendAnalysis?.energyTrend?.direction == TrendDirection.DECREASING) {
            val priority = InterventionPriority.MEDIUM
            val reason = "Voluntary check-ins report lower energy levels (%.1f/10) during active preparation.".format(avgEnergy ?: 3.5f)
            val fp = generateFingerprint("ENERGY_MANAGEMENT", priority.name, reason, todayStr)

            interventions.add(
                PersonalizedIntervention(
                    id = "int_energy_${fp.take(8)}",
                    title = "Optimize Study Environment & Hydration",
                    description = "Low energy impairs problem-solving. Relocate study sessions to cool, well-ventilated campus locations.",
                    category = InterventionCategory.ENERGY_MANAGEMENT,
                    priority = priority,
                    reason = reason,
                    recommendedAction = "Move your study location to the central library AC reading hall and refill your water bottle.",
                    estimatedDurationMinutes = 20,
                    relatedAcademicEventIds = upcomingEvents.map { it.id },
                    createdAt = System.currentTimeMillis(),
                    fingerprint = fp
                )
            )
        }

        // 5. GENERAL WELL-BEING FALLBACK INTERVENTION (If no specific warnings active)
        if (interventions.isEmpty() && upcomingEvents.isNotEmpty()) {
            val reason = "Maintain balanced study pacing for upcoming ${upcomingEvents.size} deadlines."
            val fp = generateFingerprint("GENERAL_WELLBEING", "LOW", reason, todayStr)

            interventions.add(
                PersonalizedIntervention(
                    id = "int_well_${fp.take(8)}",
                    title = "Maintain Balanced Study Pacing",
                    description = "Your workload and well-being levels are currently balanced. Keep up regular daily check-ins.",
                    category = InterventionCategory.GENERAL_WELLBEING,
                    priority = InterventionPriority.LOW,
                    reason = reason,
                    recommendedAction = "Review your weekly task list and submit your daily voluntary check-in.",
                    estimatedDurationMinutes = 5,
                    relatedAcademicEventIds = upcomingEvents.map { it.id },
                    createdAt = System.currentTimeMillis(),
                    fingerprint = fp
                )
            )
        }

        return interventions
    }

    fun generateFingerprint(category: String, priority: String, reason: String, dateStr: String): String {
        val raw = "cat=$category;prio=$priority;reason=$reason;date=$dateStr"
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(raw.toByteArray(Charsets.UTF_8))
        return hashBytes.joinToString("") { "%02x".format(it) }
    }
}
