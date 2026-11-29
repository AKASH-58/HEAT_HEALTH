package com.heathealth.app

import com.heathealth.app.data.local.entity.AcademicEventEntity
import com.heathealth.app.data.local.entity.WellbeingEntryEntity
import com.heathealth.app.util.EarlyWarningEngine
import com.heathealth.app.util.EarlyWarningRiskLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class EarlyWarningEngineTest {

    private val today = LocalDate.of(2025, 5, 1)
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    @Test
    fun testSha256FingerprintStabilityAndOrderInvariance() {
        val factors1 = listOf("High 7-day workload", "Critically short sleep average")
        val factors2 = listOf("Critically short sleep average", "High 7-day workload") // Reversed order

        val fp1 = EarlyWarningEngine.generateFingerprint("Category A", "HIGH", factors1, "2025-05-15")
        val fp2 = EarlyWarningEngine.generateFingerprint("Category A", "HIGH", factors2, "2025-05-15")

        assertEquals(fp1, fp2) // Order invariant
        assertEquals(64, fp1.length) // SHA-256 hex string length
    }

    @Test
    fun testSha256FingerprintCollisionResistanceWhenFactorsChange() {
        val factors1 = listOf("High 7-day workload")
        val factors2 = listOf("High 7-day workload", "Elevated self-reported stress")

        val fp1 = EarlyWarningEngine.generateFingerprint("Category A", "HIGH", factors1, "2025-05-15")
        val fp2 = EarlyWarningEngine.generateFingerprint("Category A", "HIGH", factors2, "2025-05-15")

        assertNotEquals(fp1, fp2)
    }

    @Test
    fun testNoCheckIns_WithNoEvents_ReturnsInsufficientDataRiskLevel() {
        val (assessment, _) = EarlyWarningEngine.evaluateEarlyWarning(
            events = emptyList(),
            checkIns = emptyList(),
            today = today
        )

        assertEquals(EarlyWarningRiskLevel.INSUFFICIENT_DATA, assessment.riskLevel)
        assertEquals(0, assessment.riskScore)
        assertEquals(0, assessment.checkInsCount)
    }

    @Test
    fun testInsufficientData_ReturnsInsufficientDataRiskLevel() {
        // 1 check-in (insufficient data threshold is < 2) and no academic events
        val checkIns = listOf(
            WellbeingEntryEntity(
                date = today.format(dateFormatter),
                sleepHours = 7.0f,
                studyHours = 4.0f,
                stressLevel = 5,
                energyLevel = 6,
                breakMinutes = 30
            )
        )

        val (assessment, _) = EarlyWarningEngine.evaluateEarlyWarning(
            events = emptyList(),
            checkIns = checkIns,
            today = today
        )

        assertEquals(EarlyWarningRiskLevel.INSUFFICIENT_DATA, assessment.riskLevel)
        assertEquals(1, assessment.checkInsCount)
    }

    @Test
    fun testBalancedScheduleAndGoodSleep_ReturnsLowRisk() {
        val dateStr = today.plusDays(3).format(dateFormatter)
        val events = listOf(
            AcademicEventEntity(
                id = "1",
                title = "Light Reading",
                subject = "HIST101",
                eventType = "Assignment",
                dueDate = dateStr,
                dueTimestamp = 1000L,
                estimatedPrepHours = 1.0f
            )
        )

        val checkIns = (0..3).map { i ->
            WellbeingEntryEntity(
                date = today.minusDays(i.toLong()).format(dateFormatter),
                sleepHours = 8.0f,
                studyHours = 2.0f,
                stressLevel = 2,
                energyLevel = 8,
                breakMinutes = 45
            )
        }

        val (assessment, _) = EarlyWarningEngine.evaluateEarlyWarning(
            events = events,
            checkIns = checkIns,
            today = today
        )

        assertEquals(EarlyWarningRiskLevel.LOW, assessment.riskLevel)
        assertTrue(assessment.riskScore < 25)
        assertEquals(5, assessment.factorContributions.size)
    }

    @Test
    fun testModerateRisk_ReturnsModerateRiskLevel() {
        val dateStr = today.plusDays(2).format(dateFormatter)
        val events = listOf(
            AcademicEventEntity(
                id = "1",
                title = "Midterm Exam",
                subject = "CS201",
                eventType = "Examination",
                dueDate = dateStr,
                dueTimestamp = 1000L,
                estimatedPrepHours = 8.0f,
                priority = "High"
            )
        )

        val checkIns = (0..2).map { i ->
            WellbeingEntryEntity(
                date = today.minusDays(i.toLong()).format(dateFormatter),
                sleepHours = 6.0f, // Slightly below target
                studyHours = 6.0f,
                stressLevel = 7, // Elevated stress
                energyLevel = 5,
                breakMinutes = 20
            )
        }

        val (assessment, _) = EarlyWarningEngine.evaluateEarlyWarning(
            events = events,
            checkIns = checkIns,
            today = today
        )

        assertEquals(EarlyWarningRiskLevel.MODERATE, assessment.riskLevel)
        assertTrue(assessment.riskScore in 25..49)
    }

    @Test
    fun testHighWorkloadAndShortSleep_ReturnsHighRisk() {
        val date1 = today.plusDays(1).format(dateFormatter)
        val date2 = today.plusDays(2).format(dateFormatter)

        val events = listOf(
            AcademicEventEntity(
                id = "1",
                title = "Exam 1",
                subject = "CS101",
                eventType = "Examination",
                dueDate = date1,
                dueTimestamp = 1000L,
                estimatedPrepHours = 12.0f,
                priority = "High"
            ),
            AcademicEventEntity(
                id = "2",
                title = "Exam 2",
                subject = "MATH101",
                eventType = "Examination",
                dueDate = date2,
                dueTimestamp = 2000L,
                estimatedPrepHours = 10.0f,
                priority = "High"
            )
        )

        val checkIns = (0..4).map { i ->
            WellbeingEntryEntity(
                date = today.minusDays(i.toLong()).format(dateFormatter),
                sleepHours = 4.0f, // Critically short
                studyHours = 10.0f,
                stressLevel = 9, // Persistent high stress
                energyLevel = 3, // Low energy
                breakMinutes = 15
            )
        }

        val (assessment, _) = EarlyWarningEngine.evaluateEarlyWarning(
            events = events,
            checkIns = checkIns,
            availableStudyHoursPerDay = 5.0f,
            today = today
        )

        assertEquals(EarlyWarningRiskLevel.HIGH, assessment.riskLevel)
        assertTrue(assessment.riskScore >= 50)
        assertTrue(assessment.contributingFactors.any { "workload" in it.lowercase() })
        assertTrue(assessment.contributingFactors.any { "sleep" in it.lowercase() })
    }

    @Test
    fun testChangingCheckInValues_UpdatesRiskAssessment() {
        val dateStr = today.plusDays(2).format(dateFormatter)
        val events = listOf(
            AcademicEventEntity(
                id = "1",
                title = "Lab Exam",
                subject = "PHYS101",
                eventType = "Examination",
                dueDate = dateStr,
                dueTimestamp = 1000L,
                estimatedPrepHours = 6.0f
            )
        )

        // Good sleep check-ins
        val goodCheckIns = (0..3).map { i ->
            WellbeingEntryEntity(
                date = today.minusDays(i.toLong()).format(dateFormatter),
                sleepHours = 8.0f,
                studyHours = 3.0f,
                stressLevel = 2,
                energyLevel = 8,
                breakMinutes = 40
            )
        }

        val (goodAssessment, _) = EarlyWarningEngine.evaluateEarlyWarning(events, goodCheckIns, today = today)

        // Poor sleep check-ins
        val poorCheckIns = (0..3).map { i ->
            WellbeingEntryEntity(
                date = today.minusDays(i.toLong()).format(dateFormatter),
                sleepHours = 4.0f,
                studyHours = 8.0f,
                stressLevel = 9,
                energyLevel = 2,
                breakMinutes = 10
            )
        }

        val (poorAssessment, _) = EarlyWarningEngine.evaluateEarlyWarning(events, poorCheckIns, today = today)

        assertTrue(poorAssessment.riskScore > goodAssessment.riskScore)
        assertNotEquals(goodAssessment.riskLevel, poorAssessment.riskLevel)
    }

    @Test
    fun testRiskScoreBoundaries_ClampedBetween0And100() {
        val checkIns = (0..6).map { i ->
            WellbeingEntryEntity(
                date = today.minusDays(i.toLong()).format(dateFormatter),
                sleepHours = 3.0f,
                studyHours = 12.0f,
                stressLevel = 10,
                energyLevel = 1,
                breakMinutes = 0
            )
        }

        val events = (1..5).map { i ->
            AcademicEventEntity(
                id = "$i",
                title = "Major Task $i",
                subject = "CS$i",
                eventType = "Examination",
                dueDate = today.plusDays((i % 3).toLong()).format(dateFormatter),
                dueTimestamp = 1000L + i,
                estimatedPrepHours = 10.0f
            )
        }

        val (assessment, _) = EarlyWarningEngine.evaluateEarlyWarning(
            events = events,
            checkIns = checkIns,
            availableStudyHoursPerDay = 4.0f,
            today = today
        )

        assertTrue(assessment.riskScore in 0..100)
    }
}
