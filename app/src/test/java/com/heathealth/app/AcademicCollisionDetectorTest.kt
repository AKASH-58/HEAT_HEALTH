package com.heathealth.app

import com.heathealth.app.data.local.entity.AcademicEventEntity
import com.heathealth.app.data.local.entity.WellbeingEntryEntity
import com.heathealth.app.util.AcademicCollisionDetector
import com.heathealth.app.util.ConflictSeverity
import com.heathealth.app.util.WorkloadAnalysisEngine
import com.heathealth.app.util.WorkloadStatus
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
    fun testNoAcademicEvents_ReturnsNoConflicts() {
        val conflicts = AcademicCollisionDetector.detectConflicts(
            events = emptyList(),
            recentCheckIns = emptyList(),
            today = today
        )
        assertTrue(conflicts.isEmpty())

        val analysis = WorkloadAnalysisEngine.analyzeWorkload(
            events = emptyList(),
            recentCheckIns = emptyList(),
            today = today
        )
        assertEquals(0.0f, analysis.total7DayPrepHours, 0.01f)
        assertEquals(0, analysis.upcomingDeadlinesCount)
        assertEquals(WorkloadStatus.LIGHT, analysis.overallWorkloadStatus)
    }

    @Test
    fun testOneUpcomingDeadline_ReturnsNoConflicts() {
        val dateStr = today.plusDays(3).format(dateFormatter)
        val events = listOf(
            AcademicEventEntity(
                id = "1",
                title = "Physics Lab Report",
                subject = "PHYS101",
                eventType = "Laboratory Submission",
                dueDate = dateStr,
                dueTimestamp = 1000L,
                estimatedPrepHours = 2.0f,
                priority = "Medium"
            )
        )

        val conflicts = AcademicCollisionDetector.detectConflicts(
            events = events,
            recentCheckIns = emptyList(),
            availableStudyHoursPerDay = 6.0f,
            today = today
        )
        assertTrue(conflicts.isEmpty())

        val analysis = WorkloadAnalysisEngine.analyzeWorkload(
            events = events,
            recentCheckIns = emptyList(),
            availableStudyHoursPerDay = 6.0f,
            today = today
        )
        assertEquals(2.0f, analysis.total7DayPrepHours, 0.01f)
        assertEquals(1, analysis.upcomingDeadlinesCount)
        assertEquals(WorkloadStatus.LIGHT, analysis.overallWorkloadStatus)
    }

    @Test
    fun testMultipleOverlappingDeadlines_TriggersClusteringConflict() {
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
    fun testHighWorkload_TriggersHeavyAcademicPeriodAndWorkloadStatus() {
        val events = (0..4).map { i ->
            AcademicEventEntity(
                id = "$i",
                title = "Task $i",
                subject = "SUBJ$i",
                eventType = if (i % 2 == 0) "Laboratory Submission" else "Assignment",
                dueDate = today.plusDays(i.toLong() + 1).format(dateFormatter),
                dueTimestamp = 1000L + i,
                estimatedPrepHours = 5.0f,
                priority = "High"
            )
        }

        val conflicts = AcademicCollisionDetector.detectConflicts(
            events = events,
            recentCheckIns = emptyList(),
            today = today
        )
        assertTrue(conflicts.any { it.category == "Heavy Academic Period" })

        val analysis = WorkloadAnalysisEngine.analyzeWorkload(
            events = events,
            recentCheckIns = emptyList(),
            availableStudyHoursPerDay = 4.0f,
            today = today
        )
        assertEquals(25.0f, analysis.total7DayPrepHours, 0.01f)
        assertEquals(WorkloadStatus.OVERLOADED, analysis.overallWorkloadStatus)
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
    fun testIncompleteWellbeingData_DoesNotRaiseFalseWellbeingWarnings() {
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
        assertFalse(conflicts.any { it.category in listOf("Sleep Deprivation", "Stress & Fatigue", "Recovery Deficit", "Compound Risk") })
    }

    @Test
    fun testPoorSleepCombinedWithAcademicPressure_TriggersSleepDeficitConflict() {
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

        assertTrue(conflicts.any { it.category == "Compound Risk" || it.category == "Sleep Deprivation" })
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

    @Test
    fun testEventModifications_ReflectsInConflictDetection() {
        val dateStr = today.plusDays(1).format(dateFormatter)
        val initialEvent = AcademicEventEntity(
            id = "1",
            title = "Heavy Assignment",
            subject = "CS202",
            eventType = "Assignment",
            dueDate = dateStr,
            dueTimestamp = 1000L,
            estimatedPrepHours = 9.0f,
            priority = "High",
            isCompleted = false
        )

        val conflictsBefore = AcademicCollisionDetector.detectConflicts(
            events = listOf(initialEvent),
            recentCheckIns = emptyList(),
            availableStudyHoursPerDay = 5.0f,
            today = today
        )
        assertTrue(conflictsBefore.any { it.category == "Workload Overload" })

        // Modify event: mark completed
        val modifiedEvent = initialEvent.copy(isCompleted = true)
        val conflictsAfter = AcademicCollisionDetector.detectConflicts(
            events = listOf(modifiedEvent),
            recentCheckIns = emptyList(),
            availableStudyHoursPerDay = 5.0f,
            today = today
        )
        assertTrue(conflictsAfter.isEmpty())
    }

    @Test
    fun testDeletedEvents_ReflectsInConflictDetection() {
        val dateStr = today.plusDays(2).format(dateFormatter)
        val event1 = AcademicEventEntity(id = "1", title = "Exam 1", subject = "CS101", eventType = "Examination", dueDate = dateStr, dueTimestamp = 1000L, estimatedPrepHours = 4.0f, priority = "High")
        val event2 = AcademicEventEntity(id = "2", title = "Exam 2", subject = "MATH101", eventType = "Examination", dueDate = dateStr, dueTimestamp = 1001L, estimatedPrepHours = 4.0f, priority = "High")

        val conflictsInitial = AcademicCollisionDetector.detectConflicts(
            events = listOf(event1, event2),
            recentCheckIns = emptyList(),
            today = today
        )
        assertTrue(conflictsInitial.any { it.category == "Deadline Clustering" })

        // Delete event 2
        val conflictsAfterDelete = AcademicCollisionDetector.detectConflicts(
            events = listOf(event1),
            recentCheckIns = emptyList(),
            today = today
        )
        assertTrue(conflictsAfterDelete.isEmpty())
    }
}
