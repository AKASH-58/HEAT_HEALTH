package com.heathealth.app

import com.heathealth.app.data.local.entity.AcademicEventEntity
import com.heathealth.app.data.local.entity.WellbeingEntryEntity
import com.heathealth.app.data.model.InterventionCategory
import com.heathealth.app.data.model.InterventionPriority
import com.heathealth.app.util.EarlyWarningRiskLevel
import com.heathealth.app.util.PersonalizedInterventionEngine
import com.heathealth.app.util.RiskAssessment
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class PersonalizedInterventionEngineTest {

    private val today = LocalDate.of(2025, 5, 20)
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    @Test
    fun testHighWorkload_GeneratesAcademicPlanningIntervention() {
        val events = listOf(
            AcademicEventEntity(
                id = "evt_1",
                title = "CS Final Exam",
                subject = "CS101",
                eventType = "Examination",
                dueDate = today.plusDays(2).format(dateFormatter),
                dueTimestamp = 1000L,
                estimatedPrepHours = 8.0f,
                priority = "High"
            )
        )

        val assessment = RiskAssessment(
            assessmentId = "eval_1",
            riskLevel = EarlyWarningRiskLevel.HIGH,
            riskScore = 65,
            contributingFactors = listOf("High 7-day academic workload"),
            explanation = "High workload",
            recommendations = listOf("Break prep into blocks"),
            dataCompleteness = 1.0f,
            relatedAcademicEventIds = listOf("evt_1")
        )

        val interventions = PersonalizedInterventionEngine.generateInterventions(
            events = events,
            checkIns = emptyList(),
            riskAssessment = assessment,
            conflicts = emptyList(),
            trendAnalysis = null,
            today = today
        )

        assertTrue(interventions.any { it.category == InterventionCategory.ACADEMIC_PLANNING })
        val acad = interventions.first { it.category == InterventionCategory.ACADEMIC_PLANNING }
        assertEquals(InterventionPriority.HIGH, acad.priority)
        assertTrue("CS Final Exam" in acad.title || "CS Final Exam" in acad.reason)
    }

    @Test
    fun testLowSleep_GeneratesSleepRecoveryIntervention() {
        val checkIns = listOf(
            WellbeingEntryEntity(
                date = today.minusDays(1).format(dateFormatter),
                sleepHours = 4.5f, // Critically short
                studyHours = 8.0f,
                stressLevel = 5,
                energyLevel = 6,
                breakMinutes = 20
            )
        )

        val interventions = PersonalizedInterventionEngine.generateInterventions(
            events = emptyList(),
            checkIns = checkIns,
            riskAssessment = null,
            conflicts = emptyList(),
            trendAnalysis = null,
            today = today
        )

        assertTrue(interventions.any { it.category == InterventionCategory.SLEEP_RECOVERY })
        val sleepInt = interventions.first { it.category == InterventionCategory.SLEEP_RECOVERY }
        assertEquals(InterventionPriority.HIGH, sleepInt.priority)
    }

    @Test
    fun testElevatedStress_GeneratesStressManagementIntervention() {
        val checkIns = listOf(
            WellbeingEntryEntity(
                date = today.minusDays(1).format(dateFormatter),
                sleepHours = 7.0f,
                studyHours = 6.0f,
                stressLevel = 9, // Elevated stress
                energyLevel = 5,
                breakMinutes = 15
            )
        )

        val interventions = PersonalizedInterventionEngine.generateInterventions(
            events = emptyList(),
            checkIns = checkIns,
            riskAssessment = null,
            conflicts = emptyList(),
            trendAnalysis = null,
            today = today
        )

        assertTrue(interventions.any { it.category == InterventionCategory.STRESS_MANAGEMENT })
    }

    @Test
    fun testLowEnergy_GeneratesEnergyManagementIntervention() {
        val checkIns = listOf(
            WellbeingEntryEntity(
                date = today.minusDays(1).format(dateFormatter),
                sleepHours = 7.0f,
                studyHours = 5.0f,
                stressLevel = 4,
                energyLevel = 3, // Low energy
                breakMinutes = 10
            )
        )

        val interventions = PersonalizedInterventionEngine.generateInterventions(
            events = emptyList(),
            checkIns = checkIns,
            riskAssessment = null,
            conflicts = emptyList(),
            trendAnalysis = null,
            today = today
        )

        assertTrue(interventions.any { it.category == InterventionCategory.ENERGY_MANAGEMENT })
    }

    @Test
    fun testLowRiskWithUpcomingTasks_GeneratesGeneralWellbeingFallback() {
        val events = listOf(
            AcademicEventEntity(
                id = "evt_light",
                title = "Light Homework",
                subject = "HIST101",
                eventType = "Assignment",
                dueDate = today.plusDays(4).format(dateFormatter),
                dueTimestamp = 1000L,
                estimatedPrepHours = 1.0f,
                priority = "Low"
            )
        )

        val interventions = PersonalizedInterventionEngine.generateInterventions(
            events = events,
            checkIns = emptyList(),
            riskAssessment = null,
            conflicts = emptyList(),
            trendAnalysis = null,
            today = today
        )

        assertTrue(interventions.any { it.category == InterventionCategory.GENERAL_WELLBEING })
    }

    @Test
    fun testSha256FingerprintGeneration_IsStableAndDeterministic() {
        val fp1 = PersonalizedInterventionEngine.generateFingerprint("ACADEMIC_PLANNING", "HIGH", "Reason A", "2025-05-20")
        val fp2 = PersonalizedInterventionEngine.generateFingerprint("ACADEMIC_PLANNING", "HIGH", "Reason A", "2025-05-20")

        assertEquals(fp1, fp2)
        assertEquals(64, fp1.length)
    }
}
