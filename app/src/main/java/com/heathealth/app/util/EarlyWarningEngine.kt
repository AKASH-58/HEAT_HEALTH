package com.heathealth.app.util

import com.heathealth.app.data.local.entity.AcademicEventEntity
import com.heathealth.app.data.local.entity.WellbeingEntryEntity
import java.security.MessageDigest
import java.time.LocalDate
import java.time.format.DateTimeFormatter

enum class EarlyWarningRiskLevel {
    LOW,
    MODERATE,
    HIGH,
    INSUFFICIENT_DATA
}

data class FactorContribution(
    val categoryName: String,
    val points: Int,
    val maxPoints: Int,
    val statusText: String
)

data class RiskAssessment(
    val assessmentId: String,
    val riskLevel: EarlyWarningRiskLevel,
    val riskScore: Int, // 0 - 100
    val assessmentTimestamp: Long = System.currentTimeMillis(),
    val contributingFactors: List<String>,
    val factorContributions: List<FactorContribution> = emptyList(),
    val explanation: String,
    val recommendations: List<String>,
    val dataCompleteness: Float, // 0.0 to 1.0
    val checkInsCount: Int = 0,
    val relatedAcademicEventIds: List<String>,
    val isWorkloadOnlyAssessment: Boolean = false
)

object EarlyWarningEngine {

    private val DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE

