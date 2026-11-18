package com.heathealth.app.util

import com.heathealth.app.data.local.entity.AcademicEventEntity
import com.heathealth.app.data.local.entity.WellbeingEntryEntity
import java.time.LocalDate
import java.time.format.DateTimeFormatter

enum class TrendDirection {
    INCREASING,
    DECREASING,
    STABLE,
    INSUFFICIENT_DATA
}

data class MetricTrend(
    val metricName: String,
    val currentValue: Float?,
    val previousValue: Float?,
    val direction: TrendDirection,
    val percentageChange: Float?,
    val interpretation: String
)

data class TrendAnalysisResult(
    val workloadTrend: MetricTrend,
    val sleepTrend: MetricTrend,
    val stressTrend: MetricTrend,
    val energyTrend: MetricTrend,
    val overallSummary: String,
    val dataCompletenessRatio: Float
)

object StudentTrendAnalyzer {

    private val DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE

    fun analyzeTrends(
        events: List<AcademicEventEntity>,
        checkIns: List<WellbeingEntryEntity>,
        today: LocalDate = LocalDate.now()
    ): TrendAnalysisResult {
        // Explicit 7-day date ranges
        val currentStartDate = today.minusDays(6)
        val currentEndDate = today

        val previousStartDate = today.minusDays(13)
        val previousEndDate = today.minusDays(7)

        val currentWindowDates = (0..6).map { today.minusDays(it.toLong()).format(DATE_FORMATTER) }.toSet()
        val previousWindowDates = (7..13).map { today.minusDays(it.toLong()).format(DATE_FORMATTER) }.toSet()

        // 1. Workload Calculations for explicit date windows
        val pendingEvents = events.filter { !it.isCompleted }
        val currentWorkloadEvents = pendingEvents.filter { it.dueDate in currentWindowDates }
        val previousWorkloadEvents = pendingEvents.filter { it.dueDate in previousWindowDates }

        val currentWorkloadHours = currentWorkloadEvents.sumOf { it.estimatedPrepHours.toDouble() }.toFloat()
        val previousWorkloadHours = previousWorkloadEvents.sumOf { it.estimatedPrepHours.toDouble() }.toFloat()

        val hasWorkloadData = currentWorkloadEvents.isNotEmpty() || previousWorkloadEvents.isNotEmpty()

        val workloadTrend = if (hasWorkloadData) {
            calculateMetricTrend(
                metricName = "Workload",
                currentVal = currentWorkloadHours,
                previousVal = previousWorkloadHours,
                isHigherBetter = false
            )
        } else {
            MetricTrend(
                metricName = "Workload",
                currentValue = null,
                previousValue = null,
                direction = TrendDirection.INSUFFICIENT_DATA,
                percentageChange = null,
                interpretation = "Insufficient academic deadlines in window for workload trend."
            )
        }

        // 2. Wellbeing Check-ins - Sort explicitly by parsed date first (do NOT rely on list order or take(7))
        val sortedCheckIns = checkIns.sortedBy { entry ->
            try {
                LocalDate.parse(entry.date, DATE_FORMATTER)
            } catch (e: Exception) {
                LocalDate.MIN
            }
        }

        val currentCheckIns = sortedCheckIns.filter { it.date in currentWindowDates }
        val previousCheckIns = sortedCheckIns.filter { it.date in previousWindowDates }

        val dataCompletenessRatio = (currentCheckIns.size / 7.0f).coerceIn(0.0f, 1.0f)

        // 3. Sleep Trend (only non-zero sleep values)
        val currentSleepList = currentCheckIns.filter { it.sleepHours > 0 }.map { it.sleepHours }
        val previousSleepList = previousCheckIns.filter { it.sleepHours > 0 }.map { it.sleepHours }

        val currentSleep = if (currentSleepList.isNotEmpty()) currentSleepList.average().toFloat() else null
        val previousSleep = if (previousSleepList.isNotEmpty()) previousSleepList.average().toFloat() else null
        val sleepTrend = calculateMetricTrend("Sleep Duration", currentSleep, previousSleep, isHigherBetter = true)

        // 4. Stress Trend
        val currentStressList = currentCheckIns.map { it.stressLevel }
        val previousStressList = previousCheckIns.map { it.stressLevel }

        val currentStress = if (currentStressList.isNotEmpty()) currentStressList.average().toFloat() else null
        val previousStress = if (previousStressList.isNotEmpty()) previousStressList.average().toFloat() else null
        val stressTrend = calculateMetricTrend("Stress Level", currentStress, previousStress, isHigherBetter = false)

        // 5. Energy Trend
        val currentEnergyList = currentCheckIns.map { it.energyLevel }
        val previousEnergyList = previousCheckIns.map { it.energyLevel }

        val currentEnergy = if (currentEnergyList.isNotEmpty()) currentEnergyList.average().toFloat() else null
        val previousEnergy = if (previousEnergyList.isNotEmpty()) previousEnergyList.average().toFloat() else null
        val energyTrend = calculateMetricTrend("Energy Level", currentEnergy, previousEnergy, isHigherBetter = true)

        // Overall Pattern Summary
        val summary = generatePatternSummary(
            workloadTrend = workloadTrend,
            sleepTrend = sleepTrend,
            stressTrend = stressTrend,
            energyTrend = energyTrend,
            completeness = dataCompletenessRatio
        )

        return TrendAnalysisResult(
            workloadTrend = workloadTrend,
            sleepTrend = sleepTrend,
            stressTrend = stressTrend,
            energyTrend = energyTrend,
            overallSummary = summary,
            dataCompletenessRatio = dataCompletenessRatio
        )
    }

