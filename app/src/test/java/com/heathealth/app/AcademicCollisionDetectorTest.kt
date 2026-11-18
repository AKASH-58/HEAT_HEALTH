package com.heathealth.app

import com.heathealth.app.data.local.entity.AcademicEventEntity
import com.heathealth.app.data.local.entity.WellbeingEntryEntity
import com.heathealth.app.util.AcademicCollisionDetector
import com.heathealth.app.util.ConflictSeverity
import com.heathealth.app.util.WorkloadAnalysisEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class AcademicCollisionDetectorTest {

    private val today = LocalDate.of(2025, 5, 1)
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    @Test
    fun testMultipleDeadlinesOnSameDay_TriggersClusteringConflict() {
        val dateStr = today.plusDays(2).format(dateFormatter)
        val events = listOf(
            AcademicEventEntity(
                id = "1",
                title = "CS Exam",
                subject = "CS101",
                eventType = "Examination",
                dueDate = dateStr,
                dueTimestamp = 1000L,
                estimatedPrepHours = 4.0f,
                priority = "High"
            ),
            AcademicEventEntity(
                id = "2",
                title = "Math Midterm",
                subject = "MATH201",
                eventType = "Examination",
                dueDate = dateStr,
                dueTimestamp = 1001L,
                estimatedPrepHours = 3.0f,
                priority = "High"
            )
        )

        val conflicts = AcademicCollisionDetector.detectConflicts(
            events = events,
            recentCheckIns = emptyList(),
            today = today
        )

        assertTrue(conflicts.any { it.category == "Deadline Clustering" })
    }

    @Test
    fun testOverloadedAcademicSchedule_TriggersWorkloadOverload() {
        val dateStr = today.plusDays(1).format(dateFormatter)
        val events = listOf(
            AcademicEventEntity(
                id = "1",
                title = "Project Report",
                subject = "CS301",
                eventType = "Project",
                dueDate = dateStr,
                dueTimestamp = 1000L,
                estimatedPrepHours = 8.0f,
                priority = "High"
            )
        )

        val conflicts = AcademicCollisionDetector.detectConflicts(
            events = events,
            recentCheckIns = emptyList(),
            availableStudyHoursPerDay = 5.0f,
            today = today
        )

        assertTrue(conflicts.any { it.category == "Workload Overload" })
    }

    @Test
    fun testCompletedAssignments_ExcludedFromConflictsAndWorkload() {
        val dateStr = today.plusDays(1).format(dateFormatter)
        val events = listOf(
            AcademicEventEntity(
                id = "1",
                title = "Completed Essay",
                subject = "ENG101",
                eventType = "Assignment",
                dueDate = dateStr,
                dueTimestamp = 1000L,
                estimatedPrepHours = 10.0f,
                priority = "High",
                isCompleted = true
            )
        )

        val analysis = WorkloadAnalysisEngine.analyzeWorkload(
            events = events,
            recentCheckIns = emptyList(),
            availableStudyHoursPerDay = 5.0f,
            today = today
        )

        assertEquals(0.0f, analysis.total7DayPrepHours, 0.01f)
        assertEquals(0, analysis.upcomingDeadlinesCount)

        val conflicts = AcademicCollisionDetector.detectConflicts(
            events = events,
            recentCheckIns = emptyList(),
            availableStudyHoursPerDay = 5.0f,
            today = today
        )

        assertTrue(conflicts.isEmpty())
    }

    @Test
    fun testMissingCheckInInformation_DoesNotRaiseFalseHighSeverityWarnings() {
        val dateStr = today.plusDays(1).format(dateFormatter)
        val events = listOf(
            AcademicEventEntity(
                id = "1",
                title = "Light Task",
                subject = "BIO101",
                eventType = "Assignment",
                dueDate = dateStr,
                dueTimestamp = 1000L,
                estimatedPrepHours = 1.0f,
                priority = "Low"
            )
        )

        // Empty check-ins
        val conflicts = AcademicCollisionDetector.detectConflicts(
            events = events,
            recentCheckIns = emptyList(),
            today = today
        )

        assertFalse(conflicts.any { it.severity == ConflictSeverity.HIGH })
    }

    @Test
    fun testInsufficientSleepAndHighStress_TriggersSleepAndStressConflicts() {
        val dateStr = today.plusDays(2).format(dateFormatter)
        val events = listOf(
            AcademicEventEntity(
                id = "1",
                title = "Final Exam",
                subject = "PHYS101",
                eventType = "Examination",
                dueDate = dateStr,
                dueTimestamp = 1000L,
                estimatedPrepHours = 8.0f,
                priority = "High"
            )
        )

        val checkIns = listOf(
            WellbeingEntryEntity(
                date = today.format(dateFormatter),
                sleepHours = 4.5f,
                studyHours = 8.0f,
                stressLevel = 8,
                energyLevel = 3,
                breakMinutes = 15
            )
        )

        val conflicts = AcademicCollisionDetector.detectConflicts(
            events = events,
            recentCheckIns = checkIns,
            today = today
        )

        assertTrue(conflicts.any { it.category == "Sleep Deprivation" })
        assertTrue(conflicts.any { it.category == "Stress & Fatigue" })
    }

    @Test
    fun testBalancedScheduleAndGoodWellbeing_ReturnsNoConflicts() {
        val dateStr = today.plusDays(3).format(dateFormatter)
        val events = listOf(
            AcademicEventEntity(
                id = "1",
                title = "Minor Quiz",
                subject = "HIST101",
                eventType = "Assignment",
                dueDate = dateStr,
                dueTimestamp = 1000L,
                estimatedPrepHours = 1.5f,
                priority = "Low"
            )
        )

        val checkIns = listOf(
            WellbeingEntryEntity(
                date = today.format(dateFormatter),
                sleepHours = 8.0f,
                studyHours = 3.0f,
                stressLevel = 3,
                energyLevel = 8,
                breakMinutes = 45
            )
        )

        val conflicts = AcademicCollisionDetector.detectConflicts(
            events = events,
            recentCheckIns = checkIns,
            availableStudyHoursPerDay = 6.0f,
            today = today
        )

        assertTrue(conflicts.isEmpty())
    }
}