    fun evaluateEarlyWarning(
        events: List<AcademicEventEntity>,
        checkIns: List<WellbeingEntryEntity>,
        availableStudyHoursPerDay: Float? = null,
        today: LocalDate = LocalDate.now()
    ): Pair<RiskAssessment, List<AcademicConflict>> {
        val pendingEvents = events.filter { !it.isCompleted }
        val workloadAnalysis = WorkloadAnalysisEngine.analyzeWorkload(events, checkIns, availableStudyHoursPerDay, today)
        val conflicts = AcademicCollisionDetector.detectConflicts(events, checkIns, availableStudyHoursPerDay, today)
        val trendAnalysis = StudentTrendAnalyzer.analyzeTrends(events, checkIns, today)

        val currentWindowDates = (0..6).map { today.minusDays(it.toLong()).format(DATE_FORMATTER) }.toSet()
        val currentCheckIns = checkIns.filter { it.date in currentWindowDates }
        val hasSufficientWellbeingData = currentCheckIns.size >= 2

        // Check for INSUFFICIENT_DATA condition: NO academic deadlines AND insufficient check-ins
        if (pendingEvents.isEmpty() && !hasSufficientWellbeingData) {
            val insufficientAssessment = RiskAssessment(
                assessmentId = "eval_${System.currentTimeMillis()}",
                riskLevel = EarlyWarningRiskLevel.INSUFFICIENT_DATA,
                riskScore = 0,
                contributingFactors = listOf("Fewer than 2 voluntary check-ins and no pending academic events recorded."),
                factorContributions = emptyList(),
                explanation = "Not enough academic or well-being information recorded yet to generate a reliable early warning assessment.",
                recommendations = listOf(
                    "Submit regular voluntary daily check-ins to enable early warning tracking.",
                    "Add your upcoming academic assignments and examination dates."
                ),
                dataCompleteness = (currentCheckIns.size / 7.0f).coerceIn(0.0f, 1.0f),
                checkInsCount = currentCheckIns.size,
                relatedAcademicEventIds = emptyList(),
                isWorkloadOnlyAssessment = false
            )
            return Pair(insufficientAssessment, conflicts)
        }

        var workloadPoints = 0
        var sleepPoints = 0
        var stressPoints = 0
        var energyPoints = 0
        var combinedPoints = 0

        val factors = mutableListOf<String>()
        val relatedEventIds = mutableListOf<String>()

        // 1. Academic Workload Scoring (0 - 30 points)
        if (workloadAnalysis.total7DayPrepHours >= 20.0f) {
            workloadPoints += 15
            factors.add("High 7-day academic workload (%.1f prep hours due)".format(workloadAnalysis.total7DayPrepHours))
        } else if (workloadAnalysis.total7DayPrepHours >= 10.0f) {
            workloadPoints += 8
            factors.add("Moderate 7-day academic workload (%.1f prep hours due)".format(workloadAnalysis.total7DayPrepHours))
        }

        if (workloadAnalysis.overloadedDaysCount >= 2) {
            workloadPoints += 10
            factors.add("Workload exceeds daily capacity on ${workloadAnalysis.overloadedDaysCount} days")
        } else if (workloadAnalysis.overloadedDaysCount == 1) {
            workloadPoints += 5
            factors.add("Workload exceeds daily capacity on 1 day")
        }

        if (workloadAnalysis.overdueEventsCount > 0) {
            workloadPoints += 5
            factors.add("${workloadAnalysis.overdueEventsCount} overdue academic tasks")
        }

        if (trendAnalysis.workloadTrend.direction == TrendDirection.INCREASING) {
            workloadPoints += 5
            factors.add("Increasing academic workload compared to previous week")
        }

        workloadPoints = workloadPoints.coerceAtMost(30)

        // 2. Sleep Pattern Scoring (0 - 25 points) - ONLY scored if sleep data exists
        val sleepEntries = currentCheckIns.filter { it.sleepHours > 0 }
        if (sleepEntries.isNotEmpty()) {
            val avgSleep = sleepEntries.map { it.sleepHours }.average().toFloat()
            if (avgSleep < 5.0f) {
                sleepPoints += 20
                factors.add("Self-reported sleep average is short (%.1f hrs/night)".format(avgSleep))
            } else if (avgSleep < 6.5f) {
                sleepPoints += 12
                factors.add("Self-reported sleep average is below target (%.1f hrs/night)".format(avgSleep))
            }

            if (trendAnalysis.sleepTrend.direction == TrendDirection.DECREASING) {
                sleepPoints += 5
                factors.add("Declining sleep duration trend over recent check-ins")
            }
        }
        sleepPoints = sleepPoints.coerceAtMost(25)

        // 3. Stress Pattern Scoring (0 - 20 points) - ONLY scored if stress data exists
        if (currentCheckIns.isNotEmpty()) {
            val avgStress = currentCheckIns.map { it.stressLevel }.average().toFloat()
            if (avgStress >= 8.0f) {
                stressPoints += 15
                factors.add("Persistent elevated self-reported stress (%.1f/10)".format(avgStress))
            } else if (avgStress >= 6.5f) {
                stressPoints += 8
                factors.add("Elevated self-reported stress (%.1f/10)".format(avgStress))
            }

            if (trendAnalysis.stressTrend.direction == TrendDirection.INCREASING) {
                stressPoints += 5
                factors.add("Rising stress level trend over recent check-ins")
            }
        }
        stressPoints = stressPoints.coerceAtMost(20)

        // 4. Energy Pattern Scoring (0 - 15 points) - ONLY scored if energy data exists
        if (currentCheckIns.isNotEmpty()) {
            val avgEnergy = currentCheckIns.map { it.energyLevel }.average().toFloat()
            if (avgEnergy <= 3.5f) {
                energyPoints += 10
                factors.add("Persistently low self-reported energy levels (%.1f/10)".format(avgEnergy))
            } else if (avgEnergy <= 5.0f) {
                energyPoints += 5
                factors.add("Below-average self-reported energy levels (%.1f/10)".format(avgEnergy))
            }

            if (trendAnalysis.energyTrend.direction == TrendDirection.DECREASING) {
                energyPoints += 5
                factors.add("Declining energy level trend")
            }
        }
        energyPoints = energyPoints.coerceAtMost(15)

        // 5. Combined Risk Indicators Scoring (0 - 10 points) - ONLY awarded if BOTH workload & wellbeing data exist
        if (hasSufficientWellbeingData) {
            if (sleepPoints >= 10 && workloadPoints >= 10) {
                combinedPoints += 5
                factors.add("Combined impact: High academic workload coupled with short sleep duration")
            }
            if (stressPoints >= 8 && energyPoints >= 5) {
                combinedPoints += 5
                factors.add("Combined impact: Elevated stress coupled with low energy levels")
            }
        }
        combinedPoints = combinedPoints.coerceAtMost(10)

        // Calculate Total Score (0 - 100)
        val totalScore = (workloadPoints + sleepPoints + stressPoints + energyPoints + combinedPoints).coerceIn(0, 100)

        // Classification
        val riskLevel = when {
            totalScore >= 50 -> EarlyWarningRiskLevel.HIGH
            totalScore >= 25 -> EarlyWarningRiskLevel.MODERATE
            else -> EarlyWarningRiskLevel.LOW
        }

        // Collect related event IDs
        val next7DaysStr = (0..6).map { today.plusDays(it.toLong()).format(DATE_FORMATTER) }
        pendingEvents.filter { it.dueDate in next7DaysStr }.forEach { relatedEventIds.add(it.id) }

        val isWorkloadOnly = !hasSufficientWellbeingData

        val factorContributions = listOf(
            FactorContribution(
                categoryName = "Academic Workload",
                points = workloadPoints,
                maxPoints = 30,
                statusText = if (workloadPoints >= 15) "High Load" else if (workloadPoints >= 8) "Moderate Load" else "Low Load"
            ),
            FactorContribution(
                categoryName = "Sleep Pattern",
                points = sleepPoints,
                maxPoints = 25,
                statusText = if (sleepEntries.isEmpty()) "No Check-ins" else if (sleepPoints >= 15) "Short Sleep" else "Normal Sleep"
            ),
            FactorContribution(
                categoryName = "Stress Level",
                points = stressPoints,
                maxPoints = 20,
                statusText = if (currentCheckIns.isEmpty()) "No Check-ins" else if (stressPoints >= 12) "Elevated Stress" else "Normal Stress"
            ),
            FactorContribution(
                categoryName = "Energy Level",
                points = energyPoints,
                maxPoints = 15,
                statusText = if (currentCheckIns.isEmpty()) "No Check-ins" else if (energyPoints >= 8) "Low Energy" else "Optimal Energy"
            ),
            FactorContribution(
                categoryName = "Combined Strain",
                points = combinedPoints,
                maxPoints = 10,
                statusText = if (combinedPoints > 0) "Multi-Factor Strain" else "Balanced"
            )
        )

        // Generate Explanation
        val explanation = when (riskLevel) {
            EarlyWarningRiskLevel.HIGH -> {
                if (isWorkloadOnly) "High academic preparation workload identified across upcoming deadlines (Workload-only assessment)."
                else "Multiple concerning workload and well-being indicators identified. High academic prep is coinciding with reduced sleep or elevated stress."
            }
            EarlyWarningRiskLevel.MODERATE -> {
                if (isWorkloadOnly) "Potential workload pressure identified across upcoming academic deadlines."
                else "Potential workload or recovery pressure identified across academic deadlines and recent voluntary check-ins."
            }
            EarlyWarningRiskLevel.LOW -> {
                if (isWorkloadOnly) "Academic preparation workload is currently within manageable limits."
                else "Academic workload and self-reported well-being indicators are currently balanced within healthy prototype limits."
            }
            EarlyWarningRiskLevel.INSUFFICIENT_DATA -> "Insufficient data available."
        }

        // Generate Recommendations
        val recommendations = EarlyWarningRecommendationEngine.generateRecommendations(
            factors = factors,
            workloadTrend = trendAnalysis.workloadTrend,
            sleepTrend = trendAnalysis.sleepTrend,
            stressTrend = trendAnalysis.stressTrend,
            energyTrend = trendAnalysis.energyTrend
        )

        val completeness = (currentCheckIns.size / 7.0f).coerceIn(0.0f, 1.0f)

        val assessment = RiskAssessment(
            assessmentId = "eval_${System.currentTimeMillis()}",
            riskLevel = riskLevel,
            riskScore = totalScore,
            assessmentTimestamp = System.currentTimeMillis(),
            contributingFactors = factors.distinct(),
            factorContributions = factorContributions,
            explanation = explanation,
            recommendations = recommendations,
            dataCompleteness = completeness,
            checkInsCount = currentCheckIns.size,
            relatedAcademicEventIds = relatedEventIds.distinct(),
            isWorkloadOnlyAssessment = isWorkloadOnly
        )

        return Pair(assessment, conflicts)
    }

    /**
     * SHA-256 fingerprint generation based on category, risk level, sorted factors, and date.
     */
    fun generateFingerprint(category: String, riskLevel: String, factors: List<String>, dateStr: String): String {
        val sortedFactors = factors.map { it.trim() }.sorted().joinToString("|")
        val rawInput = "category=$category;riskLevel=$riskLevel;date=$dateStr;factors=$sortedFactors"
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(rawInput.toByteArray(Charsets.UTF_8))
        return hashBytes.joinToString("") { "%02x".format(it) }
    }
}