    private fun calculateMetricTrend(
        metricName: String,
        currentVal: Float?,
        previousVal: Float?,
        isHigherBetter: Boolean
    ): MetricTrend {
        if (currentVal == null || previousVal == null) {
            return MetricTrend(
                metricName = metricName,
                currentValue = currentVal,
                previousValue = previousVal,
                direction = TrendDirection.INSUFFICIENT_DATA,
                percentageChange = null,
                interpretation = "Insufficient historical records for $metricName trend comparison."
            )
        }

        val diff = currentVal - previousVal
        val pct = if (previousVal > 0f) (diff / previousVal) * 100f else 0f

        val direction = when {
            diff > 0.5f -> TrendDirection.INCREASING
            diff < -0.5f -> TrendDirection.DECREASING
            else -> TrendDirection.STABLE
        }

        val interpretation = when (direction) {
            TrendDirection.INCREASING -> {
                if (isHigherBetter) "$metricName increased by %.1f (Positive recovery trend).".format(diff)
                else "$metricName increased by %.1f (Higher strain indicator).".format(diff)
            }
            TrendDirection.DECREASING -> {
                if (isHigherBetter) "$metricName decreased by %.1f (Lower rest indicator).".format(-diff)
                else "$metricName decreased by %.1f (Lower workload/stress indicator).".format(-diff)
            }
            TrendDirection.STABLE -> "$metricName remained relatively stable (Current: %.1f).".format(currentVal)
            TrendDirection.INSUFFICIENT_DATA -> "Insufficient trend data."
        }

        return MetricTrend(
            metricName = metricName,
            currentValue = currentVal,
            previousValue = previousVal,
            direction = direction,
            percentageChange = pct,
            interpretation = interpretation
        )
    }

    private fun generatePatternSummary(
        workloadTrend: MetricTrend,
        sleepTrend: MetricTrend,
        stressTrend: MetricTrend,
        energyTrend: MetricTrend,
        completeness: Float
    ): String {
        if (completeness < 0.2f && workloadTrend.direction == TrendDirection.INSUFFICIENT_DATA) {
            return "Not enough voluntary check-in data or historical records available yet to identify multi-week well-being patterns."
        }

        val issues = mutableListOf<String>()
        if (workloadTrend.direction == TrendDirection.INCREASING) issues.add("increasing academic workload")
        if (sleepTrend.direction == TrendDirection.DECREASING) issues.add("declining sleep duration")
        if (stressTrend.direction == TrendDirection.INCREASING) issues.add("rising self-reported stress")
        if (energyTrend.direction == TrendDirection.DECREASING) issues.add("decreasing energy levels")

        val improvements = mutableListOf<String>()
        if (sleepTrend.direction == TrendDirection.INCREASING) improvements.add("improving sleep duration")
        if (stressTrend.direction == TrendDirection.DECREASING) improvements.add("reducing stress levels")
        if (energyTrend.direction == TrendDirection.INCREASING) improvements.add("rising energy levels")

        return when {
            issues.isNotEmpty() && improvements.isNotEmpty() -> {
                "Recent records show a mixed pattern: ${issues.joinToString(" and ")} alongside ${improvements.joinToString(" and ")}."
            }
            issues.isNotEmpty() -> {
                "Historical records indicate escalating workload and stress pressure due to ${issues.joinToString(" and ")}."
            }
            improvements.isNotEmpty() -> {
                "Positive well-being recovery pattern observed with ${improvements.joinToString(" and ")}."
            }
            else -> {
                "Academic workload and self-reported well-being indicators have remained stable over the recent 7-day period."
            }
        }
    }
}
